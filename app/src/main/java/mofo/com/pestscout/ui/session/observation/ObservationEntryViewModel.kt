package mofo.com.pestscout.ui.session.observation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.UpsertObservationRequestDto
import mofo.com.pestscout.data.repository.FarmRepository
import mofo.com.pestscout.data.repository.SessionRepository
import mofo.com.pestscout.util.Resource
import javax.inject.Inject

data class GridRow(
    val bayIndex: Int,
    val bayLabel: String?,
    val bedIndex: Int,
    val bedLabel: String
)

data class CountDialogState(
    val bayIndex: Int,
    val bayTag: String,
    val benchIndex: Int,
    val benchTag: String,
    val speciesCode: String,
    val speciesName: String,
    val countText: String,
    val notes: String
)

data class ObservationUiState(
    val isLoading: Boolean = true,
    val sessionDate: String? = null,
    val targetName: String? = null,
    val crop: String? = null,
    val selectedCategoryIndex: Int = 0,
    val gridRows: List<GridRow> = emptyList(),
    val cellValues: Map<String, Int> = emptyMap(),      // "bayIndex:bedIndex:speciesCode" -> count
    val rowNotes: Map<String, String> = emptyMap(),       // "bayIndex:bedIndex" -> notes
    val pendingCount: Int = 0,
    val dialogState: CountDialogState? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class ObservationEntryViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val farmRepository: FarmRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ObservationUiState())
    val uiState: StateFlow<ObservationUiState> = _uiState.asStateFlow()

    private var currentSessionId: String = ""
    private var currentTargetId: String = ""

    fun loadSession(sessionId: String, targetId: String) {
        currentSessionId = sessionId
        currentTargetId = targetId

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            when (val result = sessionRepository.getSession(sessionId)) {
                is Resource.Success -> {
                    val session = result.data ?: return@launch
                    val section = session.sections.find { it.targetId == targetId }

                    // Determine the grid layout from the section's bay/bench tags
                    // or fall back to the farm's greenhouse/field-block structure
                    val bayTags = section?.bayTags?.ifEmpty { null }
                        ?: generateTags("Bay", 7) // Default from Scouting_Report.xlsx: A-G
                    val benchTags = section?.benchTags?.ifEmpty { null }
                        ?: generateTags("Bed", 4) // Default: 4 beds per bay

                    // Build the grid rows (matching the XLSX layout: Bay A → beds 1-4, Bay B → beds 5-8, etc.)
                    val gridRows = mutableListOf<GridRow>()
                    var globalBedCounter = 1
                    bayTags.forEachIndexed { bayIdx, bayTag ->
                        benchTags.forEachIndexed { bedIdx, bedTag ->
                            gridRows.add(
                                GridRow(
                                    bayIndex = bayIdx + 1,
                                    bayLabel = if (bedIdx == 0) bayTag else null,
                                    bedIndex = globalBedCounter,
                                    bedLabel = globalBedCounter.toString()
                                )
                            )
                            globalBedCounter++
                        }
                    }

                    // Populate existing observation values
                    val cellValues = mutableMapOf<String, Int>()
                    val rowNotes = mutableMapOf<String, String>()

                    section?.observations?.forEach { obs ->
                        if (obs.bayIndex != null && obs.benchIndex != null && obs.speciesCode != null) {
                            val key = "${obs.bayIndex}:${obs.benchIndex}:${obs.speciesCode}"
                            cellValues[key] = obs.count
                            if (!obs.notes.isNullOrBlank()) {
                                rowNotes["${obs.bayIndex}:${obs.benchIndex}"] = obs.notes
                            }
                        }
                    }

                    // Resolve section name
                    val targetName = if (section?.greenhouseId != null) {
                        val greenhouses = farmRepository.listGreenhouses(session.farmId)
                        if (greenhouses is Resource.Success) {
                            greenhouses.data?.find { it.id == section.greenhouseId }?.name
                        } else null
                    } else {
                        null
                    }

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        sessionDate = session.sessionDate,
                        targetName = targetName ?: session.farmName,
                        crop = session.crop,
                        gridRows = gridRows,
                        cellValues = cellValues,
                        rowNotes = rowNotes
                    )
                }

                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }

                is Resource.Loading -> {}
            }
        }

        // Observe local observation pending count via local DAO
        viewModelScope.launch {
            sessionRepository.getPendingObservations().collect { observations ->
                val pending = observations.count { it.sessionId == sessionId }
                _uiState.value = _uiState.value.copy(pendingCount = pending)
            }
        }
    }

    fun selectCategory(index: Int) {
        _uiState.value = _uiState.value.copy(selectedCategoryIndex = index)
    }

    fun openCountDialog(
        bayIndex: Int,
        bayTag: String,
        benchIndex: Int,
        benchTag: String,
        speciesCode: String,
        speciesName: String,
        currentCount: Int?
    ) {
        _uiState.value = _uiState.value.copy(
            dialogState = CountDialogState(
                bayIndex = bayIndex,
                bayTag = bayTag,
                benchIndex = benchIndex,
                benchTag = benchTag,
                speciesCode = speciesCode,
                speciesName = speciesName,
                countText = currentCount?.toString() ?: "",
                notes = _uiState.value.rowNotes["$bayIndex:$benchIndex"] ?: ""
            )
        )
    }

    fun onDialogCountChange(text: String) {
        val filtered = text.filter { it.isDigit() }
        _uiState.value = _uiState.value.copy(
            dialogState = _uiState.value.dialogState?.copy(countText = filtered)
        )
    }

    fun onDialogNotesChange(text: String) {
        _uiState.value = _uiState.value.copy(
            dialogState = _uiState.value.dialogState?.copy(notes = text)
        )
    }

    fun confirmCount() {
        val dialog = _uiState.value.dialogState ?: return
        val count = dialog.countText.toIntOrNull() ?: 0

        // Update local grid state immediately
        val cellKey = "${dialog.bayIndex}:${dialog.benchIndex}:${dialog.speciesCode}"
        val updatedCells = _uiState.value.cellValues.toMutableMap()
        if (count > 0) updatedCells[cellKey] = count else updatedCells.remove(cellKey)

        val updatedNotes = _uiState.value.rowNotes.toMutableMap()
        if (dialog.notes.isNotBlank()) {
            updatedNotes["${dialog.bayIndex}:${dialog.benchIndex}"] = dialog.notes
        }

        _uiState.value = _uiState.value.copy(
            cellValues = updatedCells,
            rowNotes = updatedNotes,
            dialogState = null
        )

        // Sync to backend (offline-first via repository)
        viewModelScope.launch {
            sessionRepository.upsertObservation(
                sessionId = currentSessionId,
                request = UpsertObservationRequestDto(
                    sessionTargetId = currentTargetId,
                    speciesCode = dialog.speciesCode,
                    bayIndex = dialog.bayIndex,
                    bayTag = dialog.bayTag,
                    benchIndex = dialog.benchIndex,
                    benchTag = dialog.benchTag,
                    spotIndex = 1,
                    count = count,
                    notes = dialog.notes.ifBlank { null },
                    clientRequestId = java.util.UUID.randomUUID().toString()
                )
            )
        }
    }

    fun dismissDialog() {
        _uiState.value = _uiState.value.copy(dialogState = null)
    }

    private fun generateTags(prefix: String, count: Int): List<String> {
        if (prefix == "Bay" && count <= 26) {
            return (0 until count).map { ('A' + it).toString() }
        }
        return (1..count).map { "$prefix-$it" }
    }
}
