package mofo.com.pestscout.ui.farm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.local.entity.FarmEntity
import mofo.com.pestscout.data.repository.AuthRepository
import mofo.com.pestscout.data.repository.FarmRepository
import mofo.com.pestscout.util.Resource
import javax.inject.Inject

data class FarmSelectorUiState(
    val farms: List<FarmEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val userRole: String = "SCOUT"
)

@HiltViewModel
class FarmSelectorViewModel @Inject constructor(
    private val farmRepository: FarmRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FarmSelectorUiState())
    val uiState: StateFlow<FarmSelectorUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = _uiState.value.copy(
            userRole = authRepository.getUserRole() ?: "SCOUT"
        )
        observeLocalFarms()
        refresh()
    }

    private fun observeLocalFarms() {
        viewModelScope.launch {
            farmRepository.getLocalFarms().collect { farms ->
                _uiState.value = _uiState.value.copy(farms = farms)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = farmRepository.listFarms()) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }

                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = if (_uiState.value.farms.isEmpty()) result.message else null
                    )
                }

                is Resource.Loading -> {}
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }
}
