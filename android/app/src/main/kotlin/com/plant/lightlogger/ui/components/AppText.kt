package com.plant.lightlogger.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun AppLabelText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = MaterialTheme.typography.labelLarge,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = style,
    )
}

@Composable
fun AppBodyText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        softWrap = true,
        style = style,
    )
}

@Composable
fun AppHeadingText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 2,
    color: Color = Color.Unspecified,
    style: TextStyle = MaterialTheme.typography.headlineSmall,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        maxLines = maxLines,
        softWrap = true,
        overflow = TextOverflow.Ellipsis,
        style = style,
    )
}

@Composable
fun AppCriticalText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        softWrap = true,
        maxLines = Int.MAX_VALUE,
        style = style,
    )
}

@Composable
fun ReflowActionGroup(
    modifier: Modifier = Modifier,
    rowContent: @Composable RowScope.() -> Unit,
    columnContent: @Composable () -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale
    if (fontScale > 1.3f) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            columnContent()
        }
    } else {
        Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowContent()
        }
    }
}
