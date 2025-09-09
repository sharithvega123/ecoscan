package com.example.ecoscam

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ecoscam.viewmodel.AuthViewModel
import com.example.ecoscam.viewmodel.AuthViewModelFactory
import com.example.ecoscam.viewmodel.PointsViewModel
import com.example.ecoscam.viewmodel.PointsViewModelFactory
import com.example.ecoscam.viewmodel.PointsState
import com.example.ecoscam.viewmodel.RedeemUiState
import com.example.ecoscam.data.SessionManager
import com.example.ecoscam.ui.theme.EcoScamTheme
import com.example.ecoscam.ui.components.GradientButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ApiResponse(
    val success: Boolean,
    val pointType: String? = null,
    val points: Int = 0,
    val message: String = ""
)

@Composable
fun PointsScreen(
    onNavigateToRedeem: () -> Unit = {},
    onNavigateToSponsors: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(context))
    val pointsViewModel: PointsViewModel = viewModel(factory = PointsViewModelFactory(context))
    
    val pointsState by pointsViewModel.pointsState.collectAsState()
    val isRefreshing by pointsViewModel.isRefreshing.collectAsState()
    
    // Obtener información del usuario logueado
    val sessionManager = remember { SessionManager(context) }
    val userData = remember { sessionManager.getUserData() }
    val userName = userData?.name ?: "Usuario"
    
    var codeText by remember { mutableStateOf("") }
    val redeemState by pointsViewModel.redeemState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }
    
    // Función para simular llamada a API
    suspend fun validateCode(code: String): ApiResponse {
        delay(1500) // Simular latencia de red
        
        return when {
            code.startsWith("APR") -> ApiResponse(true, "aprovechables", 50, "¡Código válido! Material aprovechable registrado")
            code.startsWith("NAP") -> ApiResponse(true, "noAprovechables", 25, "¡Código válido! Material no aprovechable registrado") 
            code.startsWith("PAP") -> ApiResponse(true, "papel", 75, "¡Código válido! Papel registrado")
            code.length == 8 && code.all { it.isLetterOrDigit() } -> {
                // Simular validación aleatoria para códigos de 8 caracteres
                val types = listOf("aprovechables", "noAprovechables", "papel")
                val points = listOf(45, 30, 60)
                val randomIndex = code.hashCode().mod(3).let { if (it < 0) it + 3 else it }
                ApiResponse(true, types[randomIndex], points[randomIndex], "¡Código válido! Material registrado")
            }
            else -> ApiResponse(false, null, 0, "Código inválido. Verifica e intenta nuevamente")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Logo
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier
                .size(150.dp)
                .padding(bottom = 16.dp)
        )

        // Título y botones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Puntos",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF9800),
                textAlign = TextAlign.Center
            )
            
            Row {
                // Botón de refresh
                IconButton(
                    onClick = { 
                        pointsViewModel.refreshPoints()
                    },
                    enabled = !isRefreshing
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar puntos"
                        )
                    }
                }
                
                // Botón de logout
                IconButton(
                    onClick = { 
                        authViewModel.logout()
                        // La navegación se manejará automáticamente por el estado de sesión
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Cerrar sesión"
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Saludo personalizado al usuario
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFF3E0)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "¡Bienvenido!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFE65100)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = userName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF9800)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Cuadro para ingresar código promocional
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Ingresa código de reciclaje",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = codeText,
                    onValueChange = { codeText = it },
                    label = { Text("Código") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    maxLines = 1
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                GradientButton(
                    text = if (redeemState is RedeemUiState.Loading) "Validando..." else "Validar Código",
                    onClick = {
                        if (codeText.isNotBlank() && redeemState !is RedeemUiState.Loading) {
                            pointsViewModel.redeemCode(codeText)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Mostrar respuesta del canje real
                when (val rs = redeemState) {
                    is RedeemUiState.Success -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                        ) {
                            Text(
                                text = rs.message,
                                modifier = Modifier.padding(12.dp),
                                color = Color(0xFF2E7D32)
                            )
                        }
                        // Limpiar input y ocultar mensaje a los 5s
                        LaunchedEffect(rs) {
                            codeText = ""
                            focusManager.clearFocus()
                            // refrescar puntos con indicador
                            pointsViewModel.refreshPoints()
                            kotlinx.coroutines.delay(5000)
                            pointsViewModel.resetRedeemState()
                        }
                    }
                    is RedeemUiState.Error -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Text(
                                text = rs.message,
                                modifier = Modifier.padding(12.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    else -> {}
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Mostrar puntos por categoría
        when (pointsState) {
            is PointsState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(50.dp),
                    color = Color(0xFFFF9800)
                )
            }
            is PointsState.Error -> {
                val errorMessage = (pointsState as PointsState.Error).message
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (errorMessage.contains("No hay token de acceso")) 
                            Color(0xFFFFF3E0) 
                        else 
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (errorMessage.contains("No hay token de acceso")) 
                                "¡Bienvenido a EcoScan!" 
                            else 
                                "Error al obtener puntos",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (errorMessage.contains("No hay token de acceso")) 
                                Color(0xFFE65100) 
                            else 
                                MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (errorMessage.contains("No hay token de acceso")) 
                                "Comienza a reciclar escaneando códigos para ganar tus primeros puntos" 
                            else 
                                errorMessage,
                            fontSize = 14.sp,
                            color = if (errorMessage.contains("No hay token de acceso")) 
                                Color(0xFFE65100) 
                            else 
                                MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            is PointsState.Success -> {
                val puntos = (pointsState as PointsState.Success).puntos
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Puntos Aprovechables
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Aprovechables",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF4CAF50)
                        )
                        Text(
                            text = "${puntos.aprovechables}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CAF50)
                        )
                        Text(
                            text = "pts",
                            fontSize = 10.sp,
                            color = Color(0xFF4CAF50)
                        )
                    }
                    
                    // Puntos No Aprovechables
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Aprovechables",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFFF9800)
                        )
                        Text(
                            text = "${puntos.noAprovechables}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF9800)
                        )
                        Text(
                            text = "pts",
                            fontSize = 10.sp,
                            color = Color(0xFFFF9800)
                        )
                    }
                    
                    // Puntos Papel
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Papel",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF2196F3)
                        )
                        Text(
                            text = "${puntos.papel}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2196F3)
                        )
                        Text(
                            text = "pts",
                            fontSize = 10.sp,
                            color = Color(0xFF2196F3)
                        )
                    }
                }
                
                // Total de puntos
                Spacer(modifier = Modifier.height(16.dp))
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Total de Puntos",
                            fontSize = 16.sp,
                            color = Color(0xFFE65100)
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = "${pointsViewModel.getTotalPoints()}",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF9800)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Botón de canjear
        GradientButton(
            text = "Ver Recompensas",
            onClick = onNavigateToRedeem,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Botón de patrocinadores
        GradientButton(
            text = "Ver Patrocinadores",
            onClick = onNavigateToSponsors,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Texto adicional
        Text(
            text = "¡Escanea códigos de productos reciclables y gana puntos!",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PointsScreenPreview() {
    EcoScamTheme {
        PointsScreen()
    }
}
