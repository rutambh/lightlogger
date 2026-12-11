package com.plant.lightlogger.ui.screens.logging

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.plant.lightlogger.domain.model.Spot
import com.plant.lightlogger.ui.components.AppBodyText
import com.plant.lightlogger.ui.components.AppLabelText
import com.plant.lightlogger.ui.components.AppPillButton
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.LocalMeadowTypography

data class SessionConfig(
    val spot: Spot?,
    val durationMinutes: Int, // 0 = manual stop, -1 = 30s quick check
    val intervalSeconds: Int,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SessionSetupSheet(
    spot: Spot?,
    onDismiss: () -> Unit,
    onBeginSession: (SessionConfig) -> Unit,
) {
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    var durationMinutes by remember { mutableIntStateOf(60) }
    var intervalSeconds by remember { mutableIntStateOf(60) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = meadow.card,
        contentColor = meadow.inkPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = meadow.inkMuted.copy(alpha = 0.5f)) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = spot?.let { "Log light: ${it.name}" } ?: "Quick 30s spot check",
                style = type.screenTitle,
                color = meadow.inkPrimary,
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = meadow.pill,
                contentColor = meadow.inkPrimary,
            ) {
                AppBodyText(
                    text = "Place your phone screen-up with the top sensor unobstructed. Plug in a charger for multi-hour sessions.",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = meadow.inkPrimary,
                )
            }

            if (spot != null) {
                AppLabelText("DURATION", color = meadow.inkSecondary, style = type.overline)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        -1 to "30s Quick",
                        60 to "1 Hour",
                        240 to "4 Hours",
                        720 to "12 Hours",
                        0 to "Manual Stop",
                    ).forEach { (mins, label) ->
                        PillChip(
                            label = label,
                            selected = durationMinutes == mins,
                            onClick = { durationMinutes = mins },
                        )
                    }
                }

                if (durationMinutes != -1) {
                    AppLabelText("SAMPLING INTERVAL", color = meadow.inkSecondary, style = type.overline)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            30 to "30 sec",
                            60 to "1 min",
                            300 to "5 min",
                        ).forEach { (secs, label) ->
                            PillChip(
                                label = label,
                                selected = intervalSeconds == secs,
                                onClick = { intervalSeconds = secs },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            AppPillButton(
                text = "Begin Session",
                onClick = {
                    val finalDur = if (spot == null) -1 else durationMinutes
                    val finalInt = if (finalDur == -1) 5 else intervalSeconds
                    onBeginSession(SessionConfig(spot, finalDur, finalInt))
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val meadow = LocalMeadowColors.current
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            AppLabelText(
                text = label,
                color = if (selected) meadow.onCtaTonal else meadow.inkSecondary,
            )
        },
        modifier = Modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(999.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = meadow.pillNeutral,
            labelColor = meadow.inkSecondary,
            selectedContainerColor = meadow.ctaTonal,
            selectedLabelColor = meadow.onCtaTonal,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = meadow.borderCard,
            selectedBorderColor = meadow.badgeMeadowBorder,
        ),
    )
}
