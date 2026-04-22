package mofo.com.pestscout.ui.common.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * A connectivity banner shown at the top of screens when the device is offline
 * or has pending sync items. Matches the offline-first design from EOAF Detect pillar.
 */
@Composable
fun ConnectivityBanner(
    isOnline: Boolean,
    pendingSyncCount: Int,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !isOnline || pendingSyncCount > 0,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        val (bgColor, icon, message) = when {
            !isOnline -> Triple(
                Color(0xFFE65100),
                Icons.Default.CloudOff,
                "You are offline. Changes are saved locally."
            )

            pendingSyncCount > 0 -> Triple(
                Color(0xFF1565C0),
                Icons.Default.Sync,
                "$pendingSyncCount observation(s) pending sync..."
            )

            else -> Triple(
                Color(0xFF2E7D32),
                Icons.Default.CloudDone,
                "All data synced."
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgColor)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                message,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

