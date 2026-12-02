package world.xsupreme.pov.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import world.xsupreme.pov.model.BioDetails
import world.xsupreme.pov.model.MainTab
import world.xsupreme.pov.model.UserProfile
import world.xsupreme.pov.theme.BodyFont
import world.xsupreme.pov.theme.PixelFont
import world.xsupreme.pov.theme.PovColors
import world.xsupreme.pov.ui.components.AvatarView
import world.xsupreme.pov.ui.components.CircleIconButton
import world.xsupreme.pov.ui.components.glassPanel

enum class BioSectionField(
    val title: String,
    val accent: Color,
    val icon: ImageVector
) {
    BASICS("basics", Color(0xFF3B3DB4), Icons.Rounded.Person),
    PASSIONS("passions", Color(0xFFE59D00), Icons.Rounded.Whatshot),
    PERSONAL_LIFE("personal life", Color(0xFFFF8A00), Icons.Rounded.Favorite),
    TV_MOVIES("tv & movies", Color(0xFFF50000), Icons.Rounded.Movie),
    RED_FLAGS("red flags", Color(0xFFB0001A), Icons.Rounded.Flag),
    GREEN_FLAGS("green flags", Color(0xFF0FB85A), Icons.Rounded.Verified),
    FAVORITE_SPOTS("favorite spots", Color(0xFF00A8B0), Icons.Rounded.LocationOn),
    STANDARDS("standards", Color(0xFF2A6A98), Icons.Rounded.Star),
    LOVE_LANGUAGE("love language", Color(0xFFFF69B4), Icons.Rounded.Favorite),
    STAR_SIGNS("star signs", Color(0xFF5B6BE8), Icons.Rounded.AutoAwesome),
    LINKS("links", Color(0xFF0A3CFF), Icons.Rounded.Link),
    SCHOOLS("school history", Color(0xFF3B3DB4), Icons.Rounded.School)
}

private val LevelTitles = listOf(
    "Fresh face", "Rookie", "Rising star", "Chatterbox", "Curious cat",
    "Vibing", "Hype machine", "Icon", "Legend", "Mythic", "GOAT"
)

