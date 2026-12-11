package com.plant.lightlogger.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plant.lightlogger.domain.model.LightCategory
import com.plant.lightlogger.ui.theme.LocalMeadowColors

@Composable
fun CategoryBadge(
    category: LightCategory,
    modifier: Modifier = Modifier,
) {
    val meadow = LocalMeadowColors.current
    val (label, icon, isAmber) = when (category) {
        LightCategory.Low -> Triple("Dim / Low", Icons.Filled.BrightnessLow, true)
        LightCategory.Medium -> Triple("Moderate", Icons.Filled.BrightnessMedium, false)
        LightCategory.BrightIndirect -> Triple("Bright", Icons.Filled.BrightnessHigh, false)
        LightCategory.Direct -> Triple("Intense / Direct", Icons.Filled.WbSunny, true)
    }
    val background = if (isAmber) meadow.badgeAmberBg else meadow.badgeMeadowBg
    val ink = if (isAmber) meadow.badgeAmberInk else meadow.badgeMeadowInk
    val border = if (isAmber) meadow.badgeAmberBorder else meadow.badgeMeadowBorder

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = background,
        contentColor = ink,
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, border, RoundedCornerShape(999.dp))
                .heightIn(min = 26.dp)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = ink)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp, letterSpacing = 0.1.sp),
                color = ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun MeadowBadge(
    text: String,
    modifier: Modifier = Modifier,
    amber: Boolean = false,
) {
    val meadow = LocalMeadowColors.current
    val ink: Color = if (amber) meadow.badgeAmberInk else meadow.badgeMeadowInk
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = if (amber) meadow.badgeAmberBg else meadow.badgeMeadowBg,
        contentColor = ink,
    ) {
        Row(
            modifier = Modifier
                .border(
                    1.dp,
                    if (amber) meadow.badgeAmberBorder else meadow.badgeMeadowBorder,
                    RoundedCornerShape(999.dp),
                )
                .heightIn(min = 26.dp)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                color = ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
