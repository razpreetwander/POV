package world.xsupreme.pov.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import world.xsupreme.pov.model.PovMessage
import world.xsupreme.pov.model.ShareTarget
import world.xsupreme.pov.theme.AllCardStyles
import world.xsupreme.pov.theme.BodyFont
import world.xsupreme.pov.theme.CardArtRenderer
import world.xsupreme.pov.theme.LogoFont
import world.xsupreme.pov.theme.PixelFont
import world.xsupreme.pov.theme.PovColors
import world.xsupreme.pov.theme.ReplyFontOptions
import world.xsupreme.pov.ui.screens.BioSectionField
import world.xsupreme.pov.viewmodel.ConfirmDialogState

@Composable
fun BottomSheetOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    darkTheme: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PovColors.Scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(tween(180)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(200)
            ) + fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val sheetBg = if (darkTheme) {
                Color(0xFF1E1D64).copy(alpha = 0.86f)
            } else {
                Color.White.copy(alpha = 0.90f)
            }
            val topBorder = if (darkTheme) {
                Color.White.copy(alpha = 0.22f)
            } else {
                Color.White.copy(alpha = 0.75f)
            }
            val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(sheetBg)
                    .border(1.dp, topBorder, shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun EditQuestionSheet(
    visible: Boolean,
    initialQuestion: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember(visible, initialQuestion) { mutableStateOf(initialQuestion) }

    BottomSheetOverlay(visible = visible, onDismiss = onDismiss, darkTheme = false) {
        Text(
            text = "Edit question",
            fontFamily = PixelFont,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = PovColors.Bg
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = text,
            onValueChange = { if (it.length <= 60) text = it },
            placeholder = {
                Text(
                    text = "Write your question...",
                    fontFamily = BodyFont,
                    color = PovColors.SheetMutedDark
                )
            },
            textStyle = TextStyle(
                fontFamily = BodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                color = PovColors.Bg
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PovColors.SheetInputBg,
                unfocusedContainerColor = PovColors.SheetInputBg,
                focusedBorderColor = PovColors.Indigo,
                unfocusedBorderColor = PovColors.SheetInputBorder,
                cursorColor = PovColors.Indigo
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
        )

        Spacer(Modifier.height(6.dp))
        Text(
            text = "${text.length}/60",
            fontFamily = BodyFont,
            fontSize = 12.sp,
            color = PovColors.SheetMutedDark,
            modifier = Modifier.align(Alignment.End)
        )

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PovPillButton(
                text = "Cancel",
                onClick = onDismiss,
                variant = PovButtonVariant.LIGHT_GHOST,
                height = 50.dp,
                modifier = Modifier.weight(1f)
            )
            PovPillButton(
                text = "Save",
                onClick = { onSave(text) },
                variant = PovButtonVariant.SOLID_INDIGO,
                height = 50.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun MessageDetailSheet(
    message: PovMessage?,
    initialStyleIndex: Int = 0,
    onDismiss: () -> Unit,
    onSaveLocalReply: (String, String) -> Unit,
    onShareReplyCard: (PovMessage, String, Int, Int, ShareTarget) -> Unit,
    onDelete: (PovMessage) -> Unit,
    onReportAndBlock: (PovMessage) -> Unit
) {
    var replyText by remember(message?.id) { mutableStateOf(message?.replyText.orEmpty()) }
    var styleIdx by remember(message?.id) {
        mutableIntStateOf(initialStyleIndex.coerceIn(0, AllCardStyles.lastIndex))
    }
    var fontIdx by remember(message?.id) { mutableIntStateOf(0) }
    var shareTarget by remember(message?.id) { mutableStateOf(ShareTarget.INSTAGRAM) }

    BottomSheetOverlay(visible = message != null, onDismiss = onDismiss, darkTheme = true) {
        if (message == null) return@BottomSheetOverlay
        val activeStyle = AllCardStyles[styleIdx.coerceIn(0, AllCardStyles.lastIndex)]
        val activeFont = ReplyFontOptions[fontIdx.coerceIn(0, ReplyFontOptions.lastIndex)]

        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Reply & Share",
                    fontFamily = PixelFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    color = Color.White
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable { styleIdx = (AllCardStyles.indices).random() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Random card style",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable { styleIdx = (styleIdx + 1) % AllCardStyles.size },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Next card style",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Live CardArtRenderer Reply Card Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(26.dp))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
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
                            sizePx = 42.dp.toPx()
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xEB12113A))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = message.promptText.lowercase(),
                                fontFamily = PixelFont,
                                fontSize = 12.sp,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = message.content,
                                fontFamily = BodyFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                color = PovColors.Bg,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (replyText.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = replyText,
                                fontFamily = activeFont.fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                lineHeight = 24.sp,
                                color = activeStyle.textColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // All 73 Play Card Styles strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(AllCardStyles) { idx, style ->
                    val selected = idx == styleIdx
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(13.dp)
                            )
                            .clickable { styleIdx = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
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
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = style.textColor
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Reply Font Picker strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(ReplyFontOptions) { idx, opt ->
                    val selected = idx == fontIdx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                if (selected) PovColors.Blue.copy(alpha = 0.35f)
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .border(
                                1.dp,
                                if (selected) PovColors.Blue else PovColors.Line,
                                RoundedCornerShape(99.dp)
                            )
                            .clickable { fontIdx = idx }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = opt.label,
                            fontFamily = opt.fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (selected) Color.White else PovColors.Mute
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Share platform selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShareTarget.entries.forEach { target ->
                    val active = shareTarget == target
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (active) PovColors.Blue.copy(alpha = 0.28f)
                                else Color.White.copy(alpha = 0.06f)
                            )
                            .border(
                                1.dp,
                                if (active) PovColors.Blue else PovColors.Line,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { shareTarget = target }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = target.label,
                            fontFamily = BodyFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = if (active) Color.White else PovColors.Mute
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = replyText,
                onValueChange = { if (it.length <= 240) replyText = it },
                placeholder = {
                    Text(
                        text = "Write your reply...",
                        fontFamily = activeFont.fontFamily,
                        color = PovColors.Mute.copy(alpha = 0.7f)
                    )
                },
                textStyle = TextStyle(
                    fontFamily = activeFont.fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = Color.White
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.08f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                    focusedBorderColor = PovColors.Blue,
                    unfocusedBorderColor = PovColors.Line,
                    cursorColor = PovColors.Blue
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PovPillButton(
                    text = "Share reply card",
                    onClick = { onShareReplyCard(message, replyText, styleIdx, fontIdx, shareTarget) },
                    variant = PovButtonVariant.GHOST,
                    height = 50.dp,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1.35f)
                )
                PovPillButton(
                    text = "Delete",
                    onClick = { onDelete(message) },
                    variant = PovButtonVariant.HOT,
                    height = 50.dp,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(0.85f)
                )
            }

            if (replyText.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                PovPillButton(
                    text = "Save reply privately",
                    onClick = { onSaveLocalReply(message.id, replyText) },
                    variant = PovButtonVariant.PRIMARY_GRADIENT,
                    height = 46.dp,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onReportAndBlock(message) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Report and block sender",
                    fontFamily = BodyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = PovColors.Mute
                )
            }
        }
    }
}

@Composable
fun ConfirmSheet(
    state: ConfirmDialogState?,
    onDismiss: () -> Unit
) {
    BottomSheetOverlay(visible = state != null, onDismiss = onDismiss, darkTheme = false) {
        if (state == null) return@BottomSheetOverlay
        Text(
            text = state.title,
            fontFamily = PixelFont,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = PovColors.Bg
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = state.message,
            fontFamily = BodyFont,
            fontSize = 15.sp,
            color = PovColors.SheetMutedDark,
            lineHeight = 21.sp
        )
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PovPillButton(
                text = "Cancel",
                onClick = onDismiss,
                variant = PovButtonVariant.LIGHT_GHOST,
                height = 50.dp,
                modifier = Modifier.weight(1f)
            )
            PovPillButton(
                text = "Confirm",
                onClick = state.onConfirm,
                variant = if (state.isDestructive) PovButtonVariant.HOT else PovButtonVariant.SOLID_INDIGO,
                height = 50.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun BlockedSendersSheet(
    visible: Boolean,
    blockedHashes: List<String>,
    onUnblock: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheetOverlay(visible = visible, onDismiss = onDismiss, darkTheme = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Blocked senders",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.White
            )
            CircleIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close",
                onClick = onDismiss,
                size = 36.dp
            )
        }
        Spacer(Modifier.height(14.dp))

        if (blockedHashes.isEmpty()) {
            Text(
                text = "You haven't blocked any senders yet.",
                fontFamily = BodyFont,
                fontSize = 15.sp,
                color = PovColors.Mute,
                modifier = Modifier.padding(vertical = 22.dp)
            )
        } else {
            LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                itemsIndexed(blockedHashes) { index, hash ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Anonymous Sender #${index + 1}",
                            fontFamily = BodyFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(PovColors.GhostBg)
                                .clickable { onUnblock(hash) }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "Unblock",
                                fontFamily = BodyFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PovColors.Lilac
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProModalSheet(
    visible: Boolean,
    isPro: Boolean,
    onUnlock: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheetOverlay(visible = visible, onDismiss = onDismiss, darkTheme = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "POV",
                    fontFamily = LogoFont,
                    fontSize = 30.sp,
                    color = Color.White
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(PovColors.Hot)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "PRO",
                        fontFamily = PixelFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
            CircleIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close",
                onClick = onDismiss,
                size = 36.dp
            )
        }

        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(PovColors.Indigo, PovColors.Hot)))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Unlock Unlimited Access",
                    fontFamily = PixelFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.White
                )
                ProPerkRow("👀", "Viewer Hints", "Get hints to help reveal who viewed your link")
                ProPerkRow("💌", "Sender Hints", "See device & time clues on anonymous messages")
                ProPerkRow("🕹️", "Exclusive Games", "Unlock Secret Crush, Roast & Confessions packs")
            }
        }

        Spacer(Modifier.height(16.dp))

        PovPillButton(
            text = if (isPro) "POV PRO Active ✓" else "Unlock POV PRO",
            onClick = if (isPro) onDismiss else onUnlock,
            variant = PovButtonVariant.WHITE,
            height = 52.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Cancel anytime • p0v.me",
            fontFamily = BodyFont,
            fontSize = 12.sp,
            color = PovColors.Mute,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun ProPerkRow(emoji: String, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(text = emoji, fontSize = 20.sp)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                fontFamily = BodyFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontFamily = BodyFont,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun BioSectionEditSheet(
    field: BioSectionField?,
    currentUsername: String,
    bioDetails: world.xsupreme.pov.model.BioDetails,
    onDismiss: () -> Unit,
    onSave: (world.xsupreme.pov.model.BioDetails, String) -> Unit
) {
    var draft by remember(field, bioDetails) { mutableStateOf(bioDetails) }
    var draftUsername by remember(field, currentUsername) { mutableStateOf(currentUsername) }
    var chipInput by remember(field) { mutableStateOf("") }
    var chipInput2 by remember(field) { mutableStateOf("") }

    BottomSheetOverlay(visible = field != null, onDismiss = onDismiss, darkTheme = true) {
        if (field == null) return@BottomSheetOverlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = field.title,
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.White
            )
            Spacer(Modifier.height(12.dp))

            when (field) {
                BioSectionField.BASICS -> {
                    SheetInput(
                        "Username (@handle)",
                        draftUsername,
                        { draftUsername = it.lowercase().filter { c -> c in 'a'..'z' || c in '0'..'9' || c == '_' || c == '.' }.take(20) },
                        "yourhandle",
                        field.accent
                    )
                    Spacer(Modifier.height(10.dp))
                    SheetInput("Display name", draft.displayName, { draft = draft.copy(displayName = it.take(30)) }, "Your name", field.accent)
                    Spacer(Modifier.height(10.dp))
                    SheetInput("Birthday (YYYY-MM-DD)", draft.birthday, { draft = draft.copy(birthday = it.take(16)) }, "e.g. 2006-12-01", field.accent)
                    Spacer(Modifier.height(10.dp))
                    ChoiceChipsRow(
                        label = "Gender",
                        options = listOf("Female", "Male", "Non-binary", "Prefer not to say"),
                        selected = draft.gender,
                        accent = field.accent,
                        onSelect = { draft = draft.copy(gender = it) }
                    )
                    Spacer(Modifier.height(10.dp))
                    SheetInput("City", draft.city, { draft = draft.copy(city = it.take(40)) }, "Where you live", field.accent)
                    Spacer(Modifier.height(10.dp))
                    SheetInput("Bio", draft.bio, { draft = draft.copy(bio = it.take(150)) }, "A line about you", field.accent, multiline = true)
                }

                BioSectionField.PASSIONS -> ChipEditor(
                    label = "What are you into?",
                    items = draft.passions,
                    input = chipInput,
                    onInputChange = { chipInput = it },
                    suggestions = listOf("Music", "Gaming", "Travel", "Photography", "Cricket", "Football", "Coding", "Art", "Cooking", "Reading", "Dancing", "Fitness"),
                    accent = field.accent,
                    onAdd = { item ->
                        if (draft.passions.size < 10 && draft.passions.none { it.equals(item, true) }) {
                            draft = draft.copy(passions = draft.passions + item)
                        }
                    },
                    onRemove = { item -> draft = draft.copy(passions = draft.passions - item) }
                )

                BioSectionField.PERSONAL_LIFE -> {
                    ChoiceChipsRow(
                        label = "Relationship status",
                        options = listOf("Single", "In a relationship", "It's complicated", "Prefer not to say"),
                        selected = draft.relationshipStatus,
                        accent = field.accent,
                        onSelect = { draft = draft.copy(relationshipStatus = it) }
                    )
                    Spacer(Modifier.height(10.dp))
                    SheetInput("Hometown", draft.hometown, { draft = draft.copy(hometown = it.take(40)) }, "Your hometown", field.accent)
                    Spacer(Modifier.height(10.dp))
                    SheetInput("Languages", draft.languages, { draft = draft.copy(languages = it.take(60)) }, "e.g. Hindi, English", field.accent)
                    Spacer(Modifier.height(10.dp))
                    SheetInput("Pets", draft.pets, { draft = draft.copy(pets = it.take(40)) }, "e.g. Dog named Bruno", field.accent)
                    Spacer(Modifier.height(10.dp))
                    SheetInput("About my life", draft.aboutLife, { draft = draft.copy(aboutLife = it.take(200)) }, "A little about your life...", field.accent, multiline = true)
                }

                BioSectionField.TV_MOVIES -> {
                    ChipEditor(
                        label = "Favorite shows",
                        items = draft.favShows,
                        input = chipInput,
                        onInputChange = { chipInput = it },
                        suggestions = listOf("Stranger Things", "Friends", "Breaking Bad", "Anime", "Mirzapur"),
                        accent = field.accent,
                        onAdd = { item ->
                            if (draft.favShows.size < 8 && draft.favShows.none { it.equals(item, true) }) {
                                draft = draft.copy(favShows = draft.favShows + item)
                            }
                        },
                        onRemove = { item -> draft = draft.copy(favShows = draft.favShows - item) }
                    )
                    Spacer(Modifier.height(14.dp))
                    ChipEditor(
                        label = "Favorite movies",
                        items = draft.favMovies,
                        input = chipInput2,
                        onInputChange = { chipInput2 = it },
                        suggestions = listOf("Interstellar", "Spider-Man", "Inception", "3 Idiots"),
                        accent = field.accent,
                        onAdd = { item ->
                            if (draft.favMovies.size < 8 && draft.favMovies.none { it.equals(item, true) }) {
                                draft = draft.copy(favMovies = draft.favMovies + item)
                            }
                        },
                        onRemove = { item -> draft = draft.copy(favMovies = draft.favMovies - item) }
                    )
                }

                BioSectionField.RED_FLAGS -> ChipEditor(
                    label = "My red flags",
                    items = draft.redFlags,
                    input = chipInput,
                    onInputChange = { chipInput = it },
                    suggestions = listOf("Late replies", "Overthinking", "Stubborn", "Bad texter", "Sarcastic"),
                    accent = field.accent,
                    onAdd = { item ->
                        if (draft.redFlags.size < 5 && draft.redFlags.none { it.equals(item, true) }) {
                            draft = draft.copy(redFlags = draft.redFlags + item)
                        }
                    },
                    onRemove = { item -> draft = draft.copy(redFlags = draft.redFlags - item) }
                )

                BioSectionField.GREEN_FLAGS -> ChipEditor(
                    label = "My green flags",
                    items = draft.greenFlags,
                    input = chipInput,
                    onInputChange = { chipInput = it },
                    suggestions = listOf("Good listener", "Loyal", "Honest", "Funny", "Supportive"),
                    accent = field.accent,
                    onAdd = { item ->
                        if (draft.greenFlags.size < 5 && draft.greenFlags.none { it.equals(item, true) }) {
                            draft = draft.copy(greenFlags = draft.greenFlags + item)
                        }
                    },
                    onRemove = { item -> draft = draft.copy(greenFlags = draft.greenFlags - item) }
                )

                BioSectionField.FAVORITE_SPOTS -> ChipEditor(
                    label = "Places I love",
                    items = draft.favoriteSpots,
                    input = chipInput,
                    onInputChange = { chipInput = it },
                    suggestions = listOf("Late night drives", "Coffee shop", "Rooftop", "Beach", "Gym"),
                    accent = field.accent,
                    onAdd = { item ->
                        if (draft.favoriteSpots.size < 8 && draft.favoriteSpots.none { it.equals(item, true) }) {
                            draft = draft.copy(favoriteSpots = draft.favoriteSpots + item)
                        }
                    },
                    onRemove = { item -> draft = draft.copy(favoriteSpots = draft.favoriteSpots - item) }
                )

                BioSectionField.STANDARDS -> ChipEditor(
                    label = "What I look for",
                    items = draft.standards,
                    input = chipInput,
                    onInputChange = { chipInput = it },
                    suggestions = listOf("Respect", "Effort", "Sense of humor", "Communication", "Loyalty"),
                    accent = field.accent,
                    onAdd = { item ->
                        if (draft.standards.size < 8 && draft.standards.none { it.equals(item, true) }) {
                            draft = draft.copy(standards = draft.standards + item)
                        }
                    },
                    onRemove = { item -> draft = draft.copy(standards = draft.standards - item) }
                )

                BioSectionField.LOVE_LANGUAGE -> {
                    ChoiceChipsRow(
                        label = "My love language",
                        options = listOf("Words of affirmation", "Quality time", "Receiving gifts", "Acts of service", "Physical touch"),
                        selected = draft.loveLanguage,
                        accent = field.accent,
                        onSelect = { draft = draft.copy(loveLanguage = it) }
                    )
                    Spacer(Modifier.height(10.dp))
                    SheetInput("Note (optional)", draft.loveNote, { draft = draft.copy(loveNote = it.take(120)) }, "Add a note...", field.accent, multiline = true)
                }

                BioSectionField.STAR_SIGNS -> {
                    val signs = listOf("Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo", "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces")
                    val detected = world.xsupreme.pov.model.sunSignFromBirthday(draft.birthday)
                    if (detected != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(field.accent.copy(alpha = 0.25f))
                                .border(1.dp, field.accent, RoundedCornerShape(999.dp))
                                .clickable { draft = draft.copy(sunSign = detected) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text("Use my birthday ($detected)", fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    ChoiceChipsRow("Sun sign", signs, draft.sunSign, field.accent) { draft = draft.copy(sunSign = it) }
                    Spacer(Modifier.height(10.dp))
                    ChoiceChipsRow("Moon sign", signs, draft.moonSign, field.accent) { draft = draft.copy(moonSign = it) }
                    Spacer(Modifier.height(10.dp))
                    ChoiceChipsRow("Rising sign", signs, draft.risingSign, field.accent) { draft = draft.copy(risingSign = it) }
                }

                BioSectionField.LINKS -> {
                    SheetInput("Instagram (@handle)", draft.instagram, { draft = draft.copy(instagram = it.removePrefix("@").take(30)) }, "username", field.accent)
                    Spacer(Modifier.height(8.dp))
                    SheetInput("Snapchat (@handle)", draft.snapchat, { draft = draft.copy(snapchat = it.removePrefix("@").take(30)) }, "username", field.accent)
                    Spacer(Modifier.height(8.dp))
                    SheetInput("X / Twitter (@handle)", draft.xHandle, { draft = draft.copy(xHandle = it.removePrefix("@").take(30)) }, "username", field.accent)
                    Spacer(Modifier.height(8.dp))
                    SheetInput("YouTube (@handle)", draft.youtube, { draft = draft.copy(youtube = it.removePrefix("@").take(30)) }, "channel", field.accent)
                    Spacer(Modifier.height(8.dp))
                    SheetInput("TikTok (@handle)", draft.tiktok, { draft = draft.copy(tiktok = it.removePrefix("@").take(30)) }, "username", field.accent)
                    Spacer(Modifier.height(8.dp))
                    SheetInput("Website (https://...)", draft.website, { draft = draft.copy(website = it.take(100)) }, "https://example.com", field.accent)
                }

                BioSectionField.SCHOOLS -> ChipEditor(
                    label = "Schools & Colleges",
                    items = draft.schools,
                    input = chipInput,
                    onInputChange = { chipInput = it },
                    suggestions = listOf("High School", "College", "University", "Delhi Public School"),
                    accent = field.accent,
                    onAdd = { item ->
                        if (draft.schools.size < 5 && draft.schools.none { it.equals(item, true) }) {
                            draft = draft.copy(schools = draft.schools + item)
                        }
                    },
                    onRemove = { item -> draft = draft.copy(schools = draft.schools - item) }
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PovPillButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    variant = PovButtonVariant.GHOST,
                    height = 50.dp,
                    modifier = Modifier.weight(1f)
                )
                PovPillButton(
                    text = "Save",
                    onClick = {
                        val pending = chipInput.trim()
                        val pending2 = chipInput2.trim()
                        val finalized = when (field) {
                            BioSectionField.PASSIONS -> if (pending.isNotBlank() && draft.passions.size < 10 && draft.passions.none { it.equals(pending, true) }) draft.copy(passions = draft.passions + pending) else draft
                            BioSectionField.RED_FLAGS -> if (pending.isNotBlank() && draft.redFlags.size < 5 && draft.redFlags.none { it.equals(pending, true) }) draft.copy(redFlags = draft.redFlags + pending) else draft
                            BioSectionField.GREEN_FLAGS -> if (pending.isNotBlank() && draft.greenFlags.size < 5 && draft.greenFlags.none { it.equals(pending, true) }) draft.copy(greenFlags = draft.greenFlags + pending) else draft
                            BioSectionField.FAVORITE_SPOTS -> if (pending.isNotBlank() && draft.favoriteSpots.size < 8 && draft.favoriteSpots.none { it.equals(pending, true) }) draft.copy(favoriteSpots = draft.favoriteSpots + pending) else draft
                            BioSectionField.STANDARDS -> if (pending.isNotBlank() && draft.standards.size < 8 && draft.standards.none { it.equals(pending, true) }) draft.copy(standards = draft.standards + pending) else draft
                            BioSectionField.SCHOOLS -> if (pending.isNotBlank() && draft.schools.size < 5 && draft.schools.none { it.equals(pending, true) }) draft.copy(schools = draft.schools + pending) else draft
                            BioSectionField.TV_MOVIES -> {
                                var next = draft
                                if (pending.isNotBlank() && next.favShows.size < 8 && next.favShows.none { it.equals(pending, true) }) next = next.copy(favShows = next.favShows + pending)
                                if (pending2.isNotBlank() && next.favMovies.size < 8 && next.favMovies.none { it.equals(pending2, true) }) next = next.copy(favMovies = next.favMovies + pending2)
                                next
                            }
                            else -> draft
                        }
                        onSave(finalized, draftUsername)
                    },
                    variant = PovButtonVariant.WHITE,
                    height = 50.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SheetInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    accent: Color,
    multiline: Boolean = false
) {
    Text(label, fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PovColors.Lilac)
    Spacer(Modifier.height(4.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = !multiline,
        placeholder = { Text(placeholder, fontFamily = BodyFont, color = PovColors.Mute.copy(alpha = 0.65f)) },
        textStyle = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White.copy(alpha = 0.08f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
            focusedBorderColor = accent,
            unfocusedBorderColor = PovColors.Line,
            cursorColor = accent
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (multiline) Modifier.height(84.dp) else Modifier)
    )
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ChoiceChipsRow(
    label: String,
    options: List<String>,
    selected: String,
    accent: Color,
    onSelect: (String) -> Unit
) {
    Text(label, fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PovColors.Lilac)
    Spacer(Modifier.height(6.dp))
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { opt ->
            val active = selected == opt
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (active) accent.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.10f))
                    .border(1.dp, if (active) accent else PovColors.Line, RoundedCornerShape(999.dp))
                    .clickable { onSelect(if (active) "" else opt) }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(opt, fontFamily = BodyFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ChipEditor(
    label: String,
    items: List<String>,
    input: String,
    onInputChange: (String) -> Unit,
    suggestions: List<String>,
    accent: Color,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    Text(label, fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PovColors.Lilac)
    Spacer(Modifier.height(6.dp))

    if (items.isNotEmpty()) {
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(accent.copy(alpha = 0.35f))
                        .border(1.dp, accent, RoundedCornerShape(999.dp))
                        .clickable { onRemove(item) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(item, fontFamily = BodyFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                    Text("×", fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = input,
            onValueChange = { if (it.length <= 40) onInputChange(it) },
            singleLine = true,
            placeholder = { Text("Add item...", fontFamily = BodyFont, color = PovColors.Mute.copy(alpha = 0.65f)) },
            textStyle = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.08f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                focusedBorderColor = accent,
                unfocusedBorderColor = PovColors.Line,
                cursorColor = accent
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f)
        )
        PovPillButton(
            text = "Add",
            onClick = {
                val trimmed = input.trim()
                if (trimmed.isNotEmpty()) {
                    onAdd(trimmed)
                    onInputChange("")
                }
            },
            variant = PovButtonVariant.WHITE,
            height = 48.dp,
            fontSize = 14.sp,
            modifier = Modifier.width(74.dp)
        )
    }

    if (suggestions.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            suggestions.filter { s -> items.none { it.equals(s, true) } }.forEach { sug ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, PovColors.Line, RoundedCornerShape(999.dp))
                        .clickable { onAdd(sug) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("+ $sug", fontFamily = BodyFont, fontSize = 12.sp, color = PovColors.Lilac)
                }
            }
        }
    }
}


