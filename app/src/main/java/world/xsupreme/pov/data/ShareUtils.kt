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
import world.xsupreme.pov.theme.AllCardStyles
import world.xsupreme.pov.theme.AvatarPalette
import world.xsupreme.pov.theme.CardArtRenderer
import world.xsupreme.pov.theme.CardStyle
import world.xsupreme.pov.theme.PovColors
import world.xsupreme.pov.theme.ReplyFontOptions
import world.xsupreme.pov.theme.formatPrompt
import java.io.File
import java.io.FileOutputStream

object ShareUtils {

    fun getUserLink(username: String, slug: String = ""): String {
        val clean = username.trim().removePrefix("@").ifBlank { "username" }
        return "${BuildConfig.WEBSITE_URL}/u?u=$clean"
    }

    fun getDisplayLink(username: String): String {
        val clean = username.trim().removePrefix("@").ifBlank { "username" }
        return "p0v.me/u?u=$clean"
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
        styleIndex: Int,
        fontIndex: Int,
        target: ShareTarget
    ) {
        val uri = renderReplyCardUri(context, promptText, messageContent, replyText, styleIndex, fontIndex)
        val shareText = if (replyText.isNotBlank()) {
            "Q: $messageContent\nA: $replyText — p0v.me"
        } else {
            "$messageContent — p0v.me"
        }
        launchShareIntent(context, uri, shareText, target)
    }

    fun shareProfileText(context: Context, username: String) {
        val link = getUserLink(username)
        copyToClipboard(context, link)
        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Check out my POV profile & send me anonymous messages!\n$link")
        }
        val chooser = Intent.createChooser(textIntent, "Share Profile").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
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

        // Full-screen 9:16 background asset for Instagram Stories (no black borders!)
        if (target == ShareTarget.INSTAGRAM) {
            val igStoryIntent = Intent("com.instagram.share.ADD_TO_STORY").apply {
                setDataAndType(imageUri, "image/png")
                putExtra("source_application", context.packageName)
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
        val chooser = Intent.createChooser(chooserIntent, "Share your POV Story").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    /**
     * Renders a full-screen 9:16 (1080x1920) Story Card with edge-to-edge theme background
     * (no dark outer bars), centered avatar, styled prompt, link sticker guide, and POV branding.
     */
    private suspend fun renderStoryCardUri(
        context: Context,
        profile: UserProfile,
        cardStyle: CardStyle,
        promptText: String
    ): Uri? = withContext(Dispatchers.IO) {
        runCatching {
            val width = 1080
            val height = 1920
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Edge-to-edge full-screen card background + vector sticker
            CardArtRenderer.drawCardBackground(
                canvas = canvas,
                width = width.toFloat(),
                height = height.toFloat(),
                cardStyle = cardStyle,
                drawSheen = false
            )
            CardArtRenderer.drawSticker(
                canvas = canvas,
                width = width.toFloat(),
                height = height.toFloat(),
                cardStyle = cardStyle,
                sizePx = 148f
            )

            val cardTypeface = if (cardStyle.fontKind.fontRes == 0) {
                Typeface.MONOSPACE
            } else {
                ResourcesCompat.getFont(context, cardStyle.fontKind.fontRes) ?: Typeface.DEFAULT_BOLD
            }
            val pixelTypeface = ResourcesCompat.getFont(context, R.font.pixelify_sans) ?: Typeface.DEFAULT_BOLD
            val logoTypeface = ResourcesCompat.getFont(context, R.font.lilita_one) ?: Typeface.DEFAULT_BOLD
            val bodyTypeface = ResourcesCompat.getFont(context, R.font.inter_variable) ?: Typeface.DEFAULT_BOLD

            // Centered Avatar Circle
            val cx = width / 2f
            val cy = 530f
            val radius = 128f
            val avatarColor = AvatarPalette[profile.avatarColorIndex.coerceIn(0, AvatarPalette.lastIndex)].toArgb()
            canvas.drawCircle(cx, cy, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = avatarColor })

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
                val initial = profile.username.trim().removePrefix("@").firstOrNull()?.uppercase() ?: "P"
                val txtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.WHITE
                    textSize = 112f
                    typeface = pixelTypeface
                    textAlign = Paint.Align.CENTER
                }
                val baseline = cy - (txtPaint.descent() + txtPaint.ascent()) / 2f
                canvas.drawText(initial, cx, baseline, txtPaint)
            }

            // Crisp white ring border
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 10f
                color = android.graphics.Color.WHITE
            }
            canvas.drawCircle(cx, cy, radius, borderPaint)

