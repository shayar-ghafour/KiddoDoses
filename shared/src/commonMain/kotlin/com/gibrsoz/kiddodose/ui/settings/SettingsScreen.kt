package com.gibrsoz.kiddodose.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.gibrsoz.kiddodose.data.UpdateOutcome
import com.gibrsoz.kiddodose.data.UpdateStatus
import com.gibrsoz.kiddodose.data.platformNowMillis
import com.gibrsoz.kiddodose.data.relativeTimeLabel
import com.gibrsoz.kiddodose.viewmodel.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settingsViewModel: SettingsViewModel = koinViewModel()
    val themeMode by settingsViewModel.themeMode.collectAsState()
    val notificationsEnabled by settingsViewModel.notificationsEnabled.collectAsState()
    val datasetInfo by settingsViewModel.datasetInfo.collectAsState()
    val updateStatus by settingsViewModel.updateStatus.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            SectionLabel("Theme")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ThemeOptions.forEachIndexed { index, (value, label) ->
                    SegmentedButton(
                        selected = themeMode == value,
                        onClick = { settingsViewModel.setThemeMode(value) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = ThemeOptions.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            activeBorderColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(label)
                    }
                }
            }

            SectionLabel("Notifications")
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Notifications", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "App update alerts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = settingsViewModel::setNotificationsEnabled
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            DatasetSection(settingsViewModel = settingsViewModel)

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            SectionLabel("About")
            Text("KiddoDose v1.0.2", style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "A fast pediatric dosing reference for doctors, residents " +
                    "and nurses working on the ward.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SectionLabel("Open Source")
            Text(
                text = "This app is open source.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ContactLink(
                label = "GitHub",
                value = "github.com/shayar-ghafour/KiddoDoses",
                url = "https://github.com/shayar-ghafour/KiddoDoses"
            )

            SectionLabel("Contact")
            ContactLink(label = "Email", value = "me@shayar.dev", url = "mailto:me@shayar.dev")
            ContactLink(
                label = "LinkedIn",
                value = "@shayar-ghafour",
                url = "https://www.linkedin.com/in/shayar-ghafour"
            )
            ContactLink(
                label = "Instagram",
                value = "@shayar.ghafour",
                url = "https://www.instagram.com/shayar.ghafour"
            )

            SectionLabel("Privacy")
            ContactLink(
                label = "Privacy policy",
                value = "shayar.dev/kiddodose/privacy",
                url = "https://shayar.dev/kiddodose/privacy"
            )

            SectionLabel("Open Source Licenses")
            Text(
                text = "Built with Kotlin, Compose Multiplatform, Material 3, Koin, " +
                    "JetBrains Navigation3, DataStore, and Ktor.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SectionLabel("Disclaimer")
            Text(
                text = "For qualified healthcare professionals. Not a substitute for " +
                    "clinical judgement or your local protocol.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DatasetSection(settingsViewModel: SettingsViewModel) {
    val info by settingsViewModel.datasetInfo.collectAsState()
    val status by settingsViewModel.updateStatus.collectAsState()
    val nowMs = remember { platformNowMillis() }

    SectionLabel("Dataset")
    val current = info
    if (current == null) {
        Text(
            text = "Loading dataset…",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        val age = if (current.updatedAtMs == null) "bundled"
        else "updated ${relativeTimeLabel(nowMs, current.updatedAtMs)}"
        Text(
            text = "Dataset v${current.version} · ${current.drugCount} drugs · $age",
            style = MaterialTheme.typography.bodyLarge
        )
        if (current.changelog.isNotBlank()) {
            Text(
                text = current.changelog,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    when (val s = status) {
        UpdateStatus.Idle -> Unit
        UpdateStatus.Checking -> Text(
            text = "Checking for updates…",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        is UpdateStatus.Finished -> Text(
            text = when (val o = s.outcome) {
                UpdateOutcome.NotConfigured -> "Remote updates are not configured yet."
                UpdateOutcome.UpToDate -> "Up to date."
                is UpdateOutcome.Updated -> "Updated to v${o.version} · ${o.drugCount} drugs."
                is UpdateOutcome.Ignored -> "Update ignored: ${o.reason}"
                is UpdateOutcome.Rejected -> "Update rejected: ${o.reason}"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(onClick = { settingsViewModel.checkForUpdates() }) {
            Text("Check for updates")
        }
        TextButton(
            onClick = { settingsViewModel.revertToBundled() },
            enabled = info?.isCached == true
        ) {
            Text("Revert to bundled")
        }
    }
}

private val ThemeOptions = listOf(
    "system" to "System",
    "light" to "Light",
    "dark" to "Dark"
)

@Composable
private fun ContactLink(label: String, value: String, url: String) {
    val uriHandler = LocalUriHandler.current
    Text(
        text = "$label · $value",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier
            .padding(vertical = 2.dp)
            .clickable { uriHandler.openUri(url) }
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
    )
}