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
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Nature
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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

data class RedeemSuccessResponse(
    val message: String,
    val captura: Captura,
    val material: Material,
    val categoria: Categoria,
    val puntaje_adicional: Int
)

data class Captura(
    val id: Int,
    val codigo: String,
    val material_id: Int,
    val puntos: Int,
    val canjeado_por: Int,
    val created_at: String,
    val updated_at: String,
    val material: Material
)

data class Material(
    val id: Int,
    val categoria_id: Int,
    val material: String,
    val puntos: Int,
    val descripcion: String?,
    val created_at: String,
    val updated_at: String,
    val categoria: Categoria
)

data class Categoria(
    val id: Int,
    val categoria: String,
    val descripcion: String?,
    val created_at: String?,
    val updated_at: String?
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
    var showEcoDialog by remember { mutableStateOf(false) }
    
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
                        // Limpiar input y mostrar diálogo ecológico
                        LaunchedEffect(rs) {
                            codeText = ""
                            focusManager.clearFocus()
                            // refrescar puntos con indicador
                            pointsViewModel.refreshPoints()
                            // Mostrar diálogo ecológico después de un breve delay
                            kotlinx.coroutines.delay(1000)
                            showEcoDialog = true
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

    // Diálogo ecológico flotante
    if (showEcoDialog) {
        val redeemSuccess = redeemState as? RedeemUiState.Success
        // CALCULA EL MATERIAL INFO AQUÍ UNA VEZ
        val specificMaterialInfo = redeemSuccess?.let {
            when {
                it.message.contains("aprovechable", ignoreCase = true) ->
                    getMaterialInfo(Material(1, 1, "plástico", 50, "Material aprovechable", "", "", Categoria(1, "Aprovechables", "", "", "")))
                it.message.contains("papel", ignoreCase = true) ->
                    getMaterialInfo(Material(3, 3, "papel", 75, "Material de papel", "", "", Categoria(3, "Papel", "", "", "")))
                else ->
                    getMaterialInfo(Material(2, 2, "vidrio", 25, "Material no aprovechable", "", "", Categoria(2, "No aprovechables", "", "", ""))) // O getDefaultMaterialInfo() si es el caso
            }
        } ?: getDefaultMaterialInfo() // Asegúrate de tener un fallback si redeemSuccess es null o no coincide

        val pointsToShow = redeemSuccess?.let {
            when {
                it.message.contains("aprovechable", ignoreCase = true) -> 50
                it.message.contains("papel", ignoreCase = true) -> 75
                else -> 25
            }
        } ?: 0

        EcoFloatingDialog(
            // PASA EL MATERIAL INFO CALCULADO
            calculatedMaterialInfo = specificMaterialInfo,
            points = pointsToShow,
            onDismiss = { showEcoDialog = false }
        )
    }
}

@Composable
fun EcoFloatingDialog(
    calculatedMaterialInfo: MaterialInfo, // Usamos la información del material ya procesada
    points: Int,
    onDismiss: () -> Unit
) {
    var showDialog by remember { mutableStateOf(true) }

    // Usamos el parámetro 'calculatedMaterialInfo' directamente
    val materialInfo = calculatedMaterialInfo

    if (showDialog) {
        Dialog(
            onDismissRequest = {
                // No hacer nada aquí para forzar el cierre con el botón
            },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            AnimatedVisibility(
                visible = showDialog,
                enter = slideInVertically(
                    initialOffsetY = { -it }, // Entra desde arriba
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ) + fadeIn(animationSpec = tween(600)),
                exit = slideOutVertically(
                    targetOffsetY = { -it }, // Sale hacia arriba
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(300))
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White // Fondo blanco para la tarjeta principal
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Icono
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(
                                    color = materialInfo.color.copy(alpha = 0.1f), // Color del material con alfa
                                    shape = RoundedCornerShape(40.dp) // Círculo
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = materialInfo.icon, // Icono del material
                                contentDescription = "Eco Icon",
                                modifier = Modifier.size(40.dp),
                                tint = materialInfo.color // Tinte del icono con el color del material
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Título - Usamos el título de materialInfo
                        Text(
                            text = materialInfo.title, // Título dinámico desde MaterialInfo
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = materialInfo.color, // Color del título según el material
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Información del material reciclado
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = materialInfo.color.copy(alpha = 0.1f) // Color del material con alfa
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    // Asumimos que quieres mostrar el nombre del material,
                                    // necesitarás una forma de obtenerlo desde materialInfo.title
                                    // o añadir una propiedad a MaterialInfo como 'name'.
                                    text = "Material: ${extractMaterialNameFromTitle(materialInfo.title)}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = materialInfo.color, // Color del texto según el material
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    // Similar para la categoría, podrías necesitar una propiedad en MaterialInfo
                                    // o derivarla si es posible. Por ahora, un placeholder.
                                    text = "Categoría: GENERAL", // Placeholder, ajusta según necesidad
                                    fontSize = 16.sp,
                                    color = Color(0xFF666666), // Color gris estándar
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Puntos Obtenidos: $points",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFF9800), // Color naranja para puntos
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Mensaje de cuidado del medio ambiente
                        Text(
                            text = "🌍 Cuidar el medio ambiente es responsabilidad de todos. Cada material que reciclas hace la diferencia.",
                            fontSize = 16.sp,
                            color = Color(0xFF333333), // Color oscuro para buena legibilidad
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Dato curioso específico del material - Usamos funFact de materialInfo
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFF8F9FA) // Un color de fondo muy claro
                            )
                        ) {
                            Text(
                                text = materialInfo.funFact, // Dato curioso desde MaterialInfo
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                fontSize = 13.sp,
                                color = Color(0xFF666666),
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }


                        Spacer(modifier = Modifier.height(24.dp))

                        // Botón de cerrar
                        Button(
                            onClick = {
                                showDialog = false // Oculta el diálogo internamente
                                onDismiss()       // Notifica al llamador que el diálogo se ha descartado
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = materialInfo.color // Color del botón según el material
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Text(
                                text = "¡Entendido!",
                                color = Color.White, // Texto blanco para contraste con el color del material
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// Función de ejemplo para extraer nombre del material, ajusta según necesidad
// Asegúrate de que esta función esté definida en el mismo archivo o sea accesible.
fun extractMaterialNameFromTitle(title: String): String {
    // Esta es una implementación simple, podrías necesitar algo más robusto
    // o considerar añadir una propiedad 'name' directamente a tu clase MaterialInfo.
    return when {
        title.contains("Vidrio", ignoreCase = true) -> "VIDRIO"
        title.contains("Plástico", ignoreCase = true) -> "PLÁSTICO"
        title.contains("Papel", ignoreCase = true) -> "PAPEL"
        title.contains("Metal", ignoreCase = true) -> "METAL"
        title.contains("Cartón", ignoreCase = true) -> "CARTÓN"
        // Si el título es genérico como "Material Aprovechable"
        title.contains("Aprovechable", ignoreCase = true) -> "APROVECHABLE"
        title.contains("No Aprovechable", ignoreCase = true) -> "NO APROVECHABLE"
        else -> title.uppercase() // Como último recurso, el título en mayúsculas
    }
}

data class EcoMessage(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val title: String,
    val message: String,
    val color: Color,
    val funFact: String
)

data class MaterialInfo(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val title: String,
    val message: String,
    val color: Color,
    val funFact: String
)

// Función para obtener información específica del material
fun getMaterialInfo(material: Material): MaterialInfo {
    return when (material.material.lowercase()) {
        "vidrio" -> MaterialInfo(
            icon = Icons.Default.Recycling,
            title = "🪟 ¡Vidrio Reciclado!",
            message = "El vidrio que reciclas puede reutilizarse infinitamente sin perder calidad. ¡Es 100% reciclable!",
            color = Color(0xFF2196F3),
            funFact = "Una botella de vidrio puede tardar hasta 1 millón de años en descomponerse en la naturaleza, pero puede reciclarse en solo 30 días."
        )
        "plástico" -> MaterialInfo(
            icon = Icons.Default.Eco,
            title = "🔄 ¡Plástico Reciclado!",
            message = "Cada botella de plástico que reciclas ahorra suficiente petróleo para llenar un cuarto de cucharadita.",
            color = Color(0xFF4CAF50),
            funFact = "El plástico reciclado puede convertirse en ropa, muebles, juguetes y hasta en nuevas botellas en solo 2-3 meses."
        )
        "papel" -> MaterialInfo(
            icon = Icons.Default.Nature,
            title = "📄 ¡Papel Reciclado!",
            message = "Reciclar una tonelada de papel salva 17 árboles y ahorra 26,500 litros de agua.",
            color = Color(0xFF8BC34A),
            funFact = "El papel puede reciclarse hasta 7 veces antes de que las fibras se vuelvan demasiado cortas para ser útiles."
        )
        "metal" -> MaterialInfo(
            icon = Icons.Default.Star,
            title = "⚡ ¡Metal Reciclado!",
            message = "Reciclar una lata de aluminio ahorra el 95% de la energía necesaria para hacer una nueva.",
            color = Color(0xFFFF9800),
            funFact = "El aluminio puede reciclarse infinitamente sin perder sus propiedades. Una lata reciclada puede estar de vuelta en el estante en solo 60 días."
        )
        "cartón" -> MaterialInfo(
            icon = Icons.Default.Recycling,
            title = "📦 ¡Cartón Reciclado!",
            message = "El cartón reciclado se convierte en nuevos empaques, cajas y materiales de construcción.",
            color = Color(0xFF795548),
            funFact = "Reciclar una tonelada de cartón ahorra 390 kWh de energía, suficiente para alimentar una casa durante 3 días."
        )
        else -> getDefaultMaterialInfo()
    }
}

// Función para obtener información por defecto
fun getDefaultMaterialInfo(): MaterialInfo {
    return MaterialInfo(
        icon = Icons.Default.Eco,
        title = "🌱 ¡Material Reciclado!",
        message = "Cada material que reciclas en el colegio ayuda a proteger el medio ambiente y crear un futuro más sostenible.",
        color = Color(0xFF4CAF50),
        funFact = "Los estudiantes que participan en programas de reciclaje desarrollan mayor conciencia ambiental y se convierten en agentes de cambio en sus comunidades."
    )
}

@Preview(showBackground = true)
@Composable
fun PointsScreenPreview() {
    EcoScamTheme {
        PointsScreen()
    }
}
