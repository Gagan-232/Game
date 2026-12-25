package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.db.PlayerSettingsEntity
import com.example.ui.components.BrassActionButton
import com.example.ui.components.ParchmentCard
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MossEmerald

@Composable
fun SettingsDialog(
    settings: PlayerSettingsEntity,
    onUpdate: ((PlayerSettingsEntity) -> PlayerSettingsEntity) -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99120B07)),
        contentAlignment = Alignment.Center
    ) {
        ParchmentCard(modifier = Modifier.widthIn(max = 400.dp)) {
            Text("SETTINGS", style = MaterialTheme.typography.headlineMedium, color = InkEspresso)
            Spacer(Modifier.height(10.dp))

            SettingToggleRow("Sound Effects", settings.sfxEnabled) { v -> onUpdate { it.copy(sfxEnabled = v) } }
            SettingToggleRow("Ambient Audio", settings.musicEnabled) { v -> onUpdate { it.copy(musicEnabled = v) } }
            SettingToggleRow("Haptic Feedback", settings.hapticsEnabled) { v -> onUpdate { it.copy(hapticsEnabled = v) } }
            SettingToggleRow("Damage Numbers", settings.showDamageNumbers) { v -> onUpdate { it.copy(showDamageNumbers = v) } }

            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BrassActionButton("RESET", onResetProgress, accentColor = CrimsonBanner, modifier = Modifier.weight(1f), testTag = "settings_reset_button")
                BrassActionButton("CLOSE", onDismiss, accentColor = MossEmerald, modifier = Modifier.weight(1f), testTag = "settings_close_button")
            }
        }
    }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = InkEspresso)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = BrassGold, checkedTrackColor = MossEmerald)
        )
    }
}
