package mofo.com.pestscout.ui.session.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.ScoutingSessionDetailDto
import mofo.com.pestscout.data.repository.AuthRepository
import mofo.com.pestscout.data.repository.SessionRepository
import mofo.com.pestscout.util.Resource

data class SessionListUiState(
    val allSessions: List<ScoutingSessionDetailDto> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val canCreateSession: Boolean = false,
    val selectedTab: Int = 0,
    val userRole: String = "SCOUT"
) {
    val activeSessions: List<ScoutingSessionDetailDto>
        get() = allSessions.filter { session ->
            session.status in listOf("NEW", "DRAFT", "IN_PROGRESS", "REOPENED", "INCOMPLETE")
        }

    val completedSessions: List<ScoutingSessionDetailDto>
        get() = allSessions.filter { session ->
            session.status in listOf("SUBMITTED", "COMPLETED")
        }

    val sessions: List<ScoutingSessionDetailDto>
        get() = if (selectedTab == 0) activeSessions else completedSessions
}

@HiltViewModel
class SessionListViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionListUiState())
    val uiState: StateFlow<SessionListUiState> = _uiState.asStateFlow()

    fun loadSessions(farmId: String) {
        val role = authRepository.getUserRole() ?: "SCOUT"
        _uiState.value = _uiState.value.copy(
            canCreateSession = role in listOf("SUPER_ADMIN", "FARM_ADMIN", "MANAGER"),
            userRole = role
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = sessionRepository.listSessions(farmId)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        allSessions = result.data ?: emptyList()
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
    }

    fun selectTab(index: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = index)
    }
}