@Composable
fun ProfileScreen(
    profile: UserProfile,
    repliedCount: Int,
    unreadCount: Int,
    onBack: () -> Unit,
    onOpenActivity: () -> Unit,
    onShareProfile: () -> Unit,
    onEditPhoto: () -> Unit,
    onGoToMainTab: (MainTab) -> Unit,
    onCopyBioLink: () -> Unit,
    onPlayConfessions: () -> Unit,
    onEditBioSection: (BioSectionField) -> Unit
) {
    val checklist = profile.checklist
    val bio = profile.bioDetails
    val targetPercent = checklist.strengthPercent
    val animatedPercent by animateIntAsState(
        targetValue = targetPercent,
        animationSpec = tween(500),
        label = "strength_pct"
    )
    val animatedBarFraction by animateFloatAsState(
        targetValue = targetPercent / 100f,
        animationSpec = tween(550),
        label = "strength_bar"
    )

    val xpPoints = repliedCount + bio.filledSectionsCount * 2
    val levelIndex = (xpPoints / 3).coerceIn(0, LevelTitles.lastIndex)
    val levelNum = levelIndex + 1
    val xpProgress = if (levelIndex >= LevelTitles.lastIndex) 1f else ((xpPoints % 3) / 3f).coerceIn(0.12f, 1f)
    val animatedXp by animateFloatAsState(targetValue = xpProgress, animationSpec = tween(500), label = "xp_bar")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Top Header (.ph-bar)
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
                text = "Profile",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Color.White
            )
            CircleIconButton(
                icon = Icons.Rounded.Edit,
                contentDescription = "Edit basics",
                onClick = { onEditBioSection(BioSectionField.BASICS) }
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Rainbow Conic Ring Avatar + Camera Badge
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    Color.White,
                                    Color(0xFF9FD0FF),
                                    Color(0xFFFF9FC4),
                                    Color(0xFFFFD25E),
                                    Color.White
                                )
                            )
                        )
                        .padding(4.dp)
                        .clickable(onClick = onEditPhoto),
                    contentAlignment = Alignment.Center
                ) {
                    AvatarView(
                        username = profile.username,
                        colorIndex = profile.avatarColorIndex,
                        imagePath = profile.avatarImagePath,
                        size = 108.dp,
                        borderWidth = 2.dp,
                        borderColor = PovColors.Bg,
                        letterSize = 44.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(PovColors.Indigo)
                        .border(2.dp, Color.White, CircleShape)
                        .clickable(onClick = onEditPhoto),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = "Change photo",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (bio.displayName.isNotBlank()) {
                Text(
                    text = bio.displayName,
                    fontFamily = BodyFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }

            Text(
                text = "@${profile.username}",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = PovColors.Lilac
            )

            if (bio.bio.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = bio.bio,
                    fontFamily = BodyFont,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 28.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            // Level Chip + XP Bar (.lvl)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFFFE600))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "LVL $levelNum · ${LevelTitles[levelIndex].uppercase()}",
                    fontFamily = PixelFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1D1B4D)
                )
            }
            Spacer(Modifier.height(7.dp))
            Box(
                modifier = Modifier
                    .width(156.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.White.copy(alpha = 0.24f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedXp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFFFFE600))
                )
            }

            Spacer(Modifier.height(14.dp))

            // Action Pills: Share, Answers, Activity (.hbtns)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderActionPill(
                    text = "share",
                    icon = Icons.Rounded.Share,
                    onClick = onShareProfile
                )
                HeaderActionPill(
                    text = "$repliedCount answers",
                    icon = null,
                    onClick = { onGoToMainTab(MainTab.INBOX) }
                )
                HeaderActionPill(
                    text = "activity",
                    icon = Icons.Rounded.Favorite,
                    onClick = onOpenActivity
                )
            }

            Spacer(Modifier.height(16.dp))

            // Profile Strength Card (.strength)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .glassPanel(shape = RoundedCornerShape(22.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Profile strength",
                        fontFamily = BodyFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    Text(
                        text = "$animatedPercent%",
                        fontFamily = BodyFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = PovColors.Lilac
                    )
                }

                Spacer(Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedBarFraction)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Brush.horizontalGradient(listOf(PovColors.Blue, PovColors.Lilac)))
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            ChecklistTaskRow("Add profile photo", "+10%", checklist.photoAdded, onEditPhoto)
            ChecklistTaskRow("Share anonymous link", "+30%", checklist.linkShared) { onGoToMainTab(MainTab.PLAY) }
            ChecklistTaskRow("Reply to a message", "+20%", checklist.replied) { onGoToMainTab(MainTab.INBOX) }
            ChecklistTaskRow("Add link to your Instagram bio", "+10%", checklist.instaBioAdded, onCopyBioLink)
            ChecklistTaskRow("Share Confessions game", "+20%", checklist.confessionShared, onPlayConfessions)

            // 12 Colorful Profile Sections from profile (1).html
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "about me",
                    fontFamily = PixelFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White
                )
                Text(
                    text = "${bio.filledSectionsCount}/12 filled",
                    fontFamily = BodyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = PovColors.Lilac
                )
            }

            ProfileColoredSectionCard(
                field = BioSectionField.BASICS,
                chips = listOfNotNull(
                    bio.displayName.takeIf { it.isNotBlank() },
                    bio.birthday.takeIf { it.isNotBlank() }?.let { "🎂 $it" },
                    bio.gender.takeIf { it.isNotBlank() },
                    bio.city.takeIf { it.isNotBlank() }?.let { "📍 $it" }
                ),
                subtitle = bio.bio,
                onClick = { onEditBioSection(BioSectionField.BASICS) }
            )
            ProfileColoredSectionCard(
                field = BioSectionField.PASSIONS,
                chips = bio.passions,
                onClick = { onEditBioSection(BioSectionField.PASSIONS) }
            )
            ProfileColoredSectionCard(
                field = BioSectionField.PERSONAL_LIFE,
                chips = listOfNotNull(
                    bio.relationshipStatus.takeIf { it.isNotBlank() },
                    bio.hometown.takeIf { it.isNotBlank() }?.let { "From $it" },
                    bio.languages.takeIf { it.isNotBlank() },
                    bio.pets.takeIf { it.isNotBlank() }?.let { "🐾 $it" }
                ),
                subtitle = bio.aboutLife,
                onClick = { onEditBioSection(BioSectionField.PERSONAL_LIFE) }
            )
            ProfileColoredSectionCard(
                field = BioSectionField.TV_MOVIES,
                chips = bio.favShows + bio.favMovies,
                onClick = { onEditBioSection(BioSectionField.TV_MOVIES) }
            )
            ProfileColoredSectionCard(
                field = BioSectionField.RED_FLAGS,
                chips = bio.redFlags,
                onClick = { onEditBioSection(BioSectionField.RED_FLAGS) }
            )
            ProfileColoredSectionCard(
                field = BioSectionField.GREEN_FLAGS,
                chips = bio.greenFlags,
                onClick = { onEditBioSection(BioSectionField.GREEN_FLAGS) }
            )
            ProfileColoredSectionCard(
                field = BioSectionField.FAVORITE_SPOTS,
                chips = bio.favoriteSpots,
                onClick = { onEditBioSection(BioSectionField.FAVORITE_SPOTS) }
            )
            ProfileColoredSectionCard(
                field = BioSectionField.STANDARDS,
                chips = bio.standards,
                onClick = { onEditBioSection(BioSectionField.STANDARDS) }
            )
            ProfileColoredSectionCard(
                field = BioSectionField.LOVE_LANGUAGE,
                chips = listOfNotNull(bio.loveLanguage.takeIf { it.isNotBlank() }),
                subtitle = bio.loveNote,
                onClick = { onEditBioSection(BioSectionField.LOVE_LANGUAGE) }
            )
            ProfileColoredSectionCard(
                field = BioSectionField.STAR_SIGNS,
                chips = listOfNotNull(
                    bio.sunSign.takeIf { it.isNotBlank() }?.let { "☀️ $it" },
                    bio.moonSign.takeIf { it.isNotBlank() }?.let { "🌙 $it" },
                    bio.risingSign.takeIf { it.isNotBlank() }?.let { "⬆️ $it" }
                ),
                onClick = { onEditBioSection(BioSectionField.STAR_SIGNS) }
            )
            ProfileColoredSectionCard(
                field = BioSectionField.LINKS,
                chips = listOfNotNull(
                    bio.instagram.takeIf { it.isNotBlank() }?.let { "IG @$it" },
                    bio.snapchat.takeIf { it.isNotBlank() }?.let { "Snap @$it" },
                    bio.xHandle.takeIf { it.isNotBlank() }?.let { "X @$it" },
                    bio.youtube.takeIf { it.isNotBlank() }?.let { "YT @$it" },
                    bio.tiktok.takeIf { it.isNotBlank() }?.let { "TikTok @$it" },
                    bio.website.takeIf { it.isNotBlank() }
                ),
                onClick = { onEditBioSection(BioSectionField.LINKS) }
            )
            ProfileColoredSectionCard(
                field = BioSectionField.SCHOOLS,
                chips = bio.schools,
                onClick = { onEditBioSection(BioSectionField.SCHOOLS) }
            )

            // Your Stats 2x2 Tiles (.tiles)
            Text(
                text = "your stats",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 24.dp, bottom = 10.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    value = repliedCount.toString(),
                    label = "Replies sent",
                    bg = Color(0xFF3B3DB4).copy(alpha = 0.35f),
                    accent = Color(0xFF8A7DFF),
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "${bio.filledSectionsCount}/12",
                    label = "Profile cards",
                    bg = Color(0xFFE59D00).copy(alpha = 0.25f),
                    accent = Color(0xFFFFD25E),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    value = unreadCount.toString(),
                    label = "Unread messages",
                    bg = Color(0xFFFF3D6E).copy(alpha = 0.25f),
                    accent = Color(0xFFFF7A9C),
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "$animatedPercent%",
                    label = "Profile strength",
                    bg = Color(0xFF3DDC97).copy(alpha = 0.22f),
                    accent = Color(0xFF3DDC97),
                    modifier = Modifier.weight(1f)
                )
            }

            // Small Footer
            Spacer(Modifier.height(28.dp))
            Text(
                text = "POV VERSION 1.0.0.0",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                color = PovColors.Mute.copy(alpha = 0.55f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HeaderActionPill(
    text: String,
    icon: ImageVector?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = text,
            fontFamily = BodyFont,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color.White
        )
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileColoredSectionCard(
    field: BioSectionField,
    chips: List<String>,
    subtitle: String = "",
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        field.accent.copy(alpha = 0.28f),
                        field.accent.copy(alpha = 0.10f)
                    )
                )
            )
            .border(1.5.dp, field.accent.copy(alpha = 0.45f), shape)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(field.accent.copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = field.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = field.title,
                    fontFamily = PixelFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.White
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Edit",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        }

        if (chips.isEmpty() && subtitle.isBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Tap to add ${field.title}",
                fontFamily = BodyFont,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.65f)
            )
        } else {
            if (chips.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    chips.forEach { chip ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.18f))
                                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = chip,
                                fontFamily = BodyFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    fontFamily = BodyFont,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.88f),
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Text(
            text = value,
            fontFamily = PixelFont,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = Color.White
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = BodyFont,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = accent
        )
    }
}

@Composable
private fun ChecklistTaskRow(
    label: String,
    bonus: String,
    done: Boolean,
    onClick: () -> Unit
) {
    val checkBg by animateColorAsState(
        targetValue = if (done) PovColors.Ok else Color.Transparent,
        animationSpec = tween(220),
        label = "task_check_bg"
    )
    val checkBorder by animateColorAsState(
        targetValue = if (done) PovColors.Ok else PovColors.Mute,
        animationSpec = tween(220),
        label = "task_check_border"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .glassPanel(shape = RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(checkBg)
                .border(2.dp, checkBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Done",
                    tint = PovColors.Bg,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Text(
            text = label,
            fontFamily = BodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = Color.White,
            textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
            modifier = Modifier
                .weight(1f)
                .alpha(if (done) 0.5f else 1f)
        )

        Spacer(Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Text(
                text = bonus,
                fontFamily = BodyFont,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = PovColors.Lilac
            )
        }
    }
}
