package world.xsupreme.pov.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import world.xsupreme.pov.BuildConfig
import world.xsupreme.pov.model.PovMessage
import world.xsupreme.pov.model.UserProfile
import java.net.URLEncoder
import java.util.UUID
import java.util.concurrent.TimeUnit

@Serializable
private data class SupabaseProfilePayload(
    val id: String,
    val username: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("avatar_url") val avatarUrl: String
)

enum class UsernameCheckStatus {
    AVAILABLE,
    TAKEN,
    INVALID,
    ERROR
}

data class AuthSession(
    val userId: String,
    val accessToken: String,
    val refreshToken: String
)

class SupabaseClient {
    private val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val anonKey = BuildConfig.SUPABASE_ANON_KEY

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    @Volatile
    private var userAccessToken: String? = null

    fun setAuthToken(accessToken: String?) {
        userAccessToken = accessToken?.takeIf { it.isNotBlank() }
    }

    fun isConfigured(): Boolean {
        return baseUrl != "https://your-project.supabase.co" &&
            anonKey != "your-anon-key" &&
            baseUrl.startsWith("https://")
    }

    private fun Request.Builder.addSupabaseHeaders(): Request.Builder {
        addHeader("apikey", anonKey)
        val token = userAccessToken ?: anonKey.takeIf { it.startsWith("eyJ") }
        if (!token.isNullOrBlank()) {
            addHeader("Authorization", "Bearer $token")
        }
        return this
    }

