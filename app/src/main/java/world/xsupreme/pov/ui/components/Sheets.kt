package world.xsupreme.pov.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import world.xsupreme.pov.model.PovMessage
import world.xsupreme.pov.model.ShareTarget
import world.xsupreme.pov.theme.BodyFont
import world.xsupreme.pov.theme.LogoFont
import world.xsupreme.pov.theme.PixelFont
import world.xsupreme.pov.theme.PovColors
import world.xsupreme.pov.theme.ReplyCardGradients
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
    onDismiss: () -> Unit,
    onSaveLocalReply: (String, String) -> Unit,
    onShareReplyCard: (PovMessage, String, Int, ShareTarget) -> Unit,
    onDelete: (PovMessage) -> Unit,
    onReportAndBlock: (PovMessage) -> Unit
) {
    var replyText by remember(message?.id) { mutableStateOf(message?.replyText.orEmpty()) }
    var gradientIdx by remember(message?.id) { mutableIntStateOf(0) }
    var shareTarget by remember(message?.id) { mutableStateOf(ShareTarget.INSTAGRAM) }

    BottomSheetOverlay(visible = message != null, onDismiss = onDismiss, darkTheme = true) {
        if (message == null) return@BottomSheetOverlay
        val (gStart, gEnd) = ReplyCardGradients[gradientIdx % ReplyCardGradients.size]

        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Message",
                    fontFamily = PixelFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White
                )

                // Cycle gradient color wheel
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { gradientIdx = (gradientIdx + 1) % ReplyCardGradients.size },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Change bubble style",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Gradient Bubble
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(gStart, gEnd)))
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = message.promptText.lowercase(),
                        fontFamily = PixelFont,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = message.content,
                        fontFamily = BodyFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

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

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = replyText,
                onValueChange = { if (it.length <= 240) replyText = it },
                placeholder = {
                    Text(
                        text = "Write your reply",
                        fontFamily = BodyFont,
                        color = PovColors.Mute.copy(alpha = 0.7f)
                    )
                },
                textStyle = TextStyle(
                    fontFamily = BodyFont,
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
                    .height(88.dp)
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PovPillButton(
                    text = "Share reply card",
                    onClick = { onShareReplyCard(message, replyText, gradientIdx, shareTarget) },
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
            text = "Cancel anytime • pov.xsupreme.world",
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
    initialValue: String,
    onDismiss: () -> Unit,
    onSave: (BioSectionField, String) -> Unit
) {
    var text by remember(field, initialValue) { mutableStateOf(initialValue) }

    BottomSheetOverlay(visible = field != null, onDismiss = onDismiss, darkTheme = true) {
        if (field == null) return@BottomSheetOverlay
        Text(
            text = field.title,
            fontFamily = PixelFont,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = Color.White
        )
        Spacer(Modifier.height(10.dp))

        if (field.suggestions.isNotEmpty()) {
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                field.suggestions.forEach { chip ->
                    val currentItems = text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val isSelected = currentItems.any { it.equals(chip, ignoreCase = true) }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (isSelected) field.accent.copy(alpha = 0.35f)
                                else Color.White.copy(alpha = 0.10f)
                            )
                            .border(
                                1.dp,
                                if (isSelected) field.accent else PovColors.Line,
                                RoundedCornerShape(999.dp)
                            )
                            .clickable {
                                val nextList = if (isSelected) {
                                    currentItems.filterNot { it.equals(chip, ignoreCase = true) }
                                } else {
                                    currentItems + chip
                                }
                                text = nextList.joinToString(", ")
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = chip,
                            fontFamily = BodyFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = text,
            onValueChange = { if (it.length <= 120) text = it },
            placeholder = {
                Text(
                    text = field.placeholder,
                    fontFamily = BodyFont,
                    color = PovColors.Mute.copy(alpha = 0.7f)
                )
            },
            textStyle = TextStyle(
                fontFamily = BodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = Color.White
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.08f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                focusedBorderColor = field.accent,
                unfocusedBorderColor = PovColors.Line,
                cursorColor = field.accent
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        )

        Spacer(Modifier.height(14.dp))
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
                onClick = { onSave(field, text.trim()) },
                variant = PovButtonVariant.WHITE,
                height = 50.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

