package mofo.com.pestscout.data.repository

import kotlinx.coroutines.flow.Flow
import mofo.com.pestscout.data.local.TokenManager
import mofo.com.pestscout.data.local.dao.FarmDao
import mofo.com.pestscout.data.local.dao.ObservationDao
import mofo.com.pestscout.data.local.dao.SessionDao
import mofo.com.pestscout.data.local.entity.FarmEntity
import mofo.com.pestscout.data.local.entity.ObservationEntity
import mofo.com.pestscout.data.local.entity.SessionEntity
import mofo.com.pestscout.data.remote.api.PestScoutApi
import mofo.com.pestscout.data.remote.dto.*
import mofo.com.pestscout.util.Resource
import mofo.com.pestscout.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

// ═══════════════════════════════════════════════════════════════
// AUTH REPOSITORY
// ═══════════════════════════════════════════════════════════════

@Singleton
class AuthRepository @Inject constructor(
    private val api: PestScoutApi,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Resource<LoginResponseDto> {
        val result = safeApiCall { api.login(LoginRequestDto(email, password)) }
        if (result is Resource.Success) {
            result.data?.let { response ->
                tokenManager.saveTokens(response.token, response.refreshToken)
                tokenManager.saveUserSession(
                    response.user.id, response.user.email,
                    response.user.role, response.user.farmId
                )
            }
        }
        return result
    }

    suspend fun register(request: RegisterRequestDto): Resource<UserDto> =
        safeApiCall { api.register(request) }

    suspend fun changePassword(currentPassword: String, newPassword: String): Resource<Unit> =
        safeApiCall { api.changePassword(ChangePasswordRequestDto(currentPassword, newPassword)) }

    suspend fun forgotPassword(email: String): Resource<ResetAcknowledgementResponseDto> =
        safeApiCall { api.forgotPassword(ForgotPasswordRequestDto(email)) }

    suspend fun resetPassword(request: ResetPasswordRequestDto): Resource<Unit> =
        safeApiCall { api.resetPassword(request) }

    suspend fun getCurrentUser(): Resource<UserDto> =
        safeApiCall { api.getCurrentUser() }

    suspend fun updateCurrentUser(request: UpdateUserRequestDto): Resource<UserDto> =
        safeApiCall { api.updateCurrentUser(request) }

    suspend fun refreshToken(refreshToken: String): Resource<LoginResponseDto> {
        val result = safeApiCall { api.refreshToken(RefreshTokenRequestDto(refreshToken)) }
        if (result is Resource.Success) {
            result.data?.let { response ->
                tokenManager.saveTokens(response.token, response.refreshToken)
            }
        }
        return result
    }

    fun logout() = tokenManager.clearAll()

    fun isLoggedIn() = tokenManager.getAccessToken() != null
    fun getUserRole() = tokenManager.getUserRole()
    fun getUserId() = tokenManager.getUserId()
    fun getUserEmail() = tokenManager.getUserEmail()
    fun getPasswordChangeRequired() = tokenManager.getPasswordChangeRequired()
    fun getUserDisplayName() = tokenManager.getUserDisplayName()
}

// ═══════════════════════════════════════════════════════════════
// USER REPOSITORY (admin-level user management)
// ═══════════════════════════════════════════════════════════════

@Singleton
class UserRepository @Inject constructor(
    private val api: PestScoutApi
) {
    suspend fun getUsers(farmId: String? = null): Resource<List<UserDto>> =
        safeApiCall { api.getUsers(farmId) }

    suspend fun getUserById(userId: String): Resource<UserDto> =
        safeApiCall { api.getUserById(userId) }

    suspend fun getUsersByRole(role: String, farmId: String? = null): Resource<List<UserDto>> =
        safeApiCall { api.getUsersByRole(role, farmId) }

    suspend fun searchUsers(query: String, farmId: String? = null, page: Int = 0): Resource<PagedResponseDto<UserDto>> =
        safeApiCall { api.searchUsers(query, farmId, page) }

    suspend fun updateUser(userId: String, request: UpdateUserRequestDto): Resource<UserDto> =
        safeApiCall { api.updateUser(userId, request) }

    suspend fun deleteUser(userId: String): Resource<Unit> =
        safeApiCall { api.deleteUser(userId) }

    suspend fun getUserStats(farmId: String? = null): Resource<UserStatsDto> =
        safeApiCall { api.getUserStats(farmId) }

    suspend fun createUserProfile(request: RegisterRequestDto): Resource<UserDto> =
        safeApiCall { api.createUserProfile(request) }

    suspend fun reactivateUser(userId: String, temporaryPassword: String): Resource<UserDto> =
        safeApiCall { api.reactivateUser(userId, ReactivateUserRequestDto(temporaryPassword)) }

    suspend fun resetUserTemporaryPassword(userId: String, temporaryPassword: String): Resource<UserDto> =
        safeApiCall { api.resetUserTemporaryPassword(userId, AdminResetUserPasswordRequestDto(temporaryPassword)) }
}

