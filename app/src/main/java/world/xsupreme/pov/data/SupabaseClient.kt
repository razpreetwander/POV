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
import java.util.concurrent.TimeUnit

@Serializable
private data class SupabaseProfilePayload(
    val id: String,
    val username: String,
    @SerialName("avatar_url") val avatarUrl: String,
    @SerialName("updated_at") val updatedAt: String
)

@Serializable
private data class SupabaseReportPayload(
    @SerialName("message_id") val messageId: String,
    val reason: String,
    @SerialName("created_at") val createdAt: String
)

@Serializable
private data class SupabaseBlockPayload(
    @SerialName("user_id") val userId: String,
    @SerialName("sender_ip_hash") val senderIpHash: String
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

    fun isConfigured(): Boolean {
        return baseUrl != "https://your-project.supabase.co" &&
            anonKey != "your-anon-key" &&
            baseUrl.startsWith("https://")
    }

    suspend fun checkUsernameAvailable(username: String): Boolean = withContext(Dispatchers.IO) {
        val clean = username.lowercase().trim()
        if (clean.length < 3) return@withContext false
        val reserved = setOf("admin", "pov", "official", "support", "root")
        if (clean in reserved) return@withContext false

        if (!isConfigured()) return@withContext true

        runCatching {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/profiles?select=username&username=eq.$encoded")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $anonKey")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching true
                val body = resp.body?.string().orEmpty()
                body.trim() == "[]"
            }
        }.getOrDefault(true)
    }

    suspend fun saveProfile(profile: UserProfile): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext true
        val clean = profile.username.lowercase().trim()
        val avatarMarker = if (!profile.avatarImagePath.isNullOrBlank()) "photo" else "color:${profile.avatarColorIndex}"
        val payload = SupabaseProfilePayload(
            id = clean,
            username = clean,
            avatarUrl = avatarMarker,
            updatedAt = toIsoString()
        )
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/profiles?on_conflict=username")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $anonKey")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
                .post(json.encodeToString(payload).toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    suspend fun fetchMessages(username: String): List<PovMessage> = withContext(Dispatchers.IO) {
        if (!isConfigured() || username.isBlank()) return@withContext emptyList()
        val clean = URLEncoder.encode(username.lowercase().trim(), "UTF-8")
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/messages?select=*&recipient_id=eq.$clean&order=created_at.desc")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $anonKey")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) emptyList() else json.decodeFromString<List<PovMessage>>(body)
            }
        }.getOrDefault(emptyList())
    }

    suspend fun reportMessage(messageId: String, reason: String): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext true
        runCatching {
            val payload = SupabaseReportPayload(
                messageId = messageId,
                reason = reason,
                createdAt = toIsoString()
            )
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/reports")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $anonKey")
                .addHeader("Content-Type", "application/json")
                .post(json.encodeToString(payload).toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    suspend fun blockSender(username: String, senderIpHash: String): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured() || username.isBlank() || senderIpHash.isBlank()) return@withContext true
        runCatching {
            val payload = SupabaseBlockPayload(
                userId = username.lowercase().trim(),
                senderIpHash = senderIpHash
            )
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/blocked_senders")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $anonKey")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "resolution=ignore-duplicates")
                .post(json.encodeToString(payload).toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    fun subscribeToMessages(
        username: String,
        scope: CoroutineScope,
        onNewMessage: (PovMessage) -> Unit
    ): () -> Unit {
        if (!isConfigured() || username.isBlank()) return {}
        val cleanUser = username.lowercase().trim()
        val wsUrl = baseUrl.replace("https://", "wss://") +
            "/realtime/v1/websocket?apikey=${URLEncoder.encode(anonKey, "UTF-8")}&vsn=1.0.0"

        var heartbeatJob: Job? = null
        var webSocket: WebSocket? = null

        val request = Request.Builder().url(wsUrl).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                val joinMsg = buildJsonObject {
                    put("topic", "realtime:public:messages")
                    put("event", "phx_join")
                    put("ref", "1")
                    put("payload", buildJsonObject {
                        put("config", buildJsonObject {
                            put("postgres_changes", kotlinx.serialization.json.buildJsonArray {
                                add(buildJsonObject {
                                    put("event", "INSERT")
                                    put("schema", "public")
                                    put("table", "messages")
                                    put("filter", "recipient_id=eq.$cleanUser")
                                })
                            })
                        })
                    })
                }
                ws.send(joinMsg.toString())

                heartbeatJob = scope.launch(Dispatchers.IO) {
                    var ref = 2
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
