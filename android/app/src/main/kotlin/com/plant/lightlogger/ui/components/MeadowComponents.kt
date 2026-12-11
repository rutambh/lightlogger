package com.plant.lightlogger.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plant.lightlogger.R
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.LocalMeadowTypography

@Composable
fun AppPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val meadow = LocalMeadowColors.current
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(999.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = meadow.ctaPrimary,
            contentColor = meadow.onCtaPrimary,
            disabledContainerColor = meadow.ctaPrimary.copy(alpha = 0.38f),
            disabledContentColor = meadow.onCtaPrimary.copy(alpha = 0.7f),
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AppTonalPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val meadow = LocalMeadowColors.current
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(999.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = meadow.ctaTonal,
            contentColor = meadow.onCtaTonal,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AppOutlinePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val meadow = LocalMeadowColors.current
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, meadow.ctaOutlineBorder),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = meadow.ctaOutlineInk,
        ),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The Light Logger app emblem (Lite/Pro flavor icon). */
@Suppress("UNUSED_PARAMETER")
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    color: Color = LocalMeadowColors.current.onCtaTonal,
) {
    Image(
        painter = painterResource(R.drawable.ic_brand_logo),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(7.dp)),
    )
}

/** Compact mono-numeral stat capsule used under the lux charts. */
@Composable
fun StatCapsule(
    label: String?,
    value: String,
    modifier: Modifier = Modifier,
) {
    val meadow = LocalMeadowColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = meadow.pillNeutral,
        contentColor = meadow.inkPrimary,
    ) {
        StatPill(label = label, value = value)
    }
}

@Composable
fun StatPill(
    label: String?,
    value: String,
    modifier: Modifier = Modifier,
) {
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        if (label != null) {
            Text(
                text = label,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = meadow.inkMuted,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }
        Text(
            text = value,
            style = type.stat,
            color = meadow.inkPrimary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )
    }
}

@Composable
fun HeaderRow(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    val reflow = LocalDensity.current.fontScale > 1.3f

    if (reflow) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                BrandMark(modifier = Modifier.size(22.dp), color = meadow.onCtaTonal)
                Text(
                    text = title,
                    style = type.appTitle,
                    color = meadow.inkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            trailing?.invoke()
        }
        return
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            BrandMark(modifier = Modifier.size(22.dp), color = meadow.onCtaTonal)
            Text(
                text = title,
                style = type.appTitle,
                color = meadow.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        trailing?.invoke()
    }
}

/** Pill badge matching the locked PRO indicator (padlock + PRO). */
@Composable
fun ProLockBadge(modifier: Modifier = Modifier) {
    val meadow = LocalMeadowColors.current
    val bgColor = if (meadow.isDark) Color(0x2E7EC8F8) else Color(0xFFCDE7FA)
    val inkColor = if (meadow.isDark) Color(0xFFAAD9FA) else Color(0xFF0A2538)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = "Pro feature",
                tint = inkColor,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = "PRO",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                ),
                color = inkColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ProUpgradeDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit,
    onUpgrade: () -> Unit,
) {
    val meadow = LocalMeadowColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = meadow.card,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProLockBadge()
                AppHeadingText(title)
            }
        },
        text = { AppBodyText(body, color = meadow.inkSecondary) },
        confirmButton = {
            AppPillButton(
                text = "Upgrade to Pro",
                onClick = onUpgrade,
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                AppLabelText("Not Now", color = meadow.inkSecondary)
            }
        },
    )
}
