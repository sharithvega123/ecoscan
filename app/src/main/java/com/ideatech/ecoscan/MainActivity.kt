package com.ideatech.ecoscan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.ideatech.ecoscan.ui.theme.EcoScanTheme
import com.ideatech.ecoscan.viewmodel.AuthViewModel
import com.ideatech.ecoscan.viewmodel.AuthViewModelFactory
import com.ideatech.ecoscan.data.SessionState
import com.ideatech.ecoscan.ui.AuthScreen
import com.ideatech.ecoscan.PointsScreen
import com.ideatech.ecoscan.RedeemScreen
import com.ideatech.ecoscan.SponsorsScreen
import com.ideatech.ecoscan.CanjesScreen
import com.ideatech.ecoscan.data.SessionManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Siempre limpiar cualquier sesión previa al iniciar la app
        SessionManager(this).clearSession()
        setContent {
            EcoScanTheme {
                EcoScanApp()
            }
        }
    }
}

@Composable
fun EcoScanApp() {
    val navController = rememberNavController()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "auth",
            modifier = Modifier.padding(innerPadding)
        ) {
            // Rutas de autenticación (accesibles sin login)
            composable("auth") {
                AuthScreen(
                    onNavigateToMain = {
                        navController.navigate("points") {
                            popUpTo("auth") { inclusive = true }
                        }
                    }
                )
            }

            // Rutas protegidas (requieren login)
            composable("points") {
                ProtectedRoute(
                    onUnauthenticated = {
                        navController.navigate("auth") {
                            popUpTo("points") { inclusive = true }
                        }
                    }
                ) {
                    PointsScreen(
                        onNavigateToRedeem = {
                            navController.navigate("redeem")
                        },
                        onNavigateToSponsors = {
                            navController.navigate("sponsors")
                        }
                    )
                }
            }

            composable("redeem") {
                ProtectedRoute(
                    onUnauthenticated = {
                        navController.navigate("auth") {
                            popUpTo("redeem") { inclusive = true }
                        }
                    }
                ) {
                    RedeemScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onNavigateToSponsors = { sponsorId ->
                            if (sponsorId != null) {
                                navController.navigate("sponsors/$sponsorId")
                            } else {
                                navController.navigate("sponsors")
                            }
                        },
                        onNavigateToCanjes = {
                            navController.navigate("canjes")
                        }
                    )
                }
            }

            composable(
                route = "sponsors/{selectedSponsorId}",
                arguments = listOf(
                    navArgument("selectedSponsorId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val selectedSponsorId = backStackEntry.arguments?.getInt("selectedSponsorId")
                ProtectedRoute(
                    onUnauthenticated = {
                        navController.navigate("auth") {
                            popUpTo("sponsors") { inclusive = true }
                        }
                    }
                ) {
                    SponsorsScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        selectedSponsorId = if (selectedSponsorId == -1) null else selectedSponsorId
                    )
                }
            }

            composable("canjes") {
                ProtectedRoute(
                    onUnauthenticated = {
                        navController.navigate("auth") {
                            popUpTo("canjes") { inclusive = true }
                        }
                    }
                ) {
                    CanjesScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
            
            composable("sponsors") {
                ProtectedRoute(
                    onUnauthenticated = {
                        navController.navigate("auth") {
                            popUpTo("sponsors") { inclusive = true }
                        }
                    }
                ) {
                    SponsorsScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProtectedRoute(
    onUnauthenticated: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(context))
    val sessionState by authViewModel.sessionState.collectAsState()

    when (sessionState) {
        is SessionState.Loading -> {
            // Mostrar loading
            CircularProgressIndicator()
        }
        is SessionState.Authenticated -> {
            // Usuario autenticado, mostrar contenido
            content()
        }
        is SessionState.Unauthenticated -> {
            // Usuario no autenticado, redirigir a login
            LaunchedEffect(Unit) { onUnauthenticated() }
        }
    }
}
