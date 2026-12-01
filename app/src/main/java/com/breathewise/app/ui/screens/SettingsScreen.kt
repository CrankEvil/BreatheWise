package com.breathewise.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.breathewise.app.R
import com.breathewise.app.data.model.UserSettings
import com.breathewise.app.ui.components.BreatheCard
import com.breathewise.app.ui.components.ResponsiveContentContainer
import com.breathewise.app.ui.theme.BreatheWiseTheme

@Composable
fun SettingsScreen(settings: UserSettings, onSettingsChanged: (UserSettings) -> Unit, modifier: Modifier = Modifier) {
    ResponsiveContentContainer(modifier) { _ ->
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { com.breathewise.app.ui.components.ScreenIntro("Make it yours", "A calmer view.", "Appearance and privacy, in your control.") }
            item {
                BreatheCard {
                    Text(stringResource(R.string.appearance), style = MaterialTheme.typography.titleLarge)
                    SettingSwitch(
                        title = stringResource(R.string.follow_system_theme),
                        checked = settings.followSystemTheme,
                        onCheckedChange = { onSettingsChanged(settings.copy(followSystemTheme = it)) }
                    )
                    SettingSwitch(
                        title = stringResource(R.string.dark_theme),
                        checked = settings.darkTheme,
                        enabled = !settings.followSystemTheme,
                        onCheckedChange = { onSettingsChanged(settings.copy(darkTheme = it)) }
                    )
                    Text(stringResource(R.string.appearance_note), style = MaterialTheme.typography.bodySmall)
                }
            }
            item {
                BreatheCard {
                    Text(stringResource(R.string.privacy_title), style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(R.string.privacy_body), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingSwitch(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) { Text(title) }
        Switch(
            checked = checked, onCheckedChange = onCheckedChange, enabled = enabled,
            modifier = Modifier.semantics { contentDescription = title }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() = BreatheWiseTheme { SettingsScreen(UserSettings(), {}) }
