package mofo.com.pestscout.ui.session.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.FieldBlockDto
import mofo.com.pestscout.data.remote.dto.GreenhouseDto
import mofo.com.pestscout.data.remote.dto.PhotoMetadataRequestDto
import mofo.com.pestscout.data.remote.dto.PhotoUploadConfirmDto
import mofo.com.pestscout.data.remote.dto.ScoutingPhotoDto
import mofo.com.pestscout.data.remote.dto.ScoutingSessionDetailDto
import mofo.com.pestscout.data.remote.dto.SessionSectionDto
import mofo.com.pestscout.data.remote.dto.SubmitSessionRequestDto
import mofo.com.pestscout.data.remote.dto.UpdateSessionRequestDto
import mofo.com.pestscout.data.repository.AuthRepository
import mofo.com.pestscout.data.repository.FarmRepository
import mofo.com.pestscout.data.repository.PhotoRepository
import mofo.com.pestscout.data.repository.SessionRepository
import mofo.com.pestscout.util.HotspotIssueNote
import mofo.com.pestscout.util.Resource
import mofo.com.pestscout.util.SessionNotesCodec

data class SectionDisplayInfo(
    val name: String,
    val sizeLabel: String? = null
)

data class HotspotIssueInput(
    val id: String? = null,
    val title: String,
    val bayTag: String = "",
    val benchTag: String = "",
    val note: String = ""
)

data class SessionDetailUiState(
    val session: ScoutingSessionDetailDto? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val userRole: String = "SCOUT",
    val showSubmitDialog: Boolean = false,
    val actionInProgress: Boolean = false,
    val sectionDisplayInfo: Map<String, SectionDisplayInfo> = emptyMap(),
    val notesText: String? = null,
    val hotspotIssues: List<HotspotIssueNote> = emptyList(),
    val sessionPhotosById: Map<String, ScoutingPhotoDto> = emptyMap()
)

