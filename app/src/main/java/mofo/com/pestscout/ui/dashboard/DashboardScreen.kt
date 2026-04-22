package mofo.com.pestscout.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    farmId: String,
    onNavigateToSessions: () -> Unit,
    onNavigateToHeatmap: () -> Unit,
    onNavigateToCreateSession: () -> Unit,
    onNavigateToTrends: () -> Unit = {},
    onBack: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(farmId) { viewModel.loadDashboard(farmId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.farmName ?: "Dashboard") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Quick stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Sessions",
                    value = uiState.totalSessions.toString(),
                    icon = Icons.Default.Assignment
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Active Scouts",
                    value = uiState.activeScouts.toString(),
                    icon = Icons.Default.People
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Avg Severity",
                    value = String.format("%.1f", uiState.avgSeverity),
                    icon = Icons.Default.TrendingUp
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Pests Detected",
                    value = uiState.pestsDetected.toString(),
                    icon = Icons.Default.BugReport
                )
            }

            HorizontalDivider()

            // Quick actions
            Text("Quick Actions", style = MaterialTheme.typography.titleMedium)

            ActionCard(
                title = "Create Scouting Session",
                subtitle = "Set up a new session for scouts",
                icon = Icons.Default.Add,
                onClick = onNavigateToCreateSession
            )
            ActionCard(
                title = "View Sessions",
                subtitle = "Review all scouting sessions",
                icon = Icons.Default.List,
                onClick = onNavigateToSessions
            )
            ActionCard(
                title = "Heat Map",
                subtitle = "Color-coded severity visualization",
                icon = Icons.Default.GridOn,
                onClick = onNavigateToHeatmap
            )
            ActionCard(
                title = "Analytics & Trends",
                subtitle = "Pest trends, severity distribution, reports",
                icon = Icons.Default.TrendingUp,
                onClick = onNavigateToTrends
            )

            // Severity comparison
            if (uiState.avgSeverity > 0 || uiState.avgSeverityLastWeek > 0) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Severity Comparison", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    String.format("%.1f", uiState.avgSeverity),
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text("This Week", style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val diff = uiState.avgSeverity - uiState.avgSeverityLastWeek
                                val arrow = if (diff > 0) "↑" else if (diff < 0) "↓" else "→"
                                Text(
                                    "$arrow ${String.format("%.1f", kotlin.math.abs(diff))}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = if (diff > 0) MaterialTheme.colorScheme.error
                                    else if (diff < 0) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                Text("Change", style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    String.format("%.1f", uiState.avgSeverityLastWeek),
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text("Last Week", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // Error display
            if (uiState.errorMessage != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: ImageVector
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
