package mofo.com.pestscout.ui.session.audit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.ScoutingSessionAuditDto
import mofo.com.pestscout.data.repository.SessionRepository
import mofo.com.pestscout.util.Resource
import javax.inject.Inject

@HiltViewModel
class SessionAuditViewModel @Inject constructor(
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _events = MutableStateFlow<List<ScoutingSessionAuditDto>>(emptyList())
    val events = _events.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun loadAuditTrail(sessionId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            when (val result = sessionRepository.listAuditTrail(sessionId)) {
                is Resource.Success -> {
                    _events.value = result.data ?: emptyList(); _isLoading.value = false
                }

                is Resource.Error -> {
                    _error.value = result.message; _isLoading.value = false
                }

                is Resource.Loading -> {}
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionAuditScreen(
    sessionId: String,
    onBack: () -> Unit,
    viewModel: SessionAuditViewModel = hiltViewModel()
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val events by viewModel.events.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(sessionId) { viewModel.loadAuditTrail(sessionId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Audit Trail") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            error?.let {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Text(it, modifier = Modifier.padding(16.dp))
                    }
                }
            }

            if (events.isEmpty() && !isLoading) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("No audit events recorded", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            items(events) { event ->
                val actionIcon = when (event.action) {
                    "SESSION_CREATED" -> Icons.Default.Add
                    "SESSION_STARTED" -> Icons.Default.PlayArrow
                    "SESSION_SUBMITTED" -> Icons.Default.Send
                    "SESSION_COMPLETED" -> Icons.Default.CheckCircle
                    "SESSION_REOPENED" -> Icons.Default.Refresh
                    "SESSION_VIEWED" -> Icons.Default.Visibility
                    "SESSION_EDITED" -> Icons.Default.Edit
                    else -> Icons.Default.Info
                }
                val actionColor = when (event.action) {
                    "SESSION_COMPLETED" -> Color(0xFF2ECC71)
                    "SESSION_REOPENED" -> Color(0xFFE67E22)
                    "SESSION_STARTED" -> Color(0xFF3498DB)
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(actionIcon, contentDescription = null, tint = actionColor, modifier = Modifier.size(24.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                event.action.replace("_", " "),
                                style = MaterialTheme.typography.titleSmall,
                                color = actionColor
                            )
                            event.actorName?.let { Text("By: $it", style = MaterialTheme.typography.bodySmall) }
                            event.actorRole?.let {
                                Text(
                                    "Role: $it",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            event.comment?.let {
                                Text(
                                    "\"$it\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            event.deviceType?.let { Text("Device: $it", style = MaterialTheme.typography.bodySmall) }
                            event.occurredAt?.let {
                                Text(
                                    it.replace("T", " ").take(19),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
