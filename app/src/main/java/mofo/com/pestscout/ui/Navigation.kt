package mofo.com.pestscout.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import mofo.com.pestscout.ui.analytics.TrendsScreen
import mofo.com.pestscout.ui.auth.ChangePasswordScreen
import mofo.com.pestscout.ui.auth.LoginScreen
import mofo.com.pestscout.ui.dashboard.DashboardScreen
import mofo.com.pestscout.ui.farm.FarmSelectorScreen
import mofo.com.pestscout.ui.heatmap.HeatmapScreen
import mofo.com.pestscout.ui.profile.ProfileScreen
import mofo.com.pestscout.ui.session.audit.SessionAuditScreen
import mofo.com.pestscout.ui.session.create.CreateSessionScreen
import mofo.com.pestscout.ui.session.detail.SessionDetailScreen
import mofo.com.pestscout.ui.session.list.SessionListScreen
import mofo.com.pestscout.ui.session.observation.ObservationEntryScreen
import mofo.com.pestscout.ui.session.photo.PhotoAnalysisScreen
import mofo.com.pestscout.ui.session.photo.PhotoCaptureScreen
import mofo.com.pestscout.ui.session.recommendation.RecommendationEntryScreen

object Routes {
    const val LOGIN = "login"
    const val CHANGE_PASSWORD = "change_password?mandatory={mandatory}"
    const val FARM_SELECTOR = "farm_selector"
    const val DASHBOARD = "dashboard/{farmId}"
    const val SCOUT_SESSIONS = "scout_sessions/{farmId}"
    const val SESSION_LIST = "session_list/{farmId}"
    const val CREATE_SESSION = "create_session/{farmId}"
    const val SESSION_DETAIL = "session_detail/{sessionId}"
    const val OBSERVATION_ENTRY = "observation_entry/{sessionId}/{targetId}"
    const val PHOTO_CAPTURE = "photo_capture/{sessionId}/{targetId}/{bayIndex}/{benchIndex}/{spotIndex}"
    const val PHOTO_ANALYSIS = "photo_analysis/{sessionId}/{farmId}"
    const val RECOMMENDATIONS = "recommendations/{sessionId}"
    const val HEATMAP = "heatmap/{farmId}"
    const val TRENDS = "trends/{farmId}"
    const val PROFILE = "profile"
    const val SESSION_AUDIT = "session_audit/{sessionId}"
}