            // Styled Prompt Headline
            val formatted = cardStyle.formatPrompt(promptText)
            val scaledTextSize = (cardStyle.fontSizeSp * 2.85f).coerceIn(54f, 108f)
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = cardStyle.textColor.toArgb()
                textSize = scaledTextSize
                typeface = cardTypeface
                if (cardStyle.isGlowText) {
                    setShadowLayer(30f, 0f, 0f, cardStyle.textColor.toArgb())
                } else if (cardStyle.isBlocky) {
                    setShadowLayer(0f, 9f, 9f, android.graphics.Color.argb(120, 0, 0, 0))
                }
            }
            val textWidth = width - 160
            val layout = StaticLayout.Builder
                .obtain(formatted, 0, formatted.length, textPaint, textWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(12f, 1.08f)
                .build()

            val textTop = cy + radius + 76f
            canvas.save()
            canvas.translate(80f, textTop)
            layout.draw(canvas)
            canvas.restore()

            // "Paste your 🔗 LINK here" sticker guide pill
            val pillTop = (textTop + layout.height + 84f).coerceAtLeast(1080f)
            val pillRect = RectF(cx - 210f, pillTop, cx + 210f, pillTop + 124f)
            val pillShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                setShadowLayer(22f, 0f, 8f, android.graphics.Color.argb(45, 0, 0, 0))
            }
            canvas.drawRoundRect(pillRect, 24f, 24f, pillShadow)

            val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(29, 27, 77)
                textSize = 36f
                typeface = bodyTypeface
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Paste your 🔗 LINK", cx, pillTop + 54f, pillTextPaint)
            canvas.drawText("here", cx, pillTop + 98f, pillTextPaint)

            // Three upward arrows pointing to link sticker
            val arrowY = pillTop + 210f
            val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = cardStyle.textColor.toArgb()
                style = Paint.Style.STROKE
                strokeWidth = 9f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            listOf(cx - 135f, cx, cx + 135f).forEach { ax ->
                canvas.drawLine(ax, arrowY + 75f, ax, arrowY, arrowPaint)
                canvas.drawLine(ax - 24f, arrowY + 28f, ax, arrowY, arrowPaint)
                canvas.drawLine(ax + 24f, arrowY + 28f, ax, arrowY, arrowPaint)
            }

            // Bottom POV branding
            val brandStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = PovColors.Bg.toArgb()
                style = Paint.Style.STROKE
                strokeWidth = 14f
                strokeJoin = Paint.Join.ROUND
                textSize = 72f
                typeface = logoTypeface
                textAlign = Paint.Align.CENTER
            }
            val brandFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = 72f
                typeface = logoTypeface
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("POV", cx, height - 210f, brandStroke)
            canvas.drawText("POV", cx, height - 210f, brandFill)

            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = cardStyle.textColor.toArgb()
                textSize = 32f
                typeface = bodyTypeface
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("anonymous q&a • ${getDisplayLink(profile.username)}", cx, height - 148f, subPaint)

            saveBitmapToCacheUri(context, bitmap, "pov_story_${System.currentTimeMillis()}.png")
        }.getOrNull()
    }

    private suspend fun renderReplyCardUri(
        context: Context,
        promptText: String,
        messageContent: String,
        replyText: String,
        styleIndex: Int,
        fontIndex: Int
    ): Uri? = withContext(Dispatchers.IO) {
        runCatching {
            val width = 1080
            val height = 1920
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val cardStyle = AllCardStyles[styleIndex.coerceIn(0, AllCardStyles.lastIndex)]
            CardArtRenderer.drawCardBackground(
                canvas = canvas,
                width = width.toFloat(),
                height = height.toFloat(),
                cardStyle = cardStyle,
                drawSheen = false
            )
            CardArtRenderer.drawSticker(
                canvas = canvas,
                width = width.toFloat(),
                height = height.toFloat(),
                cardStyle = cardStyle,
                sizePx = 136f
            )

            val pixelTypeface = ResourcesCompat.getFont(context, R.font.pixelify_sans) ?: Typeface.DEFAULT_BOLD
            val bodyTypeface = ResourcesCompat.getFont(context, R.font.inter_variable) ?: Typeface.DEFAULT_BOLD
            val chosenFontOpt = ReplyFontOptions[fontIndex.coerceIn(0, ReplyFontOptions.lastIndex)]
            val replyTypeface = when {
                chosenFontOpt.fontKind == null -> bodyTypeface
                chosenFontOpt.fontKind.fontRes == 0 -> Typeface.MONOSPACE
                else -> ResourcesCompat.getFont(context, chosenFontOpt.fontKind.fontRes) ?: bodyTypeface
            }

            val cardLeft = 86f
            val cardRight = width - 86f
            val cardWidth = (cardRight - cardLeft).toInt()

            // Question Card Header
            val headerRect = RectF(cardLeft, 430f, cardRight, 670f)
            val headerPath = Path().apply {
                addRoundRect(
                    headerRect,
                    floatArrayOf(64f, 64f, 64f, 64f, 0f, 0f, 0f, 0f),
                    Path.Direction.CW
                )
            }
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.argb(235, 18, 17, 58)
            }
            canvas.drawPath(headerPath, headerPaint)

            val headerTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = 52f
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

            // Question Body (white)
            val bodyTop = headerRect.bottom
            val bodyBottom = 1090f
            val bodyRect = RectF(cardLeft, bodyTop, cardRight, bodyBottom)
            val bodyPath = Path().apply {
                addRoundRect(
                    bodyRect,
                    floatArrayOf(0f, 0f, 0f, 0f, 64f, 64f, 64f, 64f),
                    Path.Direction.CW
                )
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
            }
            canvas.drawPath(bodyPath, bodyPaint)

            val msgPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = PovColors.Bg.toArgb()
                textSize = 54f
                typeface = bodyTypeface
            }
            val msgLayout = StaticLayout.Builder
                .obtain(messageContent, 0, messageContent.length, msgPaint, cardWidth - 110)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .build()
            canvas.save()
            canvas.translate(cardLeft + 55f, bodyRect.centerY() - msgLayout.height / 2f)
            msgLayout.draw(canvas)
            canvas.restore()

            var contentBottom = bodyBottom
            if (replyText.isNotBlank()) {
                val replyTop = bodyBottom + 44f
                val replyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = cardStyle.textColor.toArgb()
                    textSize = 58f
                    typeface = replyTypeface
                    setShadowLayer(10f, 0f, 4f, android.graphics.Color.argb(90, 0, 0, 0))
                }
                val replyLayout = StaticLayout.Builder
                    .obtain(replyText, 0, replyText.length, replyPaint, cardWidth - 80)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .build()
                val replyPadRect = RectF(cardLeft + 24f, replyTop, cardRight - 24f, replyTop + replyLayout.height + 84f)
                val replyGlass = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(46, 255, 255, 255)
                }
                canvas.drawRoundRect(replyPadRect, 48f, 48f, replyGlass)
                canvas.save()
                canvas.translate(cardLeft + 40f, replyPadRect.centerY() - replyLayout.height / 2f)
                replyLayout.draw(canvas)
                canvas.restore()
                contentBottom = replyPadRect.bottom
            }

            // Brand badge below card
            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = cardStyle.textColor.toArgb()
                textSize = 40f
                typeface = pixelTypeface
                textAlign = Paint.Align.CENTER
                setShadowLayer(8f, 0f, 3f, android.graphics.Color.argb(90, 0, 0, 0))
            }
            canvas.drawText("p0v.me", width / 2f, contentBottom + 92f, brandPaint)

            saveBitmapToCacheUri(context, bitmap, "pov_reply_${System.currentTimeMillis()}.png")
        }.getOrNull()
    }

    private fun saveBitmapToCacheUri(context: Context, bitmap: Bitmap, fileName: String): Uri? {
        val dir = File(context.cacheDir, "pov_shares").apply { mkdirs() }
        dir.listFiles()?.forEach { if (System.currentTimeMillis() - it.lastModified() > 3600_000L) it.delete() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
