package mofo.com.pestscout.ui.session.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.ScoutingSessionDetailDto
import mofo.com.pestscout.data.repository.AuthRepository
import mofo.com.pestscout.data.repository.SessionRepository
import mofo.com.pestscout.util.Resource
import javax.inject.Inject

data class SessionListUiState(
    val sessions: List<ScoutingSessionDetailDto> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val canCreateSession: Boolean = false
)

@HiltViewModel
class SessionListViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionListUiState())
    val uiState: StateFlow<SessionListUiState> = _uiState.asStateFlow()

    fun loadSessions(farmId: String) {
        val role = authRepository.getUserRole()
        _uiState.value = _uiState.value.copy(
            canCreateSession = role in listOf("SUPER_ADMIN", "FARM_ADMIN", "MANAGER")
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = sessionRepository.listSessions(farmId)) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    sessions = result.data ?: emptyList()
                )

                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.message
                )

                is Resource.Loading -> {}
            }
        }
    }
}