// ═══════════════════════════════════════════════════════════════
// FARM REPOSITORY
// ═══════════════════════════════════════════════════════════════

@Singleton
class FarmRepository @Inject constructor(
    private val api: PestScoutApi,
    private val farmDao: FarmDao
) {
    fun getLocalFarms(): Flow<List<FarmEntity>> = farmDao.getAllFarms()

    suspend fun listFarms(): Resource<List<FarmResponseDto>> {
        val result = safeApiCall { api.listFarms() }
        if (result is Resource.Success) {
            result.data?.forEach { farm ->
                farmDao.upsert(
                    FarmEntity(
                        id = farm.id, name = farm.name, farmTag = farm.farmTag,
                        description = farm.description,
                        country = farm.country, structureType = farm.structureType,
                        subscriptionStatus = farm.subscriptionStatus,
                        subscriptionTier = farm.subscriptionTier,
                        defaultBayCount = farm.defaultBayCount,
                        defaultBenchesPerBay = farm.defaultBenchesPerBay
                    )
                )
            }
        }
        return result
    }

    suspend fun getFarm(farmId: String): Resource<FarmResponseDto> =
        safeApiCall { api.getFarm(farmId) }

    suspend fun createFarm(request: CreateFarmRequestDto): Resource<FarmResponseDto> =
        safeApiCall { api.createFarm(request) }

    suspend fun updateFarm(farmId: String, request: UpdateFarmRequestDto): Resource<FarmResponseDto> =
        safeApiCall { api.updateFarm(farmId, request) }

    suspend fun deleteFarm(farmId: String): Resource<Unit> =
        safeApiCall { api.deleteFarm(farmId) }

    suspend fun getFarmMembers(farmId: String): Resource<List<UserDto>> =
        safeApiCall { api.getFarmMembers(farmId) }

    suspend fun previewFarmLayout(request: FarmLayoutPreviewRequestDto): Resource<FarmLayoutPreviewResponseDto> =
        safeApiCall { api.previewFarmLayout(request) }

    // ── Greenhouses ──

    suspend fun listGreenhouses(farmId: String): Resource<List<GreenhouseDto>> =
        safeApiCall { api.listGreenhouses(farmId) }

    suspend fun createGreenhouse(farmId: String, request: CreateGreenhouseRequestDto): Resource<GreenhouseDto> =
        safeApiCall { api.createGreenhouse(farmId, request) }

    suspend fun updateGreenhouse(greenhouseId: String, request: UpdateGreenhouseRequestDto): Resource<GreenhouseDto> =
        safeApiCall { api.updateGreenhouse(greenhouseId, request) }

    suspend fun deleteGreenhouse(greenhouseId: String): Resource<Unit> =
        safeApiCall { api.deleteGreenhouse(greenhouseId) }

    // ── Field Blocks ──

    suspend fun listFieldBlocks(farmId: String): Resource<List<FieldBlockDto>> =
        safeApiCall { api.listFieldBlocks(farmId) }

    suspend fun createFieldBlock(farmId: String, request: CreateFieldBlockRequestDto): Resource<FieldBlockDto> =
        safeApiCall { api.createFieldBlock(farmId, request) }

    suspend fun updateFieldBlock(fieldBlockId: String, request: UpdateFieldBlockRequestDto): Resource<FieldBlockDto> =
        safeApiCall { api.updateFieldBlock(fieldBlockId, request) }

    suspend fun deleteFieldBlock(fieldBlockId: String): Resource<Unit> =
        safeApiCall { api.deleteFieldBlock(fieldBlockId) }

    // ── Custom Species ──

    suspend fun listCustomSpecies(farmId: String, category: String? = null): Resource<List<CustomSpeciesDto>> =
        safeApiCall { api.listCustomSpecies(farmId, category) }

    suspend fun createCustomSpecies(
        farmId: String,
        request: CreateCustomSpeciesRequestDto
    ): Resource<List<CustomSpeciesDto>> =
        safeApiCall { api.createCustomSpecies(farmId, request) }

    // ── Farm License ──

    suspend fun getFarmLicense(farmId: String): Resource<FarmLicenseResponseDto> =
        safeApiCall { api.getFarmLicense(farmId) }

    suspend fun generateFarmLicense(farmId: String): Resource<FarmLicenseResponseDto> =
        safeApiCall { api.generateFarmLicense(farmId) }

    suspend fun updateFarmLicense(
        farmId: String,
        request: UpdateFarmLicenseRequestDto
    ): Resource<FarmLicenseResponseDto> =
        safeApiCall { api.updateFarmLicense(farmId, request) }

    suspend fun getFarmLicenseHistory(farmId: String): Resource<List<FarmLicenseHistoryResponseDto>> =
        safeApiCall { api.getFarmLicenseHistory(farmId) }

    // ── Farm Features ──

    suspend fun listFarmFeatures(farmId: String): Resource<List<FarmFeatureStatusResponseDto>> =
        safeApiCall { api.listFarmFeatures(farmId) }

    suspend fun updateFarmFeature(
        farmId: String,
        featureKey: String,
        enabled: Boolean
    ): Resource<FarmFeatureStatusResponseDto> =
        safeApiCall { api.updateFarmFeature(farmId, featureKey, UpdateFarmFeatureRequestDto(enabled)) }
}

