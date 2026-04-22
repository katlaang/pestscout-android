package mofo.com.pestscout.ui.heatmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.HeatmapSectionDto
import mofo.com.pestscout.data.remote.dto.SeverityLegendEntryDto
import mofo.com.pestscout.data.repository.AnalyticsRepository
import mofo.com.pestscout.util.Resource
import java.time.LocalDate
import java.time.temporal.WeekFields
import javax.inject.Inject

data class HeatmapUiState(
    val farmId: String = "",
    val farmName: String? = null,
    val week: Int = 1,
    val year: Int = 2024,
    val sections: List<HeatmapSectionDto> = emptyList(),
    val legend: List<SeverityLegendEntryDto> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class HeatmapViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HeatmapUiState())
    val uiState: StateFlow<HeatmapUiState> = _uiState.asStateFlow()

    fun loadHeatmap(farmId: String) {
        val today = LocalDate.now()
        val weekFields = WeekFields.ISO
        val currentWeek = today.get(weekFields.weekOfWeekBasedYear())
        val currentYear = today.get(weekFields.weekBasedYear())

        _uiState.value = _uiState.value.copy(
            farmId = farmId,
            week = currentWeek,
            year = currentYear
        )
        fetchHeatmap(farmId, currentWeek, currentYear)
    }

    fun previousWeek() {
        val state = _uiState.value
        var newWeek = state.week - 1
        var newYear = state.year
        if (newWeek < 1) {
            newYear--
            newWeek = 52
        }
        _uiState.value = state.copy(week = newWeek, year = newYear)
        fetchHeatmap(state.farmId, newWeek, newYear)
    }

    fun nextWeek() {
        val state = _uiState.value
        var newWeek = state.week + 1
        var newYear = state.year
        if (newWeek > 52) {
            newYear++
            newWeek = 1
        }
        _uiState.value = state.copy(week = newWeek, year = newYear)
        fetchHeatmap(state.farmId, newWeek, newYear)
    }

    private fun fetchHeatmap(farmId: String, week: Int, year: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = analyticsRepository.getHeatmap(farmId, week, year)) {
                is Resource.Success -> {
                    val data = result.data
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        farmName = data?.farmName,
                        sections = data?.sections ?: emptyList(),
                        legend = data?.severityLegend ?: emptyList()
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
    }
}
