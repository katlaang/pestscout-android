package mofo.com.pestscout.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.repository.AnalyticsRepository
import mofo.com.pestscout.data.repository.FarmRepository
import mofo.com.pestscout.util.Resource
import javax.inject.Inject

data class DashboardUiState(
    val farmName: String? = null,
    val totalSessions: Int = 0,
    val activeScouts: Int = 0,
    val avgSeverity: Double = 0.0,
    val avgSeverityLastWeek: Double = 0.0,
    val pestsDetected: Int = 0,
    val treatmentsApplied: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val farmRepository: FarmRepository,
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun loadDashboard(farmId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            // Load farm info
            when (val farmResult = farmRepository.getFarm(farmId)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(farmName = farmResult.data?.name)
                }

                is Resource.Error -> {}
                is Resource.Loading -> {}
            }

            // Load dashboard summary from the analytics endpoint
            when (val dashResult = analyticsRepository.getDashboardSummary(farmId)) {
                is Resource.Success -> {
                    val summary = dashResult.data
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        totalSessions = summary?.totalSessions ?: 0,
                        activeScouts = summary?.activeScouts ?: 0,
                        avgSeverity = summary?.averageSeverityThisWeek ?: 0.0,
                        avgSeverityLastWeek = summary?.averageSeverityLastWeek ?: 0.0,
                        pestsDetected = summary?.pestsDetectedThisWeek ?: 0,
                        treatmentsApplied = summary?.treatmentsApplied ?: 0
                    )
                }

                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = dashResult.message
                    )
                }

                is Resource.Loading -> {}
            }
        }
    }
}