@Composable
fun PestScoutNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        // ═══════════════════════════════════════════════════════
        // LOGIN — routes by role after authentication
        // ═══════════════════════════════════════════════════════

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { role, farmId, passwordChangeRequired ->
                    if (passwordChangeRequired) {
                        navController.navigate("change_password?mandatory=true") {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                        return@LoginScreen
                    }

                    // Role-based routing:
                    // SCOUT → straight to their session list (skip farm selector)
                    // MANAGER/FARM_ADMIN/SUPER_ADMIN → farm selector → dashboard
                    when (role) {
                        "SCOUT" -> {
                            if (farmId != null) {
                                navController.navigate("scout_sessions/$farmId") {
                                    popUpTo(Routes.LOGIN) { inclusive = true }
                                }
                            } else {
                                // Scout without farm assignment — show profile so they can see the issue
                                navController.navigate(Routes.PROFILE) {
                                    popUpTo(Routes.LOGIN) { inclusive = true }
                                }
                            }
                        }
                        else -> {
                            navController.navigate(Routes.FARM_SELECTOR) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    }
                }
            )
        }

        // ═══════════════════════════════════════════════════════
        // PASSWORD CHANGE (mandatory or voluntary)
        // ═══════════════════════════════════════════════════════

        composable(
            route = Routes.CHANGE_PASSWORD,
            arguments = listOf(navArgument("mandatory") { type = NavType.BoolType; defaultValue = false })
        ) { backStack ->
            val mandatory = backStack.arguments?.getBoolean("mandatory") ?: false
            ChangePasswordScreen(
                isMandatory = mandatory,
                onSuccess = {
                    // After password change, go to login to re-authenticate with new password
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onSkip = if (!mandatory) ({
                    navController.popBackStack()
                }) else null
            )
        }

        // ═══════════════════════════════════════════════════════
        // SCOUT FLOW — session list is the home screen
        // ═══════════════════════════════════════════════════════

        composable(
            route = Routes.SCOUT_SESSIONS,
            arguments = listOf(navArgument("farmId") { type = NavType.StringType })
        ) { backStack ->
            val farmId = backStack.arguments?.getString("farmId") ?: return@composable
            SessionListScreen(
                farmId = farmId,
                onSessionClick = { sessionId -> navController.navigate("session_detail/$sessionId") },
                onCreateSession = {}, // Scouts cannot create sessions
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onBack = {
                    // Scout "back" goes to profile (no farm selector for scouts)
                    navController.navigate(Routes.PROFILE)
                }
            )
        }

        // ═══════════════════════════════════════════════════════
        // MANAGER / ADMIN FLOW — farm selector is the home screen
        // ═══════════════════════════════════════════════════════

        composable(Routes.FARM_SELECTOR) {
            FarmSelectorScreen(
                onFarmSelected = { farmId ->
                    navController.navigate("dashboard/$farmId")
                },
                onProfileClick = {
                    navController.navigate(Routes.PROFILE)
                }
            )
        }

        composable(
            route = Routes.DASHBOARD,
            arguments = listOf(navArgument("farmId") { type = NavType.StringType })
        ) { backStack ->
            val farmId = backStack.arguments?.getString("farmId") ?: return@composable
            DashboardScreen(
                farmId = farmId,
                onNavigateToSessions = { navController.navigate("session_list/$farmId") },
                onNavigateToHeatmap = { navController.navigate("heatmap/$farmId") },
                onNavigateToCreateSession = { navController.navigate("create_session/$farmId") },
                onNavigateToTrends = { navController.navigate("trends/$farmId") },
                onBack = { navController.popBackStack() }
            )
        }

        // ═══════════════════════════════════════════════════════
        // SHARED SCREENS (both scout and manager flows)
        // ═══════════════════════════════════════════════════════

        composable(
            route = Routes.SESSION_LIST,
            arguments = listOf(navArgument("farmId") { type = NavType.StringType })
        ) { backStack ->
            val farmId = backStack.arguments?.getString("farmId") ?: return@composable
            SessionListScreen(
                farmId = farmId,
                onSessionClick = { sessionId -> navController.navigate("session_detail/$sessionId") },
                onCreateSession = { navController.navigate("create_session/$farmId") },
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.CREATE_SESSION,
            arguments = listOf(navArgument("farmId") { type = NavType.StringType })
        ) { backStack ->
            val farmId = backStack.arguments?.getString("farmId") ?: return@composable
            CreateSessionScreen(
                farmId = farmId,
                onSessionCreated = { sessionId -> navController.navigate("session_detail/$sessionId") },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.SESSION_DETAIL,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { backStack ->
            val sessionId = backStack.arguments?.getString("sessionId") ?: return@composable
            SessionDetailScreen(
                sessionId = sessionId,
                onNavigateToObservation = { sId, targetId ->
                    navController.navigate("observation_entry/$sId/$targetId")
                },
                onNavigateToRecommendations = { sId ->
                    navController.navigate("recommendations/$sId")
                },
                onNavigateToPhotos = { sId, farmId ->
                    navController.navigate("photo_analysis/$sId/$farmId")
                },
                onNavigateToAudit = { sId ->
                    navController.navigate("session_audit/$sId")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.OBSERVATION_ENTRY,
            arguments = listOf(
                navArgument("sessionId") { type = NavType.StringType },
                navArgument("targetId") { type = NavType.StringType }
            )
        ) { backStack ->
            val sessionId = backStack.arguments?.getString("sessionId") ?: return@composable
            val targetId = backStack.arguments?.getString("targetId") ?: return@composable
            ObservationEntryScreen(
                sessionId = sessionId,
                targetId = targetId,
                onPhotoCapture = { sId, tId, bay, bench, spot ->
                    navController.navigate("photo_capture/$sId/$tId/$bay/$bench/$spot")
                },
                onBack = { navController.popBackStack() }
            )
        }

        // PhotoCaptureScreen signature: (onPhotoCaptured: (File) -> Unit, onDismiss: () -> Unit)
        composable(
            route = Routes.PHOTO_CAPTURE,
            arguments = listOf(
                navArgument("sessionId") { type = NavType.StringType },
                navArgument("targetId") { type = NavType.StringType },
                navArgument("bayIndex") { type = NavType.IntType },
                navArgument("benchIndex") { type = NavType.IntType },
                navArgument("spotIndex") { type = NavType.IntType }
            )
        ) { _ ->
            PhotoCaptureScreen(
                onPhotoCaptured = { _ -> navController.popBackStack() },
                onDismiss = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.PHOTO_ANALYSIS,
            arguments = listOf(
                navArgument("sessionId") { type = NavType.StringType },
                navArgument("farmId") { type = NavType.StringType }
            )
        ) { backStack ->
            val sessionId = backStack.arguments?.getString("sessionId") ?: return@composable
            val farmId = backStack.arguments?.getString("farmId") ?: return@composable
            PhotoAnalysisScreen(
                sessionId = sessionId,
                farmId = farmId,
                onBack = { navController.popBackStack() }
            )
        }

        // RecommendationEntryScreen is stateless — state managed via remember here
        composable(
            route = Routes.RECOMMENDATIONS,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { backStack ->
            val sessionId = backStack.arguments?.getString("sessionId") ?: return@composable
            var biologicalControl by remember { mutableStateOf("") }
            var chemicalSprays by remember { mutableStateOf("") }
            var otherMethods by remember { mutableStateOf("") }
            RecommendationEntryScreen(
                biologicalControl = biologicalControl,
                chemicalSprays = chemicalSprays,
                otherMethods = otherMethods,
                onBiologicalControlChange = { biologicalControl = it },
                onChemicalSpraysChange = { chemicalSprays = it },
                onOtherMethodsChange = { otherMethods = it },
                onSave = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.HEATMAP,
            arguments = listOf(navArgument("farmId") { type = NavType.StringType })
        ) { backStack ->
            val farmId = backStack.arguments?.getString("farmId") ?: return@composable
            HeatmapScreen(
                farmId = farmId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.TRENDS,
            arguments = listOf(navArgument("farmId") { type = NavType.StringType })
        ) { backStack ->
            val farmId = backStack.arguments?.getString("farmId") ?: return@composable
            TrendsScreen(
                farmId = farmId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onChangePassword = {
                    navController.navigate("change_password?mandatory=false")
                },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.SESSION_AUDIT,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { backStack ->
            val sessionId = backStack.arguments?.getString("sessionId") ?: return@composable
            SessionAuditScreen(
                sessionId = sessionId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
