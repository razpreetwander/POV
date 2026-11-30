package world.xsupreme.pov.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import world.xsupreme.pov.theme.LogoFont
import world.xsupreme.pov.theme.PixelFont
import world.xsupreme.pov.theme.PovColors

@Composable
fun SplashScreen() {
    val logoScale = remember { Animatable(0.4f) }
    val logoAlpha = remember { Animatable(0f) }
    val subAlpha = remember { Animatable(0f) }
    val subOffset = remember { Animatable(18f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(280))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            kotlinx.coroutines.delay(220L)
            launch { subAlpha.animateTo(1f, animationSpec = tween(360)) }
            launch { subOffset.animateTo(0f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PovColors.Indigo),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value),
                contentAlignment = Alignment.Center
            ) {
                // Hard drop shadow matching text-shadow: 0 4px 0 var(--bg)
                Text(
                    text = "POV",
                    style = TextStyle(
                        fontFamily = LogoFont,
                        fontSize = 84.sp,
                        letterSpacing = 2.sp,
                        color = PovColors.Bg
                    ),
                    modifier = Modifier.offset(y = 5.dp)
                )
                // Dark indigo outline stroke matching -webkit-text-stroke: 3px var(--bg)
                Text(
                    text = "POV",
                    style = TextStyle(
                        fontFamily = LogoFont,
                        fontSize = 84.sp,
                        letterSpacing = 2.sp,
                        color = PovColors.Bg,
                        drawStyle = Stroke(
                            width = 12f,
                            join = StrokeJoin.Round
                        )
                    )
                )
                // Crisp white fill
                Text(
                    text = "POV",
                    style = TextStyle(
                        fontFamily = LogoFont,
                        fontSize = 84.sp,
                        letterSpacing = 2.sp,
                        color = Color.White
                    )
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = "point of view",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = PovColors.Lilac,
                modifier = Modifier
                    .offset(y = subOffset.value.dp)
                    .alpha(subAlpha.value)
            )
        }
    }
}
