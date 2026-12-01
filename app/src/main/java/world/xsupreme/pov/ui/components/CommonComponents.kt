package world.xsupreme.pov.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import world.xsupreme.pov.theme.AvatarPalette
import world.xsupreme.pov.theme.BodyFont
import world.xsupreme.pov.theme.PixelFont
import world.xsupreme.pov.theme.PovColors
import java.io.File

@Composable
fun AmbientGlowBackground(
    ambientColor: Color,
    modifier: Modifier = Modifier
) {
    val animatedColor by animateColorAsState(
        targetValue = ambientColor,
        animationSpec = tween(600),
        label = "ambient_glow_color"
    )
    val drift = rememberInfiniteTransition(label = "ambient_drift")
    val shiftX by drift.animateFloat(
        initialValue = -0.06f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(16_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_x"
    )
    val shiftY by drift.animateFloat(
        initialValue = -0.04f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(13_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_y"
    )
    val scale by drift.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(16_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PovColors.Bg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * (0.5f + shiftX)
            val cy = size.height * (0.38f + shiftY)
            val radius = maxOf(size.width, size.height) * 0.72f * scale
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedColor.copy(alpha = 0.56f),
                        animatedColor.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = radius
                ),
                center = Offset(cx, cy),
                radius = radius
            )
            // Secondary subtle bottom glow
            val cx2 = size.width * (0.45f - shiftX)
            val cy2 = size.height * (0.85f - shiftY)
            val radius2 = size.width * 0.65f * scale
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedColor.copy(alpha = 0.30f),
                        Color.Transparent
                    ),
                    center = Offset(cx2, cy2),
                    radius = radius2
                ),
                center = Offset(cx2, cy2),
                radius = radius2
            )
        }
    }
}

fun Modifier.glassPanel(
    shape: Shape = RoundedCornerShape(22.dp),
    borderColor: Color = Color.White.copy(alpha = 0.18f),
    fillAlpha: Float = 0.08f
): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = fillAlpha + 0.04f),
                Color.White.copy(alpha = fillAlpha)
            )
        ),
        shape
    )
    .border(1.dp, borderColor, shape)

enum class PovButtonVariant {
    WHITE,
    PRIMARY_GRADIENT,
    GHOST,
    HOT,
    LIGHT_GHOST,
    SOLID_INDIGO
}

@Composable
fun PovPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: PovButtonVariant = PovButtonVariant.WHITE,
    enabled: Boolean = true,
    loading: Boolean = false,
    height: Dp = 52.dp,
    fontSize: TextUnit = 16.sp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !loading) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "btn_scale"
    )

    val shape = RoundedCornerShape(999.dp)
    val bgModifier = when (variant) {
        PovButtonVariant.WHITE -> Modifier
            .shadow(12.dp, shape, ambientColor = Color.Black)
            .background(Color.White, shape)
        PovButtonVariant.PRIMARY_GRADIENT -> Modifier
            .shadow(14.dp, shape, ambientColor = PovColors.Blue, spotColor = PovColors.Blue)
            .background(Brush.horizontalGradient(listOf(PovColors.Indigo, PovColors.Blue)), shape)
            .border(1.dp, Color.White.copy(alpha = 0.28f), shape)
        PovButtonVariant.GHOST -> Modifier
            .background(Color.White.copy(alpha = 0.10f), shape)
            .border(1.dp, Color.White.copy(alpha = 0.20f), shape)
        PovButtonVariant.HOT -> Modifier
            .shadow(12.dp, shape, ambientColor = PovColors.Hot, spotColor = PovColors.Hot)
            .background(PovColors.Hot, shape)
        PovButtonVariant.LIGHT_GHOST -> Modifier.background(PovColors.SheetGhostLight, shape)
        PovButtonVariant.SOLID_INDIGO -> Modifier.background(PovColors.Indigo, shape)
    }

    val textColor = when (variant) {
        PovButtonVariant.WHITE, PovButtonVariant.LIGHT_GHOST -> PovColors.Bg
        else -> PovColors.Ink
    }

    Box(
        modifier = modifier
            .scale(scale)
            .alpha(if (enabled) 1f else 0.35f)
            .height(height)
            .clip(shape)
            .then(bgModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !loading,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = textColor
            )
        } else {
            Text(
                text = text,
                fontFamily = BodyFont,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                color = textColor
            )
        }
    }
}

@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    shape: Shape = CircleShape,
    backgroundColor: Color = Color.White.copy(alpha = 0.12f),
    borderColor: Color = Color.White.copy(alpha = 0.22f),
    iconTint: Color = PovColors.Ink
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "icon_btn_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(size)
            .clip(shape)
            .background(backgroundColor)
            .border(1.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun AvatarView(
    username: String,
    colorIndex: Int,
    imagePath: String?,
    emoji: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    borderWidth: Dp = 2.dp,
    borderColor: Color = Color.White.copy(alpha = 0.24f),
    letterSize: TextUnit = (size.value * 0.42f).sp,
    onClick: (() -> Unit)? = null
) {
    val bgColor by animateColorAsState(
        targetValue = AvatarPalette[colorIndex.coerceIn(0, AvatarPalette.lastIndex)],
        animationSpec = tween(250),
        label = "avatar_bg"
    )

    val clickMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bgColor)
            .border(borderWidth, borderColor, shape)
            .then(clickMod),
        contentAlignment = Alignment.Center
    ) {
        if (!imagePath.isNullOrBlank() && File(imagePath).exists()) {
            Image(
                painter = rememberAsyncImagePainter(model = File(imagePath)),
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (!emoji.isNullOrBlank()) {
            Text(
                text = emoji,
                fontSize = letterSize
            )
        } else {
            val initial = username.trim().removePrefix("@").firstOrNull()?.uppercase() ?: "P"
            Text(
                text = initial,
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = letterSize,
                color = Color.White
            )
        }
    }
}

@Composable
fun PovToggleSwitch(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) PovColors.Ok else Color.White.copy(alpha = 0.18f),
        animationSpec = tween(220),
        label = "switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 23.dp else 3.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "switch_thumb"
    )

    Box(
        modifier = modifier
            .width(46.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(trackColor)
            .clickable(onClick = onCheckedChange),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun AnimatedToastPill(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        ) + fadeIn(tween(180)),
        exit = slideOutVertically(
            targetOffsetY = { it / 2 },
            animationSpec = tween(180)
        ) + fadeOut(tween(180)),
        modifier = modifier
    ) {
        Surface(
            color = Color.White.copy(alpha = 0.90f),
            shape = RoundedCornerShape(999.dp),
            shadowElevation = 12.dp
        ) {
            Text(
                text = message.orEmpty(),
                fontFamily = BodyFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PovColors.Bg,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }
    }
}