// ═══════════════════════════════════════════════════════════════
// SESSION REPOSITORY (offline-first)
// ═══════════════════════════════════════════════════════════════

@Singleton
class SessionRepository @Inject constructor(
    private val api: PestScoutApi,
    private val sessionDao: SessionDao,
    private val observationDao: ObservationDao
) {
    fun getLocalSessions(farmId: String): Flow<List<SessionEntity>> =
        sessionDao.getSessionsByFarm(farmId)

    suspend fun listSessions(farmId: String?): Resource<List<ScoutingSessionDetailDto>> =
        safeApiCall { api.listSessions(farmId) }

    suspend fun getSession(sessionId: String): Resource<ScoutingSessionDetailDto> =
        safeApiCall { api.getSession(sessionId) }

    suspend fun createSession(request: CreateSessionRequestDto): Resource<ScoutingSessionDetailDto> =
        safeApiCall { api.createSession(request) }

    suspend fun updateSession(sessionId: String, request: UpdateSessionRequestDto): Resource<ScoutingSessionDetailDto> =
        safeApiCall { api.updateSession(sessionId, request) }

    suspend fun deleteSession(sessionId: String): Resource<Unit> =
        safeApiCall { api.deleteSession(sessionId) }

    suspend fun reuseSession(sessionId: String): Resource<ScoutingSessionDetailDto> =
        safeApiCall { api.reuseSession(sessionId) }

    suspend fun startSession(sessionId: String): Resource<ScoutingSessionDetailDto> =
        safeApiCall { api.startSession(sessionId) }

    suspend fun requestRemoteStart(
        sessionId: String,
        request: RemoteStartSessionRequestDto
    ): Resource<ScoutingSessionDetailDto> =
        safeApiCall { api.requestRemoteStart(sessionId, request) }

    suspend fun acceptRemoteStart(
        sessionId: String,
        request: AcceptRemoteStartRequestDto
    ): Resource<ScoutingSessionDetailDto> =
        safeApiCall { api.acceptRemoteStart(sessionId, request) }

    suspend fun submitSession(sessionId: String, request: SubmitSessionRequestDto): Resource<ScoutingSessionDetailDto> =
        safeApiCall { api.submitSession(sessionId, request) }

    suspend fun completeSession(
        sessionId: String,
        request: AcceptSessionRequestDto
    ): Resource<ScoutingSessionDetailDto> =
        safeApiCall { api.completeSession(sessionId, request) }

    suspend fun reopenSession(sessionId: String, request: ReopenSessionRequestDto): Resource<ScoutingSessionDetailDto> =
        safeApiCall { api.reopenSession(sessionId, request) }

    // ── Observations (offline-first) ──

    suspend fun upsertObservation(sessionId: String, request: UpsertObservationRequestDto): Resource<ObservationDto> {
        // Save locally first
        observationDao.upsert(
            ObservationEntity(
                id = request.clientRequestId ?: java.util.UUID.randomUUID().toString(),
                sessionId = sessionId,
                sessionTargetId = request.sessionTargetId ?: "",
                speciesCode = request.speciesCode,
                speciesDisplayName = null,
                category = null,
                bayIndex = request.bayIndex,
                bayTag = request.bayTag,
                benchIndex = request.benchIndex,
                benchTag = request.benchTag,
                spotIndex = request.spotIndex ?: 1,
                count = request.count,
                notes = request.notes,
                syncStatus = "PENDING_UPLOAD"
            )
        )
        // Try remote
        return safeApiCall { api.upsertObservation(sessionId, request) }
    }

    suspend fun updateObservation(
        sessionId: String,
        observationId: String,
        request: UpsertObservationRequestDto
    ): Resource<ObservationDto> =
        safeApiCall { api.updateObservation(sessionId, observationId, request) }

    suspend fun bulkUpsertObservations(
        sessionId: String,
        request: BulkUpsertObservationsRequestDto
    ): Resource<List<ObservationDto>> =
        safeApiCall { api.bulkUpsertObservations(sessionId, request) }

    suspend fun deleteObservation(sessionId: String, observationId: String): Resource<Unit> =
        safeApiCall { api.deleteObservation(sessionId, observationId) }

    // ── Sync ──

    suspend fun syncSessions(
        farmId: String,
        since: String,
        includeDeleted: Boolean = false
    ): Resource<ScoutingSyncResponseDto> =
        safeApiCall { api.syncSessions(farmId, since, includeDeleted) }

    // ── Audit ──

    suspend fun listAuditTrail(sessionId: String): Resource<List<ScoutingSessionAuditDto>> =
        safeApiCall { api.listAuditTrail(sessionId) }

    // ── Pending sync ──

    fun getPendingObservations(): Flow<List<ObservationEntity>> =
        observationDao.getPendingUpload()

    suspend fun markObservationSynced(id: String) =
        observationDao.updateSyncStatus(id, "SYNCED")
}