    suspend fun checkUsernameAvailability(username: String): UsernameCheckStatus = withContext(Dispatchers.IO) {
        val clean = username.lowercase().trim()
        if (!Regex("^[a-z0-9_.]{3,20}$").matches(clean)) return@withContext UsernameCheckStatus.INVALID
        val reserved = setOf("admin", "pov", "official", "support", "root", "help", "terms", "privacy", "api")
        if (clean in reserved) return@withContext UsernameCheckStatus.TAKEN

        if (!isConfigured()) return@withContext UsernameCheckStatus.AVAILABLE

        runCatching {
            val rpcBody = buildJsonObject { put("p_username", clean) }.toString()
            val rpcReq = Request.Builder()
                .url("$baseUrl/rest/v1/rpc/get_public_profile")
                .addSupabaseHeaders()
                .addHeader("Content-Type", "application/json")
                .post(rpcBody.toRequestBody(jsonMediaType))
                .build()
            client.newCall(rpcReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty().trim()
                    return@runCatching if (body == "[]" || body.isEmpty()) {
                        UsernameCheckStatus.AVAILABLE
                    } else {
                        UsernameCheckStatus.TAKEN
                    }
                }
            }

            // Fallback direct table check
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/profiles?select=username&username=eq.$encoded")
                .addSupabaseHeaders()
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching UsernameCheckStatus.ERROR
                val body = resp.body?.string().orEmpty().trim()
                if (body == "[]" || body.isEmpty()) UsernameCheckStatus.AVAILABLE else UsernameCheckStatus.TAKEN
            }
        }.getOrDefault(UsernameCheckStatus.ERROR)
    }

    private fun parseAuthSession(body: String): AuthSession? {
        val obj = json.parseToJsonElement(body).jsonObject
        val token = obj["access_token"]?.jsonPrimitive?.content
        val refresh = obj["refresh_token"]?.jsonPrimitive?.content.orEmpty()
        val uid = obj["user"]?.jsonObject?.get("id")?.jsonPrimitive?.content
        return if (!token.isNullOrBlank() && !uid.isNullOrBlank()) {
            userAccessToken = token
            AuthSession(userId = uid, accessToken = token, refreshToken = refresh)
        } else null
    }

    suspend fun ensureAnonymousSession(): AuthSession? = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext null
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/signup")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post("{}".toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                parseAuthSession(resp.body?.string().orEmpty())
            }
        }.getOrNull()
    }

    suspend fun refreshSession(refreshToken: String): AuthSession? = withContext(Dispatchers.IO) {
        if (!isConfigured() || refreshToken.isBlank()) return@withContext null
        runCatching {
            val payload = buildJsonObject { put("refresh_token", refreshToken) }.toString()
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=refresh_token")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                parseAuthSession(resp.body?.string().orEmpty())
            }
        }.getOrNull()
    }

    suspend fun saveProfile(profile: UserProfile): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext true
        val clean = profile.username.lowercase().trim()
        val display = profile.bioDetails.displayName.trim().ifBlank { "@$clean" }
        val avatarMarker = if (!profile.avatarImagePath.isNullOrBlank()) "photo" else "color:${profile.avatarColorIndex}"
        val profileId = profile.supabaseUserId.ifBlank { UUID.randomUUID().toString() }
        val payload = SupabaseProfilePayload(
            id = profileId,
            username = clean,
            displayName = display,
            avatarUrl = avatarMarker
        )
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/profiles?on_conflict=username")
                .addSupabaseHeaders()
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
                .post(json.encodeToString(payload).toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    suspend fun deleteProfile(username: String, supabaseUserId: String = ""): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured() || (username.isBlank() && supabaseUserId.isBlank())) return@withContext true
        val clean = URLEncoder.encode(username.lowercase().trim(), "UTF-8")
        val uid = URLEncoder.encode(supabaseUserId.trim(), "UTF-8")
        runCatching {
            val url = if (supabaseUserId.isNotBlank()) {
                "$baseUrl/rest/v1/profiles?id=eq.$uid"
            } else {
                "$baseUrl/rest/v1/profiles?username=eq.$clean"
            }
            val req = Request.Builder()
                .url(url)
                .addSupabaseHeaders()
                .delete()
                .build()
            client.newCall(req).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    suspend fun fetchMessages(username: String, supabaseUserId: String = ""): List<PovMessage> = withContext(Dispatchers.IO) {
        if (!isConfigured() || (username.isBlank() && supabaseUserId.isBlank())) return@withContext emptyList()
        val keys = listOfNotNull(
            supabaseUserId.trim().takeIf { it.isNotBlank() },
            username.lowercase().trim().takeIf { it.isNotBlank() }
        ).distinct()

        for (key in keys) {
            val encoded = URLEncoder.encode(key, "UTF-8")
            val result = runCatching {
                val req = Request.Builder()
                    .url("$baseUrl/rest/v1/messages?select=id,recipient_id,body,created_at&recipient_id=eq.$encoded&order=created_at.desc")
                    .addSupabaseHeaders()
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@runCatching emptyList()
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank() || body.trim() == "[]") emptyList()
                    else json.decodeFromString<List<PovMessage>>(body)
                }
            }.getOrDefault(emptyList())
            if (result.isNotEmpty()) return@withContext result
        }
        emptyList()
    }

    suspend fun deleteDeliveredMessages(messageIds: List<String>): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured() || messageIds.isEmpty()) return@withContext true
        val joined = messageIds.joinToString(",") { id ->
            val clean = id.replace("\"", "").trim()
            if (clean.contains(" ") || clean.contains(",")) "\"$clean\"" else clean
        }
        val encodedIn = URLEncoder.encode("($joined)", "UTF-8")
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/messages?id=in.$encodedIn")
                .addSupabaseHeaders()
                .delete()
                .build()
            client.newCall(req).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    suspend fun reportMessage(messageId: String, reason: String): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext true
        runCatching {
            val payload = buildJsonObject {
                put("message_id", messageId)
                put("reason", reason)
                put("created_at", toIsoString())
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/reports")
                .addSupabaseHeaders()
                .addHeader("Content-Type", "application/json")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    suspend fun blockSender(username: String, senderIpHash: String): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured() || username.isBlank() || senderIpHash.isBlank()) return@withContext true
        runCatching {
            val payload = buildJsonObject {
                put("user_id", username.lowercase().trim())
                put("sender_ip_hash", senderIpHash)
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/blocked_senders")
                .addSupabaseHeaders()
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "resolution=ignore-duplicates")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    fun subscribeToMessages(
        recipientKey: String,
        scope: CoroutineScope,
        onNewMessage: (PovMessage) -> Unit
    ): () -> Unit {
        if (!isConfigured() || recipientKey.isBlank()) return {}
        val cleanKey = recipientKey.trim()
        val wsUrl = baseUrl.replace("https://", "wss://") +
            "/realtime/v1/websocket?apikey=${URLEncoder.encode(anonKey, "UTF-8")}&vsn=1.0.0"

        var heartbeatJob: Job? = null
        var webSocket: WebSocket? = null

        val request = Request.Builder().url(wsUrl).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                val token = userAccessToken ?: anonKey.takeIf { it.startsWith("eyJ") }
                val joinMsg = buildJsonObject {
                    put("topic", "realtime:public:messages")
                    put("event", "phx_join")
                    put("ref", "1")
                    put("payload", buildJsonObject {
                        if (!token.isNullOrBlank()) put("access_token", token)
                        put("config", buildJsonObject {
                            put("postgres_changes", kotlinx.serialization.json.buildJsonArray {
                                add(buildJsonObject {
                                    put("event", "INSERT")
                                    put("schema", "public")
                                    put("table", "messages")
                                    put("filter", "recipient_id=eq.$cleanKey")
                                })
                            })
                        })
                    })
                }
                ws.send(joinMsg.toString())
                if (!token.isNullOrBlank()) {
                    val authMsg = buildJsonObject {
                        put("topic", "realtime:public:messages")
                        put("event", "access_token")
                        put("ref", "2")
                        put("payload", buildJsonObject { put("access_token", token) })
                    }
                    ws.send(authMsg.toString())
                }

                heartbeatJob = scope.launch(Dispatchers.IO) {
                    var ref = 3
                    while (isActive) {
                        delay(25_000L)
                        val hb = """{"topic":"phoenix","event":"heartbeat","payload":{},"ref":"${ref++}"}"""
                        ws.send(hb)
                    }
                }
            }

            override fun onMessage(ws: WebSocket, text: String) {
                runCatching {
                    val root = json.parseToJsonElement(text).jsonObject
                    val event = root["event"]?.jsonPrimitive?.content
                    if (event == "postgres_changes") {
                        val record: JsonObject? = root["payload"]
                            ?.jsonObject?.get("data")
                            ?.jsonObject?.get("record")
                            ?.jsonObject
                        if (record != null) {
                            val msg = json.decodeFromJsonElement<PovMessage>(record)
                            onNewMessage(msg)
                        }
                    }
                }
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                heartbeatJob?.cancel()
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                heartbeatJob?.cancel()
            }
        })

        return {
            heartbeatJob?.cancel()
            webSocket?.close(1000, "closed")
        }
    }
}
