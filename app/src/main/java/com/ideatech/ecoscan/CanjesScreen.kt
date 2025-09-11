package com.ideatech.ecoscan

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.animation.*
import com.ideatech.ecoscan.ui.theme.EcoScanTheme
import com.ideatech.ecoscan.ui.components.SmallGradientButton
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ideatech.ecoscan.viewmodel.CanjeViewModel
import com.ideatech.ecoscan.viewmodel.CanjeViewModelFactory
import com.ideatech.ecoscan.viewmodel.CanjeState
import com.ideatech.ecoscan.data.SessionManager
import com.ideatech.ecoscan.data.CanjeItem
import com.ideatech.ecoscan.config.ApiConfig
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CanjesScreen(
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val canjeViewModel: CanjeViewModel = viewModel(factory = CanjeViewModelFactory(context))
    
    val canjeState by canjeViewModel.canjeState.collectAsState()
    val isLoading by canjeViewModel.isLoading.collectAsState()
    
    // Estado para mostrar información de contacto
    var showContactInfo by remember { mutableStateOf(false) }
    
    // Obtener información del usuario logueado
    val sessionManager = remember { SessionManager(context) }
    val userData = remember { sessionManager.getUserData() }
    val userName = userData?.name ?: "Usuario"
    
    // Cargar canjes al iniciar
    LaunchedEffect(Unit) {
        canjeViewModel.loadMisCanjes(context)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- LOGO ---
            item {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .size(150.dp)
                        .padding(bottom = 16.dp)
                )
            }

            // Título y botones de navegación
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mis Canjes",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50),
                        textAlign = TextAlign.Center
                    )
                    
                    Row {
                        // Botón de información de contacto
                        IconButton(
                            onClick = { showContactInfo = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Información de contacto",
                                tint = Color(0xFF4CAF50)
                            )
                        }
                        
                        // Botón de refresh
                        IconButton(
                            onClick = { 
                                canjeViewModel.refreshCanjes(context)
                            },
                            enabled = !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color(0xFF4CAF50)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Actualizar canjes",
                                    tint = Color(0xFF4CAF50)
                                )
                            }
                        }
                        
                        // Botón de regreso
                        IconButton(
                            onClick = onNavigateBack
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Regresar",
                                tint = Color(0xFF4CAF50)
                            )
                        }
                    }
                }
            }
            
            // Saludo personalizado al usuario
            item {
                Spacer(modifier = Modifier.height(16.dp))
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8F5E9)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "¡Hola, $userName! 👋",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32),
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "Aquí puedes ver el historial de todos tus canjes realizados",
                            fontSize = 14.sp,
                            color = Color(0xFF4CAF50),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Lista de canjes
            when (canjeState) {
                is CanjeState.Loading -> {
                    item {
                        CircularProgressIndicator(
                            modifier = Modifier.size(50.dp),
                            color = Color(0xFF4CAF50)
                        )
                    }
                }
                is CanjeState.Error -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFFEBEE)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Error al cargar canjes: ${(canjeState as CanjeState.Error).message}",
                                modifier = Modifier.padding(16.dp),
                                color = Color(0xFFD32F2F),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                is CanjeState.Success -> {
                    val canjes = (canjeState as CanjeState.Success).canjes
                    if (canjes.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFF5F5F5)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = "Sin canjes",
                                        modifier = Modifier.size(48.dp),
                                        tint = Color(0xFF9E9E9E)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "No tienes canjes realizados",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF757575),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "¡Ve a la sección de canjes y realiza tu primer canje!",
                                        fontSize = 14.sp,
                                        color = Color(0xFF9E9E9E),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(canjes) { canje ->
                            CanjeCard(canje = canje)
                        }
                    }
                }
            }
        }
    }

    // Ventana de información de contacto
    if (showContactInfo) {
        ContactInfoDialog(
            onDismiss = { showContactInfo = false }
        )
    }
}

@Composable
fun CanjeCard(
    canje: CanjeItem,
    modifier: Modifier = Modifier
) {
    // Valores calculados usando remember para evitar recálculos
    val estadoColor = remember(canje.estado) {
        when (canje.estado.lowercase()) {
            "pendiente" -> Color(0xFFFF9800)
            "aprobado" -> Color(0xFF4CAF50)
            "rechazado" -> Color(0xFFF44336)
            else -> Color(0xFF9E9E9E)
        }
    }
    
    val estadoIcon = remember(canje.estado) {
        when (canje.estado.lowercase()) {
            "pendiente" -> Icons.Default.Schedule
            "aprobado" -> Icons.Default.Done
            "rechazado" -> Icons.Default.Cancel
            else -> Icons.Default.Info
        }
    }
    
    val formattedDate = remember(canje.createdAt) {
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val date = inputFormat.parse(canje.createdAt)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            canje.createdAt
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            // Imagen del producto
            val imageUrl = remember(canje.producto.imagen) {
                if (canje.producto.imagen.startsWith("http")) canje.producto.imagen else ApiConfig.IMAGE_BASE_URL + canje.producto.imagen
            }
            AsyncImage(
                model = imageUrl,
                contentDescription = canje.producto.producto,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Título del producto
                Text(
                    text = canje.producto.producto,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE65100)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = canje.producto.descripcion,
                    fontSize = 13.sp,
                    color = Color(0xFFFF9800)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Información del patrocinador
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Logo del patrocinador
                        if (canje.producto.patrocinador.logo.isNotEmpty()) {
                            AsyncImage(
                                model = "${ApiConfig.IMAGE_BASE_URL}${canje.producto.patrocinador.logo}",
                                contentDescription = "Logo de ${canje.producto.patrocinador.nombre}",
                                modifier = Modifier
                                    .size(32.dp)
                                    .padding(end = 8.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Patrocinador",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier
                                    .size(32.dp)
                                    .padding(end = 8.dp)
                            )
                        }
                        
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Patrocinado por:",
                                fontSize = 10.sp,
                                color = Color(0xFF666666),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = canje.producto.patrocinador.nombre,
                                fontSize = 14.sp,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold
                            )
                            if (canje.producto.patrocinador.siglas.isNotEmpty() && canje.producto.patrocinador.siglas != canje.producto.patrocinador.nombre) {
                                Text(
                                    text = canje.producto.patrocinador.siglas,
                                    fontSize = 12.sp,
                                    color = Color(0xFF4CAF50)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Puntos utilizados
                Column {
                    Text(
                        text = "Puntos utilizados:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF666666)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (canje.puntosAprovechables > 0) {
                        Text(
                            text = "Aprovechables: ${canje.puntosAprovechables} pts",
                            fontSize = 12.sp,
                            color = Color(0xFF4CAF50),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                    if (canje.puntosNoAprovechables > 0) {
                        Text(
                            text = "No Aprovechables: ${canje.puntosNoAprovechables} pts",
                            fontSize = 12.sp,
                            color = Color(0xFF4CAF50),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                    if (canje.puntosPapel > 0) {
                        Text(
                            text = "Papel: ${canje.puntosPapel} pts",
                            fontSize = 12.sp,
                            color = Color(0xFF2196F3),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Estado del canje
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = estadoIcon,
                            contentDescription = "Estado",
                            tint = estadoColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = canje.estado.replaceFirstChar { it.uppercase() },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = estadoColor
                        )
                    }
                    
                    Text(
                        text = formattedDate,
                        fontSize = 12.sp,
                        color = Color(0xFF666666)
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun CanjesScreenPreview() {
    MaterialTheme {
        // Preview simplificado sin dependencias
        Text("CanjesScreen Preview")
    }
}