// ═══════════════════════════════════════════════════════════════
// PHOTO REPOSITORY
// ═══════════════════════════════════════════════════════════════

@Singleton
class PhotoRepository @Inject constructor(
    private val api: PestScoutApi
) {
    suspend fun listSessionPhotos(sessionId: String): Resource<List<ScoutingPhotoDto>> =
        safeApiCall { api.listSessionPhotos(sessionId) }

    suspend fun registerPhoto(request: PhotoMetadataRequestDto): Resource<ScoutingPhotoDto> =
        safeApiCall { api.registerPhoto(request) }

    suspend fun confirmUpload(request: PhotoUploadConfirmDto): Resource<ScoutingPhotoDto> =
        safeApiCall { api.confirmPhotoUpload(request) }

    suspend fun deletePhoto(sessionId: String, photoId: String): Resource<Unit> =
        safeApiCall { api.deletePhoto(sessionId, photoId) }

    // ── Photo Analysis ──

    suspend fun analyzePhoto(photoId: String, farmId: String): Resource<PhotoAnalysisResponseDto> =
        safeApiCall { api.analyzePhoto(photoId, RunPhotoAnalysisRequestDto(farmId)) }

    suspend fun getPhotoAnalysis(photoId: String, farmId: String): Resource<PhotoAnalysisResponseDto> =
        safeApiCall { api.getPhotoAnalysis(photoId, farmId) }

    suspend fun reviewPhotoAnalysis(
        photoId: String,
        request: PhotoAnalysisReviewRequestDto
    ): Resource<PhotoAnalysisResponseDto> =
        safeApiCall { api.reviewPhotoAnalysis(photoId, request) }

    suspend fun getPhotoAnalysisAccuracy(farmId: String): Resource<PhotoAnalysisAccuracyResponseDto> =
        safeApiCall { api.getPhotoAnalysisAccuracy(farmId) }
}

// ═══════════════════════════════════════════════════════════════
// ANALYTICS REPOSITORY
// ═══════════════════════════════════════════════════════════════

