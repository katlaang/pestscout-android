package mofo.com.pestscout.ui.session.create

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSessionScreen(
    farmId: String,
    onSessionCreated: (sessionId: String) -> Unit,
    onBack: () -> Unit,
    viewModel: CreateSessionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(farmId) { viewModel.init(farmId) }

    LaunchedEffect(uiState.createdSessionId) {
        uiState.createdSessionId?.let { onSessionCreated(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Scouting Session") },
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
            // Session date
            OutlinedTextField(
                value = uiState.sessionDate,
                onValueChange = { viewModel.onDateChange(it) },
                label = { Text("Session Date (YYYY-MM-DD)") },
                placeholder = { Text(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Crop
            OutlinedTextField(
                value = uiState.crop,
                onValueChange = { viewModel.onCropChange(it) },
                label = { Text("Crop") },
                placeholder = { Text("e.g. Roses, Tomatoes") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Variety
            OutlinedTextField(
                value = uiState.variety,
                onValueChange = { viewModel.onVarietyChange(it) },
                label = { Text("Variety") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Notes
            OutlinedTextField(
                value = uiState.notes,
                onValueChange = { viewModel.onNotesChange(it) },
                label = { Text("Session Notes") },
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            // Target selection info
            if (uiState.greenhouses.isNotEmpty() || uiState.fieldBlocks.isNotEmpty()) {
                Text("Targets", style = MaterialTheme.typography.titleSmall)
                Text(
                    "All greenhouses and field blocks will be included by default.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                uiState.greenhouses.forEach { gh ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = true, onCheckedChange = null, enabled = false)
                        Text(gh.name, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                uiState.fieldBlocks.forEach { fb ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = true, onCheckedChange = null, enabled = false)
                        Text(fb.name, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Error
            uiState.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(8.dp))

            // Create button
            Button(
                onClick = { viewModel.createSession() },
                enabled = !uiState.isCreating,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (uiState.isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Create Session")
                }
            }
        }
    }
}
