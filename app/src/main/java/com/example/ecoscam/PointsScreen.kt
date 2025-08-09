package com.example.ecoscam

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecoscam.ui.theme.EcoScamTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class PointsData(
    val aprovechables: Int = 0,
    val noAprovechables: Int = 0,
    val papel: Int = 0
)

data class ApiResponse(
    val success: Boolean,
    val pointType: String? = null,
    val points: Int = 0,
    val message: String = ""
)

@Composable
fun PointsScreen(
    onNavigateToRedeem: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Estado para los 3 tipos de puntos
    var pointsData by remember { mutableStateOf(PointsData(aprovechables = 850, noAprovechables = 320, papel = 180)) }
    var codeText by remember { mutableStateOf("") }
    var apiResponse by remember { mutableStateOf<ApiResponse?>(null) }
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
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Título
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "EcoScam Points",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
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
                    .padding(16.dp)
            ) {
                Text(
                    text = "Escanear Código de Producto",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = codeText,
                        onValueChange = { 
                            codeText = it.uppercase()
                            apiResponse = null
                        },
                        label = { Text("Código del producto") },
                        placeholder = { Text("Ej: APR12345, NAP67890") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        enabled = !isLoading,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = {
                            if (codeText.isNotBlank() && !isLoading) {
                                isLoading = true
                                // Simular llamada a API usando corrutina
                                kotlinx.coroutines.MainScope().launch {
                                    try {
                                        val response = validateCode(codeText.trim())
                                        apiResponse = response
                                        
                                        if (response.success && response.pointType != null) {
                                            pointsData = when (response.pointType) {
                                                "aprovechables" -> pointsData.copy(aprovechables = pointsData.aprovechables + response.points)
                                                "noAprovechables" -> pointsData.copy(noAprovechables = pointsData.noAprovechables + response.points)
                                                "papel" -> pointsData.copy(papel = pointsData.papel + response.points)
                                                else -> pointsData
                                            }
                                            codeText = ""
                                        }
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        },
                        enabled = codeText.isNotBlank() && !isLoading,
                        modifier = Modifier.height(56.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Validar")
                        }
                    }
                }
                
                apiResponse?.let { response ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = response.message,
                        fontSize = 14.sp,
                        color = if (response.success) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Cards con los 3 tipos de puntos
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Puntos Aprovechables
            Card(
                modifier = Modifier.weight(1f),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF4CAF50).copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Aprovechables",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF4CAF50)
                    )
                    Text(
                        text = "${pointsData.aprovechables}",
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
            }
            
            // Puntos No Aprovechables
            Card(
                modifier = Modifier.weight(1f),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFF9800).copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No Aprovechables",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFF9800)
                    )
                    Text(
                        text = "${pointsData.noAprovechables}",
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
            }
            
            // Puntos Papel
            Card(
                modifier = Modifier.weight(1f),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF2196F3).copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Papel",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF2196F3)
                    )
                    Text(
                        text = "${pointsData.papel}",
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
                containerColor = MaterialTheme.colorScheme.primaryContainer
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
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "${pointsData.aprovechables + pointsData.noAprovechables + pointsData.papel}",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Botón de canjear
        Button(
            onClick = onNavigateToRedeem,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text(
                text = "Ver Recompensas",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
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
