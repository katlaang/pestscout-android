package mofo.com.pestscout.ui.profile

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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.UpdateUserRequestDto
import mofo.com.pestscout.data.remote.dto.UserDto
import mofo.com.pestscout.data.repository.AuthRepository
import mofo.com.pestscout.util.Resource
import javax.inject.Inject

data class ProfileState(
    val isLoading: Boolean = false,
    val user: UserDto? = null,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            when (val result = authRepository.getCurrentUser()) {
                is Resource.Success -> _state.value = _state.value.copy(isLoading = false, user = result.data)
                is Resource.Error -> _state.value = _state.value.copy(isLoading = false, error = result.message)
                is Resource.Loading -> {}
            }
        }
    }

    fun updateProfile(firstName: String, lastName: String, phoneNumber: String, country: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isSaving = true, error = null, saveSuccess = false)
            val request = UpdateUserRequestDto(
                firstName = firstName.ifBlank { null },
                lastName = lastName.ifBlank { null },
                phoneNumber = phoneNumber.ifBlank { null },
                country = country.ifBlank { null }
            )
            when (val result = authRepository.updateCurrentUser(request)) {
                is Resource.Success -> _state.value =
                    _state.value.copy(isSaving = false, user = result.data, saveSuccess = true)

                is Resource.Error -> _state.value = _state.value.copy(isSaving = false, error = result.message)
                is Resource.Loading -> {}
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var firstName by remember(state.user) { mutableStateOf(state.user?.firstName ?: "") }
    var lastName by remember(state.user) { mutableStateOf(state.user?.lastName ?: "") }
    var phoneNumber by remember(state.user) { mutableStateOf(state.user?.phoneNumber ?: "") }
    var country by remember(state.user) { mutableStateOf(state.user?.country ?: "") }
    var isEditing by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // User info card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(state.user?.email ?: "", style = MaterialTheme.typography.titleMedium)
                            Text(
                                state.user?.role ?: "", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    state.user?.customerNumber?.let {
                        Text(
                            "Customer #: $it", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Password expiry warning
            state.user?.passwordExpiryWarningMessage?.let { warning ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text(warning, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Editable fields
            OutlinedTextField(
                value = firstName, onValueChange = { firstName = it; isEditing = true },
                label = { Text("First Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = lastName, onValueChange = { lastName = it; isEditing = true },
                label = { Text("Last Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = phoneNumber, onValueChange = { phoneNumber = it; isEditing = true },
                label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = country, onValueChange = { country = it; isEditing = true },
                label = { Text("Country") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            if (state.saveSuccess) {
                Text(
                    "Profile updated successfully", color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (isEditing) {
                Button(
                    onClick = {
                        viewModel.updateProfile(firstName, lastName, phoneNumber, country)
                        isEditing = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving
                ) {
                    if (state.isSaving) CircularProgressIndicator(Modifier.size(20.dp))
                    else Text("Save Changes")
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Actions
            OutlinedButton(onClick = onChangePassword, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Change Password")
            }

            OutlinedButton(
                onClick = { viewModel.logout(); onLogout() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Log Out")
            }
        }
    }
}