@Singleton
class AnalyticsRepository @Inject constructor(
    private val api: PestScoutApi
) {
    suspend fun getDashboardSummary(farmId: String): Resource<DashboardSummaryDto> =
        safeApiCall { api.getDashboardSummary(farmId) }

    suspend fun getDashboardOverview(): Resource<DashboardOverviewDto> =
        safeApiCall { api.getDashboardOverview() }

    suspend fun getFullDashboard(farmId: String): Resource<FullDashboardDto> =
        safeApiCall { api.getFullDashboard(farmId) }

    suspend fun getHeatmap(farmId: String, week: Int, year: Int): Resource<HeatmapResponseDto> =
        safeApiCall { api.getHeatmap(farmId, week, year) }

    suspend fun getHeatmapTimeline(
        farmId: String,
        rangeUnit: String = "MONTHS",
        rangeSize: Int = 1,
        endDate: String? = null
    ): Resource<HeatmapTimelineResponseDto> =
        safeApiCall { api.getHeatmapTimeline(farmId, rangeUnit, rangeSize, endDate) }

    suspend fun getMonthlyHeatmap(farmId: String, year: Int, month: Int): Resource<MonthlyHeatmapResponseDto> =
        safeApiCall { api.getMonthlyHeatmap(farmId, year, month) }

    // ── Trends ──

    suspend fun getPestTrend(
        farmId: String,
        speciesCode: String,
        from: String,
        to: String
    ): Resource<PestTrendResponseDto> =
        safeApiCall { api.getPestTrend(farmId, speciesCode, from, to) }

    suspend fun getWeeklyPestTrends(farmId: String): Resource<List<WeeklyPestTrendDto>> =
        safeApiCall { api.getWeeklyPestTrends(farmId) }

    suspend fun getSeverityTrend(farmId: String): Resource<List<SeverityTrendPointDto>> =
        safeApiCall { api.getSeverityTrend(farmId) }

    suspend fun getGreenhouseWeeklyCounts(
        farmId: String,
        year: Int? = null,
        speciesCode: String? = null
    ): Resource<List<GreenhouseWeeklyCountDto>> =
        safeApiCall { api.getGreenhouseWeeklyCounts(farmId, year, speciesCode) }

    // ── Reporting ──

    suspend fun getMonthlyReport(farmId: String, year: Int, month: Int): Resource<FarmMonthlyReportDto> =
        safeApiCall { api.getMonthlyReport(farmId, year, month) }

    suspend fun exportReport(request: ReportExportRequestDto): Resource<ReportExportResponseDto> =
        safeApiCall { api.exportReport(request) }
}

// ═══════════════════════════════════════════════════════════════
// OPTIONAL CAPABILITIES REPOSITORY
// ═══════════════════════════════════════════════════════════════

@Singleton
class OptionalCapabilitiesRepository @Inject constructor(
    private val api: PestScoutApi
) {
    suspend fun aiIdentifyPhoto(photoId: String, farmId: String): Resource<AiPestIdentificationResponseDto> =
        safeApiCall { api.aiIdentifyPhoto(photoId, farmId) }

    suspend fun processDroneImagery(request: DroneImageProcessingRequestDto): Resource<DroneImageProcessingResponseDto> =
        safeApiCall { api.processDroneImagery(request) }

    suspend fun getPredictiveForecast(farmId: String): Resource<PredictiveModelResponseDto> =
        safeApiCall { api.getPredictiveForecast(farmId) }

    suspend fun getGisHeatmapLayers(
        farmId: String,
        week: Int? = null,
        year: Int? = null
    ): Resource<GisHeatmapResponseDto> =
        safeApiCall { api.getGisHeatmapLayers(farmId, week, year) }

    suspend fun getTreatmentRecommendations(farmId: String): Resource<TreatmentRecommendationResponseDto> =
        safeApiCall { api.getTreatmentRecommendations(farmId) }

    suspend fun getSupplyOrderDraft(farmId: String): Resource<SupplyOrderDraftResponseDto> =
        safeApiCall { api.getSupplyOrderDraft(farmId) }

    suspend fun submitSupplyOrder(request: CreateSupplyOrderFromDraftRequestDto): Resource<SupplyOrderResponseDto> =
        safeApiCall { api.submitSupplyOrder(request) }

    suspend fun listSupplyOrders(farmId: String): Resource<List<SupplyOrderResponseDto>> =
        safeApiCall { api.listSupplyOrders(farmId) }
}
