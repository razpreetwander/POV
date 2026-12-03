package world.xsupreme.pov.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
    username: String,
    blockedCount: Int,
    cachedMessagesCount: Int,
    onBack: () -> Unit,
    onSetNewAlerts: (Boolean) -> Unit,
    onOpenBlockedSenders: () -> Unit,
    onToggleOffensiveFilter: () -> Unit,
    onCopyLink: () -> Unit,
    onClearCache: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSetNewAlerts(granted)
    }

    val openAppNotificationSettings: () -> Unit = {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        runCatching { context.startActivity(intent) }
    }

    val openAppInfoSettings: () -> Unit = {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        runCatching { context.startActivity(intent) }
    }

    val openBatterySettings: () -> Unit = {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        val launched = runCatching { context.startActivity(intent) }.isSuccess
        if (!launched) openAppInfoSettings()
    }

    val handleToggleAlerts: () -> Unit = {
        val target = !settings.newMessageAlerts
        if (target && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                onSetNewAlerts(true)
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onSetNewAlerts(target)
        }
    }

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
                .padding(bottom = 28.dp)
        ) {
            SectionTitle("Notifications & Device")
            SettingToggleRow(
                title = "New message alerts",
                checked = settings.newMessageAlerts,
                onClick = handleToggleAlerts
            )
            SettingActionRow(
                title = "Keep alerts active in background",
                subtitle = "Disable battery restriction so alerts arrive when app is closed",
                onClick = openBatterySettings
            )
            SettingActionRow(
                title = "Android notification settings",
                subtitle = "Manage sound, vibration & lock screen alerts",
                onClick = openAppNotificationSettings
            )
            SettingActionRow(
                title = "Android app info",
                subtitle = "Permissions, storage & default links",
                onClick = openAppInfoSettings
            )

            SectionTitle("Safety & Privacy")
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

            SectionTitle("Account & Data")
            SettingValueRow(
                title = "Copy my POV link",
                value = "@$username",
                onClick = onCopyLink
            )
            SettingValueRow(
                title = "Clear message cache",
                value = "$cachedMessagesCount cached",
                onClick = onClearCache
            )
            SettingActionRow(
                title = "Privacy policy",
                onClick = onOpenPrivacy
            )
            SettingActionRow(
                title = "Terms of service",
                onClick = onOpenTerms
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

            Spacer(Modifier.height(22.dp))
            Text(
                text = "POV VERSION 1.0.0.0",
                fontFamily = PixelFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.4.sp,
                color = Color.White.copy(alpha = 0.34f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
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
        fontSize = 19.sp,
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
            fontSize = 14.sp,
            color = PovColors.Mute
        )
    }
}

@Composable
private fun SettingActionRow(
    title: String,
    subtitle: String? = null,
    titleColor: Color = Color.White,
    onClick: () -> Unit
) {
    Column(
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
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = BodyFont,
                fontSize = 12.sp,
                color = PovColors.Mute
            )
        }
    }
}
