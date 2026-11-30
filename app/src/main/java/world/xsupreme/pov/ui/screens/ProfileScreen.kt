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
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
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

@Composable
fun ProfileScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onEditPhoto: () -> Unit,
    onGoToMainTab: (MainTab) -> Unit,
    onCopyBioLink: () -> Unit,
    onPlayConfessions: () -> Unit
) {
    val checklist = profile.checklist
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
            Spacer(Modifier.size(40.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AvatarView(
                username = profile.username,
                colorIndex = profile.avatarColorIndex,
                imagePath = profile.avatarImagePath,
                emoji = profile.avatarEmoji,
                size = 104.dp,
                borderWidth = 3.dp,
                borderColor = Color.White.copy(alpha = 0.25f),
                letterSize = 44.sp,
                onClick = onEditPhoto
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "@${profile.username}",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Color.White
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Level up your profile to get more messages",
                fontFamily = BodyFont,
                fontSize = 13.sp,
                color = PovColors.Mute
            )

            Spacer(Modifier.height(18.dp))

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

            Spacer(Modifier.height(14.dp))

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
        }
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
