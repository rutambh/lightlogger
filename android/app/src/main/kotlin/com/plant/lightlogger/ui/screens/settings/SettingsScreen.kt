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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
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
import androidx.compose.ui.unit.dp
import com.plant.lightlogger.core.EditionFlags
import com.plant.lightlogger.ui.components.AppBodyText
import com.plant.lightlogger.ui.components.AppCriticalText
import com.plant.lightlogger.ui.components.AppHeadingText
import com.plant.lightlogger.ui.components.AppLabelText
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.LocalMeadowTypography

@Composable
fun SettingsScreen(
    onDeleteAllData: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                AppBodyText(
                    text = if (EditionFlags.isPro) {
                        "Pro edition: unlimited spots, the ${EditionFlags.historyLimit} most recent logs kept in History, and CSV export."
                    } else {
                        "Lite edition: 1 spot and the 2 most recent logs. Upgrade to Pro for unlimited spots, ${EditionFlags.historyLimit} logs in History, and CSV export."
                    },
                    color = meadow.inkSecondary,
                )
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
