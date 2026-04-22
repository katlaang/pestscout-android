package mofo.com.pestscout.ui.session.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import mofo.com.pestscout.data.remote.dto.ScoutingSessionDetailDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionListScreen(
    farmId: String,
    onSessionClick: (sessionId: String) -> Unit,
    onCreateSession: () -> Unit,
    onBack: () -> Unit,
    viewModel: SessionListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(farmId) { viewModel.loadSessions(farmId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scouting Sessions") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            if (uiState.canCreateSession) {
                FloatingActionButton(onClick = onCreateSession) {
                    Icon(Icons.Default.Add, "New Session")
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading && uiState.sessions.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState.sessions.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No scouting sessions yet.", style = MaterialTheme.typography.bodyLarge)
                        if (uiState.canCreateSession) {
                            Spacer(Modifier.height(16.dp))
                            FilledTonalButton(onClick = onCreateSession) {
                                Text("Create Session")
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.sessions, key = { it.id }) { session ->
                            SessionCard(session = session, onClick = { onSessionClick(session.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionCard(
    session: ScoutingSessionDetailDto,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    session.sessionDate,
                    style = MaterialTheme.typography.titleMedium
                )
                StatusChip(status = session.status)
            }

            Spacer(Modifier.height(8.dp))

            if (session.weekNumber != null) {
                Text(
                    "Week ${session.weekNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                session.crop?.let {
                    Text("Crop: $it", style = MaterialTheme.typography.bodySmall)
                }
                session.variety?.let {
                    Text("Variety: $it", style = MaterialTheme.typography.bodySmall)
                }
            }

            if (session.farmName != null) {
                Text(
                    session.farmName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun StatusChip(status: String) {
    val (bgColor, textColor) = when (status) {
        "DRAFT" -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
        "NEW" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "IN_PROGRESS" -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        "SUBMITTED" -> Color(0xFFF3E5F5) to Color(0xFF6A1B9A)
        "COMPLETED" -> Color(0xFFE8F5E9) to Color(0xFF1B5E20)
        "REOPENED" -> Color(0xFFFFF8E1) to Color(0xFFF57F17)
        "INCOMPLETE" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = bgColor,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = status.replace("_", " "),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
