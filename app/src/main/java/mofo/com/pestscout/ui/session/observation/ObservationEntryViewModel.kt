package mofo.com.pestscout.ui.session.observation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.FieldBlockDto
import mofo.com.pestscout.data.remote.dto.GreenhouseDto
import mofo.com.pestscout.data.remote.dto.SessionSectionDto
import mofo.com.pestscout.data.remote.dto.UpsertObservationRequestDto
import mofo.com.pestscout.data.repository.FarmRepository
import mofo.com.pestscout.data.repository.SessionRepository
import mofo.com.pestscout.util.Resource

data class GridRow(
    val bayIndex: Int,
    val bayTag: String,
    val benchIndex: Int,
    val benchTag: String,
    val showBayLabel: Boolean
)

data class ObservationUiState(
    val isLoading: Boolean = true,
    val sectionName: String? = null,
    val sectionSize: String? = null,
    val gridRows: List<GridRow> = emptyList(),
    val cellValues: Map<String, Int> = emptyMap(),
    val cellTexts: Map<String, String> = emptyMap(),
    val rowRemarks: Map<String, String> = emptyMap(),
    val pendingCount: Int = 0,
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
    private var pendingObservationsJob: Job? = null
    private val saveJobsByCell = mutableMapOf<String, Job>()
    private val rowRemarksByKey = mutableMapOf<String, String>()

    fun loadSession(sessionId: String, targetId: String) {
        currentSessionId = sessionId
        currentTargetId = targetId

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            when (val result = sessionRepository.getSession(sessionId)) {
                is Resource.Success -> {
                    val session = result.data
                    val section = session.sections.find { it.targetId == targetId }
                    if (section == null) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Section not found"
                        )
                        return@launch
                    }

                    val greenhouses = when (val greenhouseResult = farmRepository.listGreenhouses(session.farmId)) {
                        is Resource.Success -> greenhouseResult.data.orEmpty()
                        else -> emptyList()
                    }
                    val fieldBlocks = when (val fieldBlockResult = farmRepository.listFieldBlocks(session.farmId)) {
                        is Resource.Success -> fieldBlockResult.data.orEmpty()
                        else -> emptyList()
                    }

                    val greenhouse = greenhouses.find { it.id == section.greenhouseId }
                    val fieldBlock = fieldBlocks.find { it.id == section.fieldBlockId }
                    val bayTags = resolveBayTags(section, greenhouse, fieldBlock)
                    val benchTags = resolveBenchTags(section, greenhouse)

                    val gridRows = buildGridRows(bayTags, benchTags)
                    val cellValues = mutableMapOf<String, Int>()
                    val cellTexts = mutableMapOf<String, String>()
                    val rowRemarks = mutableMapOf<String, String>()
                    rowRemarksByKey.clear()

                    section.observations.forEach { observation ->
                        if (
                            observation.bayIndex != null &&
                            observation.benchIndex != null &&
                            observation.speciesCode != null
                        ) {
                            val cellKey = buildCellKey(
                                observation.bayIndex,
                                observation.benchIndex,
                                observation.speciesCode
                            )
                            if (observation.count > 0) {
                                cellValues[cellKey] = observation.count
                                cellTexts[cellKey] = observation.count.toString()
                            }

                            val rowKey = buildRowKey(observation.bayIndex, observation.benchIndex)
                            val note = observation.notes?.trim().orEmpty()
                            if (note.isNotBlank() && rowRemarks[rowKey].isNullOrBlank()) {
                                rowRemarks[rowKey] = note
                                rowRemarksByKey[rowKey] = note
                            }
                        }
                    }

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        sectionName = resolveSectionName(section, greenhouse, fieldBlock),
                        sectionSize = buildSectionSizeLabel(section, greenhouse, fieldBlock, bayTags, benchTags),
                        gridRows = gridRows,
                        cellValues = cellValues,
                        cellTexts = cellTexts,
                        rowRemarks = rowRemarks,
                        errorMessage = null
                    )
                }

                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }

                is Resource.Loading -> Unit
            }
        }

        pendingObservationsJob?.cancel()
        pendingObservationsJob = viewModelScope.launch {
            sessionRepository.getPendingObservations().collect { observations ->
                val pending = observations.count { it.sessionId == sessionId }
                _uiState.value = _uiState.value.copy(pendingCount = pending)
            }
        }
    }

    fun onCellTextChange(
        bayIndex: Int,
        bayTag: String,
        benchIndex: Int,
        benchTag: String,
        speciesCode: String,
        text: String
    ) {
        val filtered = text.filter { it.isDigit() }
        val cellKey = buildCellKey(bayIndex, benchIndex, speciesCode)
        val updatedCells = _uiState.value.cellValues.toMutableMap()
        val updatedTexts = _uiState.value.cellTexts.toMutableMap()

        if (filtered.isBlank()) {
            updatedCells.remove(cellKey)
            updatedTexts.remove(cellKey)
        } else {
            filtered.toIntOrNull()?.let { count ->
                if (count > 0) {
                    updatedCells[cellKey] = count
                } else {
                    updatedCells.remove(cellKey)
                }
            }
            updatedTexts[cellKey] = filtered
        }

        _uiState.value = _uiState.value.copy(
            cellValues = updatedCells,
            cellTexts = updatedTexts,
            errorMessage = null
        )

        scheduleCellSave(
            bayIndex = bayIndex,
            bayTag = bayTag,
            benchIndex = benchIndex,
            benchTag = benchTag,
            speciesCode = speciesCode
        )
    }

    fun commitCellValue(
        bayIndex: Int,
        bayTag: String,
        benchIndex: Int,
        benchTag: String,
        speciesCode: String
    ) {
        val cellKey = buildCellKey(bayIndex, benchIndex, speciesCode)
        saveJobsByCell.remove(cellKey)?.cancel()
        viewModelScope.launch {
            persistCellValue(
                bayIndex = bayIndex,
                bayTag = bayTag,
                benchIndex = benchIndex,
                benchTag = benchTag,
                speciesCode = speciesCode
            )
        }
    }

    fun onRowRemarkChange(
        bayIndex: Int,
        benchIndex: Int,
        text: String,
        defaultSpeciesCode: String
    ) {
        val rowKey = buildRowKey(bayIndex, benchIndex)
        val sanitized = text.trimStart().take(500)
        val updatedRemarks = _uiState.value.rowRemarks.toMutableMap()

        if (sanitized.isBlank()) {
            updatedRemarks.remove(rowKey)
            rowRemarksByKey.remove(rowKey)
        } else {
            updatedRemarks[rowKey] = sanitized
            rowRemarksByKey[rowKey] = sanitized
        }

        _uiState.value = _uiState.value.copy(
            rowRemarks = updatedRemarks,
            errorMessage = null
        )

        scheduleRowRemarkSave(
            bayIndex = bayIndex,
            benchIndex = benchIndex,
            defaultSpeciesCode = defaultSpeciesCode
        )
    }

    fun commitRowRemark(
        bayIndex: Int,
        bayTag: String,
        benchIndex: Int,
        benchTag: String,
        defaultSpeciesCode: String
    ) {
        val jobKey = buildRemarkJobKey(bayIndex, benchIndex)
        saveJobsByCell.remove(jobKey)?.cancel()
        viewModelScope.launch {
            persistRowRemark(
                bayIndex = bayIndex,
                bayTag = bayTag,
                benchIndex = benchIndex,
                benchTag = benchTag,
                defaultSpeciesCode = defaultSpeciesCode
            )
        }
    }

    override fun onCleared() {
        pendingObservationsJob?.cancel()
        saveJobsByCell.values.forEach { it.cancel() }
        saveJobsByCell.clear()
        super.onCleared()
    }

    private fun buildGridRows(bayTags: List<String>, benchTags: List<String>): List<GridRow> {
        return bayTags.flatMapIndexed { bayIndex, bayTag ->
            benchTags.mapIndexed { benchIndex, benchTag ->
                GridRow(
                    bayIndex = bayIndex + 1,
                    bayTag = bayTag,
                    benchIndex = benchIndex + 1,
                    benchTag = benchTag,
                    showBayLabel = benchIndex == 0
                )
            }
        }
    }

    private fun resolveBayTags(
        section: SessionSectionDto,
        greenhouse: GreenhouseDto?,
        fieldBlock: FieldBlockDto?
    ): List<String> {
        return when {
            section.bayTags.isNotEmpty() -> section.bayTags
            greenhouse?.bayTags?.isNotEmpty() == true -> greenhouse.bayTags
            greenhouse?.bays?.isNotEmpty() == true -> greenhouse.bays.map { it.bayTag }
            fieldBlock?.bayTags?.isNotEmpty() == true -> fieldBlock.bayTags
            greenhouse?.bayCount != null -> generateNumericTags("Bay", greenhouse.bayCount)
            fieldBlock?.bayCount != null -> generateNumericTags("Bay", fieldBlock.bayCount)
            else -> listOf("Bay 1")
        }
    }

    private fun resolveBenchTags(section: SessionSectionDto, greenhouse: GreenhouseDto?): List<String> {
        return when {
            section.benchTags.isNotEmpty() -> section.benchTags
            greenhouse?.benchTags?.isNotEmpty() == true -> greenhouse.benchTags
            greenhouse?.bays?.firstOrNull()?.bedTags?.isNotEmpty() == true -> greenhouse.bays.first().bedTags
            greenhouse?.benchesPerBay != null -> generateNumericTags("Bed", greenhouse.benchesPerBay)
            else -> listOf("Bed 1")
        }
    }

    private fun resolveSectionName(
        section: SessionSectionDto,
        greenhouse: GreenhouseDto?,
        fieldBlock: FieldBlockDto?
    ): String {
        return greenhouse?.name
            ?: fieldBlock?.name
            ?: section.greenhouseId
            ?: section.fieldBlockId
            ?: "Section observations"
    }

    private fun buildSectionSizeLabel(
        section: SessionSectionDto,
        greenhouse: GreenhouseDto?,
        fieldBlock: FieldBlockDto?,
        bayTags: List<String>,
        benchTags: List<String>
    ): String? {
        val parts = mutableListOf<String>()
        if (bayTags.isNotEmpty()) {
            parts += "${bayTags.size} ${pluralize("bay", bayTags.size)}"
        }
        if (benchTags.isNotEmpty()) {
            parts += "${benchTags.size} ${pluralize("bed", benchTags.size)}"
        }
        val area = section.areaHectares ?: greenhouse?.areaHectares ?: fieldBlock?.areaHectares
        if (area != null) {
            parts += "${formatNumber(area)} ha"
        }
        return parts.takeIf { it.isNotEmpty() }?.joinToString(" | ")
    }

    private fun buildCellKey(bayIndex: Int, benchIndex: Int, speciesCode: String): String {
        return "$bayIndex:$benchIndex:$speciesCode"
    }

    private fun buildRowKey(bayIndex: Int, benchIndex: Int): String {
        return "$bayIndex:$benchIndex"
    }

    private fun buildObservationClientId(bayIndex: Int, benchIndex: Int, speciesCode: String): String {
        return UUID.nameUUIDFromBytes(
            "$currentTargetId:$bayIndex:$benchIndex:$speciesCode:1".toByteArray()
        ).toString()
    }

    private fun buildRemarkJobKey(bayIndex: Int, benchIndex: Int): String {
        return "remark:${buildRowKey(bayIndex, benchIndex)}"
    }

    private fun scheduleCellSave(
        bayIndex: Int,
        bayTag: String,
        benchIndex: Int,
        benchTag: String,
        speciesCode: String
    ) {
        val cellKey = buildCellKey(bayIndex, benchIndex, speciesCode)
        saveJobsByCell.remove(cellKey)?.cancel()
        saveJobsByCell[cellKey] = viewModelScope.launch {
            delay(500)
            persistCellValue(
                bayIndex = bayIndex,
                bayTag = bayTag,
                benchIndex = benchIndex,
                benchTag = benchTag,
                speciesCode = speciesCode
            )
        }
    }

    private suspend fun persistCellValue(
        bayIndex: Int,
        bayTag: String,
        benchIndex: Int,
        benchTag: String,
        speciesCode: String
    ) {
        val cellKey = buildCellKey(bayIndex, benchIndex, speciesCode)
        val count = _uiState.value.cellTexts[cellKey]?.toIntOrNull() ?: 0

        when (
            val result = sessionRepository.upsertObservation(
                sessionId = currentSessionId,
                request = UpsertObservationRequestDto(
                    sessionTargetId = currentTargetId,
                    speciesCode = speciesCode,
                    bayIndex = bayIndex,
                    bayTag = bayTag,
                    benchIndex = benchIndex,
                    benchTag = benchTag,
                    spotIndex = 1,
                    count = count,
                    notes = rowRemarksByKey[buildRowKey(bayIndex, benchIndex)]?.ifBlank { null },
                    clientRequestId = buildObservationClientId(bayIndex, benchIndex, speciesCode)
                )
            )
        ) {
            is Resource.Error -> {
                _uiState.value = _uiState.value.copy(errorMessage = result.message)
            }

            else -> Unit
        }
    }

    private fun scheduleRowRemarkSave(
        bayIndex: Int,
        benchIndex: Int,
        defaultSpeciesCode: String
    ) {
        val jobKey = buildRemarkJobKey(bayIndex, benchIndex)
        saveJobsByCell.remove(jobKey)?.cancel()
        saveJobsByCell[jobKey] = viewModelScope.launch {
            delay(500)
            persistRowRemark(
                bayIndex = bayIndex,
                bayTag = "",
                benchIndex = benchIndex,
                benchTag = "",
                defaultSpeciesCode = defaultSpeciesCode
            )
        }
    }

    private suspend fun persistRowRemark(
        bayIndex: Int,
        bayTag: String,
        benchIndex: Int,
        benchTag: String,
        defaultSpeciesCode: String
    ) {
        val rowKey = buildRowKey(bayIndex, benchIndex)
        val remark = rowRemarksByKey[rowKey]?.trim().orEmpty()
        val speciesCode = findPrimarySpeciesCodeForRow(bayIndex, benchIndex) ?: defaultSpeciesCode
        val count = _uiState.value.cellTexts[buildCellKey(bayIndex, benchIndex, speciesCode)]?.toIntOrNull() ?: 0

        when (
            val result = sessionRepository.upsertObservation(
                sessionId = currentSessionId,
                request = UpsertObservationRequestDto(
                    sessionTargetId = currentTargetId,
                    speciesCode = speciesCode,
                    bayIndex = bayIndex,
                    bayTag = bayTag,
                    benchIndex = benchIndex,
                    benchTag = benchTag,
                    spotIndex = 1,
                    count = count,
                    notes = remark.ifBlank { null },
                    clientRequestId = buildObservationClientId(bayIndex, benchIndex, speciesCode)
                )
            )
        ) {
            is Resource.Error -> {
                _uiState.value = _uiState.value.copy(errorMessage = result.message)
            }

            else -> Unit
        }
    }

    private fun findPrimarySpeciesCodeForRow(bayIndex: Int, benchIndex: Int): String? {
        val rowPrefix = "${buildRowKey(bayIndex, benchIndex)}:"
        return _uiState.value.cellValues.keys.firstOrNull { it.startsWith(rowPrefix) }?.substringAfterLast(':')
    }

    private fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            value.toString()
        }
    }

    private fun generateNumericTags(prefix: String, count: Int): List<String> {
        return (1..count).map { "$prefix $it" }
    }

    private fun pluralize(word: String, count: Int): String {
        return if (count == 1) word else "${word}s"
    }
}
