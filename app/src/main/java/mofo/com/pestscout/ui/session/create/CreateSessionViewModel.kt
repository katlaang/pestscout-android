package mofo.com.pestscout.ui.session.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.*
import mofo.com.pestscout.data.repository.FarmRepository
import mofo.com.pestscout.data.repository.SessionRepository
import mofo.com.pestscout.util.Resource
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import javax.inject.Inject

data class CreateSessionUiState(
    val farmId: String = "",
    val sessionDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val crop: String = "",
    val variety: String = "",
    val notes: String = "",
    val greenhouses: List<GreenhouseDto> = emptyList(),
    val fieldBlocks: List<FieldBlockDto> = emptyList(),
    val isCreating: Boolean = false,
    val errorMessage: String? = null,
    val createdSessionId: String? = null
)

@HiltViewModel
class CreateSessionViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val farmRepository: FarmRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateSessionUiState())
    val uiState: StateFlow<CreateSessionUiState> = _uiState.asStateFlow()

    fun init(farmId: String) {
        _uiState.value = _uiState.value.copy(farmId = farmId)
        loadStructures(farmId)
    }

    private fun loadStructures(farmId: String) {
        viewModelScope.launch {
            val ghResult = farmRepository.listGreenhouses(farmId)
            val fbResult = farmRepository.listFieldBlocks(farmId)

            _uiState.value = _uiState.value.copy(
                greenhouses = if (ghResult is Resource.Success) ghResult.data ?: emptyList() else emptyList(),
                fieldBlocks = if (fbResult is Resource.Success) fbResult.data ?: emptyList() else emptyList()
            )
        }
    }

    fun onDateChange(date: String) {
        _uiState.value = _uiState.value.copy(sessionDate = date, errorMessage = null)
    }

    fun onCropChange(crop: String) {
        _uiState.value = _uiState.value.copy(crop = crop)
    }

    fun onVarietyChange(variety: String) {
        _uiState.value = _uiState.value.copy(variety = variety)
    }

    fun onNotesChange(notes: String) {
        _uiState.value = _uiState.value.copy(notes = notes)
    }

    fun createSession() {
        val state = _uiState.value

        // Validate date
        val parsedDate = try {
            LocalDate.parse(state.sessionDate)
        } catch (e: Exception) {
            _uiState.value = state.copy(errorMessage = "Enter a valid date in YYYY-MM-DD format.")
            return
        }

        val weekNumber = parsedDate.get(WeekFields.ISO.weekOfWeekBasedYear())

        // Build targets from all greenhouses + field blocks
        val targets = mutableListOf<SessionTargetRequestDto>()
        state.greenhouses.forEach { gh ->
            targets.add(SessionTargetRequestDto(greenhouseId = gh.id))
        }
        state.fieldBlocks.forEach { fb ->
            targets.add(SessionTargetRequestDto(fieldBlockId = fb.id))
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isCreating = true, errorMessage = null)

            val request = CreateSessionRequestDto(
                farmId = state.farmId,
                sessionDate = state.sessionDate,
                weekNumber = weekNumber,
                crop = state.crop.ifBlank { null },
                variety = state.variety.ifBlank { null },
                notes = state.notes.ifBlank { null },
                targets = targets.ifEmpty { null },
                status = "DRAFT"
            )

            when (val result = sessionRepository.createSession(request)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isCreating = false,
                        createdSessionId = result.data?.id
                    )
                }

                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isCreating = false,
                        errorMessage = result.message
                    )
                }

                is Resource.Loading -> {}
            }
        }
    }
}
