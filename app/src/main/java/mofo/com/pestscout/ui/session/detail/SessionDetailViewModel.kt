package mofo.com.pestscout.ui.session.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.ScoutingSessionDetailDto
import mofo.com.pestscout.data.remote.dto.SubmitSessionRequestDto
import mofo.com.pestscout.data.repository.AuthRepository
import mofo.com.pestscout.data.repository.SessionRepository
import mofo.com.pestscout.util.Resource
import javax.inject.Inject

data class SessionDetailUiState(
    val session: ScoutingSessionDetailDto? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val userRole: String = "SCOUT",
    val showSubmitDialog: Boolean = false,
    val actionInProgress: Boolean = false
)

@HiltViewModel
class SessionDetailViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionDetailUiState())
    val uiState: StateFlow<SessionDetailUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = _uiState.value.copy(
            userRole = authRepository.getUserRole() ?: "SCOUT"
        )
    }

    fun loadSession(sessionId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val result = sessionRepository.getSession(sessionId)) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(
                    session = result.data,
                    isLoading = false
                )

                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.message
                )

                is Resource.Loading -> {}
            }
        }
    }

    fun startSession(sessionId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(actionInProgress = true)
            when (val result = sessionRepository.startSession(sessionId)) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(
                    session = result.data,
                    actionInProgress = false
                )

                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    actionInProgress = false,
                    errorMessage = result.message
                )

                is Resource.Loading -> {}
            }
        }
    }

    fun submitSession(sessionId: String) {
        _uiState.value = _uiState.value.copy(showSubmitDialog = true)
    }

    fun dismissSubmitDialog() {
        _uiState.value = _uiState.value.copy(showSubmitDialog = false)
    }

    fun confirmSubmit(sessionId: String) {
        val session = _uiState.value.session ?: return
        val version = session.version ?: 0L

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(showSubmitDialog = false, actionInProgress = true)
            val result = sessionRepository.submitSession(
                sessionId = sessionId,
                request = SubmitSessionRequestDto(
                    version = version,
                    confirmationAcknowledged = true,
                    actorName = authRepository.getUserDisplayName()
                )
            )
            when (result) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(
                    session = result.data,
                    actionInProgress = false
                )

                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    actionInProgress = false,
                    errorMessage = result.message
                )

                is Resource.Loading -> {}
            }
        }
    }
}
