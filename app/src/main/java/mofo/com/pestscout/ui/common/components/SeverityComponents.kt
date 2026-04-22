package mofo.com.pestscout.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mofo.com.pestscout.ui.common.theme.severityColor
import mofo.com.pestscout.ui.common.theme.severityColorFromCount

/**
 * Circular badge showing a count with severity-based background color.
 * Used in heatmap cells, observation summaries, and alert indicators.
 */
@Composable
fun SeverityBadge(
    count: Int,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val bgColor = severityColorFromCount(count)
    val textColor = if (count > 10) Color.White else Color.Black

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = count.toString(),
            color = textColor,
            fontSize = (size.value * 0.35f).sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Named severity chip — shows the severity level label with its color.
 */
@Composable
fun SeverityChip(
    level: String,
    modifier: Modifier = Modifier
) {
    val color = severityColor(level)
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Text(
            text = level.replace("_", " "),
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * Compact species + count row for observation summaries.
 */
@Composable
fun ObservationCountRow(
    speciesName: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            speciesName,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        SeverityBadge(count = count, size = 28.dp)
    }
}

/**
 * Empty state placeholder used when no data is available.
 */
@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(32.dp)
        )
    }
}
