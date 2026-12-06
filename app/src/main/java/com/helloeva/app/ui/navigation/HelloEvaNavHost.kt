package com.helloeva.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.helloeva.app.HelloEvaApp
import com.helloeva.app.ui.screens.chat.ChatScreen
import com.helloeva.app.ui.screens.create.CreateConversationViewModel
import com.helloeva.app.ui.screens.create.SurveyScreen
import com.helloeva.app.ui.screens.create.TargetGradeScreen
import com.helloeva.app.ui.screens.home.HomeScreen
import com.helloeva.app.ui.screens.login.LoginScreen
import com.helloeva.app.ui.screens.onboarding.OnboardingScreen
import com.helloeva.app.ui.screens.settings.InfoPage
import com.helloeva.app.ui.screens.settings.InfoScreen
import com.helloeva.app.ui.screens.settings.SettingsScreen
import com.helloeva.app.ui.screens.start.StartScreen
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

// Type-safe routes
@Serializable data object LoginRoute
@Serializable data object OnboardingRoute
@Serializable data object HomeRoute
@Serializable data object SettingsRoute
@Serializable data class InfoRoute(val page: String)
@Serializable data object CreateGraph
@Serializable data object TargetGradeRoute
@Serializable data object SurveyRoute
@Serializable data class StartRoute(val conversationId: Long)
@Serializable data class ChatRoute(val conversationId: Long)

/**
 * login ─(first run)→ onboarding → home
 * home → settings → notice / terms / privacy
 * A saved token skips login; losing it (logout, withdraw, 401) goes back to login.
 * home → [create: target grade → survey 1..8] → start → chat
 * home → chat (resume / read-only)
 */
@Composable
fun HelloEvaNavHost(navController: NavHostController = rememberNavController()) {
    val container = (LocalContext.current.applicationContext as HelloEvaApp).container
    val scope = rememberCoroutineScope()

    fun goToLogin() {
        if (navController.currentDestination?.hasRoute(LoginRoute::class) == true) return
        navController.navigate(LoginRoute) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun goAfterLogin() {
        scope.launch {
            val next: Any = if (container.tokenManager.isOnboardingDone()) HomeRoute else OnboardingRoute
            navController.navigate(next) { popUpTo(LoginRoute) { inclusive = true } }
        }
    }

    // Pick the first screen from the saved token before drawing anything, so a logged-in user
    // never sees the login screen flash on a slow cold start.
    val startDestination by produceState<Any?>(initialValue = null) {
        val tokenManager = container.tokenManager
        value = when {
            tokenManager.getAccessToken().isNullOrEmpty() -> LoginRoute
            tokenManager.isOnboardingDone() -> HomeRoute
            else -> OnboardingRoute
        }
    }
    val start = startDestination ?: run {
        Box(Modifier.fillMaxSize().background(Color.White))
        return
    }

    // The token is removed on logout, withdraw and any 401 (AuthInterceptor).
    LaunchedEffect(Unit) {
        container.tokenManager.accessTokenFlow.collect { token ->
            if (token.isNullOrEmpty()) goToLogin()
        }
    }

    NavHost(navController = navController, startDestination = start) {
        composable<LoginRoute> {
            LoginScreen(onLoginSuccess = ::goAfterLogin)
        }
        composable<OnboardingRoute> {
            OnboardingScreen(onFinish = {
                scope.launch {
                    container.tokenManager.setOnboardingDone()
                    navController.navigate(HomeRoute) { popUpTo(OnboardingRoute) { inclusive = true } }
                }
            })
        }
        composable<HomeRoute> {
            HomeScreen(
                onNewConversation = { navController.navigate(CreateGraph) },
                onOpenConversation = { navController.navigate(ChatRoute(it.id)) },
                onSettings = { navController.navigate(SettingsRoute) },
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenInfo = { page -> navController.navigate(InfoRoute(page.name)) },
                onSignedOut = ::goToLogin,
            )
        }
        composable<InfoRoute> { entry ->
            val page = InfoPage.valueOf(entry.toRoute<InfoRoute>().page)
            InfoScreen(page, onBack = { navController.popBackStack() })
        }
        navigation<CreateGraph>(startDestination = TargetGradeRoute) {
            composable<TargetGradeRoute> { entry ->
                val parent = remember(entry) { navController.getBackStackEntry(CreateGraph) }
                val vm: CreateConversationViewModel = viewModel(parent, factory = CreateConversationViewModel.Factory)
                TargetGradeScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(SurveyRoute) },
                )
            }
            composable<SurveyRoute> { entry ->
                val parent = remember(entry) { navController.getBackStackEntry(CreateGraph) }
                val vm: CreateConversationViewModel = viewModel(parent, factory = CreateConversationViewModel.Factory)
                SurveyScreen(
                    viewModel = vm,
                    onExit = { navController.popBackStack() },
                    onCreated = { id ->
                        navController.navigate(StartRoute(id)) { popUpTo(CreateGraph) { inclusive = true } }
                    },
                )
            }
        }
        composable<StartRoute> { entry ->
            val id = entry.toRoute<StartRoute>().conversationId
            StartScreen(
                onBack = { navController.popBackStack() },
                onStart = {
                    navController.navigate(ChatRoute(id)) { popUpTo<StartRoute> { inclusive = true } }
                },
            )
        }
        composable<ChatRoute> {
            ChatScreen(onBack = { navController.popBackStack() })
        }
    }
}
