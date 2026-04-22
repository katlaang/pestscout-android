package mofo.com.pestscout.ui.session.photo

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.*
import mofo.com.pestscout.data.repository.PhotoRepository
import mofo.com.pestscout.util.Resource
import javax.inject.Inject

data class PhotoAnalysisState(
    val isLoading: Boolean = false,
    val photos: List<ScoutingPhotoDto> = emptyList(),
    val selectedPhotoAnalysis: PhotoAnalysisResponseDto? = null,
    val error: String? = null
)

@HiltViewModel
class PhotoAnalysisViewModel @Inject constructor(
    private val photoRepository: PhotoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PhotoAnalysisState())
    val state = _state.asStateFlow()

    fun loadPhotos(sessionId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            when (val result = photoRepository.listSessionPhotos(sessionId)) {
                is Resource.Success -> _state.value =
                    _state.value.copy(isLoading = false, photos = result.data ?: emptyList())

                is Resource.Error -> _state.value = _state.value.copy(isLoading = false, error = result.message)
                is Resource.Loading -> {}
            }
        }
    }

    fun analyzePhoto(photoId: String, farmId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            when (val result = photoRepository.analyzePhoto(photoId, farmId)) {
                is Resource.Success -> _state.value =
                    _state.value.copy(isLoading = false, selectedPhotoAnalysis = result.data)

                is Resource.Error -> _state.value = _state.value.copy(isLoading = false, error = result.message)
                is Resource.Loading -> {}
            }
        }
    }

    fun clearAnalysis() {
        _state.value = _state.value.copy(selectedPhotoAnalysis = null)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoAnalysisScreen(
    sessionId: String,
    farmId: String,
    onBack: () -> Unit,
    viewModel: PhotoAnalysisViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(sessionId) { viewModel.loadPhotos(sessionId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.selectedPhotoAnalysis != null) "Analysis Result" else "Session Photos") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (state.selectedPhotoAnalysis != null) viewModel.clearAnalysis()
                        else onBack()
                    }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }

        // Show analysis result
        state.selectedPhotoAnalysis?.let { analysis ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // AI prediction
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.SmartToy,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text("AI Prediction", style = MaterialTheme.typography.titleMedium)
                        }
                        analysis.predictedDisplayName?.let {
                            Text("Species: $it", style = MaterialTheme.typography.bodyLarge)
                        }
                        analysis.predictedCategory?.let {
                            Text("Category: $it", style = MaterialTheme.typography.bodyMedium)
                        }
                        analysis.predictedConfidence?.let { confidence ->
                            val pct = (confidence * 100).toInt()
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Confidence: $pct%", style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.width(8.dp))
                                LinearProgressIndicator(
                                    progress = { confidence.toFloat() },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        analysis.summary?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Review status
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = when (analysis.reviewStatus) {
                            "CONFIRMED" -> Color(0xFF2ECC71).copy(alpha = 0.15f)
                            "CORRECTED" -> Color(0xFFE67E22).copy(alpha = 0.15f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Review: ${analysis.reviewStatus ?: "PENDING"}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        if (analysis.reviewRequired) {
                            Text(
                                "Human review required", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        analysis.reviewerName?.let {
                            Text(
                                "Reviewed by: $it",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        analysis.reviewedDisplayName?.let {
                            Text(
                                "Confirmed as: $it",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                // Candidates
                if (analysis.candidates.isNotEmpty()) {
                    Text("Other Candidates", style = MaterialTheme.typography.titleMedium)
                    analysis.candidates.forEach { candidate ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(candidate.displayName, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        candidate.category, style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "${(candidate.confidence * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            return@Scaffold
        }

        // Show photo list
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.error?.let {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(it, modifier = Modifier.padding(16.dp))
                }
            }

            if (state.photos.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No photos captured yet", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            state.photos.forEach { photo ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { viewModel.analyzePhoto(photo.id, farmId) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(photo.localPhotoId, style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                photo.bayTag?.let { Text("Bay: $it", style = MaterialTheme.typography.bodySmall) }
                                photo.benchTag?.let { Text("Bed: $it", style = MaterialTheme.typography.bodySmall) }
                                photo.spotIndex?.let { Text("Spot: $it", style = MaterialTheme.typography.bodySmall) }
                            }
                            photo.purpose?.let {
                                Text(
                                    it, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            Icons.Default.Science, contentDescription = "Analyze",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
