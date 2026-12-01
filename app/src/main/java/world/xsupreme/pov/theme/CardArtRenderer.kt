package world.xsupreme.pov.theme

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

object CardArtRenderer {

    fun drawCardBackground(
        canvas: Canvas,
        width: Float,
        height: Float,
        cardStyle: CardStyle,
        drawSheen: Boolean = true
    ) {
        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        if (cardStyle.baseColors.size >= 2 && cardStyle.baseColors.first() != cardStyle.baseColors.last()) {
            val colors = cardStyle.baseColors.map { it.toArgb() }.toIntArray()
            basePaint.shader = LinearGradient(
                0f, 0f, width * 0.45f, height,
                colors, null, Shader.TileMode.CLAMP
            )
        } else {
            basePaint.color = cardStyle.baseColors.first().toArgb()
        }
        canvas.drawRect(0f, 0f, width, height, basePaint)

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val density = (width / 380f).coerceAtLeast(0.15f)

        when (cardStyle.pattern) {
            CardPatternKind.GRADIENT_CLEAN -> Unit

            CardPatternKind.NOISE -> {
                val rng = Random(42)
                p.color = android.graphics.Color.argb(18, 0, 0, 0)
                val step = max(6f, 12f * density)
                var y = 0f
                while (y < height) {
                    var x = 0f
                    while (x < width) {
                        if (rng.nextFloat() > 0.62f) {
                            canvas.drawRect(x, y, x + 2.2f * density, y + 2.2f * density, p)
                        }
                        x += step
                    }
                    y += step
                }
            }

            CardPatternKind.SKY_CLOUDS -> {
                p.color = cardStyle.accentColor.toArgb()
                canvas.drawOval(RectF(-width * 0.12f, height * 0.03f, width * 0.34f, height * 0.25f), p)
                canvas.drawOval(RectF(width * 0.68f, height * 0.78f, width * 1.12f, height * 0.98f), p)
                canvas.drawOval(RectF(-width * 0.08f, height * 0.80f, width * 0.28f, height * 1.02f), p)
            }

            CardPatternKind.NEON_GRID -> {
                p.color = cardStyle.accentColor.toArgb()
                p.strokeWidth = max(1f, 1.4f * density)
                val cell = max(8f, 24f * density)
                var x = 0f
                while (x <= width) {
                    canvas.drawLine(x, 0f, x, height, p)
                    x += cell
                }
                var y = 0f
                while (y <= height) {
                    canvas.drawLine(0f, y, width, y, p)
                    y += cell
                }
            }

            CardPatternKind.RULED_PAPER -> {
                p.color = cardStyle.accentColor.toArgb()
                p.strokeWidth = max(1f, 1.3f * density)
                val step = max(8f, 30f * density)
                var y = step
                while (y < height) {
                    canvas.drawLine(0f, y, width, y, p)
                    y += step
                }
            }

            CardPatternKind.POLKA_DOTS -> {
                p.color = cardStyle.accentColor.toArgb()
                val cell = max(10f, 30f * density)
                val r = cell * 0.24f
                var y = cell * 0.5f
                while (y < height + cell) {
                    var x = cell * 0.5f
                    while (x < width + cell) {
                        canvas.drawCircle(x, y, r, p)
                        x += cell
                    }
                    y += cell
                }
            }

            CardPatternKind.STARFIELD -> {
                val rng = Random(77)
                p.color = cardStyle.accentColor.toArgb()
                repeat(44) {
                    val sx = rng.nextFloat() * width
                    val sy = rng.nextFloat() * height
                    val sr = (1.2f + rng.nextFloat() * 1.6f) * density
                    canvas.drawCircle(sx, sy, sr, p)
                }
            }

            CardPatternKind.CHECKERBOARD -> {
                p.color = cardStyle.accentColor.toArgb()
                val cell = max(10f, 22f * density)
                var row = 0
                var y = 0f
                while (y < height) {
                    var col = 0
                    var x = 0f
                    while (x < width) {
                        if ((row + col) % 2 == 0) {
                            canvas.drawRect(x, y, x + cell, y + cell, p)
                        }
                        x += cell
                        col++
                    }
                    y += cell
                    row++
                }
            }

            CardPatternKind.DIAG_STRIPES -> {
                p.color = cardStyle.accentColor.toArgb()
                val stripe = max(8f, 24f * density)
                var x = -height
                while (x < width + height) {
                    val path = Path().apply {
                        moveTo(x, 0f)
                        lineTo(x + stripe, 0f)
                        lineTo(x + stripe - height, height)
                        lineTo(x - height, height)
                        close()
                    }
                    canvas.drawPath(path, p)
                    x += stripe * 2f
                }
            }

            CardPatternKind.SOFT_CLOUDS -> {
                val c1 = cardStyle.accentColor.toArgb()
                val c2 = (if (cardStyle.secondaryAccent != Color.Transparent) cardStyle.secondaryAccent else cardStyle.accentColor).toArgb()
                p.shader = RadialGradient(width * 0.2f, height * 0.2f, width * 0.45f, c1, android.graphics.Color.TRANSPARENT, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, width, height, p)
                p.shader = RadialGradient(width * 0.85f, height * 0.8f, width * 0.5f, c2, android.graphics.Color.TRANSPARENT, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, width, height, p)
            }

            CardPatternKind.RADIAL_GLOW -> {
                val c1 = cardStyle.accentColor.toArgb()
                val c2 = cardStyle.secondaryAccent.toArgb()
                p.shader = RadialGradient(
                    width * 0.5f, height * 0.22f, width * 0.65f,
                    c1, android.graphics.Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, width, height, p)
                if (cardStyle.secondaryAccent != Color.Transparent) {
                    p.shader = RadialGradient(
                        width * 0.8f, height * 0.72f, width * 0.6f,
                        c2, android.graphics.Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                    canvas.drawRect(0f, 0f, width, height, p)
                }
            }

            CardPatternKind.HALFTONE -> {
                p.color = cardStyle.accentColor.toArgb()
                val cell = max(8f, 18f * density)
                val r = cell * 0.23f
                var y = cell * 0.5f
                while (y < height + cell) {
                    var x = cell * 0.5f
                    while (x < width + cell) {
                        canvas.drawCircle(x, y, r, p)
                        x += cell
                    }
                    y += cell
                }
            }

            CardPatternKind.CRT_SCANLINES -> {
                if (cardStyle.accentColor != Color.Transparent) {
                    p.color = cardStyle.accentColor.toArgb()
                    val step = max(3f, 6f * density)
                    var y = 0f
                    while (y < height) {
                        canvas.drawRect(0f, y, width, y + step * 0.45f, p)
                        y += step
                    }
                }
            }

            CardPatternKind.RIPPLES -> {
                p.color = cardStyle.accentColor.toArgb()
                p.style = Paint.Style.STROKE
                p.strokeWidth = max(4f, 16f * density)
                val step = max(12f, 34f * density)
                val cx = width * 0.5f
                val cy = height * 1.15f
                var r = step
                while (r < height * 1.4f) {
                    canvas.drawCircle(cx, cy, r, p)
                    r += step
                }
            }

            CardPatternKind.CONIC_WHEEL -> {
                val cols = (cardStyle.baseColors + cardStyle.baseColors.first()).map { it.toArgb() }.toIntArray()
                p.shader = SweepGradient(width / 2f, height / 2f, cols, null)
                canvas.drawRect(0f, 0f, width, height, p)
            }

            CardPatternKind.SPLIT_DIAG -> {
                p.color = cardStyle.baseColors.first().toArgb()
                canvas.drawRect(0f, 0f, width, height, p)
                p.color = cardStyle.baseColors.last().toArgb()
                val path = Path().apply {
                    moveTo(width, 0f)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                canvas.drawPath(path, p)
            }

            CardPatternKind.SPIDERWEB_CENTER_TOP,
            CardPatternKind.SPIDERWEB_CORNER_RIGHT,
            CardPatternKind.SPIDERWEB_CENTER -> {
                if (cardStyle.pattern == CardPatternKind.SPIDERWEB_CENTER) {
                    p.color = cardStyle.baseColors.first().toArgb()
                    canvas.drawRect(0f, 0f, width, height, p)
                    p.color = cardStyle.baseColors.last().toArgb()
                    val split = Path().apply {
                        moveTo(width * 0.65f, 0f)
                        lineTo(width, 0f)
                        lineTo(width, height)
                        lineTo(width * 0.35f, height)
                        close()
                    }
                    canvas.drawPath(split, p)
                }
                val cx = if (cardStyle.pattern == CardPatternKind.SPIDERWEB_CORNER_RIGHT) width else width * 0.5f
                val cy = if (cardStyle.pattern == CardPatternKind.SPIDERWEB_CENTER) height * 0.5f else 0f
                p.shader = null
                p.color = cardStyle.accentColor.toArgb()
                p.style = Paint.Style.STROKE
                p.strokeWidth = max(1f, 1.8f * density)

                val maxR = max(width, height) * 1.15f
                val ringStep = max(12f, 38f * density)
                var r = ringStep
                while (r <= maxR) {
                    canvas.drawCircle(cx, cy, r, p)
                    r += ringStep
                }
                for (deg in 0 until 360 step 15) {
                    val rad = Math.toRadians(deg.toDouble())
                    canvas.drawLine(
                        cx, cy,
                        cx + (cos(rad) * maxR).toFloat(),
                        cy + (sin(rad) * maxR).toFloat(),
                        p
                    )
                }
            }

            CardPatternKind.SUNBURST -> {
                val cx = width * 0.5f
                val cy = height * 0.5f
                val maxR = max(width, height) * 1.2f
                p.color = cardStyle.accentColor.toArgb()
                var deg = 0f
                while (deg < 360f) {
                    val path = Path().apply {
                        moveTo(cx, cy)
                        val r1 = Math.toRadians(deg.toDouble())
                        val r2 = Math.toRadians((deg + 7f).toDouble())
                        lineTo(cx + (cos(r1) * maxR).toFloat(), cy + (sin(r1) * maxR).toFloat())
                        lineTo(cx + (cos(r2) * maxR).toFloat(), cy + (sin(r2) * maxR).toFloat())
                        close()
                    }
                    canvas.drawPath(path, p)
                    deg += 14f
                }
            }

            CardPatternKind.MATRIX_RAIN -> {
                p.color = cardStyle.accentColor.toArgb()
                val step = max(6f, 28f * density)
                val w = max(2f, step * 0.45f)
                var x = 0f
                while (x < width) {
                    canvas.drawRect(x, 0f, x + w, height, p)
                    x += step
                }
            }

            CardPatternKind.JAPAN_SUN -> {
                p.color = cardStyle.accentColor.toArgb()
                canvas.drawCircle(width * 0.5f, height * 0.23f, min(width, height) * 0.16f, p)
            }

            CardPatternKind.COSMOS_MOON -> {
                val rng = Random(99)
                p.color = cardStyle.secondaryAccent.toArgb()
                repeat(36) {
                    val sx = rng.nextFloat() * width
                    val sy = rng.nextFloat() * height
                    val sr = (1.1f + rng.nextFloat() * 1.4f) * density
                    canvas.drawCircle(sx, sy, sr, p)
                }
                p.color = cardStyle.accentColor.toArgb()
                canvas.drawCircle(width * 0.74f, height * 0.24f, min(width, height) * 0.08f, p)
            }

            CardPatternKind.GRASS_DIRT_BLOCK -> {
                // Dirt checkerboard base
                val cell = max(8f, 18f * density)
                val cA = cardStyle.baseColors.first().toArgb()
                val cB = cardStyle.baseColors.last().toArgb()
                var row = 0
                var y = 0f
                while (y < height) {
                    var col = 0
                    var x = 0f
                    while (x < width) {
                        p.color = if ((row + col) % 2 == 0) cA else cB
                        canvas.drawRect(x, y, x + cell, y + cell, p)
                        x += cell
                        col++
                    }
                    y += cell
                    row++
                }
                // Grass top 20% + darker grass lip 20-24%
                p.color = cardStyle.accentColor.toArgb()
                canvas.drawRect(0f, 0f, width, height * 0.20f, p)
                p.color = cardStyle.secondaryAccent.toArgb()
                canvas.drawRect(0f, height * 0.20f, width, height * 0.24f, p)
            }

            CardPatternKind.COFFEE_FOAM -> {
                p.color = cardStyle.accentColor.toArgb()
                canvas.drawCircle(width * 0.5f, height * 1.08f, min(width, height) * 0.36f, p)
            }

            CardPatternKind.QUAD_BLOBS -> {
                val blobs = listOf(
                    Triple(0.12f, 0.18f, Color(0xFFFF2E93)),
                    Triple(0.90f, 0.22f, Color(0xFF22D3EE)),
                    Triple(0.16f, 0.88f, Color(0xFFFACC15)),
                    Triple(0.88f, 0.86f, Color(0xFFA855F7))
                )
                blobs.forEach { (fx, fy, col) ->
                    p.color = col.toArgb()
                    canvas.drawCircle(width * fx, height * fy, min(width, height) * 0.18f, p)
                }
            }

            CardPatternKind.HORIZ_RIBS -> {
                p.color = cardStyle.accentColor.toArgb()
                val step = max(6f, 26f * density)
                var y = 0f
                while (y < height) {
                    canvas.drawRect(0f, y, width, y + step * 0.5f, p)
                    y += step
                }
            }

            CardPatternKind.VINYL_GROOVES -> {
                p.color = cardStyle.accentColor.toArgb()
                p.style = Paint.Style.STROKE
                p.strokeWidth = max(1f, 3.2f * density)
                val step = max(3f, 8f * density)
                val cx = width * 0.5f
                val cy = height * 0.5f
                var r = step
                val maxR = max(width, height) * 0.8f
                while (r < maxR) {
                    canvas.drawCircle(cx, cy, r, p)
                    r += step
                }
            }

            CardPatternKind.BRICK_WALL -> {
                p.color = cardStyle.accentColor.toArgb()
                p.strokeWidth = max(1f, 2.6f * density)
                val rowH = max(8f, 28f * density)
                val colW = rowH * 2f
                var row = 0
                var y = 0f
                while (y <= height) {
                    canvas.drawLine(0f, y, width, y, p)
                    val offset = if (row % 2 == 1) colW * 0.5f else 0f
                    var x = offset
                    while (x <= width) {
                        canvas.drawLine(x, y, x, y + rowH, p)
                        x += colW
                    }
                    y += rowH
                    row++
                }
            }

            CardPatternKind.STAINED_GLASS -> {
                p.color = cardStyle.accentColor.toArgb()
                p.strokeWidth = max(1.2f, 2.8f * density)
                val step = max(12f, 40f * density)
                var x = -height
                while (x < width + height) {
                    canvas.drawLine(x, 0f, x + height, height, p)
                    canvas.drawLine(x + height, 0f, x, height, p)
                    x += step
                }
            }

            CardPatternKind.TRI_BOKEH -> {
                val orbs = listOf(
                    Triple(0.25f, 0.30f, Color(0x99FF4D9D)),
                    Triple(0.75f, 0.25f, Color(0x994DA3FF)),
                    Triple(0.60f, 0.80f, Color(0x997DFF6A))
                )
                orbs.forEach { (fx, fy, col) ->
                    val r = min(width, height) * 0.36f
                    p.shader = RadialGradient(
                        width * fx, height * fy, r,
                        col.toArgb(), android.graphics.Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                    canvas.drawCircle(width * fx, height * fy, r, p)
                }
            }

            CardPatternKind.TERRACE_HILLS -> {
                p.color = cardStyle.secondaryAccent.toArgb()
                canvas.drawOval(RectF(-width * 0.25f, height * 0.66f, width * 0.85f, height * 1.4f), p)
                p.color = cardStyle.accentColor.toArgb()
                canvas.drawOval(RectF(width * 0.12f, height * 0.72f, width * 1.25f, height * 1.45f), p)
            }

            CardPatternKind.MARBLE_VEINS -> {
                p.color = cardStyle.accentColor.toArgb()
                p.strokeWidth = max(1f, 2f * density)
                val step = max(10f, 30f * density)
                var x = -height
                while (x < width + height) {
                    canvas.drawLine(x, 0f, x + height * 0.48f, height, p)
                    x += step
                }
            }
        }

        if (drawSheen) {
            if (cardStyle.isBlocky) {
                // Blocky 3D bevel highlight (top/left light, bottom/right shadow)
                val bevel = max(4f, 6f * density)
                val hi = Paint().apply { color = android.graphics.Color.argb(64, 255, 255, 255) }
                val lo = Paint().apply { color = android.graphics.Color.argb(78, 0, 0, 0) }
                canvas.drawRect(0f, 0f, width, bevel, hi)
                canvas.drawRect(0f, 0f, bevel, height, hi)
                canvas.drawRect(0f, height - bevel, width, height, lo)
                canvas.drawRect(width - bevel, 0f, width, height, lo)
            } else {
                val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, width * 0.55f, height * 0.42f,
                        android.graphics.Color.argb(95, 255, 255, 255),
                        android.graphics.Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, sheen)
            }
        }
    }

    fun drawSticker(
        canvas: Canvas,
        width: Float,
        height: Float,
        cardStyle: CardStyle,
        sizePx: Float
    ) {
        val stickerKind = cardStyle.sticker ?: return
        val marginX = width * 0.12f
        val left = if (cardStyle.stickerSide == StickerSide.LEFT) marginX else width - marginX - sizePx
        val top = height * cardStyle.stickerTopFraction

        canvas.save()
        canvas.translate(left, top)
        val scale = sizePx / 40f
        canvas.scale(scale, scale)

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardStyle.stickerColor.toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 2.6f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (cardStyle.stickerFillColor ?: cardStyle.stickerColor).toArgb()
            style = Paint.Style.FILL
        }

        when (stickerKind) {
            CardStickerKind.HEART -> {
                val path = Path().apply {
                    moveTo(20f, 34f)
                    cubicTo(8f, 25f, 5f, 17f, 9f, 12f)
                    cubicTo(13f, 8f, 18f, 10f, 20f, 14f)
                    cubicTo(22f, 10f, 27f, 8f, 31f, 12f)
                    cubicTo(35f, 17f, 32f, 25f, 20f, 34f)
                    close()
                }
                if (cardStyle.stickerFillColor != null) canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, strokePaint)
            }

            CardStickerKind.PIXEL_HEART -> {
                val u = 40f / 7f
                val blocks = listOf(
                    1 to 0, 2 to 0, 4 to 0, 5 to 0,
                    0 to 1, 1 to 1, 2 to 1, 3 to 1, 4 to 1, 5 to 1, 6 to 1,
                    0 to 2, 1 to 2, 2 to 2, 3 to 2, 4 to 2, 5 to 2, 6 to 2,
                    1 to 3, 2 to 3, 3 to 3, 4 to 3, 5 to 3,
                    2 to 4, 3 to 4, 4 to 4,
                    3 to 5
                )
                blocks.forEach { (bx, by) ->
                    canvas.drawRect(bx * u, (by + 0.5f) * u, (bx + 1) * u, (by + 1.5f) * u, fillPaint)
                }
            }

            CardStickerKind.SPARKLE -> {
                val path = Path().apply {
                    moveTo(20f, 2f); lineTo(24f, 16f); lineTo(38f, 20f)
                    lineTo(24f, 24f); lineTo(20f, 38f); lineTo(16f, 24f)
                    lineTo(2f, 20f); lineTo(16f, 16f); close()
                }
                if (cardStyle.stickerFillColor != null) canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, strokePaint)
            }

            CardStickerKind.STAR -> {
                val path = Path().apply {
                    moveTo(20f, 3f); lineTo(25f, 14f); lineTo(37f, 15f)
                    lineTo(28f, 23f); lineTo(31f, 35f); lineTo(20f, 29f)
                    lineTo(9f, 35f); lineTo(12f, 23f); lineTo(3f, 15f)
                    lineTo(15f, 14f); close()
                }
                if (cardStyle.stickerFillColor != null) canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, strokePaint)
            }

