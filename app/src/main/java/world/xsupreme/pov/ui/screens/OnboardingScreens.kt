package world.xsupreme.pov.ui.screens

import android.net.Uri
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
    isAvailable: Boolean,
    suggestions: List<String>,
    onUsernameChange: (String) -> Unit,
    onShuffle: () -> Unit,
    onContinue: () -> Unit
) {
    val isValid = username.length >= 3
    val hasError = username.isNotEmpty() && (!isValid || errorMessage != null)

    val borderColor by animateColorAsState(
        targetValue = when {
            hasError -> PovColors.Hot
            isValid && isAvailable -> PovColors.Ok
            isValid -> PovColors.Blue
            else -> Color.White.copy(alpha = 0.2f)
        },
        animationSpec = tween(220),
        label = "handle_border"
    )

    val hintColor by animateColorAsState(
        targetValue = when {
            errorMessage != null && username.isNotEmpty() -> PovColors.Hot
            isChecking -> PovColors.BlueSoft
            isValid && isAvailable -> PovColors.Ok
            username.isNotEmpty() && !isValid -> PovColors.Hot
            else -> PovColors.Mute
        },
        animationSpec = tween(220),
        label = "handle_hint"
    )

    val hintText = when {
        username.isEmpty() -> "Pick something short & memorable, or tap a vibe below"
        isChecking -> "Checking p0v.me/@$username..."
        errorMessage != null -> errorMessage
        isValid && isAvailable -> "✓ p0v.me/@$username is available!"
        isValid -> "p0v.me/@$username"
        else -> "Use at least 3 characters (a-z, 0-9, _ or .)"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(36.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "p0v.me/@${username.ifBlank { "you" }}",
                    fontFamily = BodyFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PovColors.BlueSoft
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Claim your POV link",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 31.sp,
                lineHeight = 35.sp,
                color = PovColors.Ink,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Friends tap your link to send you honest, anonymous messages.",
                fontFamily = BodyFont,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = PovColors.Mute,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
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
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = PovColors.BlueSoft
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
                                    text = "yourhandle",
                                    fontFamily = BodyFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp,
                                    color = PovColors.Mute.copy(alpha = 0.45f)
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = hintText,
                fontFamily = BodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = hintColor,
                textAlign = TextAlign.Center
            )

            if (suggestions.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    suggestions.take(3).forEach { s ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.09f))
                                .border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.18f),
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable { onUsernameChange(s) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "@$s",
                                fontFamily = BodyFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(PovColors.Blue.copy(alpha = 0.22f))
                            .clickable(onClick = onShuffle)
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "Shuffle",
                            fontFamily = BodyFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = PovColors.BlueSoft
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            PovPillButton(
                text = if (isChecking) "Checking..." else "Claim Link",
                onClick = onContinue,
                variant = PovButtonVariant.PRIMARY_GRADIENT,
                enabled = isValid && !isChecking && errorMessage == null,
                loading = isChecking,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
fun PhotoOnboardingScreen(
    username: String,
    colorIndex: Int,
    imagePath: String?,
    fromProfile: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onSelectColor: (Int) -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onDone: () -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    val avatarPopScale = remember { Animatable(1f) }
    LaunchedEffect(colorIndex, imagePath) {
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
                size = 150.dp,
                borderWidth = 3.dp,
                borderColor = PovColors.Line,
                letterSize = 64.sp,
                modifier = Modifier.scale(avatarPopScale.value)
            )

            Spacer(Modifier.height(24.dp))

            // Color swatches (.sw)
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

            Spacer(Modifier.height(26.dp))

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
