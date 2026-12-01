package world.xsupreme.pov.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import world.xsupreme.pov.theme.BodyFont
import world.xsupreme.pov.theme.PixelFont
import world.xsupreme.pov.theme.PovColors
import kotlin.math.max
import kotlin.math.min

@Composable
fun PhotoCropOverlay(
    bitmap: Bitmap,
    onCancel: () -> Unit,
    onConfirmCrop: (
        cropCenterNormX: Float,
        cropCenterNormY: Float,
        cropSideNormWidth: Float,
        cropSideNormHeight: Float
    ) -> Unit
) {
    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
    var zoom by remember(bitmap) { mutableFloatStateOf(1f) }
    var panX by remember(bitmap) { mutableFloatStateOf(0f) }
    var panY by remember(bitmap) { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0A26))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Crop photo",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.White
            )
            Text(
                text = "Reset",
                fontFamily = BodyFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PovColors.Lilac,
                modifier = Modifier
                    .clickable {
                        zoom = 1f
                        panX = 0f
                        panY = 0f
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        Text(
            text = "Pinch to zoom and drag to position inside the circle",
            fontFamily = BodyFont,
            fontSize = 13.sp,
            color = PovColors.Mute,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(12.dp))

        // Interactive Crop Viewport
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds(),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val viewW = with(density) { maxWidth.toPx() }
            val viewH = with(density) { maxHeight.toPx() }
            val cropDia = min(viewW, viewH) * 0.78f
            val bmpW = bitmap.width.toFloat()
            val bmpH = bitmap.height.toFloat()
            val baseScale = max(cropDia / bmpW, cropDia / bmpH)
            val totalScale = baseScale * zoom

            val maxPanX = max(0f, (bmpW * totalScale - cropDia) / 2f)
            val maxPanY = max(0f, (bmpH * totalScale - cropDia) / 2f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(bitmap) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            val nextZoom = (zoom * gestureZoom).coerceIn(1f, 5f)
                            val nextScale = baseScale * nextZoom
                            val nextMaxX = max(0f, (bmpW * nextScale - cropDia) / 2f)
                            val nextMaxY = max(0f, (bmpH * nextScale - cropDia) / 2f)
                            zoom = nextZoom
                            panX = (panX + pan.x).coerceIn(-nextMaxX, nextMaxX)
                            panY = (panY + pan.y).coerceIn(-nextMaxY, nextMaxY)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                // Scaled & Panned Photo
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Photo to crop",
                    contentScale = ContentScale.None,
                    modifier = Modifier.graphicsLayer {
                        scaleX = totalScale
                        scaleY = totalScale
                        translationX = panX.coerceIn(-maxPanX, maxPanX)
                        translationY = panY.coerceIn(-maxPanY, maxPanY)
                    }
                )

                // Circular Cutout Scrim & Guide Ring
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = cropDia / 2f
                    val circlePath = Path().apply {
                        addOval(Rect(cx - r, cy - r, cx + r, cy + r))
                    }
                    clipPath(circlePath, clipOp = ClipOp.Difference) {
                        drawRect(Color.Black.copy(alpha = 0.68f))
                    }
                    drawCircle(
                        color = Color.White,
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }

            // Bottom Action Row overlaid cleanly below viewport
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PovPillButton(
                    text = "Cancel",
                    onClick = onCancel,
                    variant = PovButtonVariant.GHOST,
                    height = 50.dp,
                    modifier = Modifier.weight(1f)
                )
                PovPillButton(
                    text = "Use photo",
                    onClick = {
                        val safePanX = panX.coerceIn(-maxPanX, maxPanX)
                        val safePanY = panY.coerceIn(-maxPanY, maxPanY)
                        val centerNormX = (bmpW / 2f - safePanX / totalScale) / bmpW
                        val centerNormY = (bmpH / 2f - safePanY / totalScale) / bmpH
                        val sideNormW = (cropDia / totalScale) / bmpW
                        val sideNormH = (cropDia / totalScale) / bmpH
                        onConfirmCrop(centerNormX, centerNormY, sideNormW, sideNormH)
                    },
                    variant = PovButtonVariant.PRIMARY_GRADIENT,
                    height = 50.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
