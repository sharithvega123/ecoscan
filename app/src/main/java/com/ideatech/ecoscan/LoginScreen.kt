package com.ideatech.ecoscan

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ideatech.ecoscan.R
import com.ideatech.ecoscan.viewmodel.AuthViewModel
import com.ideatech.ecoscan.ui.components.AnimatedGradientTextField
import com.ideatech.ecoscan.ui.components.GradientButton

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToMain: () -> Unit,
    viewModel: AuthViewModel
) {
    var email by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()
    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            is com.ideatech.ecoscan.data.AuthResult.Success -> {
                onNavigateToMain()
            }
            is com.ideatech.ecoscan.data.AuthResult.Error -> {
                // No-op here; UI will show error below
            }
            else -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
        ) {
            // --- LOGO ---
            Image(
                painter = painterResource(id = R.drawable.logo), // coloca tu logo en drawable
                contentDescription = "Logo",
                modifier = Modifier
                    .size(200.dp)
                    .padding(bottom = 16.dp)
            )

            // EMAIL
            AnimatedGradientTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = "Correo electrónico"
            )

            // BOTÓN LOGIN
            GradientButton(
                text = if (isLoading) "Verificando..." else "Iniciar Sesión",
                onClick = {
                    if (!isLoading) {
                        viewModel.login(email)
                    }
                }
            )

            when (val state = authState) {
                is com.ideatech.ecoscan.data.AuthResult.Error -> {
                    Text(
                        text = state.message,
                        color = Color.Red,
                        fontSize = 14.sp
                    )
                }
                else -> Unit
            }

            // BOTÓN REGISTRO
            GradientButton(
                text = "Regístrate Gratis",
                onClick = { onNavigateToRegister() }
            )
            
            // Texto adicional
            Text(
                text = "¿Ya tienes cuenta? Usa el botón de arriba para iniciar sesión",
                color = Color(0xFF666666),
                fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

