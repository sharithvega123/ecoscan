package com.ideatech.ecoscan.ui

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ideatech.ecoscan.viewmodel.AuthViewModel
import com.ideatech.ecoscan.viewmodel.AuthViewModelFactory
import com.ideatech.ecoscan.data.AuthResult
import com.ideatech.ecoscan.LoginScreen
import com.ideatech.ecoscan.RegisterScreen

@Composable
fun AuthScreen(
    onNavigateToMain: () -> Unit
) {
    var showLogin by remember { mutableStateOf(true) }

    if (showLogin) {
        LoginScreenWrapper(
            onNavigateToMain = onNavigateToMain,
            onNavigateToRegister = { showLogin = false }
        )
    } else {
        RegisterScreenWrapper(
            onNavigateToMain = onNavigateToMain,
            onNavigateToLogin = { showLogin = true }
        )
    }
}

@Composable
fun LoginScreenWrapper(
    onNavigateToMain: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(context))
    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        if (authState is AuthResult.Success) {
            onNavigateToMain()
        }
    }

    LoginScreen(
        onNavigateToRegister = {
            authViewModel.resetAuthState()
            onNavigateToRegister()
        },
        onNavigateToMain = onNavigateToMain,
        viewModel = authViewModel
    )
}

@Composable
fun RegisterScreenWrapper(
    onNavigateToMain: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(context))
    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthResult.Success -> {
                // Solo navegar automáticamente si NO estamos en el proceso de registro
                // El registro exitoso se maneja completamente en el RegisterScreen
                // No hacemos navegación automática aquí
            }
            is AuthResult.RegistrationSuccess -> {
                // El registro exitoso se maneja en el RegisterScreen con la alerta
                // No hacemos nada aquí, solo esperamos a que el usuario confirme
            }
            else -> {}
        }
    }

    RegisterScreen(
        onNavigateToLogin = {
            authViewModel.resetAuthState()
            onNavigateToLogin()
        },
        onNavigateToMain = onNavigateToMain,
        viewModel = authViewModel
    )
}
