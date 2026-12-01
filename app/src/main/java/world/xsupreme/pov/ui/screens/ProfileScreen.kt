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
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val placeholder: String,
    val accent: Color,
    val suggestions: List<String>
) {
    BIRTHDAY("Birthday / Age", "e.g. Dec 1, 2006 (20 yrs)", Color(0xFF9B5DE5), emptyList()),
    SCHOOL("School / College", "e.g. St. Xavier's", Color(0xFF7C3AED), emptyList()),
    PASSIONS("Passions", "Music, Gaming, Photography...", Color(0xFFF59E0B), listOf("Music", "Gaming", "Fitness", "Travel", "Coding", "Photography")),
    PERSONAL_LIFE("Personal life", "Single, Focused, Vibing...", Color(0xFFFB923C), listOf("Single", "Taken", "Focused on goals", "Night owl")),
    RED_FLAGS("Red flags", "Late replies, overthinking...", Color(0xFFEF4444), listOf("Late replies", "Overthinking", "Stubborn", "Ghosting")),
    GREEN_FLAGS("Green flags", "Good listener, loyal...", Color(0xFF3DDC97), listOf("Good listener", "Loyal", "Funny", "Honest")),
    LOVE_LANGUAGE("Love language", "Quality time, Words...", Color(0xFFFF3D6E), listOf("Quality time", "Words of affirmation", "Gifts", "Acts of service")),
    STAR_SIGN("Star sign", "Sagittarius, Leo...", Color(0xFF6366F1), listOf("Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo", "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces")),
    SOCIAL_LINK("Social link", "Instagram / Snapchat handle", Color(0xFF1A8BE0), emptyList())
}

@Composable
fun ProfileScreen(
    profile: UserProfile,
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Top Header (.top)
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
                fontSize = 20.sp,
                color = Color.White
            )
            CircleIconButton(
                icon = Icons.Rounded.Notifications,
                contentDescription = "Activity",
                onClick = onOpenActivity
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Photo + Tap to Crop Badge
            Box(contentAlignment = Alignment.BottomEnd) {
                AvatarView(
                    username = profile.username,
                    colorIndex = profile.avatarColorIndex,
                    imagePath = profile.avatarImagePath,
                    size = 104.dp,
                    borderWidth = 3.dp,
                    borderColor = Color.White.copy(alpha = 0.28f),
                    letterSize = 44.sp,
                    onClick = onEditPhoto
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(PovColors.Blue)
                        .border(2.dp, PovColors.Bg, CircleShape)
                        .clickable(onClick = onEditPhoto),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit photo",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "@${profile.username}",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Color.White
            )

            Spacer(Modifier.height(8.dp))

            // Share Profile Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onShareProfile)
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "share",
                    fontFamily = BodyFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.White
                )
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = "Share",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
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

            Spacer(Modifier.height(12.dp))

            ChecklistTaskRow(
                label = "Add profile photo",
                bonus = "+10%",
                done = checklist.photoAdded,
                onClick = onEditPhoto
            )
            ChecklistTaskRow(
                label = "Share anonymous link",
                bonus = "+30%",
                done = checklist.linkShared,
                onClick = { onGoToMainTab(MainTab.PLAY) }
            )
            ChecklistTaskRow(
                label = "Reply to a message",
                bonus = "+20%",
                done = checklist.replied,
                onClick = { onGoToMainTab(MainTab.INBOX) }
            )
            ChecklistTaskRow(
                label = "Add link to your Instagram bio",
                bonus = "+10%",
                done = checklist.instaBioAdded,
                onClick = onCopyBioLink
            )
            ChecklistTaskRow(
                label = "Share Confessions game",
                bonus = "+20%",
                done = checklist.confessionShared,
                onClick = onPlayConfessions
            )

            // Real Interactive About Me Sections (matching uploaded Profile screenshots)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "About me",
                    fontFamily = PixelFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
                Text(
                    text = "${bio.filledCount} answers",
                    fontFamily = BodyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = PovColors.Lilac
                )
            }

            ProfileSectionCard(
                icon = Icons.Rounded.Cake,
                field = BioSectionField.BIRTHDAY,
                value = bio.birthday,
                onClick = { onEditBioSection(BioSectionField.BIRTHDAY) }
            )
            ProfileSectionCard(
                icon = Icons.Rounded.School,
                field = BioSectionField.SCHOOL,
                value = bio.school,
                onClick = { onEditBioSection(BioSectionField.SCHOOL) }
            )
            ProfileSectionCard(
                icon = Icons.Rounded.Whatshot,
                field = BioSectionField.PASSIONS,
                value = bio.passions,
                onClick = { onEditBioSection(BioSectionField.PASSIONS) }
            )
            ProfileSectionCard(
                icon = Icons.Rounded.Star,
                field = BioSectionField.PERSONAL_LIFE,
                value = bio.personalLife,
                onClick = { onEditBioSection(BioSectionField.PERSONAL_LIFE) }
            )
            ProfileSectionCard(
                icon = Icons.Rounded.Flag,
                field = BioSectionField.RED_FLAGS,
                value = bio.redFlags,
                onClick = { onEditBioSection(BioSectionField.RED_FLAGS) }
            )
            ProfileSectionCard(
                icon = Icons.Rounded.Flag,
                field = BioSectionField.GREEN_FLAGS,
                value = bio.greenFlags,
                onClick = { onEditBioSection(BioSectionField.GREEN_FLAGS) }
            )
            ProfileSectionCard(
                icon = Icons.Rounded.Favorite,
                field = BioSectionField.LOVE_LANGUAGE,
                value = bio.loveLanguage,
                onClick = { onEditBioSection(BioSectionField.LOVE_LANGUAGE) }
            )
            ProfileSectionCard(
                icon = Icons.Rounded.Star,
                field = BioSectionField.STAR_SIGN,
                value = bio.starSign,
                onClick = { onEditBioSection(BioSectionField.STAR_SIGN) }
            )
            ProfileSectionCard(
                icon = Icons.Rounded.Link,
                field = BioSectionField.SOCIAL_LINK,
                value = bio.socialLink,
                onClick = { onEditBioSection(BioSectionField.SOCIAL_LINK) }
            )
        }
    }
}

@Composable
private fun ProfileSectionCard(
    icon: ImageVector,
    field: BioSectionField,
    value: String,
    onClick: () -> Unit
) {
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
                .size(38.dp)
                .clip(CircleShape)
                .background(field.accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = field.accent,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = field.title,
                fontFamily = BodyFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White
            )
            Text(
                text = value.ifBlank { "Tap to add" },
                fontFamily = BodyFont,
                fontSize = 13.sp,
                color = if (value.isBlank()) PovColors.Mute.copy(alpha = 0.7f) else PovColors.Lilac,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = PovColors.Mute,
            modifier = Modifier.size(20.dp)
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
