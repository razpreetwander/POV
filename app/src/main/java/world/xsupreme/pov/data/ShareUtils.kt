package world.xsupreme.pov.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import world.xsupreme.pov.BuildConfig
import world.xsupreme.pov.R
import world.xsupreme.pov.model.ShareTarget
import world.xsupreme.pov.model.UserProfile
import world.xsupreme.pov.theme.AvatarPalette
import world.xsupreme.pov.theme.CardArtRenderer
import world.xsupreme.pov.theme.CardStyle
import world.xsupreme.pov.theme.PovColors
import world.xsupreme.pov.theme.ReplyCardGradients
import world.xsupreme.pov.theme.formatPrompt
import java.io.File
import java.io.FileOutputStream

object ShareUtils {

    fun getUserLink(username: String, slug: String = ""): String {
        val clean = username.trim().removePrefix("@").ifBlank { "username" }
        return if (slug.isNotBlank()) {
            "${BuildConfig.WEBSITE_URL}/@$clean/$slug"
        } else {
            "${BuildConfig.WEBSITE_URL}/@$clean"
        }
    }

    fun getDisplayLink(username: String): String {
        val clean = username.trim().removePrefix("@").ifBlank { "username" }
        return "pov.xsupreme.world/@$clean"
    }

    fun copyToClipboard(context: Context, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("POV Link", text))
    }

    fun openUrl(context: Context, url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    suspend fun shareStoryCard(
        context: Context,
        profile: UserProfile,
        style: CardStyle,
        promptText: String
    ) {
        val link = getUserLink(profile.username, style.slug)
        copyToClipboard(context, link)
        val uri = renderStoryCardUri(context, profile, style, promptText)
        launchShareIntent(
            context = context,
            imageUri = uri,
            text = "Send me anonymous POV messages!\n$link",
            target = ShareTarget.INSTAGRAM
        )
    }

    suspend fun shareReplyCard(
        context: Context,
        promptText: String,
        messageContent: String,
        replyText: String,
        gradientIndex: Int,
        target: ShareTarget
    ) {
        val uri = renderReplyCardUri(context, promptText, messageContent, replyText, gradientIndex)
        val shareText = if (replyText.isNotBlank()) {
            "Q: $messageContent\nA: $replyText — pov.xsupreme.world"
        } else {
            "$messageContent — pov.xsupreme.world"
        }
        launchShareIntent(context, uri, shareText, target)
    }

    private fun launchShareIntent(
        context: Context,
        imageUri: Uri?,
        text: String,
        target: ShareTarget
    ) {
        if (imageUri == null) {
            val textIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(textIntent, "Share via").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            return
        }

        // Try direct Instagram Story sticker intent when Instagram is installed
        if (target == ShareTarget.INSTAGRAM) {
            val igStoryIntent = Intent("com.instagram.share.ADD_TO_STORY").apply {
                setDataAndType(imageUri, "image/png")
                putExtra("interactive_asset_uri", imageUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (igStoryIntent.resolveActivity(context.packageManager) != null) {
                context.grantUriPermission(
                    "com.instagram.android",
                    imageUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                context.startActivity(igStoryIntent)
                return
            }
        }

        val targetPackage = when (target) {
            ShareTarget.INSTAGRAM -> "com.instagram.android"
            ShareTarget.SNAPCHAT -> "com.snapchat.android"
            ShareTarget.WHATSAPP -> "com.whatsapp"
        }

        val targetedIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage(targetPackage)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        if (targetedIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(targetedIntent)
            return
        }

        val chooserIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(chooserIntent, "Share your POV Card").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private suspend fun renderStoryCardUri(
        context: Context,
        profile: UserProfile,
        cardStyle: CardStyle,
        promptText: String
    ): Uri? = withContext(Dispatchers.IO) {
        runCatching {
            val width = 1080
            val height = 1350
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Outer dark indigo frame + subtle ambient glow
            canvas.drawColor(PovColors.Bg.toArgb())

            // Card rounded area (.mc uses tighter 26px radius & 10px dark border)
            val cornerRadius = if (cardStyle.isBlocky) 28f else 84f
            val cardRect = RectF(72f, 140f, width - 72f, height - 180f)
            val cardClip = Path().apply { addRoundRect(cardRect, cornerRadius, cornerRadius, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(cardClip)
            canvas.translate(cardRect.left, cardRect.top)
            CardArtRenderer.drawCardBackground(
                canvas = canvas,
                width = cardRect.width(),
                height = cardRect.height(),
                cardStyle = cardStyle,
                drawSheen = true
            )
            CardArtRenderer.drawSticker(
                canvas = canvas,
                width = cardRect.width(),
                height = cardRect.height(),
                cardStyle = cardStyle,
                sizePx = 150f
            )
            canvas.restore()

            // Card glass or blocky border
            val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = if (cardStyle.isBlocky) 10f else 3f
                color = if (cardStyle.isBlocky) {
                    android.graphics.Color.argb(145, 0, 0, 0)
                } else {
                    android.graphics.Color.argb(115, 255, 255, 255)
                }
            }
            canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, cardBorderPaint)

            val cardTypeface = if (cardStyle.fontKind.fontRes == 0) {
                Typeface.MONOSPACE
            } else {
                ResourcesCompat.getFont(context, cardStyle.fontKind.fontRes) ?: Typeface.DEFAULT_BOLD
            }
            val pixelTypeface = ResourcesCompat.getFont(context, R.font.pixelify_sans) ?: Typeface.DEFAULT_BOLD
            val bodyTypeface = ResourcesCompat.getFont(context, R.font.inter_variable) ?: Typeface.DEFAULT_BOLD

            // Avatar circle centered above prompt
            val cx = width / 2f
            val cy = 385f
            val radius = 105f
            val avatarColor = AvatarPalette[profile.avatarColorIndex.coerceIn(0, AvatarPalette.lastIndex)].toArgb()

            val avatarBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = avatarColor }
            canvas.drawCircle(cx, cy, radius, avatarBgPaint)

            val avatarPath = profile.avatarImagePath
            if (!avatarPath.isNullOrBlank() && File(avatarPath).exists()) {
                val photoBmp = BitmapFactory.decodeFile(avatarPath)
                if (photoBmp != null) {
                    canvas.save()
                    val clip = Path().apply { addCircle(cx, cy, radius, Path.Direction.CW) }
                    canvas.clipPath(clip)
                    val dest = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
                    canvas.drawBitmap(photoBmp, null, dest, Paint(Paint.ANTI_ALIAS_FLAG))
                    canvas.restore()
                    photoBmp.recycle()
                }
            } else {
                val label = profile.avatarEmoji ?: profile.username.firstOrNull()?.uppercase() ?: "P"
                val txtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.WHITE
                    textSize = 92f
                    typeface = pixelTypeface
                    textAlign = Paint.Align.CENTER
                }
                val baseline = cy - (txtPaint.descent() + txtPaint.ascent()) / 2f
                canvas.drawText(label, cx, baseline, txtPaint)
            }

            // White ring border
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 9f
                color = android.graphics.Color.WHITE
            }
            canvas.drawCircle(cx, cy, radius, borderPaint)

            // Prompt text using CardStyle's exact font, size, color, blocky shadow & neon glow
            val formatted = cardStyle.formatPrompt(promptText)
            val scaledTextSize = (cardStyle.fontSizeSp * 2.65f).coerceIn(48f, 100f)
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = cardStyle.textColor.toArgb()
                textSize = scaledTextSize
                typeface = cardTypeface
                if (cardStyle.isGlowText) {
                    setShadowLayer(28f, 0f, 0f, cardStyle.textColor.toArgb())
                } else if (cardStyle.isBlocky) {
                    setShadowLayer(0f, 8f, 8f, android.graphics.Color.argb(120, 0, 0, 0))
                }
            }
            val textWidth = (cardRect.width() - 120f).toInt()
            val layout = StaticLayout.Builder
                .obtain(formatted, 0, formatted.length, textPaint, textWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(10f, 1.08f)
                .build()

            canvas.save()
            val textTop = cy + radius + 86f
            canvas.translate(cardRect.left + 60f, textTop)
            layout.draw(canvas)
            canvas.restore()

            // Footer link watermark
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = PovColors.Lilac.toArgb()
                textSize = 38f
                typeface = bodyTypeface
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(getDisplayLink(profile.username), cx, height - 76f, footerPaint)

            saveBitmapToCacheUri(context, bitmap, "pov_story_${System.currentTimeMillis()}.png")
        }.getOrNull()
    }

    private suspend fun renderReplyCardUri(
        context: Context,
        promptText: String,
        messageContent: String,
        replyText: String,
        gradientIndex: Int
    ): Uri? = withContext(Dispatchers.IO) {
        runCatching {
            val width = 1080
            val height = 1350
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(PovColors.Bg.toArgb())

            val pixelTypeface = ResourcesCompat.getFont(context, R.font.pixelify_sans) ?: Typeface.DEFAULT_BOLD
            val bodyTypeface = ResourcesCompat.getFont(context, R.font.inter_variable) ?: Typeface.DEFAULT_BOLD

            val (gStart, gEnd) = ReplyCardGradients[gradientIndex.coerceIn(0, ReplyCardGradients.lastIndex)]
            val cardLeft = 86f
            val cardRight = width - 86f
            val cardWidth = (cardRight - cardLeft).toInt()

            // Top header gradient
            val headerRect = RectF(cardLeft, 220f, cardRight, 470f)
            val headerPath = Path().apply {
                addRoundRect(
                    headerRect,
                    floatArrayOf(64f, 64f, 64f, 64f, 0f, 0f, 0f, 0f),
                    Path.Direction.CW
                )
            }
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    headerRect.left, headerRect.top,
                    headerRect.right, headerRect.bottom,
                    gStart.toArgb(), gEnd.toArgb(),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(headerPath, headerPaint)

            val headerTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = 54f
                typeface = pixelTypeface
            }
            val headerLayout = StaticLayout.Builder
                .obtain(promptText.lowercase(), 0, promptText.length, headerTextPaint, cardWidth - 100)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .build()
            canvas.save()
            canvas.translate(cardLeft + 50f, headerRect.centerY() - headerLayout.height / 2f)
            headerLayout.draw(canvas)
            canvas.restore()

            // Bottom body dark card
            val bodyTop = headerRect.bottom
            val bodyBottom = if (replyText.isNotBlank()) 1040f else 860f
            val bodyRect = RectF(cardLeft, bodyTop, cardRight, bodyBottom)
            val bodyPath = Path().apply {
                addRoundRect(
                    bodyRect,
                    floatArrayOf(0f, 0f, 0f, 0f, 64f, 64f, 64f, 64f),
                    Path.Direction.CW
                )
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = PovColors.Bg2.toArgb()
            }
            canvas.drawPath(bodyPath, bodyPaint)

            val msgPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = 52f
                typeface = bodyTypeface
            }
            val msgLayout = StaticLayout.Builder
                .obtain(messageContent, 0, messageContent.length, msgPaint, cardWidth - 110)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .build()
            canvas.save()
            canvas.translate(cardLeft + 55f, bodyTop + 70f)
            msgLayout.draw(canvas)
            canvas.restore()

            if (replyText.isNotBlank()) {
                val replyBox = RectF(cardLeft + 56f, bodyTop + 95f + msgLayout.height, cardRight - 56f, bodyBottom - 56f)
                val replyBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(30, 255, 255, 255)
                }
                canvas.drawRoundRect(replyBox, 40f, 40f, replyBoxPaint)

                val replyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = PovColors.Lilac.toArgb()
                    textSize = 44f
                    typeface = bodyTypeface
                }
                val replyLayout = StaticLayout.Builder
                    .obtain(replyText, 0, replyText.length, replyPaint, (replyBox.width() - 60f).toInt())
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .build()
                canvas.save()
                canvas.translate(replyBox.left + 30f, replyBox.centerY() - replyLayout.height / 2f)
                replyLayout.draw(canvas)
                canvas.restore()
            }

            // Brand badge below card
            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = PovColors.Mute.toArgb()
                textSize = 36f
                typeface = pixelTypeface
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("pov.xsupreme.world", width / 2f, bodyBottom + 85f, brandPaint)

            saveBitmapToCacheUri(context, bitmap, "pov_reply_${System.currentTimeMillis()}.png")
        }.getOrNull()
    }

    private fun saveBitmapToCacheUri(context: Context, bitmap: Bitmap, fileName: String): Uri? {
        val dir = File(context.cacheDir, "pov_shares").apply { mkdirs() }
        // Clean old files
        dir.listFiles()?.forEach { if (System.currentTimeMillis() - it.lastModified() > 3600_000L) it.delete() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
