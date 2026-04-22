package mofo.com.pestscout.ui.session.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Recommend
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import mofo.com.pestscout.data.remote.dto.ScoutingPhotoDto
import mofo.com.pestscout.data.remote.dto.ScoutingSessionDetailDto
import mofo.com.pestscout.ui.session.list.StatusChip
import mofo.com.pestscout.ui.session.photo.PhotoCaptureScreen
import mofo.com.pestscout.util.HotspotIssueNote
import java.io.File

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
    val lifecycleOwner = LocalLifecycleOwner.current
    var editingHotspot by remember { mutableStateOf<HotspotIssueInput?>(null) }
    var captureHotspotId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(sessionId) {
        viewModel.loadSession(sessionId)
    }

    DisposableEffect(lifecycleOwner, sessionId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadSession(sessionId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (captureHotspotId != null) {
        val issueId = captureHotspotId
        PhotoCaptureScreen(
            onPhotoCaptured = { file: File ->
                if (issueId != null) {
                    viewModel.uploadHotspotPhoto(sessionId, issueId, file)
                }
                captureHotspotId = null
            },
            onDismiss = { captureHotspotId = null }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Session Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState.session == null -> {
                    Text(
                        text = uiState.errorMessage ?: "Session not found",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    val session = uiState.session!!
                    SessionDetailContent(
                        session = session,
                        userRole = uiState.userRole,
                        sectionDisplayInfo = uiState.sectionDisplayInfo,
                        actionInProgress = uiState.actionInProgress,
                        errorMessage = uiState.errorMessage,
                        notesText = uiState.notesText,
                        hotspotIssues = uiState.hotspotIssues,
                        sessionPhotosById = uiState.sessionPhotosById,
                        onStartSession = { viewModel.startSession(sessionId) },
                        onSubmitSession = { viewModel.submitSession(sessionId) },
                        onSectionClick = { targetId -> onNavigateToObservation(sessionId, targetId) },
                        onUpdateWeather = { temp, rh, time, notes ->
                            viewModel.updateWeather(sessionId, temp, rh, time, notes)
                        },
                        onAddHotspot = {
                            editingHotspot = HotspotIssueInput(title = "")
                        },
                        onEditHotspot = { issue ->
                            editingHotspot = HotspotIssueInput(
                                id = issue.id,
                                title = issue.title,
                                bayTag = issue.bayTag,
                                benchTag = issue.benchTag,
                                note = issue.note
                            )
                        },
                        onDeleteHotspot = { issueId ->
                            viewModel.deleteHotspotIssue(sessionId, issueId)
                        },
                        onCaptureHotspotPhoto = { issueId ->
                            captureHotspotId = issueId
                        },
                        onDeleteHotspotPhoto = { issueId, photoId ->
                            viewModel.deleteHotspotPhoto(sessionId, issueId, photoId)
                        },
                        onPhotosClick = { onNavigateToPhotos(sessionId, session.farmId) },
                        onRecommendationsClick = { onNavigateToRecommendations(sessionId) },
                        onAuditClick = { onNavigateToAudit(sessionId) }
                    )
                }
            }
        }
    }

    if (uiState.showSubmitDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissSubmitDialog() },
            title = { Text("Submit Session") },
            text = {
                Text("Once submitted, you will not be able to edit observations. Are you sure all data is correct?")
            },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmSubmit(sessionId) }) {
                    Text("Submit", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissSubmitDialog() }) {
                    Text("Cancel")
                }
            }
        )
    }

    editingHotspot?.let { hotspot ->
        HotspotIssueEditorDialog(
            initialValue = hotspot,
            isSaving = uiState.actionInProgress,
            onDismiss = { editingHotspot = null },
            onSave = { updatedIssue ->
                viewModel.saveHotspotIssue(sessionId, updatedIssue)
                editingHotspot = null
            }
        )
    }
}

