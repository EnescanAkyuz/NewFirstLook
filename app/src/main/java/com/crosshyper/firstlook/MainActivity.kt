package com.crosshyper.firstlook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.crosshyper.firstlook.data.ai.GeminiClient
import com.crosshyper.firstlook.data.history.FirestoreAnalysesRepository
import com.crosshyper.firstlook.data.repository.AuthRepositoryImpl
import com.crosshyper.firstlook.data.repository.PlatformRepositoryImpl
import com.crosshyper.firstlook.domain.usecase.GetPlatformsUseCase
import com.crosshyper.firstlook.ui.analysis.AnalysisViewModel
import com.crosshyper.firstlook.ui.analysis.PrivacyScreen
import com.crosshyper.firstlook.ui.analysis.ScientificBasisScreen
import com.crosshyper.firstlook.ui.auth.LoginScreen
import com.crosshyper.firstlook.ui.auth.LoginViewModel
import com.crosshyper.firstlook.ui.auth.RegisterScreen
import com.crosshyper.firstlook.ui.auth.RegisterViewModel
import com.crosshyper.firstlook.ui.home.HomeScreen
import com.crosshyper.firstlook.ui.home.HomeViewModel
import com.crosshyper.firstlook.ui.onboarding.OnboardingScreen
import com.crosshyper.firstlook.ui.onboarding.OnboardingViewModel
import com.crosshyper.firstlook.ui.pro.ProScreen
import com.crosshyper.firstlook.ui.profile.ProfileScreen
import com.crosshyper.firstlook.ui.theme.NewFirstLookTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.crosshyper.firstlook.ui.history.HistoryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Firebase Initialization
        val auth = FirebaseAuth.getInstance()
        val firestore = FirebaseFirestore.getInstance()

        // Manual Dependency Injection
        val platformRepository = PlatformRepositoryImpl()
        val getPlatformsUseCase = GetPlatformsUseCase(platformRepository)
        val onboardingViewModel = OnboardingViewModel(getPlatformsUseCase)

        val authRepository = AuthRepositoryImpl(auth, firestore)
        val registerViewModel = RegisterViewModel(authRepository)
        val loginViewModel = LoginViewModel(authRepository)

        val homeViewModel = HomeViewModel(auth, firestore)

        val analysesRepository = FirestoreAnalysesRepository(auth, firestore)
        val geminiClient = GeminiClient()
        val analysisViewModel = AnalysisViewModel(geminiClient, analysesRepository)
        val historyViewModel = HistoryViewModel(analysesRepository)

        setContent {
            NewFirstLookTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    // Check if user is already logged in
                    val startDestination = if (auth.currentUser != null) "home" else "scientific_basis"

                    NavHost(
                        navController = navController,
                        startDestination = startDestination
                    ) {
                        composable("scientific_basis") {
                            ScientificBasisScreen(
                                onNext = { navController.navigate("privacy") }
                            )
                        }
                        composable("privacy") {
                            PrivacyScreen(
                                onBack = { navController.popBackStack() },
                                onNext = { navController.navigate("onboarding") }
                            )
                        }
                        composable("onboarding") {
                            OnboardingScreen(
                                viewModel = onboardingViewModel,
                                onContinue = { navController.navigate("register") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("register") {
                            RegisterScreen(
                                viewModel = registerViewModel,
                                onRegisterSuccess = {
                                    navController.navigate("home") {
                                        popUpTo("scientific_basis") { inclusive = true }
                                    }
                                },
                                onLoginClick = { navController.navigate("login") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("login") {
                            LoginScreen(
                                viewModel = loginViewModel,
                                onLoginSuccess = {
                                    navController.navigate("home") {
                                        popUpTo("scientific_basis") { inclusive = true }
                                    }
                                },
                                onRegisterClick = { navController.navigate("register") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("home") {
                            HomeScreen(
                                viewModel = homeViewModel,
                                onNavigateToAnalysis = { navController.navigate("analysis_loading") },
                                onNavigateToPro = { navController.navigate("pro") },
                                onNavigateToProfile = { navController.navigate("profile") },
                                onNavigateToHistory = { navController.navigate("history") }
                            )
                        }
                        composable("analysis_loading") {
                            com.crosshyper.firstlook.ui.analysis.AnalysisLoadingScreen(
                                viewModel = analysisViewModel,
                                onClose = { navController.popBackStack() },
                                onFinished = { analysisId ->
                                    navController.navigate("analysis_results/$analysisId")
                                }
                            )
                        }
                        composable(
                            route = "analysis_results/{analysisId}",
                            arguments = listOf(navArgument("analysisId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val analysisId = backStackEntry.arguments?.getString("analysisId")
                            com.crosshyper.firstlook.ui.analysis.AnalysisResultsScreen(
                                viewModel = analysisViewModel,
                                analysisId = analysisId,
                                onNewScan = { navController.navigate("analysis_loading") },
                                onNavigateToPro = { navController.navigate("pro") },
                                onBackToHome = {
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // Backwards compatibility (eski route)
                        composable("analysis_results") {
                            // id yoksa son analizi gösteremeyiz; kullanıcıyı history'e ya da home'a döndürelim.
                            navController.navigate("home")
                        }

                        composable("history") {
                            com.crosshyper.firstlook.ui.history.HistoryScreen(
                                viewModel = historyViewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateToHome = {
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                },
                                onNavigateToAnalysisResult = { analysisId ->
                                    navController.navigate("analysis_results/$analysisId")
                                }
                            )
                        }

                        composable("pro") {
                            ProScreen(
                                onClose = { navController.popBackStack() },
                                onSubscribe = { navController.navigate("home") }
                            )
                        }
                        composable("profile") {
                            ProfileScreen(
                                viewModel = homeViewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateToHome = { navController.navigate("home") },
                                onNavigateToPro = { navController.navigate("pro") },
                                onLogout = {
                                    auth.signOut()
                                    navController.navigate("login") {
                                        popUpTo(0)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