@HiltViewModel
class SessionDetailViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val authRepository: AuthRepository,
    private val farmRepository: FarmRepository,
    private val photoRepository: PhotoRepository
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
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = sessionRepository.getSession(sessionId)) {
                is Resource.Success -> {
                    updateUiFromSession(
                        session = result.data,
                        refreshSectionInfo = true,
                        refreshPhotos = true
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

    fun startSession(sessionId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(actionInProgress = true, errorMessage = null)
            when (val result = sessionRepository.startSession(sessionId)) {
                is Resource.Success -> {
                    updateUiFromSession(session = result.data)
                }

                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        actionInProgress = false,
                        errorMessage = result.message
                    )
                }

                is Resource.Loading -> Unit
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
            _uiState.value = _uiState.value.copy(
                showSubmitDialog = false,
                actionInProgress = true,
                errorMessage = null
            )
            when (
                val result = sessionRepository.submitSession(
                    sessionId = sessionId,
                    request = SubmitSessionRequestDto(
                        version = version,
                        confirmationAcknowledged = true,
                        actorName = authRepository.getUserDisplayName()
                    )
                )
            ) {
                is Resource.Success -> {
                    updateUiFromSession(session = result.data)
                }

                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        actionInProgress = false,
                        errorMessage = result.message
                    )
                }

                is Resource.Loading -> Unit
            }
        }
    }

    fun updateWeather(
        sessionId: String,
        temperatureCelsius: Double?,
        relativeHumidityPercent: Double?,
        observationTime: String?,
        weatherNotes: String?
    ) {
        val session = _uiState.value.session ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(actionInProgress = true, errorMessage = null)
            when (
                val result = sessionRepository.updateSession(
                    sessionId = sessionId,
                    request = UpdateSessionRequestDto(
                        version = session.version,
                        temperatureCelsius = temperatureCelsius,
                        relativeHumidityPercent = relativeHumidityPercent,
                        observationTime = observationTime,
                        weatherNotes = weatherNotes
                    )
                )
            ) {
                is Resource.Success -> {
                    updateUiFromSession(session = result.data)
                }

                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        actionInProgress = false,
                        errorMessage = result.message
                    )
                }

                is Resource.Loading -> Unit
            }
        }
    }

    fun saveHotspotIssue(sessionId: String, input: HotspotIssueInput) {
        val session = _uiState.value.session ?: return
        val title = input.title.trim()
        if (title.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Hotspot title is required")
            return
        }

        val currentIssue = input.id?.let { issueId ->
            _uiState.value.hotspotIssues.find { it.id == issueId }
        }
        val updatedIssue = HotspotIssueNote(
            id = currentIssue?.id ?: input.id ?: UUID.randomUUID().toString(),
            title = title,
            bayTag = input.bayTag.trim(),
            benchTag = input.benchTag.trim(),
            note = input.note.trim().take(500),
            photoIds = currentIssue?.photoIds.orEmpty(),
            rawJson = currentIssue?.rawJson
        )
        val updatedIssues = _uiState.value.hotspotIssues
            .filterNot { it.id == updatedIssue.id } + updatedIssue

        persistHotspotIssues(
            sessionId = sessionId,
            session = session,
            hotspotIssues = updatedIssues
        )
    }

    fun deleteHotspotIssue(sessionId: String, issueId: String) {
        val session = _uiState.value.session ?: return
        val issue = _uiState.value.hotspotIssues.find { it.id == issueId } ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(actionInProgress = true, errorMessage = null)

            for (photoId in issue.photoIds) {
                when (val deleteResult = photoRepository.deletePhoto(sessionId, photoId)) {
                    is Resource.Success -> Unit
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            actionInProgress = false,
                            errorMessage = deleteResult.message
                        )
                        return@launch
                    }
                    is Resource.Loading -> Unit
                }
            }

            persistHotspotIssuesInternal(
                sessionId = sessionId,
                session = session,
                hotspotIssues = _uiState.value.hotspotIssues.filterNot { it.id == issueId },
                refreshPhotos = true
            )
        }
    }

    fun uploadHotspotPhoto(sessionId: String, issueId: String, file: File) {
        val session = _uiState.value.session ?: return
        val issue = _uiState.value.hotspotIssues.find { it.id == issueId }
        if (issue == null) {
            _uiState.value = _uiState.value.copy(errorMessage = "Save the hotspot before adding photos")
            return
        }
        if (issue.photoIds.size >= 5) {
            _uiState.value = _uiState.value.copy(errorMessage = "A hotspot can only have up to 5 photos")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(actionInProgress = true, errorMessage = null)
            val localPhotoId = UUID.randomUUID().toString()

            val registerResult = photoRepository.registerPhoto(
                PhotoMetadataRequestDto(
                    sessionId = sessionId,
                    bayTag = issue.bayTag.ifBlank { null },
                    benchTag = issue.benchTag.ifBlank { null },
                    localPhotoId = localPhotoId,
                    purpose = "HOTSPOT_ISSUE:$issueId",
                    sourceType = "MOBILE_APP",
                    capturedAt = Instant.now().toString()
                )
            )
            val registerResponse = when (registerResult) {
                is Resource.Success -> registerResult.data
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        actionInProgress = false,
                        errorMessage = registerResult.message
                    )
                    file.delete()
                    return@launch
                }
                is Resource.Loading -> null
            } ?: run {
                _uiState.value = _uiState.value.copy(
                    actionInProgress = false,
                    errorMessage = "Photo registration failed"
                )
                file.delete()
                return@launch
            }

            when (val uploadResult = photoRepository.uploadRegisteredPhoto(registerResponse, file)) {
                is Resource.Success -> Unit
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        actionInProgress = false,
                        errorMessage = uploadResult.message
                    )
                    file.delete()
                    return@launch
                }
                is Resource.Loading -> Unit
            }

            val confirmPhoto = when (
                val confirmResult = photoRepository.confirmUpload(
                    PhotoUploadConfirmDto(
                        sessionId = sessionId,
                        localPhotoId = localPhotoId,
                        objectKey = registerResponse.objectKey
                    )
                )
            ) {
                is Resource.Success -> confirmResult.data
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        actionInProgress = false,
                        errorMessage = confirmResult.message
                    )
                    file.delete()
                    return@launch
                }
                is Resource.Loading -> null
            }

            if (confirmPhoto == null) {
                _uiState.value = _uiState.value.copy(
                    actionInProgress = false,
                    errorMessage = "Photo confirmation failed"
                )
                file.delete()
                return@launch
            }

            val updatedIssues = _uiState.value.hotspotIssues.map { hotspot ->
                if (hotspot.id == issueId) {
                    hotspot.copy(photoIds = (hotspot.photoIds + confirmPhoto.id).distinct())
                } else {
                    hotspot
                }
            }

            persistHotspotIssuesInternal(
                sessionId = sessionId,
                session = session,
                hotspotIssues = updatedIssues,
                refreshPhotos = true
            )
            file.delete()
        }
    }

    fun deleteHotspotPhoto(sessionId: String, issueId: String, photoId: String) {
        val session = _uiState.value.session ?: return
        val issue = _uiState.value.hotspotIssues.find { it.id == issueId } ?: return
        if (!issue.photoIds.contains(photoId)) {
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(actionInProgress = true, errorMessage = null)
            when (val deleteResult = photoRepository.deletePhoto(sessionId, photoId)) {
                is Resource.Success -> {
                    val updatedIssues = _uiState.value.hotspotIssues.map { hotspot ->
                        if (hotspot.id == issueId) {
                            hotspot.copy(photoIds = hotspot.photoIds.filterNot { it == photoId })
                        } else {
                            hotspot
                        }
                    }
                    persistHotspotIssuesInternal(
                        sessionId = sessionId,
                        session = session,
                        hotspotIssues = updatedIssues,
                        refreshPhotos = true
                    )
                }

                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        actionInProgress = false,
                        errorMessage = deleteResult.message
                    )
                }

                is Resource.Loading -> Unit
            }
        }
    }

    private fun persistHotspotIssues(
        sessionId: String,
        session: ScoutingSessionDetailDto,
        hotspotIssues: List<HotspotIssueNote>
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(actionInProgress = true, errorMessage = null)
            persistHotspotIssuesInternal(sessionId, session, hotspotIssues)
        }
    }

    private suspend fun persistHotspotIssuesInternal(
        sessionId: String,
        session: ScoutingSessionDetailDto,
        hotspotIssues: List<HotspotIssueNote>,
        refreshPhotos: Boolean = false
    ) {
        when (
            val result = sessionRepository.updateSession(
                sessionId = sessionId,
                request = UpdateSessionRequestDto(
                    version = session.version,
                    notes = SessionNotesCodec.mergeHotspotIssues(session.notes, hotspotIssues)
                )
            )
        ) {
            is Resource.Success -> {
                updateUiFromSession(
                    session = result.data,
                    refreshPhotos = refreshPhotos
                )
            }

            is Resource.Error -> {
                _uiState.value = _uiState.value.copy(
                    actionInProgress = false,
                    errorMessage = result.message
                )
            }

            is Resource.Loading -> Unit
        }
    }

    private suspend fun updateUiFromSession(
        session: ScoutingSessionDetailDto,
        refreshSectionInfo: Boolean = false,
        refreshPhotos: Boolean = false,
        errorMessage: String? = null
    ) {
        val currentState = _uiState.value
        val sectionInfo = if (
            refreshSectionInfo ||
            currentState.sectionDisplayInfo.isEmpty() ||
            currentState.session?.id != session.id
        ) {
            loadSectionDisplayInfo(session)
        } else {
            currentState.sectionDisplayInfo
        }
        val (sessionPhotosById, photoError) = if (
            refreshPhotos ||
            currentState.sessionPhotosById.isEmpty() ||
            currentState.session?.id != session.id
        ) {
            loadSessionPhotosById(session.id)
        } else {
            currentState.sessionPhotosById to null
        }
        val parsedNotes = SessionNotesCodec.parse(session.notes)

        _uiState.value = currentState.copy(
            session = session,
            isLoading = false,
            actionInProgress = false,
            errorMessage = errorMessage ?: photoError,
            sectionDisplayInfo = sectionInfo,
            notesText = parsedNotes.plainText,
            hotspotIssues = parsedNotes.hotspotIssues,
            sessionPhotosById = sessionPhotosById
        )
    }

    private suspend fun loadSessionPhotosById(
        sessionId: String
    ): Pair<Map<String, ScoutingPhotoDto>, String?> {
        return when (val result = photoRepository.listSessionPhotos(sessionId)) {
            is Resource.Success -> result.data.orEmpty().associateBy { it.id } to null
            is Resource.Error -> emptyMap<String, ScoutingPhotoDto>() to result.message
            is Resource.Loading -> emptyMap<String, ScoutingPhotoDto>() to null
        }
    }

    private suspend fun loadSectionDisplayInfo(
        session: ScoutingSessionDetailDto
    ): Map<String, SectionDisplayInfo> {
        val greenhouses = when (val greenhouseResult = farmRepository.listGreenhouses(session.farmId)) {
            is Resource.Success -> greenhouseResult.data.orEmpty()
            else -> emptyList()
        }
        val fieldBlocks = when (val fieldBlockResult = farmRepository.listFieldBlocks(session.farmId)) {
            is Resource.Success -> fieldBlockResult.data.orEmpty()
            else -> emptyList()
        }

        val greenhouseById = greenhouses.associateBy { it.id }
        val fieldBlockById = fieldBlocks.associateBy { it.id }

        return session.sections.associate { section ->
            val greenhouse = section.greenhouseId?.let(greenhouseById::get)
            val fieldBlock = section.fieldBlockId?.let(fieldBlockById::get)
            section.targetId to SectionDisplayInfo(
                name = greenhouse?.name
                    ?: fieldBlock?.name
                    ?: section.greenhouseId
                    ?: section.fieldBlockId
                    ?: "Section",
                sizeLabel = buildSectionSizeLabel(section, greenhouse, fieldBlock)
            )
        }
    }

    private fun buildSectionSizeLabel(
        section: SessionSectionDto,
        greenhouse: GreenhouseDto?,
        fieldBlock: FieldBlockDto?
    ): String? {
        val bayCount = when {
            section.bayTags.isNotEmpty() -> section.bayTags.size
            greenhouse?.bayTags?.isNotEmpty() == true -> greenhouse.bayTags.size
            greenhouse?.bayCount != null -> greenhouse.bayCount
            fieldBlock?.bayTags?.isNotEmpty() == true -> fieldBlock.bayTags.size
            fieldBlock?.bayCount != null -> fieldBlock.bayCount
            else -> null
        }
        val benchCount = when {
            section.benchTags.isNotEmpty() -> section.benchTags.size
            greenhouse?.benchTags?.isNotEmpty() == true -> greenhouse.benchTags.size
            greenhouse?.benchesPerBay != null -> greenhouse.benchesPerBay
            else -> null
        }
        val area = section.areaHectares ?: greenhouse?.areaHectares ?: fieldBlock?.areaHectares

        val parts = mutableListOf<String>()
        if (bayCount != null) {
            parts += "$bayCount ${pluralize("bay", bayCount)}"
        }
        if (benchCount != null) {
            parts += "$benchCount ${pluralize("bed", benchCount)}"
        }
        if (area != null) {
            parts += "${formatNumber(area)} ha"
        }

        return parts.takeIf { it.isNotEmpty() }?.joinToString(" | ")
    }

    private fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            value.toString()
        }
    }

    private fun pluralize(word: String, count: Int): String {
        return if (count == 1) word else "${word}s"
    }
}
