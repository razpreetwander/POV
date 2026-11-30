package world.xsupreme.pov.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import world.xsupreme.pov.model.AvatarMascotEmojis
import world.xsupreme.pov.theme.AvatarPalette
import world.xsupreme.pov.theme.BodyFont
import world.xsupreme.pov.theme.PixelFont
import world.xsupreme.pov.theme.PovColors
import world.xsupreme.pov.ui.components.AvatarView
import world.xsupreme.pov.ui.components.CircleIconButton
import world.xsupreme.pov.ui.components.PovButtonVariant
import world.xsupreme.pov.ui.components.PovPillButton
import world.xsupreme.pov.ui.components.glassPanel

@Composable
fun HandleOnboardingScreen(
    username: String,
    errorMessage: String?,
    isChecking: Boolean,
    onUsernameChange: (String) -> Unit,
    onContinue: () -> Unit
) {
    val isValid = username.length >= 3
    val hasError = username.isNotEmpty() && (!isValid || errorMessage != null)

    val borderColor by animateColorAsState(
        targetValue = when {
            hasError -> PovColors.Hot
            isValid -> PovColors.Blue
            else -> Color.White.copy(alpha = 0.18f)
        },
        animationSpec = tween(220),
        label = "handle_border"
    )

    val hintColor by animateColorAsState(
        targetValue = when {
            errorMessage != null && username.isNotEmpty() -> PovColors.Hot
            isValid -> PovColors.Ok
            username.isNotEmpty() -> PovColors.Hot
            else -> PovColors.Mute
        },
        animationSpec = tween(220),
        label = "handle_hint"
    )

    val hintText = when {
        username.isEmpty() -> "pov.xsupreme.world/@username"
        errorMessage != null -> errorMessage
        isValid -> "pov.xsupreme.world/@$username"
        else -> "Use at least 3 characters: a-z, 0-9 and _"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(56.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Choose your username",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                color = PovColors.Ink,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassPanel(shape = RoundedCornerShape(999.dp), borderColor = borderColor)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "@",
                    fontFamily = BodyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = PovColors.Mute
                )
                Spacer(Modifier.width(6.dp))
                BasicTextField(
                    value = username,
                    onValueChange = onUsernameChange,
                    singleLine = true,
                    cursorBrush = SolidColor(PovColors.Blue),
                    textStyle = TextStyle(
                        fontFamily = BodyFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = Color.White
                    ),
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (username.isEmpty()) {
                                Text(
                                    text = "username",
                                    fontFamily = BodyFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp,
                                    color = PovColors.Mute.copy(alpha = 0.45f)
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = hintText,
                fontFamily = BodyFont,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = hintColor,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            PovPillButton(
                text = "Continue",
                onClick = onContinue,
                variant = PovButtonVariant.PRIMARY_GRADIENT,
                enabled = isValid && !isChecking,
                loading = isChecking,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(40.dp))
    }
}

@Composable
fun PhotoOnboardingScreen(
    username: String,
    colorIndex: Int,
    imagePath: String?,
    selectedEmoji: String?,
    fromProfile: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onSelectColor: (Int) -> Unit,
    onSelectEmoji: (String?) -> Unit,
    onPickPhoto: (android.net.Uri) -> Unit,
    onDone: () -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    val avatarPopScale = remember { Animatable(1f) }
    LaunchedEffect(colorIndex, imagePath, selectedEmoji) {
        avatarPopScale.snapTo(0.88f)
        avatarPopScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Back",
                onClick = onBack
            )

            Text(
                text = if (fromProfile) "Cancel" else "Skip",
                fontFamily = BodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = PovColors.Mute,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onSkip)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Choose a profile picture",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                color = PovColors.Ink,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(26.dp))

            AvatarView(
                username = username,
                colorIndex = colorIndex,
                imagePath = imagePath,
                emoji = selectedEmoji,
                size = 150.dp,
                borderWidth = 3.dp,
                borderColor = PovColors.Line,
                letterSize = 64.sp,
                modifier = Modifier.scale(avatarPopScale.value)
            )

            Spacer(Modifier.height(24.dp))

            // Color swatches (exact match for .sw)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarPalette.forEachIndexed { idx, color ->
                    val isSelected = imagePath == null && colorIndex == idx
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "swatch_scale"
                    )
                    Box(
                        modifier = Modifier
                            .scale(scale)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = 2.dp,
                                color = if (isSelected) Color.White else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onSelectColor(idx) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Optional Gen-Z Mascot Emoji Strip
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Letter Initial option
                val isLetterMode = imagePath == null && selectedEmoji == null
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isLetterMode) PovColors.Indigo else PovColors.Bg2)
                        .border(
                            1.5.dp,
                            if (isLetterMode) Color.White else PovColors.Line,
                            CircleShape
                        )
                        .clickable { onSelectEmoji(null) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = username.firstOrNull()?.uppercase() ?: "P",
                        fontFamily = PixelFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }

                AvatarMascotEmojis.forEach { emoji ->
                    val active = imagePath == null && selectedEmoji == emoji
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (active) PovColors.Indigo else PovColors.Bg2)
                            .border(
                                1.5.dp,
                                if (active) Color.White else PovColors.Line,
                                CircleShape
                            )
                            .clickable { onSelectEmoji(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 18.sp)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            PovPillButton(
                text = "Choose photo",
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                variant = PovButtonVariant.WHITE,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            PovPillButton(
                text = "Done",
                onClick = onDone,
                variant = PovButtonVariant.PRIMARY_GRADIENT,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(28.dp))
        }
    }
}
