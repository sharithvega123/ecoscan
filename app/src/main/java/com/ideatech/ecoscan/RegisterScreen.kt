package com.ideatech.ecoscan

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ideatech.ecoscan.data.AuthResult
import com.ideatech.ecoscan.viewmodel.AuthViewModel
import com.ideatech.ecoscan.viewmodel.AuthViewModelFactory
import androidx.compose.material3.ExperimentalMaterial3Api
import com.ideatech.ecoscan.ui.components.CustomAlertDialog
import com.ideatech.ecoscan.ui.components.AlertType
import com.ideatech.ecoscan.ui.components.CustomSnackBar
import com.ideatech.ecoscan.ui.components.SnackBarType
import com.ideatech.ecoscan.ui.components.AnimatedGradientTextField
import com.ideatech.ecoscan.ui.components.GradientButton
import android.util.Log

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit = {},
    onNavigateToMain: () -> Unit = {},
    viewModel: AuthViewModel? = null,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var sexo by remember { mutableStateOf("") }
    var grado by remember { mutableStateOf("") }
    var sexoExpanded by remember { mutableStateOf(false) }
    var gradoExpanded by remember { mutableStateOf(false) }
    var jornada by remember { mutableStateOf("") }
    var jornadaExpanded by remember { mutableStateOf(false) }
    var showSuccessAlert by remember { mutableStateOf(false) }
    var showErrorSnackBar by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    // Usar el ViewModel si se proporciona, o crear uno nuevo
    val authViewModel = viewModel ?: run {
        val context = LocalContext.current
        viewModel(factory = AuthViewModelFactory(context))
    }
    
    val authState by authViewModel.authState.collectAsState()
    val isLoading by authViewModel.isLoading.collectAsState()
    
    LaunchedEffect(authState) {
        Log.d("RegisterScreen", "AuthState cambiado: $authState")
        when (authState) {
            is AuthResult.Success -> {
                Log.d("RegisterScreen", "Recibido AuthResult.Success")
                // No navegar automáticamente aquí, dejar que la alerta maneje la navegación
                // Solo mostrar la alerta si es un registro exitoso
            }
            is AuthResult.RegistrationSuccess -> {
                Log.d("RegisterScreen", "Recibido AuthResult.RegistrationSuccess, mostrando alerta...")
                showSuccessAlert = true
            }
            is AuthResult.Error -> {
                Log.d("RegisterScreen", "Recibido AuthResult.Error: ${(authState as AuthResult.Error).message}")
                errorMessage = (authState as AuthResult.Error).message
                showErrorSnackBar = true
            }
            else -> {
                Log.d("RegisterScreen", "Recibido otro estado: $authState")
            }
        }
    }
    
    Box(
        modifier = modifier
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
                .verticalScroll(rememberScrollState())
        ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier
                .size(200.dp)
                .padding(bottom = 16.dp)
        )

        AnimatedGradientTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = "Nombre completo"
        )

        AnimatedGradientTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = "Correo electrónico"
        )
        
        // Indicación para el correo electrónico
        Text(
            text = "💡 Este correo será tu identificación en EcoScan. No necesita ser real, solo único.",
            fontSize = 12.sp,
            color = Color(0xFF666666),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )

        // Sexo (Select)
        DropdownField(
            label = "Sexo",
            value = sexo,
            expanded = sexoExpanded,
            onExpandedChange = { sexoExpanded = it },
            options = listOf("Femenino", "Masculino", "Otro"),
            onSelect = { selection -> sexo = selection }
        )

        // Grado (Select)
        DropdownField(
            label = "Grado",
            value = grado,
            expanded = gradoExpanded,
            onExpandedChange = { gradoExpanded = it },
            options = listOf("Sexto", "Séptimo", "Octavo", "Noveno", "Décimo", "Undécimo"),
            onSelect = { selection -> grado = selection }
        )

        // Jornada (Select)
        DropdownField(
            label = "Jornada",
            value = jornada,
            expanded = jornadaExpanded,
            onExpandedChange = { jornadaExpanded = it },
            options = listOf("Mañana", "Tarde"),
            onSelect = { selection -> jornada = selection }
        )

        val allFilled = name.isNotBlank() && email.isNotBlank() && sexo.isNotBlank() && grado.isNotBlank() && jornada.isNotBlank()
        GradientButton(
            text = if (isLoading) "Creando..." else "Crear Cuenta",
            onClick = {
                if (!isLoading && allFilled) {
                    authViewModel.register(name.trim(), email.trim(), sexo, grado, jornada)
                }
            }
        )

        // El error se muestra con SnackBar en lugar de texto estático

            TextButton(onClick = onNavigateToLogin) {
                Text(
                    text = "¿Ya tienes cuenta? Inicia sesión",
                    color = Color(0xFF4CAF50)
                )
            }
        }
        
        // Mostrar alerta de éxito cuando el registro sea exitoso
        if (showSuccessAlert && authState is AuthResult.RegistrationSuccess) {
            val hasToken = authViewModel.getAuthToken()?.isNotBlank() == true
            CustomAlertDialog(
                title = "¡Registro Exitoso!",
                message = (authState as AuthResult.RegistrationSuccess).message,
                confirmText = if (hasToken) "Continuar" else "Iniciar Sesión",
                type = AlertType.SUCCESS,
                onConfirm = {
                    showSuccessAlert = false
                    authViewModel.resetAuthState()
                    if (hasToken) {
                        onNavigateToMain()
                    } else {
                        onNavigateToLogin()
                    }
                }
            )
        }
        
        // Mostrar SnackBar de error
        CustomSnackBar(
            message = errorMessage,
            type = SnackBarType.ERROR,
            show = showErrorSnackBar,
            onDismiss = {
                showErrorSnackBar = false
                errorMessage = ""
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen()
}

@Composable
fun AnimatedGradientPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isVisible: Boolean,
    onToggleVisibility: () -> Unit,
    imeAction: ImeAction
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) Color(0xFF4CAF50) else Color.Gray,
        label = "borderAnimPwd"
    )

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.Gray) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent
        ),
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        trailingIcon = {
            TextButton(onClick = onToggleVisibility) {
                Text(text = if (isVisible) "Ocultar" else "Mostrar", color = Color(0xFF4CAF50))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    label: String,
    value: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) Color(0xFF4CAF50) else Color.Gray,
        label = "borderAnimDropdown"
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
                .border(
                    width = if (isFocused) 2.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(12.dp)
                ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}
