package mofo.com.pestscout.ui.session.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
    onProfileClick: (() -> Unit)? = null,
    viewModel: SessionListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(farmId) {
        viewModel.loadSessions(farmId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scouting Sessions") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (onProfileClick != null) {
                        IconButton(onClick = onProfileClick) {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = "Profile",
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (uiState.canCreateSession) {
                FloatingActionButton(onClick = onCreateSession) {
                    Icon(Icons.Default.Add, contentDescription = "New Session")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = uiState.selectedTab) {
                Tab(
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    text = { Text("Active (${uiState.activeSessions.size})") }
                )
                Tab(
                    selected = uiState.selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    text = { Text("Completed (${uiState.completedSessions.size})") }
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading && uiState.allSessions.isEmpty() -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    uiState.sessions.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (!uiState.errorMessage.isNullOrBlank()) {
                                Text(
                                    text = uiState.errorMessage!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                            Text(
                                text = if (uiState.selectedTab == 0) {
                                    "No active scouting sessions."
                                } else {
                                    "No completed scouting sessions."
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (uiState.canCreateSession && uiState.selectedTab == 0) {
                                Spacer(modifier = Modifier.height(16.dp))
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
                            if (!uiState.errorMessage.isNullOrBlank()) {
                                item {
                                    Text(
                                        text = uiState.errorMessage!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            items(uiState.sessions, key = { it.id }) { session ->
                                SessionCard(
                                    session = session,
                                    onClick = { onSessionClick(session.id) }
                                )
                            }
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
                Column(modifier = Modifier.weight(1f)) {
                    val title = buildString {
                        session.crop?.takeIf { it.isNotBlank() }?.let { append(it) }
                        session.variety?.takeIf { it.isNotBlank() }?.let {
                            if (isNotEmpty()) append(" · ")
                            append(it)
                        }
                        session.weekKey?.takeIf { it.isNotBlank() }?.let {
                            if (isNotEmpty()) append(" — ")
                            append(it)
                        }
                    }
                    if (title.isNotBlank()) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                    } else {
                        Text(session.sessionDate, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = session.sessionDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusChip(status = session.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            session.farmName?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val totalObservations = session.sections.sumOf { it.observations.size }
            if (totalObservations > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$totalObservations observations",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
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