@Composable
private fun SessionDetailContent(
    session: ScoutingSessionDetailDto,
    userRole: String,
    sectionDisplayInfo: Map<String, SectionDisplayInfo>,
    actionInProgress: Boolean,
    errorMessage: String?,
    notesText: String?,
    hotspotIssues: List<HotspotIssueNote>,
    sessionPhotosById: Map<String, ScoutingPhotoDto>,
    onStartSession: () -> Unit,
    onSubmitSession: () -> Unit,
    onSectionClick: (targetId: String) -> Unit,
    onUpdateWeather: (temp: Double?, rh: Double?, time: String?, notes: String?) -> Unit,
    onAddHotspot: () -> Unit,
    onEditHotspot: (HotspotIssueNote) -> Unit,
    onDeleteHotspot: (String) -> Unit,
    onCaptureHotspotPhoto: (String) -> Unit,
    onDeleteHotspotPhoto: (issueId: String, photoId: String) -> Unit,
    onPhotosClick: () -> Unit,
    onRecommendationsClick: () -> Unit,
    onAuditClick: () -> Unit
) {
    val isWeatherEditable = session.status in listOf("IN_PROGRESS", "REOPENED")
    var tempText by remember(
        session.id,
        session.updatedAt,
        session.temperatureCelsius
    ) { mutableStateOf(session.temperatureCelsius?.toString().orEmpty()) }
    var rhText by remember(
        session.id,
        session.updatedAt,
        session.relativeHumidityPercent
    ) { mutableStateOf(session.relativeHumidityPercent?.toString().orEmpty()) }
    var timeText by remember(
        session.id,
        session.updatedAt,
        session.observationTime
    ) { mutableStateOf(session.observationTime.orEmpty()) }
    var weatherNotesText by remember(
        session.id,
        session.updatedAt,
        session.weatherNotes
    ) { mutableStateOf(session.weatherNotes.orEmpty()) }
    var weatherDirty by remember(
        session.id,
        session.updatedAt,
        session.temperatureCelsius,
        session.relativeHumidityPercent,
        session.observationTime,
        session.weatherNotes
    ) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = session.sessionDate, style = MaterialTheme.typography.headlineMedium)
                session.weekKey?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            StatusChip(status = session.status)
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                session.farmName?.let { MetadataRow("Farm", it) }
                session.crop?.let { MetadataRow("Crop", it) }
                session.variety?.let { MetadataRow("Variety", it) }
                notesText?.takeIf { it.isNotBlank() }?.let { MetadataRow("Notes", it) }
            }
        }

        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        when {
            session.status in listOf("NEW", "DRAFT") && userRole == "SCOUT" -> {
                Button(
                    onClick = onStartSession,
                    enabled = !actionInProgress,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Scouting")
                }
            }

            session.status == "IN_PROGRESS" && userRole == "SCOUT" -> {
                Button(
                    onClick = onSubmitSession,
                    enabled = !actionInProgress,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Session")
                }
            }
        }

        if (session.sections.isNotEmpty()) {
            Text(text = "Scouting Sections", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Tap a section to open the scouting table.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            session.sections.forEach { section ->
                val sectionInfo = sectionDisplayInfo[section.targetId]
                val summaryParts = mutableListOf<String>()
                sectionInfo?.sizeLabel?.let(summaryParts::add)
                summaryParts += "${section.observations.size} observations"
                summaryParts += "Total count: ${section.observations.sumOf { it.count }}"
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
                            imageVector = if (section.greenhouseId != null) Icons.Default.Home else Icons.Default.Terrain,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sectionInfo?.name ?: "Section ${section.targetId.take(8)}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = summaryParts.joinToString(" | "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { onSectionClick(section.targetId) },
                        enabled = isActive || session.status == "COMPLETED",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInFull,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Full-Page Entry")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        HotspotSection(
            hotspotIssues = hotspotIssues,
            sessionPhotosById = sessionPhotosById,
            isEditable = session.status in listOf("IN_PROGRESS", "REOPENED"),
            actionInProgress = actionInProgress,
            onAddHotspot = onAddHotspot,
            onEditHotspot = onEditHotspot,
            onDeleteHotspot = onDeleteHotspot,
            onCaptureHotspotPhoto = onCaptureHotspotPhoto,
            onDeleteHotspotPhoto = onDeleteHotspotPhoto
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Weather",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFF57F17)
                    )

                    if (isWeatherEditable && weatherDirty) {
                        Button(
                            onClick = {
                                onUpdateWeather(
                                    tempText.toDoubleOrNull(),
                                    rhText.toDoubleOrNull(),
                                    timeText.ifBlank { null },
                                    weatherNotesText.ifBlank { null }
                                )
                                weatherDirty = false
                            },
                            enabled = !actionInProgress
                        ) {
                            if (actionInProgress) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Save")
                            }
                        }
                    }
                }

                if (isWeatherEditable) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tempText,
                            onValueChange = {
                                tempText = it
                                weatherDirty = true
                            },
                            label = { Text("Temp C") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                        OutlinedTextField(
                            value = rhText,
                            onValueChange = {
                                rhText = it
                                weatherDirty = true
                            },
                            label = { Text("RH %") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }

                    OutlinedTextField(
                        value = timeText,
                        onValueChange = {
                            timeText = it
                            weatherDirty = true
                        },
                        label = { Text("Time") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = weatherNotesText,
                        onValueChange = {
                            weatherNotesText = it
                            weatherDirty = true
                        },
                        label = { Text("Remarks") },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (
                    session.temperatureCelsius != null ||
                    session.relativeHumidityPercent != null ||
                    !session.observationTime.isNullOrBlank() ||
                    !session.weatherNotes.isNullOrBlank()
                ) {
                    session.temperatureCelsius?.let { MetadataRow("Temp", "$it C") }
                    session.relativeHumidityPercent?.let { MetadataRow("RH", "$it%") }
                    session.observationTime?.let { MetadataRow("Time", it) }
                    session.weatherNotes?.let { MetadataRow("Remarks", it) }
                } else {
                    Text(
                        text = "No weather data recorded.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (session.recommendations.isNotEmpty()) {
            Text(text = "Recommendations", style = MaterialTheme.typography.titleMedium)
            session.recommendations.forEach { recommendation ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = recommendation.type.replace("_", " "),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(text = recommendation.text, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Text(text = "Actions", style = MaterialTheme.typography.titleMedium)

        Card(modifier = Modifier.fillMaxWidth(), onClick = onPhotosClick) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Photos & AI Analysis", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "View captured photos and AI identifications",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (session.status in listOf("IN_PROGRESS", "REOPENED")) {
            Card(modifier = Modifier.fillMaxWidth(), onClick = onRecommendationsClick) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Recommend,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Add Recommendations", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Biological, chemical, or other methods",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (userRole == "SUPER_ADMIN") {
            Card(modifier = Modifier.fillMaxWidth(), onClick = onAuditClick) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Audit Trail", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "View session lifecycle events",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (session.remoteStartConsentRequired) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Remote Start Requested", style = MaterialTheme.typography.titleSmall)
                    session.remoteStartRequestedByName?.let {
                        Text(text = "Requested by: $it", style = MaterialTheme.typography.bodySmall)
                    }
                    session.remoteStartRequestedAt?.let {
                        Text(
                            text = "At: ${it.replace("T", " ").take(19)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        session.reopenComment?.let { comment ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Reopen Reason", style = MaterialTheme.typography.titleSmall)
                    Text(text = comment, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun HotspotSection(
    hotspotIssues: List<HotspotIssueNote>,
    sessionPhotosById: Map<String, ScoutingPhotoDto>,
    isEditable: Boolean,
    actionInProgress: Boolean,
    onAddHotspot: () -> Unit,
    onEditHotspot: (HotspotIssueNote) -> Unit,
    onDeleteHotspot: (String) -> Unit,
    onCaptureHotspotPhoto: (String) -> Unit,
    onDeleteHotspotPhoto: (issueId: String, photoId: String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Hotspots", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Saved in session notes metadata and synced with session photos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isEditable) {
                    Button(
                        onClick = onAddHotspot,
                        enabled = !actionInProgress
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Issue")
                    }
                }
            }

            if (hotspotIssues.isEmpty()) {
                Text(
                    text = if (isEditable) {
                        "No hotspot issues recorded yet."
                    } else {
                        "No hotspot issues were recorded for this session."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isEditable) {
                    Button(
                        onClick = onAddHotspot,
                        enabled = !actionInProgress,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Hotspot Issue")
                    }
                }
            }

            hotspotIssues.forEach { issue ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(issue.title, style = MaterialTheme.typography.titleSmall)
                                val locationLabel = listOf(issue.bayTag, issue.benchTag)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" / ")
                                if (locationLabel.isNotBlank()) {
                                    Text(
                                        text = locationLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (isEditable) {
                                Row {
                                    IconButton(
                                        onClick = { onEditHotspot(issue) },
                                        enabled = !actionInProgress
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit hotspot")
                                    }
                                    IconButton(
                                        onClick = { onDeleteHotspot(issue.id) },
                                        enabled = !actionInProgress
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete hotspot")
                                    }
                                }
                            }
                        }

                        if (issue.note.isNotBlank()) {
                            Text(issue.note, style = MaterialTheme.typography.bodyMedium)
                        }

                        Text(
                            text = "Photos (${issue.photoIds.size}/5)",
                            style = MaterialTheme.typography.labelMedium
                        )

                        if (issue.photoIds.isEmpty()) {
                            Text(
                                text = "No hotspot photos attached.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            issue.photoIds.forEach { photoId ->
                                val photo = sessionPhotosById[photoId]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = photo?.localPhotoId ?: photoId,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isEditable) {
                                        IconButton(
                                            onClick = { onDeleteHotspotPhoto(issue.id, photoId) },
                                            enabled = !actionInProgress
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete photo")
                                        }
                                    }
                                }
                            }
                        }

                        if (isEditable && issue.photoIds.size < 5) {
                            TextButton(
                                onClick = { onCaptureHotspotPhoto(issue.id) },
                                enabled = !actionInProgress
                            ) {
                                Text("Capture Photo")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HotspotIssueEditorDialog(
    initialValue: HotspotIssueInput,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (HotspotIssueInput) -> Unit
) {
    var title by remember(initialValue.id, initialValue.title) { mutableStateOf(initialValue.title) }
    var bayTag by remember(initialValue.id, initialValue.bayTag) { mutableStateOf(initialValue.bayTag) }
    var benchTag by remember(initialValue.id, initialValue.benchTag) { mutableStateOf(initialValue.benchTag) }
    var note by remember(initialValue.id, initialValue.note) { mutableStateOf(initialValue.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialValue.id == null) "Add Hotspot" else "Edit Hotspot") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bayTag,
                        onValueChange = { bayTag = it },
                        label = { Text("Bay") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = benchTag,
                        onValueChange = { benchTag = it },
                        label = { Text("Bed") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { value ->
                        note = value.take(500)
                    },
                    label = { Text("Note") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "${note.length}/500",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        HotspotIssueInput(
                            id = initialValue.id,
                            title = title,
                            bayTag = bayTag,
                            benchTag = benchTag,
                            note = note
                        )
                    )
                },
                enabled = !isSaving
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun MetadataRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.width(100.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}
