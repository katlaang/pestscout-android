package mofo.com.pestscout.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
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
fun PestScoutNavGraph(
    navController: NavHostController = rememberNavController(),
    isLoggedIn: Boolean = false
) {
    val startDestination = if (isLoggedIn) Routes.FARM_SELECTOR else Routes.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { passwordChangeRequired ->
                    if (passwordChangeRequired) {
                        navController.navigate("change_password?mandatory=true") {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Routes.FARM_SELECTOR) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = Routes.CHANGE_PASSWORD,
            arguments = listOf(navArgument("mandatory") { type = NavType.BoolType; defaultValue = false })
        ) { backStack ->
            val mandatory = backStack.arguments?.getBoolean("mandatory") ?: false
            ChangePasswordScreen(
                isMandatory = mandatory,
                onSuccess = {
                    navController.navigate(Routes.FARM_SELECTOR) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onSkip = if (!mandatory) ({
                    navController.navigate(Routes.FARM_SELECTOR) {
                        popUpTo(0) { inclusive = true }
                    }
                }) else null
            )
        }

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

        composable(
            route = Routes.SESSION_LIST,
            arguments = listOf(navArgument("farmId") { type = NavType.StringType })
        ) { backStack ->
            val farmId = backStack.arguments?.getString("farmId") ?: return@composable
            SessionListScreen(
                farmId = farmId,
                onSessionClick = { sessionId -> navController.navigate("session_detail/$sessionId") },
                onCreateSession = { navController.navigate("create_session/$farmId") },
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
                onBack = { navController.popBackStack() }
            )
        }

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

        composable(
            route = Routes.RECOMMENDATIONS,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { backStack ->
            val sessionId = backStack.arguments?.getString("sessionId") ?: return@composable
            val biologicalControl = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
            val chemicalSprays = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
            val otherMethods = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
            RecommendationEntryScreen(
                biologicalControl = biologicalControl.value,
                chemicalSprays = chemicalSprays.value,
                otherMethods = otherMethods.value,
                onBiologicalControlChange = { biologicalControl.value = it },
                onChemicalSpraysChange = { chemicalSprays.value = it },
                onOtherMethodsChange = { otherMethods.value = it },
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
