package world.xsupreme.pov.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import world.xsupreme.pov.data.ShareUtils
import world.xsupreme.pov.data.formatTimeAgo
import world.xsupreme.pov.model.MainTab
import world.xsupreme.pov.model.PovMessage
import world.xsupreme.pov.model.UserProfile
import world.xsupreme.pov.theme.AllCardStyles
import world.xsupreme.pov.theme.BodyFont
import world.xsupreme.pov.theme.CardStyle
import world.xsupreme.pov.theme.CardArtRenderer
import world.xsupreme.pov.theme.PixelFont
import world.xsupreme.pov.theme.PovColors
import world.xsupreme.pov.theme.formatPrompt
import world.xsupreme.pov.ui.components.AvatarView
import world.xsupreme.pov.ui.components.CircleIconButton
import world.xsupreme.pov.ui.components.PovButtonVariant
import world.xsupreme.pov.ui.components.PovPillButton
import world.xsupreme.pov.ui.components.glassPanel

@Composable
fun MainScreen(
    profile: UserProfile,
    activeTab: MainTab,
    messages: List<PovMessage>,
    unreadCount: Int,
    isRefreshingInbox: Boolean,
    isSharingCard: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectTheme: (Int) -> Unit,
    onShufflePrompt: () -> Unit,
    onEditQuestion: () -> Unit,
    onCopyLink: () -> Unit,
    onShareCard: () -> Unit,
    onRefreshInbox: () -> Unit,
    onOpenMessage: (PovMessage) -> Unit,
    onOpenPro: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        MainHeader(
            profile = profile,
            activeTab = activeTab,
            unreadCount = unreadCount,
            onOpenProfile = onOpenProfile,
            onSelectTab = onSelectTab,
            onOpenSettings = onOpenSettings
        )

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                val forward = targetState == MainTab.INBOX
                (slideInHorizontally(
                    initialOffsetX = { if (forward) it / 4 else -it / 4 },
                    animationSpec = tween(240)
                ) + fadeIn(tween(220))) togetherWith (slideOutHorizontally(
                    targetOffsetX = { if (forward) -it / 4 else it / 4 },
                    animationSpec = tween(200)
                ) + fadeOut(tween(180)))
            },
            label = "main_tab_pane",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                MainTab.PLAY -> PlayPane(
                    profile = profile,
                    isSharingCard = isSharingCard,
                    onSelectTheme = onSelectTheme,
                    onShufflePrompt = onShufflePrompt,
                    onEditQuestion = onEditQuestion,
                    onCopyLink = onCopyLink,
                    onShareCard = onShareCard
                )

                MainTab.INBOX -> InboxPane(
                    messages = messages,
                    isRefreshing = isRefreshingInbox,
                    onRefresh = onRefreshInbox,
                    onOpenMessage = onOpenMessage,
                    onGoToPlay = { onSelectTab(MainTab.PLAY) },
                    onOpenPro = onOpenPro
                )
            }
        }
    }
}

@Composable
private fun MainHeader(
    profile: UserProfile,
    activeTab: MainTab,
    unreadCount: Int,
    onOpenProfile: () -> Unit,
    onSelectTab: (MainTab) -> Unit,
    onOpenSettings: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "unread_dot_pulse")
    val dotScale by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarView(
            username = profile.username,
            colorIndex = profile.avatarColorIndex,
            imagePath = profile.avatarImagePath,
            emoji = profile.avatarEmoji,
            size = 40.dp,
            borderWidth = 2.dp,
            borderColor = Color.White.copy(alpha = 0.25f),
            letterSize = 18.sp,
            onClick = onOpenProfile
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeaderTabButton(
                label = "play",
                selected = activeTab == MainTab.PLAY,
                showDot = false,
                dotScale = 1f,
                onClick = { onSelectTab(MainTab.PLAY) }
            )
            HeaderTabButton(
                label = "inbox",
                selected = activeTab == MainTab.INBOX,
                showDot = unreadCount > 0,
                dotScale = dotScale,
                onClick = { onSelectTab(MainTab.INBOX) }
            )
        }

        CircleIconButton(
            icon = Icons.Rounded.Settings,
            contentDescription = "Settings",
            onClick = onOpenSettings
        )
    }
}

@Composable
private fun HeaderTabButton(
    label: String,
    selected: Boolean,
    showDot: Boolean,
    dotScale: Float,
    onClick: () -> Unit
) {
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
        animationSpec = tween(200),
        label = "tab_color"
    )

    Box(
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = label,
            fontFamily = PixelFont,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = textColor
        )
        if (showDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 10.dp, y = 2.dp)
                    .scale(dotScale)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(PovColors.Hot)
            )
        }
    }
}

