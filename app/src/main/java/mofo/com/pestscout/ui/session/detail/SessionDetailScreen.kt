package mofo.com.pestscout.ui.session.detail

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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import mofo.com.pestscout.data.remote.dto.ScoutingSessionDetailDto
import mofo.com.pestscout.ui.session.list.StatusChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(
    sessionId: String,
    onNavigateToObservation: (sessionId: String, targetId: String) -> Unit,
    onNavigateToRecommendations: (sessionId: String) -> Unit = {},
    onNavigateToPhotos: (sessionId: String, farmId: String) -> Unit = { _, _ -> },
    onNavigateToAudit: (sessionId: String) -> Unit = {},
    onBack: () -> Unit,
    viewModel: SessionDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(sessionId) { viewModel.loadSession(sessionId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Session Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                uiState.session == null -> Text(
                    uiState.errorMessage ?: "Session not found",
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> {
                    val session = uiState.session!!
                    SessionDetailContent(
                        session = session,
                        userRole = uiState.userRole,
                        onStartSession = { viewModel.startSession(sessionId) },
                        onSubmitSession = { viewModel.submitSession(sessionId) },
                        onSectionClick = { targetId -> onNavigateToObservation(sessionId, targetId) },
                        onPhotosClick = { onNavigateToPhotos(sessionId, session.farmId) },
                        onRecommendationsClick = { onNavigateToRecommendations(sessionId) },
                        onAuditClick = { onNavigateToAudit(sessionId) }
                    )
                }
            }
        }
    }

    // Submit confirmation dialog
    if (uiState.showSubmitDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissSubmitDialog() },
            title = { Text("Submit Session") },
            text = { Text("Once submitted, you will not be able to edit observations. Are you sure all data is correct?") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmSubmit(sessionId) }) {
                    Text("Submit", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissSubmitDialog() }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SessionDetailContent(
    session: ScoutingSessionDetailDto,
    userRole: String,
    onStartSession: () -> Unit,
    onSubmitSession: () -> Unit,
    onSectionClick: (targetId: String) -> Unit,
    onPhotosClick: () -> Unit = {},
    onRecommendationsClick: () -> Unit = {},
    onAuditClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Status + Date header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(session.sessionDate, style = MaterialTheme.typography.headlineMedium)
                session.weekKey?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            StatusChip(status = session.status)
        }

        // Metadata card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                session.farmName?.let { MetadataRow("Farm", it) }
                session.crop?.let { MetadataRow("Crop", it) }
                session.variety?.let { MetadataRow("Variety", it) }
                session.temperatureCelsius?.let { MetadataRow("Temperature", "${it}°C") }
                session.relativeHumidityPercent?.let { MetadataRow("Humidity", "${it}%") }
                session.observationTime?.let { MetadataRow("Time", it) }
                session.weatherNotes?.let { MetadataRow("Weather", it) }
                session.notes?.let { MetadataRow("Notes", it) }
            }
        }

        // Action button based on status + role
        when {
            session.status in listOf("NEW", "DRAFT") && userRole == "SCOUT" -> {
                Button(
                    onClick = onStartSession,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Start Scouting")
                }
            }

            session.status == "IN_PROGRESS" && userRole == "SCOUT" -> {
                Button(
                    onClick = onSubmitSession,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(Icons.Default.Send, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Submit Session")
                }
            }
        }

        // Sections (greenhouses / field blocks)
        if (session.sections.isNotEmpty()) {
            Text("Scouting Sections", style = MaterialTheme.typography.titleMedium)

            session.sections.forEach { section ->
                val observationCount = section.observations.size
                val totalCount = section.observations.sumOf { it.count }
                val isActive = session.status in listOf("IN_PROGRESS", "REOPENED")

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (isActive || session.status == "COMPLETED") {
                            onSectionClick(section.targetId)
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (section.greenhouseId != null) Icons.Default.Home
                            else Icons.Default.Terrain,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Section ${section.targetId.take(8)}...",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                "$observationCount observations | Total count: $totalCount",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isActive) {
                            Icon(
                                Icons.Default.Edit,
                                "Enter observations",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Recommendations
        if (session.recommendations.isNotEmpty()) {
            Text("Recommendations", style = MaterialTheme.typography.titleMedium)
            session.recommendations.forEach { rec ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            rec.type.replace("_", " "),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(rec.text, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Quick navigation actions
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Text("Actions", style = MaterialTheme.typography.titleMedium)

        Card(modifier = Modifier.fillMaxWidth(), onClick = onPhotosClick) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Photos & AI Analysis", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "View captured photos and AI identifications",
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

        if (session.status in listOf("IN_PROGRESS", "REOPENED")) {
            Card(modifier = Modifier.fillMaxWidth(), onClick = onRecommendationsClick) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Recommend, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Add Recommendations", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Biological, chemical, or other methods",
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

        if (userRole == "SUPER_ADMIN") {
            Card(modifier = Modifier.fillMaxWidth(), onClick = onAuditClick) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Audit Trail", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "View session lifecycle events",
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

        // Remote start info
        if (session.remoteStartConsentRequired) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Remote Start Requested", style = MaterialTheme.typography.titleSmall)
                    session.remoteStartRequestedByName?.let {
                        Text("Requested by: $it", style = MaterialTheme.typography.bodySmall)
                    }
                    session.remoteStartRequestedAt?.let {
                        Text("At: ${it.replace("T", " ").take(19)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Reopen comment
        session.reopenComment?.let { comment ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Reopen Reason", style = MaterialTheme.typography.titleSmall)
                    Text(comment, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Coverage info
        session.sections.forEach { section ->
            section.coverage?.let { coverage ->
                if (coverage.totalBayCount != null && coverage.totalBayCount > 0) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "Coverage: ${section.targetId.take(8)}...",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                "Bays: ${coverage.coveredBayCount ?: 0}/${coverage.totalBayCount}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                "Beds: ${coverage.coveredBedCount ?: 0}/${coverage.totalBedCount ?: 0}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (coverage.fullyCovered) {
                                Text(
                                    "Fully covered",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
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
private fun MetadataRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            "$label:",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.width(100.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
