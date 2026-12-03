package world.xsupreme.pov.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import world.xsupreme.pov.data.DailyNudgeWorker
import world.xsupreme.pov.data.EngagementWorker
import world.xsupreme.pov.data.InboxPollWorker
import world.xsupreme.pov.data.LocalStorage
import world.xsupreme.pov.data.NotificationHelper
import world.xsupreme.pov.data.OffensiveFilter
import world.xsupreme.pov.data.ShareUtils
import world.xsupreme.pov.data.SupabaseClient
import world.xsupreme.pov.data.UsernameCheckStatus
import world.xsupreme.pov.data.toIsoString
import world.xsupreme.pov.model.AppScreen
import world.xsupreme.pov.model.AppSettings
import world.xsupreme.pov.model.BioDetails
import world.xsupreme.pov.model.MainTab
import world.xsupreme.pov.model.PovMessage
import world.xsupreme.pov.model.PromptSuggestions
import world.xsupreme.pov.model.ShareTarget
import world.xsupreme.pov.model.UserProfile
import world.xsupreme.pov.theme.AllCardStyles
import world.xsupreme.pov.ui.screens.BioSectionField
import java.util.UUID
import kotlin.math.min
import kotlin.math.roundToInt

data class ConfirmDialogState(
    val title: String,
    val message: String,
    val isDestructive: Boolean = true,
    val onConfirm: () -> Unit
)

data class PovUiState(
    val screen: AppScreen = AppScreen.Splash,
    val previousTab: MainTab = MainTab.PLAY,
    val activeTab: MainTab = MainTab.PLAY,
    val profile: UserProfile = UserProfile(),
    val draftUsername: String = "",
    val draftPin: String = "",
    val isExistingAccountMode: Boolean = false,
    val onboardingStep: Int = 1,
    val draftSupabaseUserId: String = "",
    val draftSupabaseAccessToken: String = "",
    val draftSupabaseRefreshToken: String = "",
    val usernameError: String? = null,
    val isUsernameAvailable: Boolean = false,
    val isCheckingUsername: Boolean = false,
    val suggestedUsernames: List<String> = emptyList(),
    val draftAvatarColorIndex: Int = 0,
    val draftAvatarImagePath: String? = null,
    val pendingCropBitmap: Bitmap? = null,
    val messages: List<PovMessage> = emptyList(),
    val blockedSenders: List<String> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val isRefreshingInbox: Boolean = false,
    val isSharingCard: Boolean = false,
    val showEditQuestionSheet: Boolean = false,
    val selectedMessage: PovMessage? = null,
    val editingBioField: BioSectionField? = null,
    val showBlockedSheet: Boolean = false,
    val showProSheet: Boolean = false,
    val confirmDialog: ConfirmDialogState? = null,
    val toastMessage: String? = null
) {
    val unreadCount: Int
        get() = messages.count { !it.isRead }

    val repliedCount: Int
        get() = messages.count { !it.replyText.isNullOrBlank() }

    val visibleMessages: List<PovMessage>
        get() = messages
            .filter { msg -> msg.senderIpHash.isBlank() || msg.senderIpHash !in blockedSenders }
            .map { msg ->
                msg.copy(
                    content = OffensiveFilter.sanitize(msg.content, settings.filterOffensiveWords)
                )
            }
}

class PovViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LocalStorage(application.applicationContext)
    private val supabase = SupabaseClient()

    private val _uiState = MutableStateFlow(PovUiState())
    val uiState: StateFlow<PovUiState> = _uiState.asStateFlow()

    private var realtimeUnsubscribe: (() -> Unit)? = null
    private var toastJob: kotlinx.coroutines.Job? = null
    private var usernameCheckJob: kotlinx.coroutines.Job? = null

    init {
        bootstrap()
    }

    private fun hashPin(username: String, pin: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest("${username.lowercase().trim()}:$pin".toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun generateRelatedSuggestions(base: String): List<String> {
        val clean = base.lowercase().trim().take(13).ifBlank { "pov" }
        val suffix1 = (10..99).random()
        val suffix2 = listOf("pov", "real", "official", "x", "07").random()
        return listOf(
            "${clean}_$suffix1",
            "iam_$clean".take(20),
            "${clean}_$suffix2".take(20)
        ).distinct().filter { it != base && it.length in 3..20 }
    }

    private fun bootstrap() {
        viewModelScope.launch {
            val savedProfile = storage.getProfile()
            val savedMessages = storage.getMessages()
            val savedBlocked = storage.getBlockedSenders()
            val savedSettings = storage.getSettings()

            _uiState.update {
                it.copy(
                    profile = savedProfile ?: UserProfile(),
                    messages = savedMessages,
                    blockedSenders = savedBlocked,
                    settings = savedSettings,
                    draftAvatarColorIndex = savedProfile?.avatarColorIndex ?: 0,
                    draftAvatarImagePath = savedProfile?.avatarImagePath
                )
            }

            delay(1350L)

            if (savedProfile != null && savedProfile.username.isNotBlank()) {
                if (savedProfile.supabaseAccessToken.isNotBlank()) {
                    supabase.setAuthToken(savedProfile.supabaseAccessToken)
                }
                if (savedProfile.supabaseRefreshToken.isNotBlank()) {
                    val refreshed = supabase.refreshSession(savedProfile.supabaseRefreshToken)
                    if (refreshed != null) {
                        val updatedProfile = savedProfile.copy(
                            supabaseUserId = refreshed.userId,
                            supabaseAccessToken = refreshed.accessToken,
                            supabaseRefreshToken = refreshed.refreshToken
                        )
                        storage.saveProfile(updatedProfile)
                        _uiState.update { it.copy(profile = updatedProfile) }
                    }
                }
                _uiState.update { it.copy(screen = AppScreen.Main) }
                val activeProfile = _uiState.value.profile
                syncInboxAndRealtime(activeProfile.username, activeProfile.supabaseUserId)
            } else {
                _uiState.update {
                    it.copy(
                        screen = AppScreen.HandleOnboarding,
                        suggestedUsernames = emptyList()
                    )
                }
            }
        }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(1900L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    // --- Navigation ---

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(screen = screen) }
    }

    fun selectTab(tab: MainTab) {
        if (tab == MainTab.INBOX) {
            _uiState.update {
                it.copy(
                    activeTab = tab,
                    previousTab = tab
                )
            }
            refreshInbox()
        } else {
            _uiState.update {
                it.copy(
                    activeTab = tab,
                    previousTab = tab
                )
            }
        }
    }

    fun openProfile() {
        _uiState.update { it.copy(screen = AppScreen.Profile) }
    }

    fun openActivity() {
        _uiState.update { it.copy(screen = AppScreen.Activity) }
    }

    fun openSettings() {
        _uiState.update { it.copy(screen = AppScreen.Settings) }
    }

    fun backToMain() {
        _uiState.update { it.copy(screen = AppScreen.Main) }
    }

    // --- Onboarding & Interactive Photo Cropper ---

    fun onToggleOnboardingMode(existingMode: Boolean) {
        usernameCheckJob?.cancel()
        _uiState.update {
            it.copy(
                isExistingAccountMode = existingMode,
                onboardingStep = 1,
                draftPin = "",
                usernameError = null,
                isUsernameAvailable = false,
                isCheckingUsername = false,
                suggestedUsernames = emptyList()
            )
        }
        val current = _uiState.value.draftUsername
        if (current.length >= 3) onDraftUsernameChange(current)
    }

    fun onDraftPinChange(input: String) {
        val cleaned = input.filter { !it.isWhitespace() }.take(4)
        _uiState.update { it.copy(draftPin = cleaned, usernameError = null) }
    }

    fun onBackOnboardingStep() {
        _uiState.update { it.copy(onboardingStep = 1, draftPin = "", usernameError = null) }
    }

    fun onDraftUsernameChange(input: String) {
        val cleaned = input.lowercase().filter { it in 'a'..'z' || it in '0'..'9' || it == '_' || it == '.' }.take(20)
        usernameCheckJob?.cancel()
        if (cleaned.isEmpty()) {
            _uiState.update {
                it.copy(
                    draftUsername = "",
                    usernameError = null,
                    isUsernameAvailable = false,
                    isCheckingUsername = false,
                    suggestedUsernames = emptyList()
                )
            }
            return
        }
        if (cleaned.length < 3) {
            _uiState.update {
                it.copy(
                    draftUsername = cleaned,
                    usernameError = "Use at least 3 characters (a-z, 0-9, _ or .)",
                    isUsernameAvailable = false,
                    isCheckingUsername = false,
                    suggestedUsernames = emptyList()
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                draftUsername = cleaned,
                usernameError = null,
                isUsernameAvailable = false,
                isCheckingUsername = true,
                suggestedUsernames = emptyList()
            )
        }

        val existingMode = _uiState.value.isExistingAccountMode
        usernameCheckJob = viewModelScope.launch {
            delay(350L)
            val status = supabase.checkUsernameAvailability(cleaned)
            if (_uiState.value.draftUsername != cleaned) return@launch
            if (existingMode) {
                when (status) {
                    UsernameCheckStatus.TAKEN -> _uiState.update {
                        it.copy(isCheckingUsername = false, isUsernameAvailable = true, usernameError = null, suggestedUsernames = emptyList())
                    }
                    UsernameCheckStatus.AVAILABLE -> _uiState.update {
                        it.copy(isCheckingUsername = false, isUsernameAvailable = false, usernameError = "No account found for @$cleaned", suggestedUsernames = emptyList())
                    }
                    UsernameCheckStatus.INVALID -> _uiState.update {
                        it.copy(isCheckingUsername = false, isUsernameAvailable = false, usernameError = "Use 3–20 characters: a-z, 0-9, _ or .", suggestedUsernames = emptyList())
                    }
                    UsernameCheckStatus.ERROR -> _uiState.update {
                        it.copy(isCheckingUsername = false, isUsernameAvailable = false, usernameError = "Check connection and try again", suggestedUsernames = emptyList())
                    }
                }
            } else {
                when (status) {
                    UsernameCheckStatus.AVAILABLE -> _uiState.update {
                        it.copy(isCheckingUsername = false, isUsernameAvailable = true, usernameError = null, suggestedUsernames = emptyList())
                    }
                    UsernameCheckStatus.TAKEN -> _uiState.update {
                        it.copy(
                            isCheckingUsername = false,
                            isUsernameAvailable = false,
                            usernameError = "Already taken — try one below!",
                            suggestedUsernames = generateRelatedSuggestions(cleaned)
                        )
                    }
                    UsernameCheckStatus.INVALID -> _uiState.update {
                        it.copy(isCheckingUsername = false, isUsernameAvailable = false, usernameError = "Use 3–20 characters: a-z, 0-9, _ or .", suggestedUsernames = emptyList())
                    }
                    UsernameCheckStatus.ERROR -> _uiState.update {
                        it.copy(isCheckingUsername = false, isUsernameAvailable = false, usernameError = "Check connection and try again", suggestedUsernames = emptyList())
                    }
                }
            }
        }
    }

    fun submitUsername() {
        val state = _uiState.value
        val username = state.draftUsername
        val existingMode = state.isExistingAccountMode

        if (state.onboardingStep == 1) {
            if (username.length < 3) {
                _uiState.update { it.copy(usernameError = "Use at least 3 characters (a-z, 0-9, _ or .)") }
                return
            }
            usernameCheckJob?.cancel()
            viewModelScope.launch {
                _uiState.update { it.copy(isCheckingUsername = true, usernameError = null) }
                val status = supabase.checkUsernameAvailability(username)
                if (existingMode) {
                    when (status) {
                        UsernameCheckStatus.TAKEN -> _uiState.update {
                            it.copy(isCheckingUsername = false, isUsernameAvailable = true, onboardingStep = 2, draftPin = "", usernameError = null)
                        }
                        UsernameCheckStatus.AVAILABLE -> _uiState.update {
                            it.copy(isCheckingUsername = false, isUsernameAvailable = false, usernameError = "No account found for @$username")
                        }
                        UsernameCheckStatus.INVALID -> _uiState.update {
                            it.copy(isCheckingUsername = false, isUsernameAvailable = false, usernameError = "Use 3–20 characters: a-z, 0-9, _ or .")
                        }
                        UsernameCheckStatus.ERROR -> _uiState.update {
                            it.copy(isCheckingUsername = false, isUsernameAvailable = false, usernameError = "Couldn't reach server. Check internet & retry.")
                        }
                    }
                } else {
                    when (status) {
                        UsernameCheckStatus.AVAILABLE -> _uiState.update {
                            it.copy(isCheckingUsername = false, isUsernameAvailable = true, onboardingStep = 2, draftPin = "", usernameError = null, suggestedUsernames = emptyList())
                        }
                        UsernameCheckStatus.TAKEN -> _uiState.update {
                            it.copy(
                                isCheckingUsername = false,
                                isUsernameAvailable = false,
                                usernameError = "That username is already taken. Try one below!",
                                suggestedUsernames = generateRelatedSuggestions(username)
                            )
                        }
                        UsernameCheckStatus.INVALID -> _uiState.update {
                            it.copy(isCheckingUsername = false, isUsernameAvailable = false, usernameError = "Use 3–20 characters: a-z, 0-9, _ or .")
                        }
                        UsernameCheckStatus.ERROR -> _uiState.update {
                            it.copy(isCheckingUsername = false, isUsernameAvailable = false, usernameError = "Couldn't reach server. Check internet & retry.")
                        }
                    }
                }
            }
            return
        }

        // Step 2: Verify or set 4-character PIN
        val pin = state.draftPin
        if (pin.length != 4) {
            _uiState.update { it.copy(usernameError = "Enter a 4-character PIN") }
            return
        }
        val computedHash = hashPin(username, pin)

        if (existingMode) {
            val backup = storage.getAccountBackup(username)
            val savedDeviceHash = storage.getPinHash(username) ?: backup?.pinHash
            if (!savedDeviceHash.isNullOrBlank() && savedDeviceHash != computedHash) {
                _uiState.update { it.copy(usernameError = "Wrong PIN for @$username") }
                return
            }
            viewModelScope.launch {
                _uiState.update { it.copy(isCheckingUsername = true, usernameError = null) }
                val refreshed = backup?.supabaseRefreshToken?.takeIf { it.isNotBlank() }?.let {
                    supabase.refreshSession(it)
                }
                val session = refreshed ?: if (backup == null || backup.supabaseUserId.isBlank()) {
                    supabase.ensureAnonymousSession()
                } else null

                if (session == null && backup?.supabaseAccessToken?.isNotBlank() == true) {
                    supabase.setAuthToken(backup.supabaseAccessToken)
                }

                storage.savePinHash(username, computedHash)
                val restoredProfile = (backup ?: UserProfile(id = username, username = username)).copy(
                    id = username,
                    username = username,
                    pinHash = computedHash,
                    supabaseUserId = session?.userId ?: backup?.supabaseUserId.orEmpty(),
                    supabaseAccessToken = session?.accessToken ?: backup?.supabaseAccessToken.orEmpty(),
                    supabaseRefreshToken = session?.refreshToken ?: backup?.supabaseRefreshToken.orEmpty()
                )
                storage.saveProfile(restoredProfile)
                supabase.saveProfile(restoredProfile)
                _uiState.update {
                    it.copy(
                        isCheckingUsername = false,
                        profile = restoredProfile,
                        screen = AppScreen.Main
                    )
                }
                syncInboxAndRealtime(username, restoredProfile.supabaseUserId)
                showToast("Welcome back, @$username!")
            }
        } else {
            viewModelScope.launch {
                _uiState.update { it.copy(isCheckingUsername = true, usernameError = null) }
                val session = supabase.ensureAnonymousSession()
                storage.savePinHash(username, computedHash)
                _uiState.update {
                    it.copy(
                        draftSupabaseUserId = session?.userId.orEmpty(),
                        draftSupabaseAccessToken = session?.accessToken.orEmpty(),
                        draftSupabaseRefreshToken = session?.refreshToken.orEmpty(),
                        isCheckingUsername = false,
                        screen = AppScreen.PhotoOnboarding(fromProfile = false)
                    )
                }
            }
        }
    }

    fun openPhotoEditorFromProfile() {
        val p = _uiState.value.profile
        _uiState.update {
            it.copy(
                draftAvatarColorIndex = p.avatarColorIndex,
                draftAvatarImagePath = p.avatarImagePath,
                screen = AppScreen.PhotoOnboarding(fromProfile = true)
            )
        }
    }

    fun selectDraftAvatarColor(index: Int) {
        _uiState.update {
            it.copy(
                draftAvatarColorIndex = index,
                draftAvatarImagePath = null
            )
        }
    }

    fun pickAvatarPhoto(uri: Uri) {
        viewModelScope.launch {
            val bitmap = storage.loadBitmapForCrop(uri)
            if (bitmap != null) {
                _uiState.update { it.copy(pendingCropBitmap = bitmap) }
            } else {
                showToast("Could not load photo")
            }
        }
    }

    fun cancelPhotoCrop() {
        _uiState.update { it.copy(pendingCropBitmap = null) }
    }

    fun confirmPhotoCrop(
        cropCenterNormX: Float,
        cropCenterNormY: Float,
        cropSideNormWidth: Float,
        cropSideNormHeight: Float
    ) {
        val src = _uiState.value.pendingCropBitmap ?: return
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                val w = src.width
                val h = src.height
                val cropW = (cropSideNormWidth * w).roundToInt().coerceIn(32, w)
                val cropH = (cropSideNormHeight * h).roundToInt().coerceIn(32, h)
                val side = min(cropW, cropH)
                val left = ((cropCenterNormX * w) - side / 2f).roundToInt().coerceIn(0, (w - side).coerceAtLeast(0))
                val top = ((cropCenterNormY * h) - side / 2f).roundToInt().coerceIn(0, (h - side).coerceAtLeast(0))
                val cropped = Bitmap.createBitmap(src, left, top, side, side)
                val path = storage.saveCroppedAvatarBitmap(cropped)
                if (cropped != src) cropped.recycle()
                path
            }
            if (savedPath != null) {
                _uiState.update {
                    it.copy(
                        draftAvatarImagePath = savedPath,
                        pendingCropBitmap = null
                    )
                }
                showToast("Photo cropped & ready")
            } else {
                _uiState.update { it.copy(pendingCropBitmap = null) }
                showToast("Could not crop photo")
            }
        }
    }

    fun finishPhotoStep(skip: Boolean = false) {
        val state = _uiState.value
        val isFromProfile = (state.screen as? AppScreen.PhotoOnboarding)?.fromProfile == true
        val finalUsername = if (isFromProfile) state.profile.username else state.draftUsername

        val hasPhoto = !skip && state.draftAvatarImagePath != null
        val updatedChecklist = state.profile.checklist.copy(
            photoAdded = state.profile.checklist.photoAdded || hasPhoto
        )

        val supabaseUid = if (isFromProfile) {
            state.profile.supabaseUserId
        } else {
            state.draftSupabaseUserId.ifBlank { state.profile.supabaseUserId }
        }
        val accessToken = if (isFromProfile) {
            state.profile.supabaseAccessToken
        } else {
            state.draftSupabaseAccessToken.ifBlank { state.profile.supabaseAccessToken }
        }
        val refreshToken = if (isFromProfile) {
            state.profile.supabaseRefreshToken
        } else {
            state.draftSupabaseRefreshToken.ifBlank { state.profile.supabaseRefreshToken }
        }

        val newProfile = state.profile.copy(
            id = finalUsername,
            supabaseUserId = supabaseUid,
            supabaseAccessToken = accessToken,
            supabaseRefreshToken = refreshToken,
            username = finalUsername,
            avatarColorIndex = if (skip) state.profile.avatarColorIndex else state.draftAvatarColorIndex,
            avatarImagePath = if (skip) null else state.draftAvatarImagePath,
            checklist = updatedChecklist
        )

        storage.saveProfile(newProfile)
        _uiState.update {
            it.copy(
                profile = newProfile,
                screen = if (isFromProfile) AppScreen.Profile else AppScreen.Main
            )
        }

        viewModelScope.launch {
            supabase.saveProfile(newProfile)
        }
        if (!isFromProfile) {
            syncInboxAndRealtime(finalUsername, supabaseUid)
            EngagementWorker.scheduleAfterCreateOrShare(getApplication<Application>().applicationContext)
        }
    }

    // --- Play Screen Actions ---

    fun selectTheme(index: Int) {
        val safeIdx = index.coerceIn(0, AllCardStyles.lastIndex)
        val updated = _uiState.value.profile.copy(themeIndex = safeIdx)
        storage.saveProfile(updated)
        _uiState.update { it.copy(profile = updated) }
    }

    fun shufflePrompt() {
        val current = _uiState.value.profile.customPrompt
        val idx = PromptSuggestions.indexOf(current)
        val next = PromptSuggestions[(idx + 1) % PromptSuggestions.size]
        val updated = _uiState.value.profile.copy(customPrompt = next)
        storage.saveProfile(updated)
        _uiState.update { it.copy(profile = updated) }
    }

    fun openEditQuestionSheet() {
        _uiState.update { it.copy(showEditQuestionSheet = true) }
    }

    fun closeEditQuestionSheet() {
        _uiState.update { it.copy(showEditQuestionSheet = false) }
    }

    fun saveCustomPrompt(newPrompt: String) {
        val finalPrompt = newPrompt.trim().ifBlank { PromptSuggestions.first() }
        val updated = _uiState.value.profile.copy(customPrompt = finalPrompt)
        storage.saveProfile(updated)
        _uiState.update {
            it.copy(
                profile = updated,
                showEditQuestionSheet = false
            )
        }
        showToast("Question updated")
    }

    fun copyShareLink() {
        val ctx = getApplication<Application>().applicationContext
        val profile = _uiState.value.profile
        val link = ShareUtils.getUserLink(profile.username)
        ShareUtils.copyToClipboard(ctx, link)
        markChecklist(linkShared = true)
        showToast("Link copied")
    }

    fun shareStoryCard() {
        val ctx = getApplication<Application>().applicationContext
        val state = _uiState.value
        val style = AllCardStyles[state.profile.themeIndex.coerceIn(0, AllCardStyles.lastIndex)]
        viewModelScope.launch {
            _uiState.update { it.copy(isSharingCard = true) }
            ShareUtils.shareStoryCard(
                context = ctx,
                profile = state.profile,
                style = style,
                promptText = state.profile.customPrompt
            )
            markChecklist(linkShared = true)
            EngagementWorker.scheduleAfterCreateOrShare(ctx)
            _uiState.update { it.copy(isSharingCard = false) }
        }
    }

    // --- Inbox & Message Detail Actions ---

    private var foregroundPollJob: kotlinx.coroutines.Job? = null

    private fun syncInboxAndRealtime(username: String, supabaseUserId: String = "") {
        val ctx = getApplication<Application>().applicationContext
        InboxPollWorker.schedule(ctx)
        DailyNudgeWorker.schedule(ctx)
        refreshInbox()
        realtimeUnsubscribe?.invoke()
        val recipientKey = supabaseUserId.ifBlank { username }
        realtimeUnsubscribe = supabase.subscribeToMessages(recipientKey, viewModelScope) { incoming ->
            viewModelScope.launch {
                val current = storage.getMessages()
                if (current.none { it.id == incoming.id }) {
                    val updated = listOf(incoming) + current
                    storage.saveMessages(updated)
                    _uiState.update { it.copy(messages = updated) }
                    if (_uiState.value.settings.newMessageAlerts) {
                        showToast("New anonymous message!")
                        NotificationHelper.showNewMessageNotification(ctx)
                    }
                }
                supabase.deleteDeliveredMessages(listOf(incoming.id))
            }
        }
        foregroundPollJob?.cancel()
        foregroundPollJob = viewModelScope.launch {
            while (true) {
                delay(12_000L)
                refreshInbox(silent = true)
            }
        }
    }

    fun refreshInbox(silent: Boolean = false) {
        val ctx = getApplication<Application>().applicationContext
        val profile = _uiState.value.profile
        val username = profile.username
        if ((username.isBlank() && profile.supabaseUserId.isBlank()) || !supabase.isConfigured()) return

        viewModelScope.launch {
            if (!silent) _uiState.update { it.copy(isRefreshingInbox = true) }
            val storedLocal = storage.getMessages()
            val remote = supabase.fetchMessages(username, profile.supabaseUserId)
            if (remote.isNotEmpty()) {
                val localById = storedLocal.associateBy { it.id }
                val newRemoteCount = remote.count { it.id !in localById }
                val remoteMerged = remote.map { msg ->
                    val existing = localById[msg.id]
                    if (existing != null) {
                        msg.copy(
                            isRead = existing.isRead || msg.isRead,
                            replyText = existing.replyText ?: msg.replyText
                        )
                    } else msg
                }
                val remoteIds = remoteMerged.map { it.id }.toSet()
                val localOnly = storedLocal.filterNot { it.id in remoteIds }
                val merged = (remoteMerged + localOnly).sortedByDescending { it.createdAt }
                storage.saveMessages(merged)
                _uiState.update { it.copy(messages = merged) }
                // Delete delivered messages from server once saved on device
                supabase.deleteDeliveredMessages(remote.map { it.id })
                if (newRemoteCount > 0 && _uiState.value.settings.newMessageAlerts) {
                    NotificationHelper.showNewMessageNotification(ctx)
                }
            } else if (storedLocal != _uiState.value.messages) {
                _uiState.update { it.copy(messages = storedLocal) }
            }
            if (!silent) _uiState.update { it.copy(isRefreshingInbox = false) }
        }
    }

    fun openMessage(msg: PovMessage) {
        val updated = _uiState.value.messages.map {
            if (it.id == msg.id) it.copy(isRead = true) else it
        }
        storage.saveMessages(updated)
        _uiState.update {
            it.copy(
                messages = updated,
                selectedMessage = msg.copy(isRead = true)
            )
        }
    }

    fun closeMessageSheet() {
        _uiState.update { it.copy(selectedMessage = null) }
    }

    fun saveReplyLocally(messageId: String, replyText: String) {
        val trimmed = replyText.trim()
        if (trimmed.isBlank()) {
            showToast("Write a reply first")
            return
        }
        val updated = _uiState.value.messages.map {
            if (it.id == messageId) it.copy(isRead = true, replyText = trimmed) else it
        }
        storage.saveMessages(updated)
        markChecklist(replied = true)
        _uiState.update {
            it.copy(
                messages = updated,
                selectedMessage = updated.find { m -> m.id == messageId }
            )
        }
        showToast("Reply saved on device")
    }

    fun shareReplyCard(
        message: PovMessage,
        replyText: String,
        styleIndex: Int,
        fontIndex: Int,
        target: ShareTarget
    ) {
        val trimmed = replyText.trim()
        if (trimmed.isBlank()) {
            showToast("Write a reply first")
            return
        }
        val updated = _uiState.value.messages.map {
            if (it.id == message.id) it.copy(isRead = true, replyText = trimmed) else it
        }
        storage.saveMessages(updated)
        markChecklist(replied = true)
        _uiState.update {
            it.copy(
                messages = updated,
                selectedMessage = null
            )
        }

        val ctx = getApplication<Application>().applicationContext
        viewModelScope.launch {
            ShareUtils.shareReplyCard(
                context = ctx,
                promptText = message.promptText,
                messageContent = message.content,
                replyText = trimmed,
                styleIndex = styleIndex,
                fontIndex = fontIndex,
                target = target
            )
        }
        showToast("Reply card ready to share")
    }

    fun requestDeleteMessage(message: PovMessage) {
        _uiState.update {
            it.copy(
                selectedMessage = null,
                confirmDialog = ConfirmDialogState(
                    title = "Delete message",
                    message = "This message will be removed from this device.",
                    isDestructive = true,
                    onConfirm = {
                        val remaining = _uiState.value.messages.filterNot { m -> m.id == message.id }
                        storage.saveMessages(remaining)
                        _uiState.update { state ->
                            state.copy(messages = remaining, confirmDialog = null)
                        }
                        showToast("Message deleted")
                    }
                )
            )
        }
    }

    fun requestReportAndBlock(message: PovMessage) {
        _uiState.update {
            it.copy(
                selectedMessage = null,
                confirmDialog = ConfirmDialogState(
                    title = "Report and block",
                    message = "The sender will be blocked and this message sent to our safety team.",
                    isDestructive = true,
                    onConfirm = {
                        val hash = message.senderIpHash.ifBlank { "blocked_${message.id}" }
                        val blocked = (_uiState.value.blockedSenders + hash).distinct()
                        storage.saveBlockedSenders(blocked)

                        val remaining = _uiState.value.messages.filterNot { m -> m.id == message.id }
                        storage.saveMessages(remaining)

                        val username = _uiState.value.profile.username
                        viewModelScope.launch {
                            supabase.reportMessage(message.id, "user_reported")
                            supabase.blockSender(username, hash)
                        }

                        _uiState.update { state ->
                            state.copy(
                                blockedSenders = blocked,
                                messages = remaining,
                                confirmDialog = null
                            )
                        }
                        showToast("Sender blocked")
                    }
                )
            )
        }
    }

    // --- Profile Bio Sections & Checklist Actions ---

    fun openBioEditor(field: BioSectionField) {
        _uiState.update { it.copy(editingBioField = field) }
    }

    fun closeBioEditor() {
        _uiState.update { it.copy(editingBioField = null) }
    }

    fun saveBioDetails(updatedBio: BioDetails, newUsername: String = _uiState.value.profile.username) {
        val current = _uiState.value.profile
        val cleanNew = newUsername.lowercase().trim().filter { it in 'a'..'z' || it in '0'..'9' || it == '_' || it == '.' }.take(20)

        if (cleanNew.isBlank() || cleanNew == current.username) {
            val nextProfile = current.copy(bioDetails = updatedBio)
            storage.saveProfile(nextProfile)
            _uiState.update {
                it.copy(
                    profile = nextProfile,
                    editingBioField = null
                )
            }
            viewModelScope.launch { supabase.saveProfile(nextProfile) }
            showToast("Profile updated")
            return
        }

        if (cleanNew.length < 3) {
            showToast("Username must be at least 3 characters")
            return
        }

        viewModelScope.launch {
            when (supabase.checkUsernameAvailability(cleanNew)) {
                UsernameCheckStatus.AVAILABLE -> {
                    val existingPinHash = storage.getPinHash(current.username) ?: current.pinHash
                    if (existingPinHash.isNotBlank()) {
                        storage.savePinHash(cleanNew, existingPinHash)
                    }
                    val nextProfile = current.copy(
                        id = cleanNew,
                        username = cleanNew,
                        pinHash = existingPinHash,
                        bioDetails = updatedBio
                    )
                    storage.saveProfile(nextProfile)
                    supabase.saveProfile(nextProfile)
                    _uiState.update {
                        it.copy(
                            profile = nextProfile,
                            editingBioField = null
                        )
                    }
                    syncInboxAndRealtime(cleanNew, nextProfile.supabaseUserId)
                    showToast("Updated to @$cleanNew")
                }
                UsernameCheckStatus.TAKEN -> showToast("@$cleanNew is already taken")
                UsernameCheckStatus.INVALID -> showToast("Invalid username format")
                UsernameCheckStatus.ERROR -> showToast("Couldn't verify username — check internet")
            }
        }
    }

    private fun markChecklist(
        photoAdded: Boolean? = null,
        linkShared: Boolean? = null,
        replied: Boolean? = null,
        instaBioAdded: Boolean? = null,
        confessionShared: Boolean? = null
    ) {
        val current = _uiState.value.profile
        val nextChecklist = current.checklist.copy(
            photoAdded = photoAdded ?: current.checklist.photoAdded,
            linkShared = linkShared ?: current.checklist.linkShared,
            replied = replied ?: current.checklist.replied,
            instaBioAdded = instaBioAdded ?: current.checklist.instaBioAdded,
            confessionShared = confessionShared ?: current.checklist.confessionShared
        )
        if (nextChecklist == current.checklist) return
        val nextProfile = current.copy(checklist = nextChecklist)
        storage.saveProfile(nextProfile)
        _uiState.update { it.copy(profile = nextProfile) }
    }

    fun copyBioLinkFromProfile() {
        val ctx = getApplication<Application>().applicationContext
        val link = ShareUtils.getUserLink(_uiState.value.profile.username)
        ShareUtils.copyToClipboard(ctx, link)
        markChecklist(instaBioAdded = true)
        showToast("Link copied. Paste it in your bio")
    }

    fun activateConfessionsMode() {
        markChecklist(confessionShared = true)
        val confIndex = AllCardStyles.indexOfFirst { it.id == "CONF" }.coerceAtLeast(0)
        val updated = _uiState.value.profile.copy(
            themeIndex = confIndex,
            customPrompt = "confess something to me",
            checklist = _uiState.value.profile.checklist.copy(confessionShared = true)
        )
        storage.saveProfile(updated)
        _uiState.update {
            it.copy(
                profile = updated,
                screen = AppScreen.Main,
                activeTab = MainTab.PLAY
            )
        }
        showToast("Confessions card ready!")
    }

    // --- Settings Actions ---

    fun setNewMessageAlertsEnabled(enabled: Boolean) {
        val next = _uiState.value.settings.copy(newMessageAlerts = enabled)
        storage.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
        showToast(if (enabled) "Message alerts enabled" else "Message alerts muted")
    }

    fun toggleOffensiveFilter() {
        val next = _uiState.value.settings.copy(
            filterOffensiveWords = !_uiState.value.settings.filterOffensiveWords
        )
        storage.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun requestClearMessageCache() {
        if (_uiState.value.messages.isEmpty()) {
            showToast("Message cache is already empty")
            return
        }
        _uiState.update {
            it.copy(
                confirmDialog = ConfirmDialogState(
                    title = "Clear message cache",
                    message = "Remove locally cached messages from this device? Pull to refresh inbox anytime to reload.",
                    isDestructive = true,
                    onConfirm = {
                        storage.saveMessages(emptyList())
                        _uiState.update { state ->
                            state.copy(messages = emptyList(), confirmDialog = null)
                        }
                        showToast("Message cache cleared")
                    }
                )
            )
        }
    }

    fun openBlockedSheet() {
        _uiState.update { it.copy(showBlockedSheet = true) }
    }

    fun closeBlockedSheet() {
        _uiState.update { it.copy(showBlockedSheet = false) }
    }

    fun unblockSender(hash: String) {
        val updated = _uiState.value.blockedSenders.filterNot { it == hash }
        storage.saveBlockedSenders(updated)
        _uiState.update { it.copy(blockedSenders = updated) }
        showToast("Sender unblocked")
    }

    fun openProSheet() {
        _uiState.update { it.copy(showProSheet = true) }
    }

    fun closeProSheet() {
        _uiState.update { it.copy(showProSheet = false) }
    }

    fun activateProPreview() {
        val updated = _uiState.value.profile.copy(isPro = true)
        storage.saveProfile(updated)
        _uiState.update {
            it.copy(
                profile = updated,
                showProSheet = false
            )
        }
        showToast("POV PRO unlocked")
    }

    fun openExternalLegal(path: String = "") {
        val ctx = getApplication<Application>().applicationContext
        ShareUtils.openUrl(ctx, "https://p0v.me$path")
        showToast("Opens on p0v.me")
    }

    fun requestLogout() {
        _uiState.update {
            it.copy(
                confirmDialog = ConfirmDialogState(
                    title = "Log out",
                    message = "You'll be signed out on this device. Your @${it.profile.username} handle stays reserved with your 4-character PIN.",
                    isDestructive = false,
                    onConfirm = { performLogout() }
                )
            )
        }
    }

    fun requestDeleteAccount() {
        _uiState.update {
            it.copy(
                confirmDialog = ConfirmDialogState(
                    title = "Delete account",
                    message = "Your username, link and all messages will be permanently removed and your username will be freed.",
                    isDestructive = true,
                    onConfirm = { performDeleteAccount() }
                )
            )
        }
    }

    private fun performLogout() {
        realtimeUnsubscribe?.invoke()
        realtimeUnsubscribe = null
        foregroundPollJob?.cancel()
        foregroundPollJob = null
        val ctx = getApplication<Application>().applicationContext
        EngagementWorker.cancelAll(ctx)
        InboxPollWorker.cancel(ctx)
        DailyNudgeWorker.cancel(ctx)
        supabase.setAuthToken(null)
        storage.clearSessionOnly()
        _uiState.value = PovUiState(
            screen = AppScreen.HandleOnboarding,
            isExistingAccountMode = true,
            messages = emptyList()
        )
        showToast("Logged out")
    }

    private fun performDeleteAccount() {
        val currentProfile = _uiState.value.profile
        realtimeUnsubscribe?.invoke()
        realtimeUnsubscribe = null
        foregroundPollJob?.cancel()
        foregroundPollJob = null
        val ctx = getApplication<Application>().applicationContext
        EngagementWorker.cancelAll(ctx)
        InboxPollWorker.cancel(ctx)
        DailyNudgeWorker.cancel(ctx)
        viewModelScope.launch {
            supabase.deleteProfile(currentProfile.username, currentProfile.supabaseUserId)
            supabase.setAuthToken(null)
            storage.clearAll()
            _uiState.value = PovUiState(
                screen = AppScreen.HandleOnboarding,
                isExistingAccountMode = false,
                messages = emptyList()
            )
            showToast("Account deleted")
        }
    }

    fun dismissConfirmDialog() {
        _uiState.update { it.copy(confirmDialog = null) }
    }

    override fun onCleared() {
        super.onCleared()
        realtimeUnsubscribe?.invoke()
    }
}