@Composable
private fun PlayPane(
    profile: UserProfile,
    isSharingCard: Boolean,
    onSelectTheme: (Int) -> Unit,
    onShufflePrompt: () -> Unit,
    onEditQuestion: () -> Unit,
    onCopyLink: () -> Unit,
    onShareCard: () -> Unit
) {
    val activeIdx = profile.themeIndex.coerceIn(0, AllCardStyles.lastIndex)
    val activeStyle = AllCardStyles[activeIdx]
    val cardTextColor by animateColorAsState(
        targetValue = activeStyle.textColor,
        animationSpec = tween(280),
        label = "card_text_color"
    )

    var shuffleRotation by remember { mutableFloatStateOf(0f) }
    val animatedRotation by animateFloatAsState(
        targetValue = shuffleRotation,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "shuffle_spin"
    )

    val rowState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(bottom = 14.dp)
    ) {
        // Fixed Flexible Stage (#p-play .stage)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = 4.dp)
        ) {
            val cardShape = RoundedCornerShape(if (activeStyle.isBlocky) 10.dp else 30.dp)
            val innerItemShape = if (activeStyle.isBlocky) RoundedCornerShape(8.dp) else CircleShape
            val cardBorderWidth = if (activeStyle.isBlocky) 4.dp else 1.dp
            val cardBorderColor = if (activeStyle.isBlocky) {
                Color.Black.copy(alpha = 0.55f)
            } else {
                Color.White.copy(alpha = 0.45f)
            }

            // Story Card (.pcard / .pcard.mc)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(24.dp, cardShape, ambientColor = Color.Black)
                    .clip(cardShape)
                    .border(cardBorderWidth, cardBorderColor, cardShape)
            ) {
                // Pattern, Gradient, Glossy/Blocky Sheen & Custom Vector Sticker Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { canvas ->
                        val nc = canvas.nativeCanvas
                        CardArtRenderer.drawCardBackground(
                            canvas = nc,
                            width = size.width,
                            height = size.height,
                            cardStyle = activeStyle,
                            drawSheen = true
                        )
                        CardArtRenderer.drawSticker(
                            canvas = nc,
                            width = size.width,
                            height = size.height,
                            cardStyle = activeStyle,
                            sizePx = 54.dp.toPx()
                        )
                    }
                }

                // Foreground Content
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    // Top-left tag
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.35f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Tap pencil to edit",
                            fontFamily = BodyFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = cardTextColor
                        )
                    }

                    // Centered Avatar + Styled Prompt
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AvatarView(
                            username = profile.username,
                            colorIndex = profile.avatarColorIndex,
                            imagePath = profile.avatarImagePath,
                            emoji = profile.avatarEmoji,
                            size = 74.dp,
                            shape = innerItemShape,
                            borderWidth = 3.dp,
                            borderColor = Color.White,
                            letterSize = 30.sp
                        )

                        Spacer(Modifier.height(14.dp))

                        AnimatedContent(
                            targetState = activeStyle to profile.customPrompt,
                            transitionSpec = {
                                (slideInVertically { it / 4 } + fadeIn(tween(220))) togetherWith
                                    (slideOutVertically { -it / 4 } + fadeOut(tween(150))) using
                                    SizeTransform(clip = false)
                            },
                            label = "prompt_anim"
                        ) { (style, rawPrompt) ->
                            val textShadow = when {
                                style.isGlowText -> Shadow(
                                    color = style.textColor,
                                    offset = Offset.Zero,
                                    blurRadius = 28f
                                )
                                style.isBlocky -> Shadow(
                                    color = Color.Black.copy(alpha = 0.45f),
                                    offset = Offset(6f, 6f),
                                    blurRadius = 0f
                                )
                                else -> null
                            }
                            Text(
                                text = style.formatPrompt(rawPrompt),
                                style = TextStyle(
                                    fontFamily = style.fontKind.composeFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = style.fontSizeSp.sp,
                                    lineHeight = (style.fontSizeSp * 1.18f).sp,
                                    color = style.textColor,
                                    textAlign = TextAlign.Center,
                                    shadow = textShadow
                                )
                            )
                        }
                    }

                    // Bottom-right Glass/Blocky FABs (Shuffle + Edit)
                    Row(
                        modifier = Modifier.align(Alignment.BottomEnd),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircleIconButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = "New prompt",
                            onClick = {
                                shuffleRotation += 360f
                                onShufflePrompt()
                            },
                            size = 42.dp,
                            shape = innerItemShape,
                            backgroundColor = Color.Black.copy(alpha = 0.28f),
                            borderColor = Color.White.copy(alpha = 0.30f),
                            iconTint = Color.White,
                            modifier = Modifier.rotate(animatedRotation)
                        )

                        CircleIconButton(
                            icon = Icons.Rounded.Edit,
                            contentDescription = "Edit question",
                            onClick = onEditQuestion,
                            size = 42.dp,
                            shape = innerItemShape,
                            backgroundColor = Color.Black.copy(alpha = 0.28f),
                            borderColor = Color.White.copy(alpha = 0.30f),
                            iconTint = Color.White
                        )
                    }
                }
            }

            // Horizontally Scrollable "Aa" Mini Theme Swatches (.themes)
            LazyRow(
                state = rowState,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(AllCardStyles) { idx, style ->
                    MiniCardSwatch(
                        style = style,
                        selected = idx == activeIdx,
                        onClick = { onSelectTheme(idx) }
                    )
                }
            }
        }

        // Compact Frosted Glass Share Box (.sharebox)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .glassPanel(shape = RoundedCornerShape(26.dp))
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Step 1: Copy your link",
                fontFamily = BodyFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PovColors.Ink
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = ShareUtils.getDisplayLink(profile.username),
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = PovColors.Lilac,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            PovPillButton(
                text = "Copy link",
                onClick = onCopyLink,
                variant = PovButtonVariant.GHOST,
                height = 44.dp,
                fontSize = 15.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Step 2: Share it on your story",
                fontFamily = BodyFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PovColors.Ink
            )
            Spacer(Modifier.height(8.dp))
            PovPillButton(
                text = "Share",
                onClick = onShareCard,
                variant = PovButtonVariant.WHITE,
                loading = isSharingCard,
                height = 46.dp,
                fontSize = 15.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MiniCardSwatch(
    style: CardStyle,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "mini_swatch_scale"
    )
    val shape = RoundedCornerShape(if (style.isBlocky) 8.dp else 14.dp)

    Box(
        modifier = Modifier
            .scale(scale)
            .size(46.dp)
            .shadow(6.dp, shape, ambientColor = Color.Black)
            .clip(shape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.5f),
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawIntoCanvas { canvas ->
                CardArtRenderer.drawCardBackground(
                    canvas = canvas.nativeCanvas,
                    width = size.width,
                    height = size.height,
                    cardStyle = style,
                    drawSheen = false
                )
            }
        }
        Text(
            text = "Aa",
            fontFamily = style.fontKind.composeFont,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = style.textColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InboxPane(
    messages: List<PovMessage>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onOpenMessage: (PovMessage) -> Unit,
    onGoToPlay: () -> Unit,
    onOpenPro: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Inbox,
                        contentDescription = null,
                        tint = PovColors.Mute,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "No messages yet",
                        fontFamily = PixelFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Share your link on your story and messages will show up here.",
                        fontFamily = BodyFont,
                        fontSize = 14.sp,
                        color = PovColors.Mute,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(22.dp))
                    PovPillButton(
                        text = "Get messages",
                        onClick = onGoToPlay,
                        variant = PovButtonVariant.PRIMARY_GRADIENT,
                        height = 48.dp,
                        modifier = Modifier.width(200.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        MessageRowCard(
                            message = msg,
                            onClick = { onOpenMessage(msg) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }

        if (messages.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                PovPillButton(
                    text = "Who sent these? 👀",
                    onClick = onOpenPro,
                    variant = PovButtonVariant.HOT,
                    height = 52.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun MessageRowCard(
    message: PovMessage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isNew = !message.isRead
    val borderColor = if (isNew) PovColors.Hot.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f)
    val iconGradient = if (isNew) {
        Brush.linearGradient(listOf(Color(0xFFFF0F7B), Color(0xFFF89B29)))
    } else {
        Brush.linearGradient(listOf(PovColors.Blue, PovColors.Indigo))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .glassPanel(shape = RoundedCornerShape(22.dp), borderColor = borderColor)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(iconGradient),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.MailOutline,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isNew) "New message" else "Anonymous message",
                fontFamily = BodyFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (isNew) PovColors.HotSoft else Color.White
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (isNew) "Tap to read" else message.content,
                fontFamily = BodyFont,
                fontSize = 14.sp,
                color = Color(0xFFDFE0F5),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatTimeAgo(message.createdAt),
                    fontFamily = BodyFont,
                    fontSize = 12.sp,
                    color = PovColors.Mute
                )
                if (!message.replyText.isNullOrBlank()) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "• Replied ✓",
                        fontFamily = BodyFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = PovColors.Ok
                    )
                }
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = PovColors.Mute,
            modifier = Modifier.size(22.dp)
        )
    }
}
