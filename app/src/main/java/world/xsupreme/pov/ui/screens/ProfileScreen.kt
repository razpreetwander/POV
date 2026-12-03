package world.xsupreme.pov.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.Cloud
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import world.xsupreme.pov.model.BioDetails
import world.xsupreme.pov.model.MainTab
import world.xsupreme.pov.model.UserProfile
import world.xsupreme.pov.theme.BodyFont
import world.xsupreme.pov.theme.PixelFont
import world.xsupreme.pov.ui.components.AvatarView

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

private val DeepIndigo = Color(0xFF1D1B4D)
private val LinkInk = Color(0xFF2A2CB0)
private val MutedSlate = Color(0xFF6C6E9A)
private val BorderLight = Color(0xFFE3E7F0)
private val YellowBadge = Color(0xFFFFE600)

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
    val xpProgress = if (levelIndex >= LevelTitles.lastIndex) 1f else ((xpPoints % 3) / 3f).coerceIn(0.14f, 1f)
    val animatedXp by animateFloatAsState(targetValue = xpProgress, animationSpec = tween(500), label = "xp_bar")

    val bobTransition = rememberInfiniteTransition(label = "profile_bob")
    val bobOffset by bobTransition.animateFloat(
        initialValue = 0f,
        targetValue = -7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob_y"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // ===== .ph-head: Blue-to-Sky Gradient Header =====
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF2B2DA6),
                            Color(0xFF4468E0),
                            Color(0xFF5AA4FF)
                        )
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(top = 14.dp, bottom = 52.dp)
        ) {
            // Floating decorative stickers (.hs1..hs4)
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = Color(0xFFFFD25E).copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 12.dp, top = 84.dp)
                    .offset(y = bobOffset.dp)
                    .size(34.dp)
                    .rotate(-12f)
            )
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = Color(0xFFFF7AA8).copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 10.dp, top = 72.dp)
                    .offset(y = (-bobOffset * 0.8f).dp)
                    .size(36.dp)
                    .rotate(14f)
            )
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 34.dp, top = 192.dp)
                    .offset(y = (-bobOffset * 0.6f).dp)
                    .size(28.dp)
            )
            Icon(
                imageVector = Icons.Rounded.Cloud,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.68f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 26.dp, top = 196.dp)
                    .offset(y = bobOffset.dp)
                    .size(32.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // .ph-bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderGlassButton(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Back",
                        onClick = onBack
                    )
                    Text(
                        text = "Profile",
                        fontFamily = PixelFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = Color.White
                    )
                    HeaderGlassButton(
                        icon = Icons.Rounded.Edit,
                        contentDescription = "Edit profile",
                        onClick = { onEditBioSection(BioSectionField.BASICS) }
                    )
                }

                Spacer(Modifier.height(22.dp))

                // .ava with conic rainbow ring + camera edit button
                Box(
                    modifier = Modifier.size(132.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(132.dp)
                            .shadow(12.dp, CircleShape, ambientColor = DeepIndigo, spotColor = DeepIndigo)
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
                            .padding(5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF9FB0FF))
                            .clickable(onClick = onEditPhoto),
                        contentAlignment = Alignment.Center
                    ) {
                        AvatarView(
                            username = profile.username,
                            colorIndex = profile.avatarColorIndex,
                            imagePath = profile.avatarImagePath,
                            size = 122.dp,
                            borderWidth = 0.dp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1A8BE0))
                            .border(3.5.dp, DeepIndigo, CircleShape)
                            .clickable(onClick = onEditPhoto),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Change profile photo",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (bio.displayName.isNotBlank()) {
                    Text(
                        text = bio.displayName,
                        fontFamily = BodyFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Spacer(Modifier.height(2.dp))
                }

                Text(
                    text = "@${profile.username}",
                    fontFamily = PixelFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 29.sp,
                    color = Color.White
                )

                if (bio.bio.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = bio.bio,
                        fontFamily = BodyFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                // .lvl blue pill + XP bar
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier
                            .shadow(4.dp, RoundedCornerShape(99.dp))
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color(0xFFE0F4FF))
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFF1A8BE0),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "LV $levelNum • ${LevelTitles[levelIndex].uppercase()}",
                            fontFamily = PixelFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = DeepIndigo
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(154.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.28f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedXp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color(0xFF9FD0FF))
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // .hbtns: share, N answers, activity (all single-line)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderActionPill(
                        label = "share",
                        icon = Icons.Rounded.Share,
                        onClick = onShareProfile
                    )
                    Row(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .border(2.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(26.dp))
                            .clickable { onGoToMainTab(MainTab.INBOX) }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color(0xFF1A8BE0))
                                .padding(horizontal = 8.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "$repliedCount",
                                fontFamily = BodyFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Text(
                            text = "answers",
                            fontFamily = BodyFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    HeaderActionPill(
                        label = "activity",
                        icon = null,
                        onClick = onOpenActivity
                    )
                }
            }
        }

        // ===== .psheet: Overlapping White Sheet =====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-26).dp)
                .clip(RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp))
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 22.dp)
        ) {
            // .comp Profile Completion Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFECE9FF), Color(0xFFE1F1FF))
                        )
                    )
                    .border(2.dp, Color(0xFFD3DCFF), RoundedCornerShape(24.dp))
                    .clickable { onEditBioSection(BioSectionField.BASICS) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (targetPercent >= 100) "profile complete! ($animatedPercent%)" else "complete your profile · $animatedPercent%",
                        fontFamily = BodyFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = DeepIndigo
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color(0xFFE6E9F5))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedBarFraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(99.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF3B3DB4), Color(0xFF5AA4FF))
                                    )
                                )
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .shadow(4.dp, RoundedCornerShape(30.dp))
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color(0xFF3B3DB4))
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "EDIT",
                        fontFamily = PixelFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }

            // Checklist rows (.srow) — disappear once completed!
            if (!checklist.photoAdded || !checklist.linkShared || !(checklist.replied && checklist.confessionShared) || !checklist.instaBioAdded) {
                Spacer(Modifier.height(14.dp))
                if (!checklist.photoAdded) {
                    SheetChecklistRow(
                        tileColor = Color(0xFFE8EDFF),
                        iconTint = Color(0xFF3B3DB4),
                        icon = Icons.Rounded.CameraAlt,
                        label = "Add your profile photo",
                        done = false,
                        onClick = onEditPhoto
                    )
                }
                if (!checklist.linkShared) {
                    SheetChecklistRow(
                        tileColor = Color(0xFFE0F4FF),
                        iconTint = Color(0xFF1A8BE0),
                        icon = Icons.Rounded.Share,
                        label = "Share your POV link to your story",
                        done = false,
                        onClick = onShareProfile
                    )
                }
                if (!(checklist.replied && checklist.confessionShared)) {
                    SheetChecklistRow(
                        tileColor = Color(0xFFFFE8F3),
                        iconTint = Color(0xFFFF69B4),
                        icon = Icons.Rounded.Whatshot,
                        label = "Play Confessions & reply to 1 question",
                        done = false,
                        onClick = onPlayConfessions
                    )
                }
                if (!checklist.instaBioAdded) {
                    SheetChecklistRow(
                        tileColor = Color(0xFFFFF4D9),
                        iconTint = Color(0xFFE59D00),
                        icon = Icons.Rounded.Link,
                        label = "Copy POV link for your bio",
                        done = false,
                        onClick = onCopyBioLink
                    )
                }
            }

            // ===== All 12 Pastel .vc Section Cards =====
            Spacer(Modifier.height(14.dp))
            Text(
                text = "about me",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = LinkInk,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Text(
                text = "Tap any card to edit & customize your profile",
                fontFamily = BodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MutedSlate,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // 1. basics
            ColoredVcCard(
                field = BioSectionField.BASICS,
                tiltDeg = 10f,
                onClick = { onEditBioSection(BioSectionField.BASICS) }
            ) {
                val hasBasics = bio.displayName.isNotBlank() || bio.birthday.isNotBlank() || bio.gender.isNotBlank() || bio.city.isNotBlank() || bio.bio.isNotBlank()
                if (!hasBasics) {
                    VcEmpty("Add your name, birthday, city & bio")
                } else {
                    if (bio.displayName.isNotBlank()) VcField("display name", bio.displayName)
                    if (bio.birthday.isNotBlank()) VcField("birthday", bio.birthday)
                    if (bio.gender.isNotBlank()) VcField("gender", bio.gender)
                    if (bio.city.isNotBlank()) VcField("city", bio.city)
                    if (bio.bio.isNotBlank()) VcField("bio", bio.bio)
                }
            }

            // 2. passions
            ColoredVcCard(
                field = BioSectionField.PASSIONS,
                tiltDeg = -8f,
                onClick = { onEditBioSection(BioSectionField.PASSIONS) }
            ) {
                if (bio.passions.isEmpty()) VcEmpty("Pick what you are into")
                else VcChips(bio.passions, BioSectionField.PASSIONS.accent)
            }

            // 3. personal life
            ColoredVcCard(
                field = BioSectionField.PERSONAL_LIFE,
                tiltDeg = 10f,
                onClick = { onEditBioSection(BioSectionField.PERSONAL_LIFE) }
            ) {
                val hasLife = bio.relationshipStatus.isNotBlank() || bio.hometown.isNotBlank() || bio.languages.isNotBlank() || bio.pets.isNotBlank() || bio.aboutLife.isNotBlank()
                if (!hasLife) {
                    VcEmpty("Relationship status, hometown, languages & pets")
                } else {
                    if (bio.relationshipStatus.isNotBlank()) VcField("status", bio.relationshipStatus)
                    if (bio.hometown.isNotBlank()) VcField("hometown", bio.hometown)
                    if (bio.languages.isNotBlank()) VcField("languages", bio.languages)
                    if (bio.pets.isNotBlank()) VcField("pets", bio.pets)
                    if (bio.aboutLife.isNotBlank()) VcField("about my life", bio.aboutLife)
                }
            }

            // 4. tv & movies
            ColoredVcCard(
                field = BioSectionField.TV_MOVIES,
                tiltDeg = -8f,
                onClick = { onEditBioSection(BioSectionField.TV_MOVIES) }
            ) {
                if (bio.favShows.isEmpty() && bio.favMovies.isEmpty()) {
                    VcEmpty("Add your favorite shows & movies")
                } else {
                    if (bio.favShows.isNotEmpty()) {
                        VcLabel("favorite shows", BioSectionField.TV_MOVIES.accent)
                        VcChips(bio.favShows, BioSectionField.TV_MOVIES.accent)
                    }
                    if (bio.favMovies.isNotEmpty()) {
                        if (bio.favShows.isNotEmpty()) Spacer(Modifier.height(8.dp))
                        VcLabel("favorite movies", BioSectionField.TV_MOVIES.accent)
                        VcChips(bio.favMovies, BioSectionField.TV_MOVIES.accent)
                    }
                }
            }

            // 5. red flags
            ColoredVcCard(
                field = BioSectionField.RED_FLAGS,
                tiltDeg = 10f,
                onClick = { onEditBioSection(BioSectionField.RED_FLAGS) }
            ) {
                if (bio.redFlags.isEmpty()) VcEmpty("Add your red flags")
                else VcChips(bio.redFlags, BioSectionField.RED_FLAGS.accent)
            }

            // 6. green flags
            ColoredVcCard(
                field = BioSectionField.GREEN_FLAGS,
                tiltDeg = -8f,
                onClick = { onEditBioSection(BioSectionField.GREEN_FLAGS) }
            ) {
                if (bio.greenFlags.isEmpty()) VcEmpty("Add your green flags")
                else VcChips(bio.greenFlags, BioSectionField.GREEN_FLAGS.accent)
            }

            // 7. favorite spots
            ColoredVcCard(
                field = BioSectionField.FAVORITE_SPOTS,
                tiltDeg = 10f,
                onClick = { onEditBioSection(BioSectionField.FAVORITE_SPOTS) }
            ) {
                if (bio.favoriteSpots.isEmpty()) VcEmpty("Add places you love")
                else VcChips(bio.favoriteSpots, BioSectionField.FAVORITE_SPOTS.accent)
            }

            // 8. standards
            ColoredVcCard(
                field = BioSectionField.STANDARDS,
                tiltDeg = -8f,
                onClick = { onEditBioSection(BioSectionField.STANDARDS) }
            ) {
                if (bio.standards.isEmpty()) VcEmpty("What you look for")
                else VcChips(bio.standards, BioSectionField.STANDARDS.accent)
            }

            // 9. love language
            ColoredVcCard(
                field = BioSectionField.LOVE_LANGUAGE,
                tiltDeg = 10f,
                onClick = { onEditBioSection(BioSectionField.LOVE_LANGUAGE) }
            ) {
                if (bio.loveLanguage.isBlank() && bio.loveNote.isBlank()) {
                    VcEmpty("Choose your love language")
                } else {
                    if (bio.loveLanguage.isNotBlank()) VcField("primary", bio.loveLanguage)
                    if (bio.loveNote.isNotBlank()) VcField("note", bio.loveNote)
                }
            }

            // 10. star signs
            ColoredVcCard(
                field = BioSectionField.STAR_SIGNS,
                tiltDeg = -8f,
                onClick = { onEditBioSection(BioSectionField.STAR_SIGNS) }
            ) {
                if (bio.sunSign.isBlank() && bio.moonSign.isBlank() && bio.risingSign.isBlank()) {
                    VcEmpty("Sun, moon & rising signs")
                } else {
                    if (bio.sunSign.isNotBlank()) VcField("sun sign", bio.sunSign)
                    if (bio.moonSign.isNotBlank()) VcField("moon sign", bio.moonSign)
                    if (bio.risingSign.isNotBlank()) VcField("rising sign", bio.risingSign)
                }
            }

            // 11. links
            ColoredVcCard(
                field = BioSectionField.LINKS,
                tiltDeg = 10f,
                onClick = { onEditBioSection(BioSectionField.LINKS) }
            ) {
                val socials = listOfNotNull(
                    bio.instagram.takeIf { it.isNotBlank() }?.let { "Instagram: @$it" },
                    bio.snapchat.takeIf { it.isNotBlank() }?.let { "Snapchat: @$it" },
                    bio.xHandle.takeIf { it.isNotBlank() }?.let { "X: @$it" },
                    bio.youtube.takeIf { it.isNotBlank() }?.let { "YouTube: @$it" },
                    bio.tiktok.takeIf { it.isNotBlank() }?.let { "TikTok: @$it" },
                    bio.website.takeIf { it.isNotBlank() }
                )
                if (socials.isEmpty()) VcEmpty("Add Instagram, Snapchat, X, YouTube or website")
                else VcChips(socials, BioSectionField.LINKS.accent)
            }

            // 12. school history
            ColoredVcCard(
                field = BioSectionField.SCHOOLS,
                tiltDeg = -8f,
                onClick = { onEditBioSection(BioSectionField.SCHOOLS) }
            ) {
                if (bio.schools.isEmpty()) VcEmpty("Add your schools or college")
                else VcChips(bio.schools, BioSectionField.SCHOOLS.accent)
            }

            // ===== .tiles: your stats 2x2 grid =====
            Spacer(Modifier.height(26.dp))
            Text(
                text = "your stats",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = LinkInk,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatPastelTile(
                    value = "$repliedCount",
                    label = "Replies sent",
                    bgColor = Color(0xFFE8EAFF),
                    icon = Icons.Rounded.Star,
                    iconTint = Color(0xFF5B6BE8),
                    tiltDeg = 10f,
                    modifier = Modifier.weight(1f)
                )
                StatPastelTile(
                    value = "${bio.filledSectionsCount}/12",
                    label = "Profile cards",
                    bgColor = Color(0xFFE0F4FF),
                    icon = Icons.Rounded.Verified,
                    iconTint = Color(0xFF1A8BE0),
                    tiltDeg = -10f,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatPastelTile(
                    value = "$unreadCount",
                    label = "Unread messages",
                    bgColor = Color(0xFFFFE8F3),
                    icon = Icons.Rounded.Favorite,
                    iconTint = Color(0xFFFF69B4),
                    tiltDeg = 10f,
                    modifier = Modifier.weight(1f)
                )
                StatPastelTile(
                    value = "$animatedPercent%",
                    label = "Profile strength",
                    bgColor = Color(0xFFFFF4D9),
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = Color(0xFFE59D00),
                    tiltDeg = -10f,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(26.dp))
            Text(
                text = "POV VERSION 1.0.0.0",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.4.sp,
                color = MutedSlate.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            )
        }
    }
}

@Composable
private fun HeaderGlassButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.2f))
            .border(2.dp, Color.White.copy(alpha = 0.42f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun HeaderActionPill(
    label: String,
    icon: ImageVector?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White.copy(alpha = 0.2f))
            .border(2.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            fontFamily = BodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = Color.White,
            maxLines = 1,
            softWrap = false
        )
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SheetChecklistRow(
    tileColor: Color,
    iconTint: Color,
    icon: ImageVector,
    label: String,
    done: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .border(2.dp, BorderLight, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(74.dp)
                .height(68.dp)
                .background(if (done) Color(0xFFDCF7E6) else tileColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (done) Icons.Rounded.Check else icon,
                contentDescription = null,
                tint = if (done) Color(0xFF0B7A3E) else iconTint,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = label,
            fontFamily = BodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = if (done) MutedSlate else DeepIndigo,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFFB8C6DC),
            modifier = Modifier.padding(end = 12.dp)
        )
    }
}

@Composable
private fun ColoredVcCard(
    field: BioSectionField,
    tiltDeg: Float,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val accent = field.accent
    val topBg = lerp(accent, Color.White, 0.78f)
    val botBg = lerp(accent, Color.White, 0.93f)
    val borderCol = lerp(accent, Color.White, 0.66f)
    val titleCol = lerp(accent, Color.Black, 0.16f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(topBg, botBg)))
            .border(2.dp, borderCol, RoundedCornerShape(30.dp))
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Icon(
            imageVector = field.icon,
            contentDescription = null,
            tint = accent.copy(alpha = 0.24f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(56.dp)
                .rotate(tiltDeg)
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = field.title,
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = titleCol,
                modifier = Modifier.padding(end = 62.dp)
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun VcLabel(label: String, accent: Color) {
    Text(
        text = label.uppercase(),
        fontFamily = BodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.9.sp,
        color = lerp(accent, Color(0xFF4A4C7A), 0.4f)
    )
}

@Composable
private fun VcField(label: String, value: String) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(
            text = label.uppercase(),
            fontFamily = BodyFont,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.8.sp,
            color = Color(0xFF7A7CAB)
        )
        Text(
            text = value,
            fontFamily = BodyFont,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = DeepIndigo
        )
    }
}

@Composable
private fun VcEmpty(text: String) {
    Text(
        text = text,
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = Color(0xFF7A7CAB)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VcChips(items: List<String>, accent: Color) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            Box(
                modifier = Modifier
                    .shadow(2.dp, RoundedCornerShape(99.dp))
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.White)
                    .border(2.dp, accent, RoundedCornerShape(99.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = item,
                    fontFamily = BodyFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun StatPastelTile(
    value: String,
    label: String,
    bgColor: Color,
    icon: ImageVector,
    iconTint: Color,
    tiltDeg: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(124.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(bgColor)
            .border(1.5.dp, Color.Black.copy(alpha = 0.05f), RoundedCornerShape(26.dp))
            .padding(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint.copy(alpha = 0.35f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(46.dp)
                .rotate(tiltDeg)
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Text(
                text = value,
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 36.sp,
                color = DeepIndigo
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                fontFamily = BodyFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = Color(0xFF3A3B6B)
            )
        }
    }
}
