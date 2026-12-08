package com.example.ucp2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.di.AppContainer
import com.example.ucp2.ui.auth.AuthViewModel
import com.example.ucp2.ui.auth.LoginScreen
import com.example.ucp2.ui.auth.RegisterScreen
import com.example.ucp2.ui.components.LoadingView
import com.example.ucp2.ui.hewan.HewanDetailScreen
import com.example.ucp2.ui.hewan.HewanDetailViewModel
import com.example.ucp2.ui.hewan.HewanFormScreen
import com.example.ucp2.ui.hewan.HewanFormViewModel
import com.example.ucp2.ui.hewan.HewanListScreen
import com.example.ucp2.ui.hewan.HewanListViewModel
import kotlinx.coroutines.flow.first

private const val KEY_LOGIN_INFO = "login_info"
private const val KEY_REFRESH_LIST = "refresh_list"
private const val KEY_FEEDBACK_MSG = "feedback_msg"
private const val KEY_REFRESH_DETAIL = "refresh_detail"

@Composable
fun TernakNavGraph(
    container: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    fun navigateToLoginClearingStack(message: String? = null) {
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
        if (!message.isNullOrBlank()) {
            navController.currentBackStackEntry?.savedStateHandle?.set(KEY_LOGIN_INFO, message)
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            LaunchedEffect(Unit) {
                val token = container.authRepository.tokenFlow.first()
                val destination = if (!token.isNullOrBlank()) {
                    Screen.HewanList.route
                } else {
                    Screen.Login.route
                }
                navController.navigate(destination) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
            LoadingView(message = "Memeriksa sesi...")
        }

        composable(Screen.Login.route) { backStackEntry ->
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.Factory(container.authRepository)
            )
            val infoMessage by backStackEntry.savedStateHandle
                .getStateFlow<String?>(KEY_LOGIN_INFO, null)
                .collectAsStateWithLifecycle()

            LoginScreen(
                viewModel = authViewModel,
                infoMessage = infoMessage,
                onConsumeInfoMessage = {
                    backStackEntry.savedStateHandle[KEY_LOGIN_INFO] = null
                },
                onLoginSuccess = {
                    navController.navigate(Screen.HewanList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.Factory(container.authRepository)
            )
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { msg ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(KEY_LOGIN_INFO, msg)
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.HewanList.route) { backStackEntry ->
            val listViewModel: HewanListViewModel = viewModel(
                factory = HewanListViewModel.Factory(
                    container.hewanRepository,
                    container.authRepository
                )
            )
            val shouldRefresh by backStackEntry.savedStateHandle
                .getStateFlow(KEY_REFRESH_LIST, false)
                .collectAsStateWithLifecycle()
            val feedbackMessage by backStackEntry.savedStateHandle
                .getStateFlow<String?>(KEY_FEEDBACK_MSG, null)
                .collectAsStateWithLifecycle()

            HewanListScreen(
                viewModel = listViewModel,
                shouldRefresh = shouldRefresh,
                feedbackMessage = feedbackMessage,
                onConsumeRefresh = {
                    backStackEntry.savedStateHandle[KEY_REFRESH_LIST] = false
                },
                onConsumeFeedback = {
                    backStackEntry.savedStateHandle[KEY_FEEDBACK_MSG] = null
                },
                onHewanClick = { id ->
                    navController.navigate(Screen.HewanDetail.createRoute(id))
                },
                onAddClick = {
                    navController.navigate(Screen.HewanAdd.route)
                },
                onSessionExpired = { msg ->
                    navigateToLoginClearingStack(msg)
                },
                onLoggedOut = {
                    navigateToLoginClearingStack("Anda berhasil logout")
                }
            )
        }

        composable(
            route = Screen.HewanDetail.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            val detailViewModel: HewanDetailViewModel = viewModel(
                factory = HewanDetailViewModel.Factory(container.hewanRepository)
            )
            val shouldRefresh by backStackEntry.savedStateHandle
                .getStateFlow(KEY_REFRESH_DETAIL, false)
                .collectAsStateWithLifecycle()

            HewanDetailScreen(
                hewanId = hewanId,
                viewModel = detailViewModel,
                shouldRefresh = shouldRefresh,
                onConsumeRefresh = {
                    backStackEntry.savedStateHandle[KEY_REFRESH_DETAIL] = false
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onEditClick = { id ->
                    navController.navigate(Screen.HewanEdit.createRoute(id))
                },
                onDeleteSuccess = { msg ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(KEY_REFRESH_LIST, true)
                    navController.previousBackStackEntry?.savedStateHandle?.set(KEY_FEEDBACK_MSG, msg)
                    navController.popBackStack()
                },
                onSessionExpired = { msg ->
                    navigateToLoginClearingStack(msg)
                }
            )
        }

        composable(Screen.HewanAdd.route) {
            val formViewModel: HewanFormViewModel = viewModel(
                factory = HewanFormViewModel.Factory(container.hewanRepository)
            )
            HewanFormScreen(
                editId = null,
                viewModel = formViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSubmitSuccess = { msg ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(KEY_REFRESH_LIST, true)
                    navController.previousBackStackEntry?.savedStateHandle?.set(KEY_FEEDBACK_MSG, msg)
                    navController.popBackStack()
                },
                onSessionExpired = { msg ->
                    navigateToLoginClearingStack(msg)
                }
            )
        }

        composable(
            route = Screen.HewanEdit.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            val formViewModel: HewanFormViewModel = viewModel(
                factory = HewanFormViewModel.Factory(container.hewanRepository)
            )
            HewanFormScreen(
                editId = hewanId,
                viewModel = formViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSubmitSuccess = { msg ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(KEY_REFRESH_DETAIL, true)
                    navController.getBackStackEntry(Screen.HewanList.route).savedStateHandle.apply {
                        set(KEY_REFRESH_LIST, true)
                        set(KEY_FEEDBACK_MSG, msg)
                    }
                    navController.popBackStack()
                },
                onSessionExpired = { msg ->
                    navigateToLoginClearingStack(msg)
                }
            )
        }
    }
}
