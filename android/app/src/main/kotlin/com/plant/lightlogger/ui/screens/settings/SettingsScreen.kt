package com.plant.lightlogger.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.plant.lightlogger.core.EditionFlags
import com.plant.lightlogger.domain.model.ThemeMode
import com.plant.lightlogger.ui.components.AppBodyText
import com.plant.lightlogger.ui.components.AppCriticalText
import com.plant.lightlogger.ui.components.AppHeadingText
import com.plant.lightlogger.ui.components.AppLabelText
import com.plant.lightlogger.ui.components.AppPillButton
import com.plant.lightlogger.ui.components.BrandMark
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.LocalMeadowTypography

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDeleteAllData: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(24.dp)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            AppHeadingText("Settings", style = type.screenTitle)
        }

        statusMessage?.let { msg ->
            item {
                AppLabelText(msg, color = meadow.onCtaTonal)
            }
        }

        item {
            SettingsCard(title = "Edition", shape = cardShape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandMark(modifier = Modifier.size(44.dp))
                    AppBodyText(
                        text = if (EditionFlags.isPro) {
                            "Pro edition: unlimited spots, the ${EditionFlags.historyLimit} most recent logs kept in History, log comparison, and PDF report export."
                        } else {
                            "Lite edition: 1 spot and the 2 most recent logs. Upgrade to Pro for unlimited spots, ${EditionFlags.historyLimit} logs in History, comparison, and PDF report export."
                        },
                        color = meadow.inkSecondary,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (!EditionFlags.isPro) {
                    AppPillButton(
                        text = "Upgrade to Pro",
                        onClick = { EditionFlags.openProStore(context) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item {
            SettingsCard(title = "Appearance", shape = cardShape) {
                AppBodyText(
                    "Match system theme, or switch between light and dark.",
                    color = meadow.inkSecondary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = themeMode == mode
                        val icon = when (mode) {
                            ThemeMode.SYSTEM -> Icons.Filled.PhoneAndroid
                            ThemeMode.LIGHT -> Icons.Filled.LightMode
                            ThemeMode.DARK -> Icons.Filled.DarkMode
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .semantics { contentDescription = "${mode.label} theme" }
                                .selectable(
                                    selected = selected,
                                    onClick = { onThemeModeChange(mode) },
                                    role = Role.RadioButton,
                                ),
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) meadow.ctaTonal else meadow.pillNeutral,
                            border = BorderStroke(
                                1.dp,
                                if (selected) meadow.borderSubtle else meadow.borderCard,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                    tint = if (selected) meadow.onCtaTonal else meadow.inkSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SettingsCard(title = "About & Privacy", shape = cardShape) {
                AppBodyText(
                    "Light Logger runs 100% offline with zero network permissions. Sensor readings are automatically normalized against your device hardware range.",
                    color = meadow.inkSecondary,
                )
                Spacer(Modifier.height(2.dp))
                Button(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                ) {
                    Text("Delete All Data", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item {
            AppBodyText(
                "Readings are relative to your phone's ambient light sensor and are approximate; this is not a PAR/PPFD meter.",
                color = meadow.inkMuted,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        item {
            SettingsLinkCard(
                title = "Important disclaimer",
                shape = cardShape,
                onClick = onOpenDisclaimer,
            )
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = meadow.card,
            shape = RoundedCornerShape(24.dp),
            title = { AppHeadingText("Delete All Data?", style = MaterialTheme.typography.headlineSmall) },
            text = { AppCriticalText("This will permanently erase all saved spots and logged light checks.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAllData()
                        showDeleteConfirm = false
                        statusMessage = "All data deleted."
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    AppLabelText("Delete Everything")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    AppLabelText("Cancel", color = meadow.inkSecondary)
                }
            },
        )
    }
}

@Composable
private fun SettingsLinkCard(
    title: String,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val meadow = LocalMeadowColors.current
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = meadow.card,
        border = BorderStroke(1.dp, meadow.borderCard),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = meadow.inkPrimary,
                softWrap = true,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = meadow.inkMuted,
            )
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    shape: RoundedCornerShape,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val meadow = LocalMeadowColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, meadow.borderCard, shape),
        shape = shape,
        color = meadow.card,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppHeadingText(title, style = MaterialTheme.typography.headlineSmall)
            content()
        }
    }
}