            CardStickerKind.BOLT -> {
                val path = Path().apply {
                    moveTo(22f, 2f); lineTo(6f, 24f); lineTo(16f, 24f)
                    lineTo(14f, 38f); lineTo(32f, 14f); lineTo(22f, 14f); close()
                }
                if (cardStyle.stickerFillColor != null) canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, strokePaint)
            }

            CardStickerKind.SMILEY -> {
                canvas.drawCircle(20f, 20f, 16f, strokePaint)
                canvas.drawLine(13f, 15f, 13f, 19f, strokePaint)
                canvas.drawLine(27f, 15f, 27f, 19f, strokePaint)
                val smile = Path().apply {
                    moveTo(12f, 24f)
                    cubicTo(16f, 30f, 24f, 30f, 28f, 24f)
                }
                canvas.drawPath(smile, strokePaint)
            }

            CardStickerKind.SPIDER -> {
                strokePaint.strokeWidth = 1.8f
                canvas.drawLine(20f, 0f, 20f, 44f, strokePaint)
                canvas.save()
                canvas.translate(0f, 42f)
                canvas.drawOval(RectF(16f, 4f, 24f, 16f), fillPaint)
                canvas.drawCircle(20f, 19f, 2.8f, fillPaint)
                canvas.drawLine(17f, 6f, 6f, -1f, strokePaint)
                canvas.drawLine(16f, 10f, 3f, 10f, strokePaint)
                canvas.drawLine(17f, 14f, 6f, 22f, strokePaint)
                canvas.drawLine(23f, 6f, 34f, -1f, strokePaint)
                canvas.drawLine(24f, 10f, 37f, 10f, strokePaint)
                canvas.drawLine(23f, 14f, 34f, 22f, strokePaint)
                canvas.restore()
            }

            CardStickerKind.DINO -> {
                canvas.save()
                canvas.scale(0.55f, 0.55f)
                canvas.drawOval(RectF(26f, 24f, 78f, 52f), fillPaint)
                canvas.drawCircle(25f, 10f, 7f, fillPaint)
                val neck = Path().apply {
                    moveTo(22f, 12f); lineTo(30f, 12f); lineTo(38f, 36f); lineTo(28f, 36f); close()
                }
                canvas.drawPath(neck, fillPaint)
                canvas.drawRect(34f, 46f, 42f, 58f, fillPaint)
                canvas.drawRect(58f, 46f, 66f, 58f, fillPaint)
                canvas.restore()
            }

            CardStickerKind.PAW -> {
                canvas.drawOval(RectF(11f, 19f, 29f, 35f), fillPaint)
                canvas.drawOval(RectF(5f, 8f, 13f, 19f), fillPaint)
                canvas.drawOval(RectF(16f, 3f, 24f, 16f), fillPaint)
                canvas.drawOval(RectF(27f, 8f, 35f, 19f), fillPaint)
            }

            CardStickerKind.SAKURA -> {
                for (deg in 0 until 360 step 72) {
                    canvas.save()
                    canvas.rotate(deg.toFloat(), 20f, 20f)
                    canvas.drawOval(RectF(15f, 2f, 25f, 17f), fillPaint)
                    canvas.restore()
                }
                val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
                canvas.drawCircle(20f, 20f, 3.2f, centerPaint)
            }

            CardStickerKind.SKULL -> {
                canvas.drawOval(RectF(7f, 4f, 33f, 27f), fillPaint)
                canvas.drawRect(13f, 23f, 27f, 34f, fillPaint)
                val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK }
                canvas.drawCircle(15f, 17f, 3f, eyePaint)
                canvas.drawCircle(25f, 17f, 3f, eyePaint)
            }

            CardStickerKind.GHOST -> {
                val path = Path().apply {
                    moveTo(8f, 36f)
                    lineTo(8f, 16f)
                    cubicTo(8f, 8f, 13f, 4f, 20f, 4f)
                    cubicTo(27f, 4f, 32f, 8f, 32f, 16f)
                    lineTo(32f, 36f)
                    lineTo(28f, 31f); lineTo(24f, 36f); lineTo(20f, 31f)
                    lineTo(16f, 36f); lineTo(12f, 31f); close()
                }
                canvas.drawPath(path, fillPaint)
                val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK }
                canvas.drawCircle(15f, 16f, 2.5f, eyePaint)
                canvas.drawCircle(25f, 16f, 2.5f, eyePaint)
            }

            CardStickerKind.CROWN -> {
                val path = Path().apply {
                    moveTo(4f, 32f); lineTo(7f, 12f); lineTo(16f, 22f)
                    lineTo(20f, 8f); lineTo(24f, 22f); lineTo(33f, 12f)
                    lineTo(36f, 32f); close()
                }
                canvas.drawPath(path, fillPaint)
            }

            CardStickerKind.CODE -> {
                strokePaint.strokeWidth = 3f
                canvas.drawLine(14f, 10f, 4f, 20f, strokePaint)
                canvas.drawLine(4f, 20f, 14f, 30f, strokePaint)
                canvas.drawLine(26f, 10f, 36f, 20f, strokePaint)
                canvas.drawLine(36f, 20f, 26f, 30f, strokePaint)
                canvas.drawLine(23f, 6f, 17f, 34f, strokePaint)
            }

            CardStickerKind.WARN -> {
                strokePaint.strokeWidth = 3f
                val tri = Path().apply {
                    moveTo(20f, 4f); lineTo(3f, 35f); lineTo(37f, 35f); close()
                }
                canvas.drawPath(tri, strokePaint)
                canvas.drawLine(20f, 15f, 20f, 25f, strokePaint)
                canvas.drawCircle(20f, 30f, 1.4f, fillPaint)
            }

            CardStickerKind.XMARK -> {
                strokePaint.strokeWidth = 5f
                canvas.drawLine(8f, 8f, 32f, 32f, strokePaint)
                canvas.drawLine(32f, 8f, 8f, 32f, strokePaint)
            }

            CardStickerKind.BASEBALL -> {
                canvas.drawCircle(20f, 20f, 16f, fillPaint)
                val seam = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.WHITE
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                    pathEffect = DashPathEffect(floatArrayOf(3f, 2.5f), 0f)
                }
                val leftArc = Path().apply { moveTo(9f, 9f); quadTo(15f, 20f, 9f, 31f) }
                val rightArc = Path().apply { moveTo(31f, 9f); quadTo(25f, 20f, 31f, 31f) }
                canvas.drawPath(leftArc, seam)
                canvas.drawPath(rightArc, seam)
            }

            CardStickerKind.PLANET -> {
                canvas.drawCircle(20f, 20f, 9f, fillPaint)
                canvas.save()
                canvas.rotate(-20f, 20f, 20f)
                strokePaint.strokeWidth = 2.2f
                canvas.drawOval(RectF(3f, 15f, 37f, 25f), strokePaint)
                canvas.restore()
            }

            CardStickerKind.CUBE -> {
                val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardStyle.stickerColor.toArgb() }
                val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = (cardStyle.stickerFillColor ?: cardStyle.stickerColor).toArgb() }
                val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(110, 69, 38) }
                val top = Path().apply { moveTo(20f, 4f); lineTo(35f, 12f); lineTo(20f, 20f); lineTo(5f, 12f); close() }
                val leftP = Path().apply { moveTo(5f, 12f); lineTo(20f, 20f); lineTo(20f, 36f); lineTo(5f, 28f); close() }
                val rightP = Path().apply { moveTo(35f, 12f); lineTo(20f, 20f); lineTo(20f, 36f); lineTo(35f, 28f); close() }
                canvas.drawPath(top, topPaint)
                canvas.drawPath(leftP, leftPaint)
                canvas.drawPath(rightP, rightPaint)
            }

            CardStickerKind.COFFEE -> {
                val cup = Path().apply {
                    moveTo(8f, 16f); lineTo(28f, 16f); lineTo(28f, 24f)
                    cubicTo(28f, 34f, 8f, 34f, 8f, 24f); close()
                }
                canvas.drawPath(cup, strokePaint)
                canvas.drawArc(RectF(25f, 18f, 34f, 26f), -90f, 180f, false, strokePaint)
                strokePaint.strokeWidth = 2f
                canvas.drawLine(14f, 12f, 14f, 6f, strokePaint)
                canvas.drawLine(20f, 12f, 20f, 6f, strokePaint)
            }

            CardStickerKind.SWIRL -> {
                strokePaint.strokeWidth = 3f
                canvas.drawArc(RectF(8f, 6f, 32f, 32f), -90f, 260f, false, strokePaint)
                canvas.drawArc(RectF(14f, 13f, 26f, 26f), 170f, 220f, false, strokePaint)
            }

            CardStickerKind.VAPOR_SUN -> {
                canvas.drawCircle(20f, 20f, 14f, strokePaint.apply { style = Paint.Style.FILL; color = cardStyle.stickerColor.toArgb() })
                val bar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = (cardStyle.stickerFillColor ?: Color(0xFFB967FF)).toArgb()
                    strokeWidth = 2.2f
                }
                canvas.drawLine(6f, 24f, 34f, 24f, bar)
                canvas.drawLine(8f, 29f, 32f, 29f, bar)
                canvas.drawLine(11f, 33f, 29f, 33f, bar)
            }

            CardStickerKind.CRESCENT -> {
                val path = Path().apply {
                    addCircle(20f, 20f, 14f, Path.Direction.CW)
                }
                canvas.drawPath(path, fillPaint)
                val cutout = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardStyle.baseColors.first().toArgb() }
                canvas.drawCircle(25f, 18f, 11.5f, cutout)
            }

            CardStickerKind.SNOWFLAKE -> {
                strokePaint.strokeWidth = 3f
                canvas.drawLine(20f, 3f, 20f, 37f, strokePaint)
                canvas.drawLine(5f, 11f, 35f, 29f, strokePaint)
                canvas.drawLine(5f, 29f, 35f, 11f, strokePaint)
            }

            CardStickerKind.MUSIC_NOTE -> {
                strokePaint.strokeWidth = 3f
                canvas.drawLine(14f, 30f, 14f, 8f, strokePaint)
                canvas.drawLine(14f, 8f, 32f, 4f, strokePaint)
                canvas.drawLine(32f, 4f, 32f, 26f, strokePaint)
                canvas.drawOval(RectF(5f, 26f, 15f, 34f), fillPaint)
                canvas.drawOval(RectF(23f, 22f, 33f, 30f), fillPaint)
            }

            CardStickerKind.CLOUD -> {
                canvas.drawCircle(14f, 22f, 7f, fillPaint)
                canvas.drawCircle(22f, 17f, 9f, fillPaint)
                canvas.drawCircle(29f, 22f, 7f, fillPaint)
                canvas.drawRect(13f, 20f, 29f, 29f, fillPaint)
            }

            CardStickerKind.CACTUS -> {
                strokePaint.strokeWidth = 4f
                canvas.drawLine(20f, 36f, 20f, 9f, strokePaint)
                canvas.drawLine(20f, 24f, 13f, 24f, strokePaint)
                canvas.drawLine(13f, 24f, 13f, 16f, strokePaint)
                canvas.drawLine(20f, 20f, 27f, 20f, strokePaint)
                canvas.drawLine(27f, 20f, 27f, 12f, strokePaint)
            }

            CardStickerKind.ALIEN -> {
                canvas.drawOval(RectF(7f, 4f, 33f, 35f), fillPaint)
                val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardStyle.baseColors.first().toArgb() }
                canvas.drawOval(RectF(10f, 16f, 18f, 23f), eyePaint)
                canvas.drawOval(RectF(22f, 16f, 30f, 23f), eyePaint)
            }

            CardStickerKind.ENVELOPE -> {
                strokePaint.strokeWidth = 3f
                canvas.drawRoundRect(RectF(4f, 9f, 36f, 31f), 3f, 3f, strokePaint)
                canvas.drawLine(4f, 12f, 20f, 23f, strokePaint)
                canvas.drawLine(20f, 23f, 36f, 12f, strokePaint)
            }

            CardStickerKind.BARCODE -> {
                val bars = listOf(6f to 2f, 10f to 4f, 17f to 2f, 22f to 5f, 30f to 2f, 34f to 3f)
                bars.forEach { (bx, bw) ->
                    canvas.drawRect(bx, 8f, bx + bw, 32f, fillPaint)
                }
            }

            CardStickerKind.CIRCLE_OUTLINE -> {
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(20f, 20f, 15f, strokePaint)
            }

            CardStickerKind.SUN_DISC -> {
                canvas.drawCircle(20f, 20f, 12f, fillPaint)
            }
        }

        canvas.restore()
    }
}
