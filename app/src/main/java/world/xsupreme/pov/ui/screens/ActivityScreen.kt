package world.xsupreme.pov.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import world.xsupreme.pov.theme.BodyFont
import world.xsupreme.pov.theme.PixelFont
import world.xsupreme.pov.theme.PovColors
import world.xsupreme.pov.ui.components.CircleIconButton
import world.xsupreme.pov.ui.components.glassPanel

@Composable
fun ActivityScreen(
    totalQuestions: Int,
    unreadCount: Int,
    repliedCount: Int,
    blockedCount: Int,
    profileStrength: Int,
    onBack: () -> Unit,
    onOpenInbox: () -> Unit,
    onOpenBlocked: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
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
                text = "Activity",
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "live overview",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = PovColors.Mute,
                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
            )

            ActivityStatRow(
                icon = Icons.Rounded.ChatBubbleOutline,
                tintBg = Color(0xFF3DDC97),
                label = "$totalQuestions questions received",
                onClick = onOpenInbox
            )
            ActivityStatRow(
                icon = Icons.Rounded.MarkEmailUnread,
                tintBg = Color(0xFFFF3D6E),
                label = "$unreadCount unread messages",
                onClick = onOpenInbox
            )
            ActivityStatRow(
                icon = Icons.Rounded.CheckCircleOutline,
                tintBg = Color(0xFF1A8BE0),
                label = "$repliedCount replies shared",
                onClick = onOpenInbox
            )
            ActivityStatRow(
                icon = Icons.Rounded.Block,
                tintBg = Color(0xFFF59E0B),
                label = "$blockedCount blocked senders",
                onClick = onOpenBlocked
            )
            ActivityStatRow(
                icon = Icons.Rounded.PersonOutline,
                tintBg = Color(0xFF7C3AED),
                label = "$profileStrength% profile strength",
                onClick = onOpenProfile
            )
        }
    }
}

@Composable
private fun ActivityStatRow(
    icon: ImageVector,
    tintBg: Color,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassPanel(shape = RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(tintBg.copy(alpha = 0.24f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tintBg,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Text(
            text = label,
            fontFamily = BodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = PovColors.Mute
        )
    }
}
