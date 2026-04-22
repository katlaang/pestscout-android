package mofo.com.pestscout.data.remote.api

import mofo.com.pestscout.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface PestScoutApi {

    // ═══════════════════════════════════════════════════════════
    // AUTH — AuthController
    // ═══════════════════════════════════════════════════════════

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<UserDto>

    @GET("auth/bootstrap/super-admin/status")
    suspend fun getSuperAdminBootstrapStatus(): Response<InitialSuperAdminStatusResponseDto>

    @POST("auth/bootstrap/super-admin")
    suspend fun bootstrapSuperAdmin(@Body request: RegisterRequestDto): Response<UserDto>

    @POST("auth/users")
    suspend fun createUserProfile(@Body request: RegisterRequestDto): Response<UserDto>

    @POST("auth/users/{userId}/reactivate")
    suspend fun reactivateUser(
        @Path("userId") userId: String,
        @Body request: ReactivateUserRequestDto
    ): Response<UserDto>

    @POST("auth/users/{userId}/temporary-password")
    suspend fun resetUserTemporaryPassword(
        @Path("userId") userId: String,
        @Body request: AdminResetUserPasswordRequestDto
    ): Response<UserDto>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequestDto): Response<ResetAcknowledgementResponseDto>

    @POST("auth/reset-password")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequestDto,
        @Query("token") token: String? = null
    ): Response<Unit>

    @POST("auth/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequestDto): Response<Unit>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequestDto): Response<LoginResponseDto>

    @POST("auth/session/claim")
    suspend fun claimSession(@Body request: ClaimSessionRequestDto): Response<LoginResponseDto>

    @GET("auth/me")
    suspend fun getCurrentUser(): Response<UserDto>

    @PUT("auth/me")
    suspend fun updateCurrentUser(@Body request: UpdateUserRequestDto): Response<UserDto>

    @GET("auth/users/{userId}")
    suspend fun getUserById(@Path("userId") userId: String): Response<UserDto>

    @GET("auth/users")
    suspend fun getUsers(
        @Query("farmId") farmId: String? = null
    ): Response<List<UserDto>>

    @GET("auth/users/role/{role}")
    suspend fun getUsersByRole(
        @Path("role") role: String,
        @Query("farmId") farmId: String? = null
    ): Response<List<UserDto>>

    @GET("auth/users/search")
    suspend fun searchUsers(
        @Query("q") query: String,
        @Query("farmId") farmId: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<PagedResponseDto<UserDto>>

    @PUT("auth/users/{userId}")
    suspend fun updateUser(
        @Path("userId") userId: String,
        @Body request: UpdateUserRequestDto
    ): Response<UserDto>

    @DELETE("auth/users/{userId}")
    suspend fun deleteUser(@Path("userId") userId: String): Response<Unit>

    @GET("auth/users/stats")
    suspend fun getUserStats(
        @Query("farmId") farmId: String? = null
    ): Response<UserStatsDto>

    // ═══════════════════════════════════════════════════════════
    // FARMS — FarmController
    // ═══════════════════════════════════════════════════════════

    @POST("farms")
    suspend fun createFarm(@Body request: CreateFarmRequestDto): Response<FarmResponseDto>

    @PUT("farms/{farmId}")
    suspend fun updateFarm(
        @Path("farmId") farmId: String,
        @Body request: UpdateFarmRequestDto
    ): Response<FarmResponseDto>

    @GET("farms")
    suspend fun listFarms(): Response<List<FarmResponseDto>>

    @GET("farms/{farmId}")
    suspend fun getFarm(@Path("farmId") farmId: String): Response<FarmResponseDto>

    @GET("farms/{farmId}/members")
    suspend fun getFarmMembers(@Path("farmId") farmId: String): Response<List<UserDto>>

    @DELETE("farms/{farmId}")
    suspend fun deleteFarm(@Path("farmId") farmId: String): Response<Unit>

    @POST("farms/layout/preview")
    suspend fun previewFarmLayout(@Body request: FarmLayoutPreviewRequestDto): Response<FarmLayoutPreviewResponseDto>

    // ── Farm Features — FarmFeatureController ──

    @GET("farms/{farmId}/features")
    suspend fun listFarmFeatures(@Path("farmId") farmId: String): Response<List<FarmFeatureStatusResponseDto>>

    @PUT("farms/{farmId}/features/{featureKey}")
    suspend fun updateFarmFeature(
        @Path("farmId") farmId: String,
        @Path("featureKey") featureKey: String,
        @Body request: UpdateFarmFeatureRequestDto
    ): Response<FarmFeatureStatusResponseDto>

    // ── Farm License — FarmLicenseController ──

    @GET("farms/{farmId}/license")
    suspend fun getFarmLicense(@Path("farmId") farmId: String): Response<FarmLicenseResponseDto>

    @POST("farms/{farmId}/license/generate")
    suspend fun generateFarmLicense(@Path("farmId") farmId: String): Response<FarmLicenseResponseDto>

    @PUT("farms/{farmId}/license")
    suspend fun updateFarmLicense(
        @Path("farmId") farmId: String,
        @Body request: UpdateFarmLicenseRequestDto
    ): Response<FarmLicenseResponseDto>

    @GET("farms/{farmId}/license/history")
    suspend fun getFarmLicenseHistory(@Path("farmId") farmId: String): Response<List<FarmLicenseHistoryResponseDto>>

    // ── Greenhouses — GreenhouseController ──

    @GET("farms/{farmId}/greenhouses")
    suspend fun listGreenhouses(@Path("farmId") farmId: String): Response<List<GreenhouseDto>>

    @POST("farms/{farmId}/greenhouses")
    suspend fun createGreenhouse(
        @Path("farmId") farmId: String,
        @Body request: CreateGreenhouseRequestDto
    ): Response<GreenhouseDto>

    @PUT("greenhouses/{greenhouseId}")
    suspend fun updateGreenhouse(
        @Path("greenhouseId") greenhouseId: String,
        @Body request: UpdateGreenhouseRequestDto
    ): Response<GreenhouseDto>

    @DELETE("greenhouses/{greenhouseId}")
    suspend fun deleteGreenhouse(@Path("greenhouseId") greenhouseId: String): Response<Unit>

    // ── Field Blocks — FieldBlockController ──

    @GET("farms/{farmId}/field-blocks")
    suspend fun listFieldBlocks(@Path("farmId") farmId: String): Response<List<FieldBlockDto>>

    @POST("farms/{farmId}/field-blocks")
    suspend fun createFieldBlock(
        @Path("farmId") farmId: String,
        @Body request: CreateFieldBlockRequestDto
    ): Response<FieldBlockDto>

    @PUT("field-blocks/{fieldBlockId}")
    suspend fun updateFieldBlock(
        @Path("fieldBlockId") fieldBlockId: String,
        @Body request: UpdateFieldBlockRequestDto
    ): Response<FieldBlockDto>

    @DELETE("field-blocks/{fieldBlockId}")
    suspend fun deleteFieldBlock(@Path("fieldBlockId") fieldBlockId: String): Response<Unit>

    // ── Heatmap — HeatmapController ──

    @GET("farms/{farmId}/heatmap")
    suspend fun getHeatmap(
        @Path("farmId") farmId: String,
        @Query("week") week: Int,
        @Query("year") year: Int
    ): Response<HeatmapResponseDto>

    // ── Custom Species — CustomSpeciesController ──

    @GET("farms/{farmId}/custom-species")
    suspend fun listCustomSpecies(
        @Path("farmId") farmId: String,
        @Query("category") category: String? = null
    ): Response<List<CustomSpeciesDto>>

    @POST("farms/{farmId}/custom-species")
    suspend fun createCustomSpecies(
        @Path("farmId") farmId: String,
        @Body request: CreateCustomSpeciesRequestDto
    ): Response<List<CustomSpeciesDto>>

    // ═══════════════════════════════════════════════════════════
    // SCOUTING SESSIONS — ScoutingSessionController
    // ═══════════════════════════════════════════════════════════

    @POST("scouting/sessions")
    suspend fun createSession(@Body request: CreateSessionRequestDto): Response<ScoutingSessionDetailDto>

    @PUT("scouting/sessions/{sessionId}")
    suspend fun updateSession(
        @Path("sessionId") sessionId: String,
        @Body request: UpdateSessionRequestDto
    ): Response<ScoutingSessionDetailDto>

    @DELETE("scouting/sessions/{sessionId}")
    suspend fun deleteSession(@Path("sessionId") sessionId: String): Response<Unit>

    @POST("scouting/sessions/{sessionId}/reuse")
    suspend fun reuseSession(@Path("sessionId") sessionId: String): Response<ScoutingSessionDetailDto>

    @POST("scouting/sessions/{sessionId}/start")
    suspend fun startSession(@Path("sessionId") sessionId: String): Response<ScoutingSessionDetailDto>

    @POST("scouting/sessions/{sessionId}/remote-start-request")
    suspend fun requestRemoteStart(
        @Path("sessionId") sessionId: String,
        @Body request: RemoteStartSessionRequestDto
    ): Response<ScoutingSessionDetailDto>

    @POST("scouting/sessions/{sessionId}/accept-remote-start")
    suspend fun acceptRemoteStart(
        @Path("sessionId") sessionId: String,
        @Body request: AcceptRemoteStartRequestDto
    ): Response<ScoutingSessionDetailDto>

    @POST("scouting/sessions/{sessionId}/submit")
    suspend fun submitSession(
        @Path("sessionId") sessionId: String,
        @Body request: SubmitSessionRequestDto
    ): Response<ScoutingSessionDetailDto>

    @POST("scouting/sessions/{sessionId}/accept")
    suspend fun completeSession(
        @Path("sessionId") sessionId: String,
        @Body request: AcceptSessionRequestDto
    ): Response<ScoutingSessionDetailDto>

    @POST("scouting/sessions/{sessionId}/reopen")
    suspend fun reopenSession(
        @Path("sessionId") sessionId: String,
        @Body request: ReopenSessionRequestDto
    ): Response<ScoutingSessionDetailDto>

    // ── Observations ──

    @POST("scouting/sessions/{sessionId}/observations")
    suspend fun upsertObservation(
        @Path("sessionId") sessionId: String,
        @Body request: UpsertObservationRequestDto
    ): Response<ObservationDto>

    @PUT("scouting/sessions/{sessionId}/observations/{observationId}")
    suspend fun updateObservation(
        @Path("sessionId") sessionId: String,
        @Path("observationId") observationId: String,
        @Body request: UpsertObservationRequestDto
    ): Response<ObservationDto>

    @POST("scouting/sessions/{sessionId}/observations/bulk")
    suspend fun bulkUpsertObservations(
        @Path("sessionId") sessionId: String,
        @Body request: BulkUpsertObservationsRequestDto
    ): Response<List<ObservationDto>>

    @DELETE("scouting/sessions/{sessionId}/observations/{observationId}")
    suspend fun deleteObservation(
        @Path("sessionId") sessionId: String,
        @Path("observationId") observationId: String
    ): Response<Unit>

    // ── Session Retrieval ──

    @GET("scouting/sessions/{sessionId}")
    suspend fun getSession(@Path("sessionId") sessionId: String): Response<ScoutingSessionDetailDto>

    @GET("scouting/sessions")
    suspend fun listSessions(@Query("farmId") farmId: String? = null): Response<List<ScoutingSessionDetailDto>>

    @GET("scouting/sessions/sync")
    suspend fun syncSessions(
        @Query("farmId") farmId: String,
        @Query("since") since: String,
        @Query("includeDeleted") includeDeleted: Boolean = false
    ): Response<ScoutingSyncResponseDto>

    @GET("scouting/sessions/{sessionId}/audits")
    suspend fun listAuditTrail(@Path("sessionId") sessionId: String): Response<List<ScoutingSessionAuditDto>>

    // ═══════════════════════════════════════════════════════════
    // SCOUTING PHOTOS — ScoutingPhotoController
    // ═══════════════════════════════════════════════════════════

    @GET("scouting/photos/session/{sessionId}")
    suspend fun listSessionPhotos(@Path("sessionId") sessionId: String): Response<List<ScoutingPhotoDto>>

    @POST("scouting/photos/register")
    suspend fun registerPhoto(@Body request: PhotoMetadataRequestDto): Response<RegisterScoutingPhotoResponseDto>

    @POST("scouting/photos/confirm")
    suspend fun confirmPhotoUpload(@Body request: PhotoUploadConfirmDto): Response<ScoutingPhotoDto>

    @DELETE("scouting/photos/session/{sessionId}/{photoId}")
    suspend fun deletePhoto(
        @Path("sessionId") sessionId: String,
        @Path("photoId") photoId: String
    ): Response<Unit>

    // ═══════════════════════════════════════════════════════════
    // PHOTO ANALYSIS — ScoutingImageAnalysisController
    // ═══════════════════════════════════════════════════════════

    @POST("scouting/photos/{photoId}/analysis")
    suspend fun analyzePhoto(
        @Path("photoId") photoId: String,
        @Body request: RunPhotoAnalysisRequestDto
    ): Response<PhotoAnalysisResponseDto>

    @GET("scouting/photos/{photoId}/analysis")
    suspend fun getPhotoAnalysis(
        @Path("photoId") photoId: String,
        @Query("farmId") farmId: String
    ): Response<PhotoAnalysisResponseDto>

    @PUT("scouting/photos/{photoId}/analysis/review")
    suspend fun reviewPhotoAnalysis(
        @Path("photoId") photoId: String,
        @Body request: PhotoAnalysisReviewRequestDto
    ): Response<PhotoAnalysisResponseDto>

    @GET("scouting/photos/analysis/accuracy")
    suspend fun getPhotoAnalysisAccuracy(
        @Query("farmId") farmId: String
    ): Response<PhotoAnalysisAccuracyResponseDto>

    // ═══════════════════════════════════════════════════════════
    // ANALYTICS — DashboardController
    // ═══════════════════════════════════════════════════════════

    @GET("analytics/dashboard")
    suspend fun getDashboardSummary(@Query("farmId") farmId: String): Response<DashboardSummaryDto>

    @GET("analytics/dashboard/overview")
    suspend fun getDashboardOverview(): Response<DashboardOverviewDto>

    @GET("analytics/dashboard/full")
    suspend fun getFullDashboard(@Query("farmId") farmId: String): Response<FullDashboardDto>

    // ── Trends — TrendController ──

    @GET("analytics/trend/pest")
    suspend fun getPestTrend(
        @Query("farmId") farmId: String,
        @Query("species") speciesCode: String,
        @Query("from") from: String,
        @Query("to") to: String
    ): Response<PestTrendResponseDto>

    @GET("analytics/trend/weekly")
    suspend fun getWeeklyPestTrends(@Query("farmId") farmId: String): Response<List<WeeklyPestTrendDto>>

    @GET("analytics/trend/severity")
    suspend fun getSeverityTrend(@Query("farmId") farmId: String): Response<List<SeverityTrendPointDto>>

    @GET("analytics/trend/greenhouse-weekly")
    suspend fun getGreenhouseWeeklyCounts(
        @Query("farmId") farmId: String,
        @Query("year") year: Int? = null,
        @Query("species") speciesCode: String? = null
    ): Response<List<GreenhouseWeeklyCountDto>>

    // ── Heatmap Timeline — HeatmapTimelineController ──

    @GET("analytics/heatmap/timeline")
    suspend fun getHeatmapTimeline(
        @Query("farmId") farmId: String,
        @Query("rangeUnit") rangeUnit: String = "MONTHS",
        @Query("rangeSize") rangeSize: Int = 1,
        @Query("endDate") endDate: String? = null
    ): Response<HeatmapTimelineResponseDto>

    // ── Monthly Heatmap — MonthlyHeatmapController ──

    @GET("analytics/heatmap/monthly")
    suspend fun getMonthlyHeatmap(
        @Query("farmId") farmId: String,
        @Query("year") year: Int,
        @Query("month") month: Int
    ): Response<MonthlyHeatmapResponseDto>

    // ── Reporting — ReportingController ──

    @GET("analytics/reports/monthly")
    suspend fun getMonthlyReport(
        @Query("farmId") farmId: String,
        @Query("year") year: Int,
        @Query("month") month: Int
    ): Response<FarmMonthlyReportDto>

    @POST("analytics/reports/export")
    suspend fun exportReport(@Body request: ReportExportRequestDto): Response<ReportExportResponseDto>

    // ═══════════════════════════════════════════════════════════
    // OPTIONAL CAPABILITIES — OptionalCapabilityController
    // ═══════════════════════════════════════════════════════════

    @GET("optional-capabilities/ai-pest-identification/photos/{photoId}")
    suspend fun aiIdentifyPhoto(
        @Path("photoId") photoId: String,
        @Query("farmId") farmId: String
    ): Response<AiPestIdentificationResponseDto>

    @POST("optional-capabilities/drone-image-processing/analyze")
    suspend fun processDroneImagery(@Body request: DroneImageProcessingRequestDto): Response<DroneImageProcessingResponseDto>

    @GET("optional-capabilities/predictive-modeling/forecast")
    suspend fun getPredictiveForecast(@Query("farmId") farmId: String): Response<PredictiveModelResponseDto>

    @GET("optional-capabilities/gis-heatmaps/layers")
    suspend fun getGisHeatmapLayers(
        @Query("farmId") farmId: String,
        @Query("week") week: Int? = null,
        @Query("year") year: Int? = null
    ): Response<GisHeatmapResponseDto>

    @GET("optional-capabilities/automated-treatment-recommendations")
    suspend fun getTreatmentRecommendations(@Query("farmId") farmId: String): Response<TreatmentRecommendationResponseDto>

    @GET("optional-capabilities/supply-ordering/draft")
    suspend fun getSupplyOrderDraft(@Query("farmId") farmId: String): Response<SupplyOrderDraftResponseDto>

    @POST("optional-capabilities/supply-ordering/orders")
    suspend fun submitSupplyOrder(@Body request: CreateSupplyOrderFromDraftRequestDto): Response<SupplyOrderResponseDto>

    @GET("optional-capabilities/supply-ordering/orders")
    suspend fun listSupplyOrders(@Query("farmId") farmId: String): Response<List<SupplyOrderResponseDto>>

    // ═══════════════════════════════════════════════════════════
    // CACHE ADMIN — CacheAdminController (SUPER_ADMIN only)
    // ═══════════════════════════════════════════════════════════

    @GET("admin/cache/stats")
    suspend fun getCacheStats(): Response<CacheStatsDto>

    @POST("admin/cache/clear-all")
    suspend fun clearAllCaches(): Response<ClearCacheResponseDto>

    @POST("admin/cache/clear-farm/{farmId}")
    suspend fun clearFarmCaches(@Path("farmId") farmId: String): Response<ClearCacheResponseDto>

    @POST("admin/cache/clear-user/{userId}")
    suspend fun clearUserCache(@Path("userId") userId: String): Response<ClearCacheResponseDto>
}
