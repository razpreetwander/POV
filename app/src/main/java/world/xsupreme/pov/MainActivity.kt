package world.xsupreme.pov

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import world.xsupreme.pov.model.AppScreen
import world.xsupreme.pov.model.MainTab
import world.xsupreme.pov.theme.AllCardStyles
import world.xsupreme.pov.theme.PovColors
import world.xsupreme.pov.theme.PovTheme
import world.xsupreme.pov.ui.components.AmbientGlowBackground
import world.xsupreme.pov.ui.components.AnimatedToastPill
import world.xsupreme.pov.ui.components.BioSectionEditSheet
import world.xsupreme.pov.ui.components.BlockedSendersSheet
import world.xsupreme.pov.ui.components.ConfirmSheet
import world.xsupreme.pov.ui.components.EditQuestionSheet
import world.xsupreme.pov.ui.components.MessageDetailSheet
import world.xsupreme.pov.ui.components.PhotoCropOverlay
import world.xsupreme.pov.ui.components.ProModalSheet
import world.xsupreme.pov.ui.screens.ActivityScreen
import world.xsupreme.pov.ui.screens.HandleOnboardingScreen
import world.xsupreme.pov.ui.screens.MainScreen
import world.xsupreme.pov.ui.screens.PhotoOnboardingScreen
import world.xsupreme.pov.ui.screens.ProfileScreen
import world.xsupreme.pov.ui.screens.SettingsScreen
import world.xsupreme.pov.ui.screens.SplashScreen
import world.xsupreme.pov.viewmodel.PovViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#12113A"))
        )

        setContent {
            PovTheme {
                val vm: PovViewModel = viewModel()
                val state by vm.uiState.collectAsState()
                val context = LocalContext.current
                val activeStyle = AllCardStyles[state.profile.themeIndex.coerceIn(0, AllCardStyles.lastIndex)]
                var promptedPermissions by remember { mutableStateOf(false) }

                val requestBatteryExemption: () -> Unit = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
                        if (!pm.isIgnoringBatteryOptimizations(context.packageName)) {
                            val batIntent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            runCatching { context.startActivity(batIntent) }
                        }
                    }
                }

                val notifLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    vm.setNewMessageAlertsEnabled(granted)
                    requestBatteryExemption()
                }

                LaunchedEffect(state.screen) {
                    if ((state.screen is AppScreen.PhotoOnboarding || state.screen is AppScreen.Main) && !promptedPermissions) {
                        promptedPermissions = true
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!granted) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                requestBatteryExemption()
                            }
                        } else {
                            requestBatteryExemption()
                        }
                    }
                    if (state.screen is AppScreen.Main && intent?.getStringExtra("open_tab") == "inbox") {
                        intent?.removeExtra("open_tab")
                        vm.selectTab(MainTab.INBOX)
                    }
                }

                // Handle Android system back button gracefully
                BackHandler(
                    enabled = state.pendingCropBitmap != null ||
                        state.confirmDialog != null ||
                        state.editingBioField != null ||
                        state.showEditQuestionSheet ||
                        state.selectedMessage != null ||
                        state.showBlockedSheet ||
                        state.showProSheet ||
                        state.screen is AppScreen.Activity ||
                        state.screen is AppScreen.Profile ||
                        state.screen is AppScreen.Settings ||
                        state.screen is AppScreen.PhotoOnboarding ||
                        (state.screen is AppScreen.Main && state.activeTab == MainTab.INBOX)
                ) {
                    when {
                        state.pendingCropBitmap != null -> vm.cancelPhotoCrop()
                        state.confirmDialog != null -> vm.dismissConfirmDialog()
                        state.editingBioField != null -> vm.closeBioEditor()
                        state.showEditQuestionSheet -> vm.closeEditQuestionSheet()
                        state.selectedMessage != null -> vm.closeMessageSheet()
                        state.showBlockedSheet -> vm.closeBlockedSheet()
                        state.showProSheet -> vm.closeProSheet()
                        state.screen is AppScreen.Activity -> vm.openProfile()
                        state.screen is AppScreen.PhotoOnboarding -> {
                            val fromProfile = (state.screen as AppScreen.PhotoOnboarding).fromProfile
                            vm.navigateTo(if (fromProfile) AppScreen.Profile else AppScreen.HandleOnboarding)
                        }
                        state.screen is AppScreen.Profile || state.screen is AppScreen.Settings -> vm.backToMain()
                        state.screen is AppScreen.Main && state.activeTab == MainTab.INBOX -> vm.selectTab(MainTab.PLAY)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PovColors.Bg)
                ) {
                    AmbientGlowBackground(ambientColor = activeStyle.ambientColor)

                    AnimatedContent(
                        targetState = state.screen,
                        transitionSpec = {
                            val enteringProfile = targetState is AppScreen.Profile && initialState is AppScreen.Main
                            val leavingProfile = initialState is AppScreen.Profile && targetState is AppScreen.Main
                            val isSubScreen = targetState is AppScreen.Activity ||
                                targetState is AppScreen.Settings ||
                                targetState is AppScreen.PhotoOnboarding
                            val leavingSubScreen = initialState is AppScreen.Activity ||
                                initialState is AppScreen.Settings ||
                                (initialState is AppScreen.PhotoOnboarding && targetState is AppScreen.HandleOnboarding)

                            when {
                                initialState is AppScreen.Splash -> {
                                    fadeIn(tween(340)) togetherWith fadeOut(tween(260))
                                }
                                enteringProfile -> {
                                    (slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(260)) + fadeIn(tween(220))) togetherWith
                                        (slideOutHorizontally(targetOffsetX = { it / 5 }, animationSpec = tween(220)) + fadeOut(tween(180)))
                                }
                                leavingProfile -> {
                                    (slideInHorizontally(initialOffsetX = { it / 5 }, animationSpec = tween(240)) + fadeIn(tween(200))) togetherWith
                                        (slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = tween(240)) + fadeOut(tween(180)))
                                }
                                isSubScreen -> {
                                    (slideInHorizontally(initialOffsetX = { it / 3 }, animationSpec = tween(260)) + fadeIn(tween(220))) togetherWith
                                        (slideOutHorizontally(targetOffsetX = { -it / 5 }, animationSpec = tween(220)) + fadeOut(tween(180)))
                                }
                                leavingSubScreen -> {
                                    (slideInHorizontally(initialOffsetX = { -it / 5 }, animationSpec = tween(240)) + fadeIn(tween(200))) togetherWith
                                        (slideOutHorizontally(targetOffsetX = { it / 3 }, animationSpec = tween(240)) + fadeOut(tween(180)))
                                }
                                else -> fadeIn(tween(240)) togetherWith fadeOut(tween(200))
                            }
                        },
                        label = "root_screen_nav"
                    ) { screen ->
                        when (screen) {
                            AppScreen.Splash -> SplashScreen()

                            AppScreen.HandleOnboarding -> HandleOnboardingScreen(
                                username = state.draftUsername,
                                pin = state.draftPin,
                                isExistingMode = state.isExistingAccountMode,
                                step = state.onboardingStep,
                                errorMessage = state.usernameError,
                                isChecking = state.isCheckingUsername,
                                isAvailable = state.isUsernameAvailable,
                                suggestions = state.suggestedUsernames,
                                onToggleMode = vm::onToggleOnboardingMode,
                                onUsernameChange = vm::onDraftUsernameChange,
                                onPinChange = vm::onDraftPinChange,
                                onBackStep = vm::onBackOnboardingStep,
                                onContinue = vm::submitUsername
                            )

                            is AppScreen.PhotoOnboarding -> PhotoOnboardingScreen(
                                username = if (screen.fromProfile) state.profile.username else state.draftUsername,
                                colorIndex = state.draftAvatarColorIndex,
                                imagePath = state.draftAvatarImagePath,
                                fromProfile = screen.fromProfile,
                                onBack = {
                                    vm.navigateTo(if (screen.fromProfile) AppScreen.Profile else AppScreen.HandleOnboarding)
                                },
                                onSkip = {
                                    if (screen.fromProfile) vm.navigateTo(AppScreen.Profile)
                                    else vm.finishPhotoStep(skip = true)
                                },
                                onSelectColor = vm::selectDraftAvatarColor,
                                onPickPhoto = vm::pickAvatarPhoto,
                                onDone = { vm.finishPhotoStep(skip = false) }
                            )

                            AppScreen.Main -> MainScreen(
                                profile = state.profile,
                                activeTab = state.activeTab,
                                messages = state.visibleMessages,
                                unreadCount = state.unreadCount,
                                isRefreshingInbox = state.isRefreshingInbox,
                                isSharingCard = state.isSharingCard,
                                onSelectTab = vm::selectTab,
                                onOpenProfile = vm::openProfile,
                                onOpenSettings = vm::openSettings,
                                onSelectTheme = vm::selectTheme,
                                onShufflePrompt = vm::shufflePrompt,
                                onEditQuestion = vm::openEditQuestionSheet,
                                onCopyLink = vm::copyShareLink,
                                onShareCard = vm::shareStoryCard,
                                onRefreshInbox = vm::refreshInbox,
                                onOpenMessage = vm::openMessage
                            )

                            AppScreen.Profile -> ProfileScreen(
                                profile = state.profile,
                                repliedCount = state.repliedCount,
                                unreadCount = state.unreadCount,
                                onBack = vm::backToMain,
                                onOpenActivity = vm::openActivity,
                                onShareProfile = vm::shareStoryCard,
                                onEditPhoto = vm::openPhotoEditorFromProfile,
                                onGoToMainTab = { tab ->
                                    vm.selectTab(tab)
                                    vm.backToMain()
                                },
                                onCopyBioLink = vm::copyBioLinkFromProfile,
                                onPlayConfessions = vm::activateConfessionsMode,
                                onEditBioSection = vm::openBioEditor
                            )

                            AppScreen.Activity -> ActivityScreen(
                                totalQuestions = state.visibleMessages.size,
                                unreadCount = state.unreadCount,
                                repliedCount = state.repliedCount,
                                blockedCount = state.blockedSenders.size,
                                profileStrength = state.profile.checklist.strengthPercent,
                                onBack = vm::openProfile,
                                onOpenInbox = {
                                    vm.selectTab(MainTab.INBOX)
                                    vm.backToMain()
                                },
                                onOpenBlocked = vm::openBlockedSheet,
                                onOpenProfile = vm::openProfile
                            )

                            AppScreen.Settings -> SettingsScreen(
                                settings = state.settings,
                                username = state.profile.username,
                                blockedCount = state.blockedSenders.size,
                                cachedMessagesCount = state.messages.size,
                                onBack = vm::backToMain,
                                onSetNewAlerts = vm::setNewMessageAlertsEnabled,
                                onOpenBlockedSenders = vm::openBlockedSheet,
                                onToggleOffensiveFilter = vm::toggleOffensiveFilter,
                                onCopyLink = vm::copyShareLink,
                                onClearCache = vm::requestClearMessageCache,
                                onOpenPrivacy = { vm.openExternalLegal("/privacy") },
                                onOpenTerms = { vm.openExternalLegal("/terms") },
                                onLogout = vm::requestLogout,
                                onDeleteAccount = vm::requestDeleteAccount
                            )
                        }
                    }

                    // Interactive Modal Bottom Sheets
                    EditQuestionSheet(
                        visible = state.showEditQuestionSheet,
                        initialQuestion = state.profile.customPrompt,
                        onDismiss = vm::closeEditQuestionSheet,
                        onSave = vm::saveCustomPrompt
                    )

                    MessageDetailSheet(
                        message = state.selectedMessage,
                        initialStyleIndex = state.profile.themeIndex,
                        onDismiss = vm::closeMessageSheet,
                        onSaveLocalReply = vm::saveReplyLocally,
                        onShareReplyCard = vm::shareReplyCard,
                        onDelete = vm::requestDeleteMessage,
                        onReportAndBlock = vm::requestReportAndBlock
                    )

                    BioSectionEditSheet(
                        field = state.editingBioField,
                        currentUsername = state.profile.username,
                        bioDetails = state.profile.bioDetails,
                        onDismiss = vm::closeBioEditor,
                        onSave = vm::saveBioDetails
                    )

                    BlockedSendersSheet(
                        visible = state.showBlockedSheet,
                        blockedHashes = state.blockedSenders,
                        onUnblock = vm::unblockSender,
                        onDismiss = vm::closeBlockedSheet
                    )

                    ProModalSheet(
                        visible = state.showProSheet,
                        isPro = state.profile.isPro,
                        onUnlock = vm::activateProPreview,
                        onDismiss = vm::closeProSheet
                    )

                    ConfirmSheet(
                        state = state.confirmDialog,
                        onDismiss = vm::dismissConfirmDialog
                    )

                    // Interactive Circular Photo Cropper Overlay
                    val cropBmp = state.pendingCropBitmap
                    if (cropBmp != null) {
                        PhotoCropOverlay(
                            bitmap = cropBmp,
                            onCancel = vm::cancelPhotoCrop,
                            onConfirmCrop = vm::confirmPhotoCrop
                        )
                    }

                    // Floating White Pill Toast
                    AnimatedToastPill(
                        message = state.toastMessage,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 86.dp)
                    )
                }
            }
        }
    }
}
