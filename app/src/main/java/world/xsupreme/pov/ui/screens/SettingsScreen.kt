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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import world.xsupreme.pov.model.AppSettings
import world.xsupreme.pov.theme.BodyFont
import world.xsupreme.pov.theme.PixelFont
import world.xsupreme.pov.theme.PovColors
import world.xsupreme.pov.ui.components.CircleIconButton
import world.xsupreme.pov.ui.components.PovToggleSwitch
import world.xsupreme.pov.ui.components.glassPanel

@Composable
fun SettingsScreen(
    settings: AppSettings,
    blockedCount: Int,
    isPro: Boolean,
    onBack: () -> Unit,
    onToggleNewAlerts: () -> Unit,
    onToggleProductUpdates: () -> Unit,
    onOpenBlockedSenders: () -> Unit,
    onToggleOffensiveFilter: () -> Unit,
    onOpenPro: () -> Unit,
    onSendTestMessage: () -> Unit,
    onOpenLegal: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Top Header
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
                text = "Settings",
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
                .padding(bottom = 32.dp)
        ) {
            // PRO Highlight Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(PovColors.Indigo, PovColors.Hot)))
                    .clickable(onClick = onOpenPro)
                    .padding(horizontal = 18.dp, vertical = 15.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isPro) "POV PRO Active ✓" else "POV PRO",
                        fontFamily = PixelFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Unlock sender hints & exclusive games",
                        fontFamily = BodyFont,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            SectionTitle("Notifications")
            SettingToggleRow(
                title = "New message alerts",
                checked = settings.newMessageAlerts,
                onClick = onToggleNewAlerts
            )
            SettingToggleRow(
                title = "Product updates",
                checked = settings.productUpdates,
                onClick = onToggleProductUpdates
            )

            SectionTitle("Safety")
            SettingValueRow(
                title = "Blocked senders",
                value = blockedCount.toString(),
                onClick = onOpenBlockedSenders
            )
            SettingToggleRow(
                title = "Filter offensive words",
                checked = settings.filterOffensiveWords,
                onClick = onToggleOffensiveFilter
            )

            SectionTitle("Account")
            SettingActionRow(
                title = "Send a test message",
                onClick = onSendTestMessage
            )
            SettingActionRow(
                title = "Privacy policy",
                onClick = onOpenLegal
            )
            SettingActionRow(
                title = "Terms of service",
                onClick = onOpenLegal
            )
            SettingActionRow(
                title = "Log out and reset",
                titleColor = PovColors.HotSoft,
                onClick = onLogout
            )
            SettingActionRow(
                title = "Delete account",
                titleColor = PovColors.HotSoft,
                onClick = onDeleteAccount
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontFamily = PixelFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = Color.White,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 10.dp)
    )
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .glassPanel(shape = RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = BodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = Color.White
        )
        PovToggleSwitch(checked = checked, onCheckedChange = onClick)
    }
}

@Composable
private fun SettingValueRow(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .glassPanel(shape = RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = BodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = Color.White
        )
        Text(
            text = value,
            fontFamily = BodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = PovColors.Mute
        )
    }
}

@Composable
private fun SettingActionRow(
    title: String,
    titleColor: Color = Color.White,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .glassPanel(shape = RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(
            text = title,
            fontFamily = BodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = titleColor
        )
    }
}
