package com.ideatech.ecoscan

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
import com.ideatech.ecoscan.viewmodel.AuthViewModel
import com.ideatech.ecoscan.viewmodel.AuthViewModelFactory
import com.ideatech.ecoscan.viewmodel.PointsViewModel
import com.ideatech.ecoscan.viewmodel.PointsViewModelFactory
import com.ideatech.ecoscan.viewmodel.PointsState
import com.ideatech.ecoscan.viewmodel.RedeemUiState
import com.ideatech.ecoscan.data.SessionManager
import com.ideatech.ecoscan.ui.theme.EcoScanTheme
import com.ideatech.ecoscan.ui.components.GradientButton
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
                text = "EcoScan",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50),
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
        
        // Saludo personalizado al usuario con puntajes
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE8F5E9)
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
                    color = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = userName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50)
                )
                
                // Mostrar puntos por categoría debajo del nombre
                when (pointsState) {
                    is PointsState.Success -> {
                        val puntos = (pointsState as PointsState.Success).puntos
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Puntos Aprovechables - Verde
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Aprovechables:",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF4CAF50)
                                )
                                Text(
                                    text = "${puntos.aprovechables} pts",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4CAF50)
                                )
                            }
                            
                            // Puntos No Aprovechables - Rojo
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "No Aprovechables:",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFF44336)
                                )
                                Text(
                                    text = "${puntos.noAprovechables} pts",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF44336)
                                )
                            }
                            
                            // Puntos Papel - Azul
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Papel:",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF2196F3)
                                )
                                Text(
                                    text = "${puntos.papel} pts",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2196F3)
                                )
                            }
                        }
                    }
                    else -> {}
                }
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
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Indicación para el código
                Text(
                    text = "💡 Escribe aquí el código generado para obtener puntos por reciclar",
                    fontSize = 12.sp,
                    color = Color(0xFF666666),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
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
                        LaunchedEffect(rs.message) {
                            codeText = ""
                            focusManager.clearFocus()
                            // Mostrar diálogo ecológico después de un breve delay
                            kotlinx.coroutines.delay(1000)
                            showEcoDialog = true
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
        
        // Mostrar estado de carga o error si no hay puntos
        when (pointsState) {
            is PointsState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(50.dp),
                    color = Color(0xFF4CAF50)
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
                                Color(0xFF2E7D32) 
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
                                Color(0xFF2E7D32) 
                            else 
                                MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            else -> {}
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
        redeemSuccess?.let { success ->
            // Usar los datos reales de la respuesta de la API
            val materialInfo = getMaterialInfo(success.material)
            val pointsToShow = success.puntajeAdicional

            EcoFloatingDialog(
                calculatedMaterialInfo = materialInfo,
                points = pointsToShow,
                material = success.material,
                categoria = success.categoria,
                onDismiss = { 
                    showEcoDialog = false
                    // Resetear el estado del redeem y actualizar puntos solo cuando el usuario cierre el diálogo
                    pointsViewModel.resetRedeemState()
                    pointsViewModel.refreshPoints()
                }
            )
        } ?: run {
            // Si no hay datos de éxito, cerrar el diálogo
            showEcoDialog = false
        }
    }
}

@Composable
fun EcoFloatingDialog(
    calculatedMaterialInfo: MaterialInfo, // Usamos la información del material ya procesada
    points: Int,
    material: com.ideatech.ecoscan.data.Material,
    categoria: com.ideatech.ecoscan.data.Categoria,
    onDismiss: () -> Unit
) {
    // Usamos el parámetro 'calculatedMaterialInfo' directamente
    val materialInfo = calculatedMaterialInfo

    Dialog(
        onDismissRequest = {
            // No hacer nada aquí para forzar el cierre solo con el botón
        },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        AnimatedVisibility(
            visible = true,
            enter = slideInVertically(
                initialOffsetY = { -it }, // Entra desde arriba
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeIn(animationSpec = tween(600))
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f) // Limitar altura máxima al 90% de la pantalla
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
                        .verticalScroll(rememberScrollState()) // Agregar scroll vertical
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
                                text = "Material: ${material.material.uppercase()}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = materialInfo.color, // Color del texto según el material
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Categoría: ${categoria.categoria.uppercase()}",
                                fontSize = 16.sp,
                                color = Color(0xFF666666), // Color gris estándar
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Puntos Obtenidos: $points",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50), // Color naranja para puntos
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

                    // Indicador visual de que hay más contenido
                    Text(
                        text = "↓ Desliza para ver el botón ↓",
                        fontSize = 12.sp,
                        color = Color(0xFF666666),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Botón de cerrar
                    Button(
                        onClick = {
                            onDismiss() // Cierra el diálogo y actualiza los puntos
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = materialInfo.color // Color del botón según el material
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(
                            text = "¡Seguir reciclando!",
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

// Función para obtener información específica del material basada en categoría
fun getMaterialInfo(material: com.ideatech.ecoscan.data.Material): MaterialInfo {
    val categoriaName = material.categoria.categoria.lowercase().trim()
    val randomIndex = (material.id.hashCode() % 3).let { if (it < 0) it + 3 else it }
    
    // Log para debug
    println("DEBUG: Categoría detectada: '$categoriaName' para material: '${material.material}'")
    
    return when (categoriaName) {
        "aprovechables" -> {
            println("DEBUG: Usando mensajes de APROVECHABLES")
            getAprovechablesInfo(randomIndex, material.material)
        }
        "no aprovechables" -> {
            println("DEBUG: Usando mensajes de NO APROVECHABLES")
            getNoAprovechablesInfo(randomIndex, material.material)
        }
        "papel" -> {
            println("DEBUG: Usando mensajes de PAPEL")
            getPapelInfo(randomIndex, material.material)
        }
        else -> {
            println("DEBUG: Categoría no reconocida: '$categoriaName', usando mensaje por defecto")
            getDefaultMaterialInfo()
        }
    }
}

// Mensajes específicos para materiales aprovechables
fun getAprovechablesInfo(index: Int, materialName: String): MaterialInfo {
    val messages = listOf(
        "♻️ ¡Material Aprovechable Reciclado!",
        "🔄 ¡Aprovechable Sostenible!",
        "🌱 ¡Aprovechable Verde!"
    )
    val descriptions = listOf(
        "Los materiales aprovechables como $materialName se pueden reciclar y reutilizar para crear nuevos productos. ¡Son 100% reciclables!",
        "Cada $materialName aprovechable que reciclas ahorra recursos naturales y reduce la contaminación del medio ambiente.",
        "El $materialName aprovechable reciclado se convierte en nuevos productos, reduciendo la necesidad de extraer materias primas."
    )
    val tips = listOf(
        "💡 Tip: Lava los materiales aprovechables antes de reciclarlos para evitar contaminación.",
        "💡 Tip: Separa los materiales aprovechables por tipo para facilitar el proceso de reciclaje.",
        "💡 Tip: ¡Mantén los materiales aprovechables limpios! Los residuos pueden contaminar todo el lote de reciclaje."
    )
    val funFacts = listOf(
        "Los materiales aprovechables pueden reciclarse múltiples veces sin perder sus propiedades fundamentales.",
        "Reciclar una tonelada de materiales aprovechables ahorra hasta 70% de energía comparado con producir materiales nuevos.",
        "El reciclaje de materiales aprovechables crea empleos verdes y fortalece la economía circular sostenible."
    )
    
    return MaterialInfo(
        icon = Icons.Default.Recycling,
        title = messages[index],
        message = descriptions[index],
        color = Color(0xFF4CAF50),
        funFact = "${tips[index]}\n\n${funFacts[index]}"
    )
}

// Mensajes específicos para materiales no aprovechables
fun getNoAprovechablesInfo(index: Int, materialName: String): MaterialInfo {
    val messages = listOf(
        "🚫 ¡Material No Aprovechable Reciclado!",
        "♻️ ¡No Aprovechable Sostenible!",
        "🌿 ¡No Aprovechable Verde!"
    )
    val descriptions = listOf(
        "Los materiales no aprovechables como $materialName requieren un tratamiento especial para su disposición final responsable.",
        "Cada $materialName no aprovechable que depositas correctamente evita la contaminación del suelo y las aguas subterráneas.",
        "El $materialName no aprovechable se procesa de manera segura para minimizar su impacto ambiental negativo."
    )
    val tips = listOf(
        "💡 Tip: Separa correctamente los materiales no aprovechables de los aprovechables para evitar contaminación cruzada.",
        "💡 Tip: ¡No mezcles materiales no aprovechables con orgánicos! Pueden contaminar el proceso de compostaje.",
        "💡 Tip: Consulta las etiquetas de los productos para identificar correctamente los materiales no aprovechables."
    )
    val funFacts = listOf(
        "Los materiales no aprovechables requieren tratamiento especializado para evitar la contaminación del medio ambiente.",
        "Una correcta disposición de materiales no aprovechables previene la contaminación de suelos y aguas por hasta 100 años.",
        "El manejo responsable de materiales no aprovechables protege la salud humana y la biodiversidad del planeta."
    )
    
    return MaterialInfo(
        icon = Icons.Default.Eco,
        title = messages[index],
        message = descriptions[index],
        color = Color(0xFFFF9800),
        funFact = "${tips[index]}\n\n${funFacts[index]}"
    )
}

// Mensajes específicos para papel
fun getPapelInfo(index: Int, materialName: String): MaterialInfo {
    val messages = listOf(
        "📄 ¡Papel Reciclado!",
        "🌳 ¡Papel Sostenible!",
        "📚 ¡Papel Verde!"
    )
    val descriptions = listOf(
        "Reciclar $materialName salva árboles y ahorra miles de litros de agua. ¡Es una de las mejores formas de cuidar el planeta!",
        "El $materialName reciclado se convierte en nuevos productos de papel, reduciendo la necesidad de talar más árboles.",
        "Cada $materialName que reciclas ahorra suficiente energía para cargar un teléfono móvil y protege nuestros bosques."
    )
    val tips = listOf(
        "💡 Tip: Separa el papel limpio del papel con restos de comida o grasa para mejor reciclaje.",
        "💡 Tip: ¡No recicles papel con cinta adhesiva! Puede dañar las máquinas de reciclaje.",
        "💡 Tip: El papel de periódico es perfecto para envolver objetos frágiles antes de reciclarlo."
    )
    val funFacts = listOf(
        "El papel puede reciclarse hasta 7 veces antes de que las fibras se vuelvan demasiado cortas para ser útiles.",
        "Reciclar una tonelada de papel ahorra 4,000 kWh de energía, suficiente para una casa durante 4 meses.",
        "Una tonelada de papel reciclado evita la tala de 17 árboles y ahorra 26,500 litros de agua."
    )
    
    return MaterialInfo(
        icon = Icons.Default.Nature,
        title = messages[index],
        message = descriptions[index],
        color = Color(0xFF8BC34A),
        funFact = "${tips[index]}\n\n${funFacts[index]}"
    )
}


// Función para obtener información por defecto
fun getDefaultMaterialInfo(): MaterialInfo {
    val motivationalMessages = listOf(
        "🌱 ¡Material Reciclado!",
        "🌍 ¡Planeta Protegido!",
        "♻️ ¡Futuro Sostenible!",
        "🌿 ¡Naturaleza Cuidada!",
        "💚 ¡Eco-Héroe!"
    )
    val descriptions = listOf(
        "Cada material que reciclas en el colegio ayuda a proteger el medio ambiente y crear un futuro más sostenible.",
        "Tu acción de reciclar hoy contribuye a un mañana más limpio y saludable para las próximas generaciones.",
        "El reciclaje es un acto de amor hacia nuestro planeta. ¡Cada pequeño gesto cuenta!",
        "Al reciclar, te conviertes en un guardián del medio ambiente. ¡Sigue así!",
        "Cada material reciclado es un paso más hacia un mundo sin contaminación. ¡Eres increíble!"
    )
    val tips = listOf(
        "💡 Tip: ¡Sé consistente! El reciclaje funciona mejor cuando se convierte en un hábito diario.",
        "💡 Tip: ¡Educa a otros! Comparte tus conocimientos sobre reciclaje con familia y amigos.",
        "💡 Tip: ¡Reduce y reutiliza! Antes de reciclar, piensa si puedes darle otro uso al material.",
        "💡 Tip: ¡Sé creativo! Muchos materiales pueden convertirse en manualidades antes de reciclarse.",
        "💡 Tip: ¡Organiza tu espacio! Ten contenedores separados para cada tipo de material."
    )
    val funFacts = listOf(
        "Los estudiantes que participan en programas de reciclaje desarrollan mayor conciencia ambiental y se convierten en agentes de cambio en sus comunidades.",
        "Una persona que recicla durante toda su vida puede ahorrar suficiente energía para alimentar una casa durante 10 años.",
        "El reciclaje no solo protege el medio ambiente, también crea empleos verdes y fortalece la economía circular.",
        "Cada tonelada de material reciclado ahorra espacio en vertederos y reduce la contaminación del aire y agua.",
        "Los jóvenes que reciclan tienen 3 veces más probabilidades de adoptar otros hábitos sostenibles en su vida adulta."
    )
    
    val randomIndex = (System.currentTimeMillis() % 5).toInt()
    
    return MaterialInfo(
        icon = Icons.Default.Eco,
        title = motivationalMessages[randomIndex],
        message = descriptions[randomIndex],
        color = Color(0xFF4CAF50),
        funFact = "${tips[randomIndex]}\n\n${funFacts[randomIndex]}"
    )
}

@Preview(showBackground = true)
@Composable
fun PointsScreenPreview() {
    EcoScanTheme {
        PointsScreen()
    }
}
