package com.plant.lightlogger.ui.screens.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.plant.lightlogger.ui.components.AppBodyText
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.LocalMeadowTypography

private data class DisclaimerSection(
    val heading: String,
    val body: String,
)

private val disclaimerSections = listOf(
    DisclaimerSection(
        heading = "1. Not Medical Advice",
        body = "This app is for general information, convenience and personal organization only. It is not a medical device and does not diagnose, treat, cure, monitor or prevent any disease or health condition. Nothing in this app, including reminders, readings, tools, calculators, charts or text, is a substitute for professional medical advice, diagnosis or treatment. Always consult a qualified doctor, pharmacist or healthcare professional about your health and medicines. Never ignore, delay or change medical advice or treatment because of anything in this app.",
    ),
    DisclaimerSection(
        heading = "2. Emergencies",
        body = "This app is not for emergencies. In a medical emergency, contact your local emergency services or go to the nearest hospital immediately.",
    ),
    DisclaimerSection(
        heading = "3. Reminders Are Not Guaranteed",
        body = "Reminders and notifications depend on your device, operating system, battery settings, permissions, network and other factors outside our control. They may be delayed, silenced or missed. Do not rely on this app as your only way to remember medicines or time-critical tasks. You are responsible for taking medicines as prescribed and for checking that every entry, dose and time is correct.",
    ),
    DisclaimerSection(
        heading = "4. Sensor and Tool Accuracy",
        body = "Readings from device sensors and tools (such as barometer, compass, light, motion or similar features) and any values calculated from them are approximate. Accuracy varies by device, hardware quality, calibration and environment. They are not suitable for medical, safety-critical, scientific, navigational, aviation, industrial or professional use. Do not base health, safety, financial or legal decisions on them.",
    ),
    DisclaimerSection(
        heading = "5. Use at Your Own Risk",
        body = "You use this app entirely at your own risk and discretion. You are responsible for how you use any information or result from this app.",
    ),
    DisclaimerSection(
        heading = "6. No Warranty",
        body = """This app is provided "as is" and "as available" without warranties of any kind, express or implied, including accuracy, reliability, availability, fitness for a particular purpose or uninterrupted, error-free operation.""",
    ),
    DisclaimerSection(
        heading = "7. Limitation of Liability",
        body = "To the fullest extent permitted by applicable law, Rutambh Apps, its developer and affiliates are not liable for any direct, indirect, incidental, consequential or special loss, injury, damage or harm arising from the use of, or inability to use, this app. This includes missed or delayed reminders, inaccurate readings, data loss and reliance on any content in the app.",
    ),
    DisclaimerSection(
        heading = "8. Third-Party Content",
        body = "This app may use third-party services or libraries. We are not responsible for their content, availability or practices.",
    ),
    DisclaimerSection(
        heading = "9. Changes",
        body = "We may update this disclaimer at any time. Continued use of the app means you accept the current version.",
    ),
)

@Composable
fun DisclaimerScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    val cardShape = RoundedCornerShape(24.dp)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = meadow.inkSecondary,
                    )
                }
                Text(
                    text = "IMPORTANT DISCLAIMER",
                    style = type.screenTitle,
                    color = meadow.inkPrimary,
                    softWrap = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, meadow.borderCard, cardShape),
                shape = cardShape,
                color = meadow.card,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    AppBodyText(
                        text = "Please read this carefully before using any app by Rutambh Apps.",
                        color = meadow.inkSecondary,
                    )

                    disclaimerSections.forEach { section ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleMedium,
                                color = meadow.inkPrimary,
                                softWrap = true,
                            )
                            AppBodyText(
                                text = section.body,
                                color = meadow.inkSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    AppBodyText(
                        text = "By using this app, you confirm that you have read, understood and agreed to this disclaimer. If you do not agree, please uninstall the app.",
                        color = meadow.inkPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}
