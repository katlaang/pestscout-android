package mofo.com.pestscout.data.remote.dto

import kotlinx.serialization.Serializable

// ═══════════════════════════════════════════════════════════════
// AUTH DTOs
// ═══════════════════════════════════════════════════════════════

@Serializable
data class LoginRequestDto(val email: String, val password: String)

@Serializable
data class LoginResponseDto(
    val token: String, val refreshToken: String, val expiresIn: Long,
    val user: UserDto, val clientSessionId: String? = null
)

@Serializable
data class RefreshTokenRequestDto(val refreshToken: String)

@Serializable
data class UserDto(
    val id: String, val farmId: String? = null, val email: String,
    val firstName: String? = null, val lastName: String? = null,
    val phoneNumber: String? = null, val country: String? = null,
    val customerNumber: String? = null, val role: String,
    val isEnabled: Boolean? = null, val active: Boolean? = null,
    val deleted: Boolean? = null,
    val passwordChangeRequired: Boolean? = null,
    val reactivationRequired: Boolean? = null,
    val passwordExpired: Boolean? = null,
    val passwordExpiresAt: String? = null,
    val passwordExpiryWarningRequired: Boolean? = null,
    val passwordExpiryWarningDaysRemaining: Long? = null,
    val passwordExpiryWarningMessage: String? = null,
    val temporaryPasswordExpiresAt: String? = null,
    val deletedAt: String? = null, val lastLogin: String? = null,
    val lastActivityAt: String? = null, val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class RegisterRequestDto(
    val email: String, val password: String, val firstName: String,
    val lastName: String, val phoneNumber: String,
    val customerNumber: String? = null, val country: String,
    val role: String, val farmId: String? = null
)

@Serializable
data class ChangePasswordRequestDto(val currentPassword: String, val newPassword: String)

@Serializable
data class ForgotPasswordRequestDto(
    val email: String, val channel: String? = null, val requestNotes: String? = null
)

@Serializable
data class ResetPasswordRequestDto(
    val token: String? = null, val password: String,
    val verificationChannel: String? = null,
    val firstName: String? = null, val lastName: String? = null,
    val email: String? = null, val callerName: String? = null,
    val callbackNumber: String? = null, val verificationNotes: String? = null,
    val lastLoginDate: String? = null, val customerNumber: String? = null
)

@Serializable
data class ResetAcknowledgementResponseDto(val message: String)

@Serializable
data class InitialSuperAdminStatusResponseDto(val superAdminExists: Boolean, val bootstrapAllowed: Boolean)

@Serializable
data class UpdateUserRequestDto(
    val email: String? = null, val password: String? = null,
    val firstName: String? = null, val lastName: String? = null,
    val phoneNumber: String? = null, val country: String? = null,
    val role: String? = null, val isEnabled: Boolean? = null
)

@Serializable
data class UserStatsDto(val totalUsers: Long, val activeUsers: Long, val inactiveUsers: Long)

@Serializable
data class ClaimSessionRequestDto(val refreshToken: String)

@Serializable
data class ReactivateUserRequestDto(val temporaryPassword: String)

@Serializable
data class AdminResetUserPasswordRequestDto(val temporaryPassword: String)

// ═══════════════════════════════════════════════════════════════
// FARM DTOs
// ═══════════════════════════════════════════════════════════════

@Serializable
data class FarmResponseDto(
    val id: String, val farmTag: String? = null, val name: String,
    val description: String? = null, val externalId: String? = null,
    val address: String? = null, val latitude: Double? = null,
    val longitude: Double? = null, val latitudeDisplay: String? = null,
    val longitudeDisplay: String? = null, val city: String? = null,
    val province: String? = null, val postalCode: String? = null,
    val country: String? = null, val contactName: String? = null,
    val contactEmail: String? = null, val contactPhone: String? = null,
    val subscriptionStatus: String, val subscriptionTier: String,
    val billingEmail: String? = null, val licensedAreaHectares: Double? = null,
    val licensedUnitQuota: Int? = null, val quotaDiscountPercentage: Double? = null,
    val licenseExpiryDate: String? = null, val autoRenewEnabled: Boolean? = null,
    val accessLocked: Boolean? = null, val structureType: String? = null,
    val defaultBayCount: Int? = null, val defaultBenchesPerBay: Int? = null,
    val defaultSpotChecksPerBench: Int? = null,
    val createdAt: String? = null, val updatedAt: String? = null,
    val timezone: String? = null, val ownerId: String? = null, val scoutId: String? = null
)

@Serializable
data class CreateFarmRequestDto(
    val name: String, val description: String? = null,
    val address: String? = null, val city: String? = null,
    val province: String? = null, val postalCode: String? = null,
    val country: String? = null, val ownerId: String? = null,
    val scoutId: String? = null, val contactName: String? = null,
    val contactEmail: String? = null, val contactPhone: String? = null,
    val subscriptionStatus: String, val subscriptionTier: String,
    val billingEmail: String? = null, val licensedAreaHectares: Double,
    val licensedUnitQuota: Int? = null, val quotaDiscountPercentage: Double? = null,
    val structureType: String? = null, val defaultBayCount: Int? = null,
    val defaultBenchesPerBay: Int? = null, val defaultSpotChecksPerBench: Int? = null,
    val greenhouses: List<CreateGreenhouseRequestDto>? = null,
    val fieldBlocks: List<CreateFieldBlockRequestDto>? = null,
    val timezone: String? = null, val licenseExpiryDate: String? = null,
    val autoRenewEnabled: Boolean? = null, val latitude: Double? = null,
    val longitude: Double? = null,
    val memberAssignments: List<FarmMemberAssignmentRequestDto>? = null
)

@Serializable
data class UpdateFarmRequestDto(
    val name: String? = null, val description: String? = null,
    val address: String? = null, val latitude: Double? = null,
    val longitude: Double? = null, val city: String? = null,
    val province: String? = null, val postalCode: String? = null,
    val country: String? = null, val contactName: String? = null,
    val contactEmail: String? = null, val contactPhone: String? = null,
    val subscriptionStatus: String? = null, val subscriptionTier: String? = null,
    val billingEmail: String? = null, val licensedAreaHectares: Double? = null,
    val licensedUnitQuota: Int? = null, val quotaDiscountPercentage: Double? = null,
    val licenseExpiryDate: String? = null, val licenseGracePeriodEnd: String? = null,
    val licenseArchivedDate: String? = null, val autoRenewEnabled: Boolean? = null,
    val isArchived: Boolean? = null, val defaultBayCount: Int? = null,
    val defaultBenchesPerBay: Int? = null, val defaultSpotChecksPerBench: Int? = null,
    val timezone: String? = null, val ownerId: String? = null,
    val scoutId: String? = null, val accessLocked: Boolean? = null,
    val memberAssignments: List<FarmMemberAssignmentRequestDto>? = null
)

@Serializable
data class FarmMemberAssignmentRequestDto(val userId: String, val role: String)

@Serializable
data class FarmLayoutPreviewRequestDto(
    val latitude: Double? = null, val longitude: Double? = null,
    val greenhouseCount: Int, val greenhouseNames: List<String>? = null
)

@Serializable
data class FarmLayoutPreviewResponseDto(
    val greenhouseCount: Int, val rows: Int, val columns: Int,
    val geoReferenced: Boolean, val layoutMode: String,
    val originLatitude: Double? = null, val originLongitude: Double? = null,
    val greenhouses: List<FarmLayoutStructureDto> = emptyList()
)

@Serializable
data class FarmLayoutStructureDto(
    val name: String, val orderIndex: Int,
    val centerLatitude: Double? = null, val centerLongitude: Double? = null,
    val polygon: List<List<Double>> = emptyList()
)

// ── Greenhouse ──

@Serializable
data class GreenhouseDto(
    val id: String, val version: Long? = null, val farmId: String,
    val name: String, val description: String? = null,
    val bayCount: Int? = null, val benchesPerBay: Int? = null,
    val spotChecksPerBench: Int? = null,
    val bayTags: List<String> = emptyList(), val benchTags: List<String> = emptyList(),
    val active: Boolean? = null, val areaHectares: Double? = null,
    val bays: List<GreenhouseBayDto> = emptyList()
)

@Serializable
data class GreenhouseBayDto(
    val position: Int,
    val bayTag: String,
    val bedCount: Int,
    val bedTags: List<String> = emptyList()
)

@Serializable
data class CreateGreenhouseRequestDto(
    val name: String, val description: String? = null,
    val bayCount: Int? = null, val benchesPerBay: Int? = null,
    val spotChecksPerBench: Int? = null, val bayTags: List<String>? = null,
    val benchTags: List<String>? = null, val areaHectares: Double? = null,
    val bays: List<GreenhouseBayRequestDto>? = null
)

@Serializable
data class UpdateGreenhouseRequestDto(
    val name: String? = null, val bayCount: Int? = null,
    val benchesPerBay: Int? = null, val spotChecksPerBench: Int? = null,
    val active: Boolean? = null, val description: String? = null,
    val bayTags: List<String>? = null, val benchTags: List<String>? = null,
    val areaHectares: Double? = null, val bays: List<GreenhouseBayRequestDto>? = null
)

@Serializable
data class GreenhouseBayRequestDto(val bayTag: String, val bedCount: Int, val bedTags: List<String>? = null)

// ── Field Block ──

@Serializable
data class FieldBlockDto(
    val id: String, val version: Long? = null, val farmId: String,
    val name: String, val bayCount: Int? = null, val spotChecksPerBay: Int? = null,
    val bayTags: List<String> = emptyList(), val active: Boolean? = null,
    val areaHectares: Double? = null, val cropType: String? = null
)

@Serializable
data class CreateFieldBlockRequestDto(
    val name: String, val bayCount: Int? = null, val spotChecksPerBay: Int? = null,
    val bayTags: List<String>? = null, val active: Boolean? = null,
    val areaHectares: Double? = null, val cropType: String? = null
)

@Serializable
data class UpdateFieldBlockRequestDto(
    val name: String? = null, val bayCount: Int? = null,
    val spotChecksPerBay: Int? = null, val bayTags: List<String>? = null,
    val active: Boolean? = null, val areaHectares: Double? = null, val cropType: String? = null
)

// ── Farm License ──

@Serializable
data class FarmLicenseResponseDto(
    val farmId: String, val farmName: String, val licenseReference: String? = null,
    val licenseType: String? = null, val licenseStartDate: String? = null,
    val licenseExtensionMonths: Int? = null, val subscriptionStatus: String,
    val subscriptionTier: String, val billingEmail: String? = null,
    val licensedAreaHectares: Double? = null, val quotaDiscountPercentage: Double? = null,
    val effectiveLicensedAreaHectares: Double? = null,
    val licenseExpiryDate: String? = null, val licenseGracePeriodEnd: String? = null,
    val licenseArchivedDate: String? = null, val autoRenewEnabled: Boolean? = null,
    val archived: Boolean? = null, val expiryNotificationSentAt: String? = null,
    val generatedAt: String? = null, val updatedAt: String? = null
)

@Serializable
data class UpdateFarmLicenseRequestDto(
    val subscriptionStatus: String? = null, val subscriptionTier: String? = null,
    val licenseType: String? = null, val licenseStartDate: String? = null,
    val licenseExtensionMonths: Int? = null, val billingEmail: String? = null,
    val licensedAreaHectares: Double? = null, val quotaDiscountPercentage: Double? = null,
    val licenseExpiryDate: String? = null, val licenseGracePeriodEnd: String? = null,
    val licenseArchivedDate: String? = null, val autoRenewEnabled: Boolean? = null,
    val isArchived: Boolean? = null, val notes: String? = null
)

@Serializable
data class FarmLicenseHistoryResponseDto(
    val historyId: String, val licenseReference: String, val action: String,
    val licenseType: String? = null, val licenseStartDate: String? = null,
    val licenseExtensionMonths: Int? = null, val subscriptionStatus: String,
    val subscriptionTier: String, val billingEmail: String? = null,
    val licensedAreaHectares: Double? = null, val quotaDiscountPercentage: Double? = null,
    val effectiveLicensedAreaHectares: Double? = null,
    val licenseExpiryDate: String? = null, val licenseGracePeriodEnd: String? = null,
    val licenseArchivedDate: String? = null, val autoRenewEnabled: Boolean? = null,
    val archived: Boolean? = null, val notes: String? = null,
    val actorUserId: String? = null, val actorEmail: String? = null,
    val createdAt: String? = null
)

// ── Farm Features ──

@Serializable
data class FarmFeatureStatusResponseDto(
    val key: String, val displayName: String, val globalEnabled: Boolean,
    val tierAllowed: Boolean, val overrideEnabled: Boolean? = null, val effectiveEnabled: Boolean
)

@Serializable
data class UpdateFarmFeatureRequestDto(val enabled: Boolean)

// ═══════════════════════════════════════════════════════════════
// SCOUTING SESSION DTOs
// ═══════════════════════════════════════════════════════════════

@Serializable
data class CreateSessionRequestDto(
    val farmId: String, val scoutId: String? = null,
    val targets: List<SessionTargetRequestDto>? = null,
    val sessionDate: String, val weekNumber: Int? = null,
    val crop: String? = null, val variety: String? = null,
    val temperatureCelsius: Double? = null, val relativeHumidityPercent: Double? = null,
    val observationTime: String? = null, val weatherNotes: String? = null,
    val notes: String? = null, val surveySpeciesCodes: List<String>? = null,
    val customSurveySpeciesIds: List<String>? = null,
    val defaultPhotoSourceType: String? = null, val status: String? = null,
    val deviceId: String? = null, val deviceType: String? = null,
    val location: String? = null, val comment: String? = null,
    val actorName: String? = null, val observationTimezone: String? = null
)

@Serializable
data class UpdateSessionRequestDto(
    val sessionDate: String? = null, val weekNumber: Int? = null,
    val targets: List<SessionTargetRequestDto>? = null,
    val scoutId: String? = null, val crop: String? = null,
    val variety: String? = null, val temperatureCelsius: Double? = null,
    val relativeHumidityPercent: Double? = null, val observationTime: String? = null,
    val weatherNotes: String? = null, val notes: String? = null,
    val surveySpeciesCodes: List<String>? = null,
    val customSurveySpeciesIds: List<String>? = null,
    val defaultPhotoSourceType: String? = null, val status: String? = null,
    val version: Long? = null, val deviceId: String? = null,
    val deviceType: String? = null, val location: String? = null,
    val comment: String? = null, val actorName: String? = null,
    val observationTimezone: String? = null
)

@Serializable
data class SessionTargetRequestDto(
    val greenhouseId: String? = null, val fieldBlockId: String? = null,
    val includeAllBays: Boolean? = true, val includeAllBenches: Boolean? = true,
    val bayTags: List<String> = emptyList(), val benchTags: List<String> = emptyList(),
    val areaHectares: Double? = null
)

@Serializable
data class ScoutingSessionDetailDto(
    val id: String, val version: Long? = null, val farmId: String,
    val sessionDate: String, val weekNumber: Int? = null,
    val status: String, val syncStatus: String? = null,
    val managerId: String? = null, val scoutId: String? = null,
    val crop: String? = null, val variety: String? = null,
    val temperatureCelsius: Double? = null, val relativeHumidityPercent: Double? = null,
    val observationTime: String? = null, val weatherNotes: String? = null,
    val notes: String? = null,
    val surveySpeciesCodes: List<String> = emptyList(),
    val customSurveySpecies: List<CustomSpeciesDto> = emptyList(),
    val defaultPhotoSourceType: String? = null,
    val startedAt: String? = null, val submittedAt: String? = null,
    val completedAt: String? = null, val remoteStartConsentRequired: Boolean = false,
    val remoteStartRequestedAt: String? = null,
    val remoteStartRequestedByName: String? = null,
    val updatedAt: String? = null, val confirmationAcknowledged: Boolean = false,
    val reopenComment: String? = null,
    val sections: List<SessionSectionDto> = emptyList(),
    val recommendations: List<RecommendationEntryDto> = emptyList(),
    val farmName: String? = null, val weekYear: Int? = null,
    val weekKey: String? = null, val openRestricted: Boolean = false,
    val observationTimezone: String? = null
)

@Serializable
data class SessionSectionDto(
    val targetId: String, val greenhouseId: String? = null,
    val fieldBlockId: String? = null, val includeAllBays: Boolean? = null,
    val includeAllBenches: Boolean? = null,
    val bayTags: List<String> = emptyList(), val benchTags: List<String> = emptyList(),
    val observations: List<ObservationDto> = emptyList(),
    val areaHectares: Double? = null, val coverage: SectionCoverageDto? = null
)

@Serializable
data class SectionCoverageDto(
    val coveredBayCount: Int? = null, val totalBayCount: Int? = null,
    val coveredBedCount: Int? = null, val totalBedCount: Int? = null,
    val fullyCovered: Boolean = false
)

@Serializable
data class ObservationDto(
    val id: String, val version: Long? = null, val sessionId: String,
    val sessionTargetId: String, val greenhouseId: String? = null,
    val fieldBlockId: String? = null, val speciesCode: String? = null,
    val customSpeciesId: String? = null, val speciesDisplayName: String? = null,
    val speciesIdentifier: String? = null, val category: String? = null,
    val bayIndex: Int? = null, val bayTag: String? = null,
    val benchIndex: Int? = null, val benchTag: String? = null,
    val spotIndex: Int? = null, val count: Int = 0,
    val notes: String? = null, val updatedAt: String? = null,
    val syncStatus: String? = null, val deleted: Boolean = false,
    val deletedAt: String? = null, val clientRequestId: String? = null
)

@Serializable
data class UpsertObservationRequestDto(
    val sessionId: String? = null, val sessionTargetId: String? = null,
    val speciesCode: String? = null, val customSpeciesId: String? = null,
    val bayIndex: Int, val bayTag: String? = null,
    val benchIndex: Int, val benchTag: String? = null,
    val spotIndex: Int? = 1, val count: Int,
    val notes: String? = null, val clientRequestId: String? = null,
    val version: Long? = null
)

@Serializable
data class BulkUpsertObservationsRequestDto(
    val sessionId: String? = null,
    val observations: List<UpsertObservationRequestDto>
)

@Serializable
data class SubmitSessionRequestDto(
    val version: Long, val confirmationAcknowledged: Boolean,
    val actorName: String, val comment: String? = null,
    val deviceId: String? = null, val deviceType: String? = null,
    val location: String? = null
)

@Serializable
data class AcceptSessionRequestDto(
    val version: Long, val comment: String? = null,
    val deviceId: String? = null, val deviceType: String? = null,
    val location: String? = null, val actorName: String
)

@Serializable
data class ReopenSessionRequestDto(
    val comment: String? = null, val deviceId: String? = null,
    val deviceType: String? = null, val location: String? = null,
    val actorName: String? = null
)

@Serializable
data class RemoteStartSessionRequestDto(
    val version: Long, val comment: String? = null,
    val deviceId: String? = null, val deviceType: String? = null,
    val location: String? = null, val actorName: String? = null
)

@Serializable
data class AcceptRemoteStartRequestDto(
    val version: Long, val comment: String? = null,
    val deviceId: String? = null, val deviceType: String? = null,
    val location: String? = null, val actorName: String? = null
)

@Serializable
data class RecommendationEntryDto(val type: String, val text: String)

@Serializable
data class RecommendationUpdateRequestDto(val type: String, val text: String)

// ── Session Sync ──

@Serializable
data class ScoutingSyncResponseDto(
    val sessions: List<ScoutingSessionDetailDto> = emptyList(),
    val observations: List<ObservationDto> = emptyList()
)

// ── Session Audit ──

@Serializable
data class ScoutingSessionAuditDto(
    val id: String, val sessionId: String, val action: String,
    val actorId: String? = null, val actorName: String? = null,
    val actorEmail: String? = null, val actorRole: String? = null,
    val deviceId: String? = null, val deviceType: String? = null,
    val location: String? = null, val comment: String? = null,
    val occurredAt: String? = null, val syncStatus: String? = null
)

// ── Custom Species ──

@Serializable
data class CustomSpeciesDto(val id: String, val category: String, val name: String, val code: String? = null)

@Serializable
data class CreateCustomSpeciesRequestDto(val category: String, val names: List<String>)

// ── Scouting Photos ──

@Serializable
data class ScoutingPhotoDto(
    val id: String, val sessionId: String, val observationId: String? = null,
    val sessionTargetId: String? = null, val farmId: String? = null,
    val bayIndex: Int? = null, val bayTag: String? = null,
    val benchIndex: Int? = null, val benchTag: String? = null,
    val spotIndex: Int? = null, val localPhotoId: String,
    val purpose: String? = null, val objectKey: String? = null,
    val sourceType: String? = null, val capturedAt: String? = null,
    val updatedAt: String? = null, val syncStatus: String? = null
)

@Serializable
data class RegisterScoutingPhotoResponseDto(
    val photoId: String? = null,
    val localPhotoId: String,
    val objectKey: String,
    val uploadUrl: String? = null,
    val storageUrl: String? = null,
    val signedUrl: String? = null,
    val presignedUrl: String? = null,
    val headers: Map<String, String> = emptyMap(),
    val uploadHeaders: Map<String, String> = emptyMap(),
    val requiredHeaders: Map<String, String> = emptyMap()
)

@Serializable
data class PhotoMetadataRequestDto(
    val sessionId: String, val observationId: String? = null,
    val sessionTargetId: String? = null, val bayIndex: Int? = null,
    val bayTag: String? = null, val benchIndex: Int? = null,
    val benchTag: String? = null, val spotIndex: Int? = null,
    val localPhotoId: String, val purpose: String? = null,
    val sourceType: String? = null, val capturedAt: String? = null
)

@Serializable
data class PhotoUploadConfirmDto(val sessionId: String, val localPhotoId: String, val objectKey: String)

// ── Photo Analysis (AI) ──

@Serializable
data class RunPhotoAnalysisRequestDto(val farmId: String)

@Serializable
data class PhotoAnalysisResponseDto(
    val farmId: String, val photoId: String, val photoSourceType: String? = null,
    val provider: String? = null, val modelVersion: String? = null,
    val summary: String? = null, val reviewRequired: Boolean = false,
    val reviewStatus: String? = null, val predictedSpeciesCode: String? = null,
    val predictedDisplayName: String? = null, val predictedCategory: String? = null,
    val predictedConfidence: Double? = null, val reviewedSpeciesCode: String? = null,
    val reviewedDisplayName: String? = null, val reviewedCategory: String? = null,
    val reviewNotes: String? = null, val analyzedAt: String? = null,
    val reviewedAt: String? = null, val reviewerName: String? = null,
    val candidates: List<PhotoAnalysisCandidateDto> = emptyList(),
    val aiAnalysis: AiAnalysisSnapshotDto? = null,
    val manualAnalysis: ManualAnalysisSnapshotDto? = null,
    val comparison: AnalysisComparisonDto? = null
)

@Serializable
data class PhotoAnalysisCandidateDto(
    val speciesCode: String, val displayName: String, val category: String,
    val confidence: Double, val rationale: String? = null
)

@Serializable
data class AiAnalysisSnapshotDto(
    val provider: String? = null, val modelVersion: String? = null,
    val summary: String? = null, val speciesCode: String? = null,
    val displayName: String? = null, val category: String? = null,
    val confidence: Double? = null,
    val candidates: List<PhotoAnalysisCandidateDto> = emptyList()
)

@Serializable
data class ManualAnalysisSnapshotDto(
    val reviewStatus: String? = null, val speciesCode: String? = null,
    val displayName: String? = null, val category: String? = null,
    val reviewNotes: String? = null, val reviewedAt: String? = null,
    val reviewerName: String? = null
)

@Serializable
data class AnalysisComparisonDto(val status: String, val exactMatch: Boolean, val sameCategory: Boolean)

@Serializable
data class PhotoAnalysisReviewRequestDto(val farmId: String, val speciesCode: String, val reviewNotes: String? = null)

@Serializable
data class PhotoAnalysisAccuracyResponseDto(
    val farmId: String, val provider: String? = null, val modelVersion: String? = null,
    val totalAnalyses: Long = 0, val pendingReviewCount: Long = 0,
    val reviewedCount: Long = 0, val exactMatchCount: Long = 0,
    val correctedCount: Long = 0, val accuracyRate: Double = 0.0,
    val averagePredictedConfidence: Double = 0.0,
    val speciesBreakdown: List<PhotoAnalysisAccuracyBySpeciesDto> = emptyList()
)

@Serializable
data class PhotoAnalysisAccuracyBySpeciesDto(
    val speciesCode: String, val displayName: String,
    val reviewedCount: Long, val exactMatchCount: Long, val accuracyRate: Double
)

// ═══════════════════════════════════════════════════════════════
// ANALYTICS DTOs
// ═══════════════════════════════════════════════════════════════

@Serializable
data class DashboardSummaryDto(
    val farmId: String, val totalSessions: Int = 0, val activeScouts: Int = 0,
    val averageSeverityThisWeek: Double = 0.0, val averageSeverityLastWeek: Double = 0.0,
    val pestsDetectedThisWeek: Int = 0, val treatmentsApplied: Int = 0,
    val currentWeekHeatmap: List<WeeklyHeatmapResponseDto> = emptyList(),
    val severityTrend: List<TrendPointDto> = emptyList()
)

@Serializable
data class DashboardOverviewDto(
    val farmCount: Int, val farms: List<DashboardFarmCardDto> = emptyList(),
    val licenseAlerts: List<LicenseAlertSummaryDto> = emptyList()
)

@Serializable
data class DashboardFarmCardDto(
    val farmId: String, val farmTag: String? = null, val farmName: String,
    val licenseExpiryDate: String? = null, val daysUntilLicenseExpiry: Long? = null,
    val accessLocked: Boolean? = null
)

@Serializable
data class LicenseAlertSummaryDto(
    val farmId: String, val farmName: String, val licenseExpiryDate: String? = null,
    val daysUntilExpiry: Long, val status: String
)

@Serializable
data class FullDashboardDto(
    val summary: DashboardSummaryDto,
    val pestDistribution: List<PestDistributionItemDto> = emptyList(),
    val diseaseDistribution: List<DiseaseDistributionItemDto> = emptyList(),
    val weeklyTrends: List<WeeklyPestTrendDto> = emptyList(),
    val severityTrend: List<SeverityTrendPointDto> = emptyList(),
    val heatmap: List<HeatmapCellDto> = emptyList(),
    val alerts: List<AlertDto> = emptyList(),
    val recommendations: List<AnalyticsRecommendationDto> = emptyList(),
    val farmComparison: List<FarmComparisonDto> = emptyList(),
    val scoutPerformance: List<ScoutPerformanceDto> = emptyList()
)

@Serializable
data class TrendPointDto(val date: String, val severity: Double)

@Serializable
data class PestDistributionItemDto(
    val name: String,
    val value: Int,
    val percentage: Double,
    val severity: String,
    val count: Int = 0
)

@Serializable
data class DiseaseDistributionItemDto(
    val name: String,
    val value: Int,
    val percentage: Double,
    val severity: String,
    val count: Int = 0
)

@Serializable
data class WeeklyPestTrendDto(
    val week: String, val thrips: Int = 0, val redSpider: Int = 0,
    val whiteflies: Int = 0, val mealybugs: Int = 0,
    val caterpillars: Int = 0, val fcm: Int = 0, val otherPests: Int = 0,
    val weekNumber: Int? = null, val year: Int? = null
)

@Serializable
data class SeverityTrendPointDto(
    val week: String, val zero: Int = 0, val low: Int = 0,
    val medium: Int = 0, val high: Int = 0, val critical: Int = 0,
    val weekNumber: Int? = null, val year: Int? = null
)

@Serializable
data class GreenhouseWeeklyCountDto(
    val greenhouseId: String, val greenhouseName: String,
    val weekNumber: Int, val year: Int, val weekKey: String,
    val species: String, val totalCount: Int
)

@Serializable
data class AlertDto(val location: String, val pest: String, val severity: String, val count: Int, val time: String)

@Serializable
data class AnalyticsRecommendationDto(
    val scout: String,
    val location: String,
    val text: String,
    val priority: String,
    val status: String,
    val date: String
)

@Serializable
data class FarmComparisonDto(val farm: String, val avgSeverity: Double, val observations: Int, val alerts: Int)

@Serializable
data class ScoutPerformanceDto(
    val scout: String,
    val observations: Int,
    val accuracy: Int,
    val avgTime: String,
    val reviewedComparisons: Int
)

@Serializable
data class PestTrendResponseDto(
    val farmId: String,
    val speciesCode: String,
    val points: List<TrendPointDto> = emptyList()
)

// ── Heatmap ──

@Serializable
data class HeatmapResponseDto(
    val farmId: String, val farmName: String, val week: Int, val year: Int,
    val bayCount: Int, val benchesPerBay: Int,
    val cells: List<HeatmapCellDto> = emptyList(),
    val sections: List<HeatmapSectionDto> = emptyList(),
    val severityLegend: List<SeverityLegendEntryDto> = emptyList()
)

@Serializable
data class HeatmapCellDto(
    val bayIndex: Int, val benchIndex: Int, val pestCount: Int,
    val diseaseCount: Int, val beneficialCount: Int, val totalCount: Int,
    val severityLevel: String, val colorHex: String
)

@Serializable
data class HeatmapSectionDto(
    val targetId: String, val greenhouseId: String? = null,
    val fieldBlockId: String? = null, val targetName: String,
    val bayCount: Int, val benchesPerBay: Int,
    val cells: List<HeatmapCellDto> = emptyList(),
    val bayLayouts: List<HeatmapBayLayoutDto> = emptyList()
)

@Serializable
data class HeatmapBayLayoutDto(
    val bayIndex: Int,
    val bayTag: String,
    val bedCount: Int,
    val bedTags: List<String> = emptyList()
)

@Serializable
data class SeverityLegendEntryDto(val level: String, val minInclusive: Int, val maxInclusive: Int, val colorHex: String)

@Serializable
data class WeeklyHeatmapResponseDto(
    val weekNumber: Int, val year: Int? = null,
    val rangeStart: String? = null, val rangeEnd: String? = null,
    val sections: List<HeatmapSectionDto> = emptyList()
)

@Serializable
data class HeatmapTimelineResponseDto(
    val farmId: String, val farmName: String, val rangeStart: String,
    val rangeEnd: String, val rangeUnit: String, val rangeSize: Int,
    val weeklyHeatmaps: List<WeeklyHeatmapResponseDto> = emptyList(),
    val legend: List<SeverityLegendEntryDto> = emptyList()
)

@Serializable
data class MonthlyHeatmapResponseDto(
    val farmId: String, val year: Int, val month: Int,
    val weeklyHeatmaps: List<WeeklyHeatmapResponseDto> = emptyList(),
    val legend: List<SeverityLegendEntryDto> = emptyList()
)

// ── Reporting ──

@Serializable
data class FarmMonthlyReportDto(
    val farmId: String, val year: Int, val month: Int,
    val weeklyHeatmaps: List<WeeklyHeatmapResponseDto> = emptyList(),
    val severityTrend: List<TrendPointDto> = emptyList(),
    val topPestTrends: List<PestTrendResponseDto> = emptyList(),
    val totalSessions: Int = 0, val totalObservations: Int = 0,
    val activeScouts: Int = 0, val averageSeverity: Double = 0.0,
    val worstSeverity: Double = 0.0, val distinctPestsDetected: Int = 0,
    val periodStart: String? = null, val periodEnd: String? = null,
    val legend: SeverityLegendEntryDto? = null
)

@Serializable
data class ReportExportRequestDto(val farmId: String, val year: Int, val month: Int, val format: String)

@Serializable
data class ReportExportResponseDto(val fileName: String, val downloadUrl: String)

// ═══════════════════════════════════════════════════════════════
// OPTIONAL CAPABILITIES DTOs
// ═══════════════════════════════════════════════════════════════

@Serializable
data class AiPestIdentificationResponseDto(
    val farmId: String, val photoId: String, val provider: String? = null,
    val summary: String? = null, val reviewRequired: Boolean = false,
    val candidates: List<AiPestCandidateDto> = emptyList()
)

@Serializable
data class AiPestCandidateDto(
    val speciesCode: String,
    val displayName: String,
    val category: String,
    val confidence: Double,
    val rationale: String? = null
)

@Serializable
data class DroneImageProcessingRequestDto(val farmId: String, val sessionId: String, val photoIds: List<String>? = null)

@Serializable
data class DroneImageProcessingResponseDto(
    val farmId: String, val sessionId: String, val week: Int, val year: Int,
    val processedPhotoCount: Int, val analysisMode: String, val coverageSummary: String,
    val hotspots: List<DroneHotspotDto> = emptyList(), val notes: List<String> = emptyList()
)

@Serializable
data class DroneHotspotDto(
    val layerName: String,
    val bayIndex: Int,
    val benchIndex: Int,
    val totalCount: Int,
    val severityLevel: String,
    val colorHex: String
)

@Serializable
data class PredictiveModelResponseDto(
    val farmId: String, val generatedOn: String, val forecastHorizonWeeks: Int,
    val forecasts: List<PredictiveForecastDto> = emptyList()
)

@Serializable
data class PredictiveForecastDto(
    val speciesCode: String, val displayName: String, val direction: String,
    val lastObservedCount: Int, val projectedCount: Int, val riskLevel: String,
    val confidence: Double, val rationale: String? = null
)

@Serializable
data class GisHeatmapResponseDto(
    val farmId: String, val week: Int, val year: Int, val coordinateMode: String,
    val geoReferenced: Boolean, val layers: List<GisLayerDto> = emptyList(),
    val legend: List<SeverityLegendEntryDto> = emptyList()
)

@Serializable
data class GisLayerDto(
    val layerId: String,
    val layerName: String,
    val layerType: String,
    val features: List<GisFeatureDto> = emptyList()
)

@Serializable
data class GisFeatureDto(
    val featureId: String, val sectionName: String, val bayIndex: Int,
    val benchIndex: Int, val totalCount: Int, val severityLevel: String,
    val colorHex: String, val polygon: List<List<Double>> = emptyList()
)

@Serializable
data class TreatmentRecommendationResponseDto(
    val farmId: String,
    val generatedOn: String,
    val recommendations: List<TreatmentRecommendationItemDto> = emptyList()
)

@Serializable
data class TreatmentRecommendationItemDto(
    val speciesCode: String, val displayName: String, val category: String,
    val sectionName: String, val observedCount: Int, val severityLevel: String,
    val priority: String, val treatmentType: String, val action: String,
    val rationale: String? = null, val skuHint: String? = null,
    val supplyItemName: String? = null, val suggestedOrderQuantity: Double? = null,
    val unitOfMeasure: String? = null, val estimatedUnitPrice: Double? = null
)

// ── Supply Ordering ──

@Serializable
data class SupplyOrderDraftResponseDto(
    val farmId: String, val vendorHint: String? = null, val currencyCode: String = "USD",
    val estimatedTotal: Double = 0.0, val items: List<SupplyOrderLineDto> = emptyList(),
    val advisoryNotes: List<String> = emptyList()
)

@Serializable
data class CreateSupplyOrderFromDraftRequestDto(
    val farmId: String,
    val vendorName: String? = null,
    val notes: String? = null
)

@Serializable
data class SupplyOrderResponseDto(
    val orderId: String, val farmId: String, val vendorName: String? = null,
    val status: String, val currencyCode: String = "USD",
    val estimatedTotal: Double = 0.0, val notes: String? = null,
    val createdAt: String? = null, val submittedAt: String? = null,
    val items: List<SupplyOrderLineDto> = emptyList()
)

@Serializable
data class SupplyOrderLineDto(
    val sku: String, val itemName: String, val unitOfMeasure: String,
    val quantity: Double, val unitPrice: Double, val lineTotal: Double,
    val rationale: String? = null, val sourceSpeciesCode: String? = null
)

// ═══════════════════════════════════════════════════════════════
// COMMON DTOs
// ═══════════════════════════════════════════════════════════════

@Serializable
data class ErrorResponseDto(
    val status: Int, val errorCode: String? = null, val message: String? = null,
    val path: String? = null, val details: List<String>? = null
)

@Serializable
data class PagedResponseDto<T>(
    val content: List<T> = emptyList(), val page: Int = 0, val size: Int = 20,
    val totalElements: Long = 0, val totalPages: Int = 0, val last: Boolean = true
)

@Serializable
data class CacheStatsDto(val totalCaches: Long, val cacheNames: List<String> = emptyList())

@Serializable
data class ClearCacheResponseDto(val message: String, val cachesCleared: Long)

@Serializable
data class AssignScoutRequestDto(val scoutId: String)
