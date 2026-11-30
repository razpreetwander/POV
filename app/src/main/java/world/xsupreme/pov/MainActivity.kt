package world.xsupreme.pov

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import world.xsupreme.pov.model.AppScreen
import world.xsupreme.pov.model.MainTab
import world.xsupreme.pov.theme.AllCardStyles
import world.xsupreme.pov.theme.PovColors
import world.xsupreme.pov.theme.PovTheme
import world.xsupreme.pov.ui.components.AmbientGlowBackground
import world.xsupreme.pov.ui.components.AnimatedToastPill
import world.xsupreme.pov.ui.components.BlockedSendersSheet
import world.xsupreme.pov.ui.components.ConfirmSheet
import world.xsupreme.pov.ui.components.EditQuestionSheet
import world.xsupreme.pov.ui.components.MessageDetailSheet
import world.xsupreme.pov.ui.components.ProModalSheet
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
                val activeStyle = AllCardStyles[state.profile.themeIndex.coerceIn(0, AllCardStyles.lastIndex)]

                // Handle Android system back button gracefully
                BackHandler(
                    enabled = state.confirmDialog != null ||
                        state.showEditQuestionSheet ||
                        state.selectedMessage != null ||
                        state.showBlockedSheet ||
                        state.showProSheet ||
                        state.screen is AppScreen.Profile ||
                        state.screen is AppScreen.Settings ||
                        state.screen is AppScreen.PhotoOnboarding ||
                        (state.screen is AppScreen.Main && state.activeTab == MainTab.INBOX)
                ) {
                    when {
                        state.confirmDialog != null -> vm.dismissConfirmDialog()
                        state.showEditQuestionSheet -> vm.closeEditQuestionSheet()
                        state.selectedMessage != null -> vm.closeMessageSheet()
                        state.showBlockedSheet -> vm.closeBlockedSheet()
                        state.showProSheet -> vm.closeProSheet()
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
                    // Drifting blurred ambient aura (#bgl) behind all glassmorphism screens
                    AmbientGlowBackground(ambientColor = activeStyle.ambientColor)
                    AnimatedContent(
                        targetState = state.screen,
                        transitionSpec = {
                            val isSubScreen = targetState is AppScreen.Profile ||
                                targetState is AppScreen.Settings ||
                                targetState is AppScreen.PhotoOnboarding
                            val leavingSubScreen = initialState is AppScreen.Profile ||
                                initialState is AppScreen.Settings ||
                                (initialState is AppScreen.PhotoOnboarding && targetState is AppScreen.HandleOnboarding)

                            when {
                                initialState is AppScreen.Splash -> {
                                    fadeIn(tween(340)) togetherWith fadeOut(tween(260))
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
                                errorMessage = state.usernameError,
                                isChecking = state.isCheckingUsername,
                                onUsernameChange = vm::onDraftUsernameChange,
                                onContinue = vm::submitUsername
                            )

                            is AppScreen.PhotoOnboarding -> PhotoOnboardingScreen(
                                username = if (screen.fromProfile) state.profile.username else state.draftUsername,
                                colorIndex = state.draftAvatarColorIndex,
                                imagePath = state.draftAvatarImagePath,
                                selectedEmoji = state.draftAvatarEmoji,
                                fromProfile = screen.fromProfile,
                                onBack = {
                                    vm.navigateTo(if (screen.fromProfile) AppScreen.Profile else AppScreen.HandleOnboarding)
                                },
                                onSkip = {
                                    if (screen.fromProfile) vm.navigateTo(AppScreen.Profile)
                                    else vm.finishPhotoStep(skip = true)
                                },
                                onSelectColor = vm::selectDraftAvatarColor,
                                onSelectEmoji = vm::selectDraftAvatarEmoji,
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
                                onOpenMessage = vm::openMessage,
                                onOpenPro = vm::openProSheet
                            )

                            AppScreen.Profile -> ProfileScreen(
                                profile = state.profile,
                                onBack = vm::backToMain,
                                onEditPhoto = vm::openPhotoEditorFromProfile,
                                onGoToMainTab = { tab ->
                                    vm.selectTab(tab)
                                    vm.backToMain()
                                },
                                onCopyBioLink = vm::copyBioLinkFromProfile,
                                onPlayConfessions = vm::activateConfessionsMode
                            )

                            AppScreen.Settings -> SettingsScreen(
                                settings = state.settings,
                                blockedCount = state.blockedSenders.size,
                                isPro = state.profile.isPro,
                                onBack = vm::backToMain,
                                onToggleNewAlerts = vm::toggleNewMessageAlerts,
                                onToggleProductUpdates = vm::toggleProductUpdates,
                                onOpenBlockedSenders = vm::openBlockedSheet,
                                onToggleOffensiveFilter = vm::toggleOffensiveFilter,
                                onOpenPro = vm::openProSheet,
                                onSendTestMessage = vm::sendTestMessage,
                                onOpenLegal = { vm.openExternalLegal() },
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
                        onDismiss = vm::closeMessageSheet,
                        onSaveLocalReply = vm::saveReplyLocally,
                        onShareReplyCard = vm::shareReplyCard,
                        onDelete = vm::requestDeleteMessage,
                        onReportAndBlock = vm::requestReportAndBlock,
                        onOpenPro = vm::openProSheet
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
