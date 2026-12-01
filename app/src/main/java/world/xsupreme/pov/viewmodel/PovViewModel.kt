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
import world.xsupreme.pov.data.LocalStorage
import world.xsupreme.pov.data.OffensiveFilter
import world.xsupreme.pov.data.ShareUtils
import world.xsupreme.pov.data.SupabaseClient
import world.xsupreme.pov.data.toIsoString
import world.xsupreme.pov.model.AppScreen
import world.xsupreme.pov.model.AppSettings
import world.xsupreme.pov.model.MainTab
import world.xsupreme.pov.model.PovMessage
import world.xsupreme.pov.model.PromptSuggestions
import world.xsupreme.pov.model.SampleDemoMessages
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
    val usernameError: String? = null,
    val isUsernameAvailable: Boolean = false,
    val isCheckingUsername: Boolean = false,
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

    init {
        bootstrap()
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
                _uiState.update { it.copy(screen = AppScreen.Main) }
                syncInboxAndRealtime(savedProfile.username)
            } else {
                _uiState.update { it.copy(screen = AppScreen.HandleOnboarding) }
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
            val marked = _uiState.value.messages.map { it.copy(isRead = true) }
            storage.saveMessages(marked)
            _uiState.update {
                it.copy(
                    activeTab = tab,
                    previousTab = tab,
                    messages = marked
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

    fun onDraftUsernameChange(input: String) {
        val cleaned = input.lowercase().filter { it in 'a'..'z' || it in '0'..'9' || it == '_' }.take(20)
        val error = when {
            cleaned.isEmpty() -> null
            cleaned.length < 3 -> "Use at least 3 characters: a-z, 0-9 and _"
            else -> null
        }
        _uiState.update {
            it.copy(
                draftUsername = cleaned,
                usernameError = error,
                isUsernameAvailable = cleaned.length >= 3
            )
        }
    }

    fun submitUsername() {
        val username = _uiState.value.draftUsername
        if (username.length < 3) {
            _uiState.update { it.copy(usernameError = "Use at least 3 characters: a-z, 0-9 and _") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingUsername = true, usernameError = null) }
            val available = supabase.checkUsernameAvailable(username)
            if (!available) {
                _uiState.update {
                    it.copy(
                        isCheckingUsername = false,
                        isUsernameAvailable = false,
                        usernameError = "Username is already taken. Try another!"
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    isCheckingUsername = false,
                    isUsernameAvailable = true,
                    screen = AppScreen.PhotoOnboarding(fromProfile = false)
                )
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

        val newProfile = state.profile.copy(
            id = finalUsername,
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
            syncInboxAndRealtime(finalUsername)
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
            _uiState.update { it.copy(isSharingCard = false) }
        }
    }

    // --- Inbox & Message Detail Actions ---

    private fun syncInboxAndRealtime(username: String) {
        refreshInbox()
        realtimeUnsubscribe?.invoke()
        realtimeUnsubscribe = supabase.subscribeToMessages(username, viewModelScope) { incoming ->
            viewModelScope.launch {
                val current = _uiState.value.messages
                if (current.none { it.id == incoming.id }) {
                    val updated = listOf(incoming) + current
                    storage.saveMessages(updated)
                    _uiState.update { it.copy(messages = updated) }
                    if (_uiState.value.settings.newMessageAlerts) {
                        showToast("New anonymous message!")
                    }
                }
            }
        }
    }

    fun refreshInbox() {
        val username = _uiState.value.profile.username
        if (username.isBlank() || !supabase.isConfigured()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingInbox = true) }
            val remote = supabase.fetchMessages(username)
            if (remote.isNotEmpty()) {
                val localById = _uiState.value.messages.associateBy { it.id }
                val merged = remote.map { msg ->
                    val existing = localById[msg.id]
                    if (existing != null) {
                        msg.copy(
                            isRead = existing.isRead || msg.isRead,
                            replyText = existing.replyText ?: msg.replyText
                        )
                    } else msg
                }
                storage.saveMessages(merged)
                _uiState.update { it.copy(messages = merged) }
            }
            _uiState.update { it.copy(isRefreshingInbox = false) }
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
        gradientIndex: Int,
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
                gradientIndex = gradientIndex,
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

    fun getBioFieldValue(field: BioSectionField): String {
        val b = _uiState.value.profile.bioDetails
        return when (field) {
            BioSectionField.BIRTHDAY -> b.birthday
            BioSectionField.SCHOOL -> b.school
            BioSectionField.PASSIONS -> b.passions
            BioSectionField.PERSONAL_LIFE -> b.personalLife
            BioSectionField.RED_FLAGS -> b.redFlags
            BioSectionField.GREEN_FLAGS -> b.greenFlags
            BioSectionField.LOVE_LANGUAGE -> b.loveLanguage
            BioSectionField.STAR_SIGN -> b.starSign
            BioSectionField.SOCIAL_LINK -> b.socialLink
        }
    }

    fun saveBioSection(field: BioSectionField, value: String) {
        val current = _uiState.value.profile
        val b = current.bioDetails
        val nextBio = when (field) {
            BioSectionField.BIRTHDAY -> b.copy(birthday = value)
            BioSectionField.SCHOOL -> b.copy(school = value)
            BioSectionField.PASSIONS -> b.copy(passions = value)
            BioSectionField.PERSONAL_LIFE -> b.copy(personalLife = value)
            BioSectionField.RED_FLAGS -> b.copy(redFlags = value)
            BioSectionField.GREEN_FLAGS -> b.copy(greenFlags = value)
            BioSectionField.LOVE_LANGUAGE -> b.copy(loveLanguage = value)
            BioSectionField.STAR_SIGN -> b.copy(starSign = value)
            BioSectionField.SOCIAL_LINK -> b.copy(socialLink = value)
        }
        val nextProfile = current.copy(bioDetails = nextBio)
        storage.saveProfile(nextProfile)
        _uiState.update {
            it.copy(
                profile = nextProfile,
                editingBioField = null
            )
        }
        showToast("${field.title} updated")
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

    // --- Settings & PRO Actions ---

    fun toggleNewMessageAlerts() {
        val next = _uiState.value.settings.copy(
            newMessageAlerts = !_uiState.value.settings.newMessageAlerts
        )
        storage.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun toggleProductUpdates() {
        val next = _uiState.value.settings.copy(
            productUpdates = !_uiState.value.settings.productUpdates
        )
        storage.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun toggleOffensiveFilter() {
        val next = _uiState.value.settings.copy(
            filterOffensiveWords = !_uiState.value.settings.filterOffensiveWords
        )
        storage.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun sendTestMessage() {
        val demo = PovMessage(
            id = "demo_${UUID.randomUUID()}",
            recipientId = _uiState.value.profile.username,
            promptText = _uiState.value.profile.customPrompt,
            content = SampleDemoMessages.random(),
            createdAt = toIsoString(),
            isRead = false,
            senderIpHash = "demo_sender_${System.currentTimeMillis()}"
        )
        val updated = listOf(demo) + _uiState.value.messages
        storage.saveMessages(updated)
        _uiState.update {
            it.copy(
                messages = updated,
                screen = AppScreen.Main,
                activeTab = MainTab.PLAY
            )
        }
        showToast("Test message received")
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
        ShareUtils.openUrl(ctx, "https://pov.xsupreme.world$path")
        showToast("Opens on pov.xsupreme.world")
    }

    fun requestLogout() {
        _uiState.update {
            it.copy(
                confirmDialog = ConfirmDialogState(
                    title = "Log out and reset",
                    message = "This clears everything stored on this device.",
                    isDestructive = true,
                    onConfirm = { performWipe() }
                )
            )
        }
    }

    fun requestDeleteAccount() {
        _uiState.update {
            it.copy(
                confirmDialog = ConfirmDialogState(
                    title = "Delete account",
                    message = "Your username, link and all messages will be permanently removed.",
                    isDestructive = true,
                    onConfirm = { performWipe() }
                )
            )
        }
    }

    private fun performWipe() {
        realtimeUnsubscribe?.invoke()
        realtimeUnsubscribe = null
        storage.clearAll()
        _uiState.value = PovUiState(
            screen = AppScreen.HandleOnboarding,
            messages = emptyList()
        )
    }

    fun dismissConfirmDialog() {
        _uiState.update { it.copy(confirmDialog = null) }
    }

    override fun onCleared() {
        super.onCleared()
        realtimeUnsubscribe?.invoke()
    }
}
