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
import com.ideatech.ecoscan.viewmodel.AuthViewModel
import com.ideatech.ecoscan.viewmodel.AuthViewModelFactory
import com.ideatech.ecoscan.viewmodel.PointsViewModel
import com.ideatech.ecoscan.viewmodel.PointsViewModelFactory
import com.ideatech.ecoscan.viewmodel.PointsState
import com.ideatech.ecoscan.viewmodel.InventoryViewModel
import com.ideatech.ecoscan.viewmodel.InventoryViewModelFactory
import com.ideatech.ecoscan.viewmodel.InventoryState
import com.ideatech.ecoscan.viewmodel.RedeemState
import com.ideatech.ecoscan.data.SessionManager
import com.ideatech.ecoscan.data.RewardItem
import com.ideatech.ecoscan.data.PuntosData
import com.ideatech.ecoscan.config.ApiConfig
import coil.compose.AsyncImage



@Composable
fun RedeemScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToSponsors: (Int?) -> Unit = {},
    onNavigateToCanjes: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(context))
    val pointsViewModel: PointsViewModel = viewModel(factory = PointsViewModelFactory(context))
    val inventoryViewModel: InventoryViewModel = viewModel(factory = InventoryViewModelFactory(context))
    
    val pointsState by pointsViewModel.pointsState.collectAsState()
    val inventoryState by inventoryViewModel.inventoryState.collectAsState()
    val redeemState by inventoryViewModel.redeemState.collectAsState()
    val isRefreshing by pointsViewModel.isRefreshing.collectAsState()
    
    // Estado para mostrar información de contacto
    var showContactInfo by remember { mutableStateOf(false) }
    
    // Obtener información del usuario logueado
    val sessionManager = remember { SessionManager(context) }
    val userData = remember { sessionManager.getUserData() }
    val userName = userData?.name ?: "Usuario"
    
    // Cargar inventario al iniciar
    LaunchedEffect(Unit) {
        inventoryViewModel.loadInventory(context)
    }

    // Mostrar diálogo de éxito cuando el canje sea exitoso
    LaunchedEffect(redeemState) {
        if (redeemState is RedeemState.Success) {
            // El diálogo se mostrará automáticamente
        }
    }
    
    // Obtener puntos del usuario por categoría para las recompensas
    val userPointsData = when (val state = pointsState) {
        is PointsState.Success -> state.puntos
        else -> null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                        text = "Canjear Puntos",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50),
                        textAlign = TextAlign.Center
                    )
                    
                    Row {
                        // Botón para ver mis canjes
                        IconButton(
                            onClick = onNavigateToCanjes
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Ver mis canjes",
                                tint = Color(0xFF4CAF50)
                            )
                        }
                        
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
                        
                        // Botón de regreso
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color(0xFF4CAF50)
                            )
                        }
                    }
                }
            }
            
            
            
            // Mostrar puntos por categoría
            item {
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
                                    Color(0xFFE8F5E9) 
                                else 
                                    Color(0xFFFFEBEE)
                            ),
                            shape = RoundedCornerShape(12.dp)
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
                                        Color(0xFFFF9800) 
                                    else 
                                        Color(0xFFD32F2F),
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
                                        Color(0xFFD32F2F),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    is PointsState.Success -> {
                        val puntos = (pointsState as PointsState.Success).puntos
                        
                        // Puntos por categoría en disposición vertical
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Puntos Aprovechables - Verde
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Aprovechables:",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF4CAF50)
                                )
                                Text(
                                    text = "${puntos.aprovechables} pts",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4CAF50)
                                )
                            }
                            
                            // Puntos No Aprovechables - Rojo
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "No Aprovechables:",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFF44336)
                                )
                                Text(
                                    text = "${puntos.noAprovechables} pts",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF44336)
                                )
                            }
                            
                            // Puntos Papel - Azul
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Papel:",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF2196F3)
                                )
                                Text(
                                    text = "${puntos.papel} pts",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2196F3)
                                )
                            }
                        }
                        
                    }
                }
            }
            
            // Lista de recompensas
            when (inventoryState) {
                is InventoryState.Loading -> {
                    item {
                        CircularProgressIndicator(
                            modifier = Modifier.size(50.dp),
                            color = Color(0xFF4CAF50)
                        )
                    }
                }
                is InventoryState.Error -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFFEBEE)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Error al cargar productos: ${(inventoryState as InventoryState.Error).message}",
                                modifier = Modifier.padding(16.dp),
                                color = Color(0xFFD32F2F),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                is InventoryState.Success -> {
                    val rewards = (inventoryState as InventoryState.Success).items
                    items(rewards) { reward ->
                        RewardCard(
                            reward = reward,
                            userPointsData = userPointsData,
                            isRedeeming = redeemState is RedeemState.Loading,
                            onRedeem = { points ->
                                inventoryViewModel.canjearProducto(context, reward)
                            },
                            onNavigateToSponsor = { patrocinadorId ->
                                onNavigateToSponsors(patrocinadorId)
                            }
                        )
                    }
                }
            }
        }
    }

    // Ventana flotante de felicitaciones para el canje
    if (redeemState is RedeemState.Success) {
        RedeemSuccessDialog(
            onDismiss = { 
                inventoryViewModel.resetRedeemState()
                // Refrescar puntos después del canje exitoso
                pointsViewModel.refreshPoints()
            }
        )
    }

    // Ventana de información de contacto
    if (showContactInfo) {
        ContactInfoDialog(
            onDismiss = { showContactInfo = false }
        )
    }
}

@Composable
fun RewardCard(
    reward: RewardItem,
    userPointsData: PuntosData?,
    isRedeeming: Boolean = false,
    onRedeem: (Int) -> Unit,
    onNavigateToSponsor: (Int?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Calcular el precio total basado en los puntos de cada categoría
    val totalPoints = reward.pointsAprovechables + reward.pointsNoAprovechables + reward.pointsPapel
    
    // Validar que el usuario tenga suficientes puntos de cada categoría específica
    val canRedeem = userPointsData?.let { points ->
        points.aprovechables >= reward.pointsAprovechables &&
        points.noAprovechables >= reward.pointsNoAprovechables &&
        points.papel >= reward.pointsPapel &&
        reward.stock > 0
    } ?: false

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
            // Imagen grande del producto (cabecera de la tarjeta)
            val imageUrl = remember(reward.imageUrl) {
                if (reward.imageUrl.startsWith("http")) reward.imageUrl else ApiConfig.IMAGE_BASE_URL + reward.imageUrl
            }
            AsyncImage(
                model = imageUrl,
                contentDescription = reward.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentScale = ContentScale.Fit
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = reward.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = reward.description,
                    fontSize = 12.sp,
                    color = Color(0xFF4CAF50)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Información del patrocinador (más compacta)
                if (reward.patrocinador != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Logo del patrocinador (más grande)
                        if (reward.patrocinador.logo.isNotEmpty()) {
                            AsyncImage(
                                model = "${ApiConfig.IMAGE_BASE_URL}${reward.patrocinador.logo}",
                                contentDescription = "Logo de ${reward.patrocinador.nombre}",
                                modifier = Modifier
                                    .size(24.dp)
                                    .padding(end = 6.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Patrocinador",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier
                                    .size(24.dp)
                                    .padding(end = 6.dp)
                            )
                        }
                        
                        Text(
                            text = "Patrocinado por:",
                            fontSize = 9.sp,
                            color = Color(0xFF666666),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        TextButton(
                            onClick = { onNavigateToSponsor(reward.patrocinador?.id) },
                            modifier = Modifier.padding(0.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = reward.patrocinador?.nombre ?: "IDEATECH",
                                fontSize = 10.sp,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }

                // Puntos por categoría en columna vertical con colores distintivos
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    // Puntos Aprovechables - Verde
                    if (reward.pointsAprovechables > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Aprovechables:",
                                fontSize = 12.sp,
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${reward.pointsAprovechables} pts",
                                fontSize = 12.sp,
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    
                    // Puntos No Aprovechables - Rojo
                    if (reward.pointsNoAprovechables > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "No Aprovechables:",
                                fontSize = 12.sp,
                                color = Color(0xFFF44336),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${reward.pointsNoAprovechables} pts",
                                fontSize = 12.sp,
                                color = Color(0xFFF44336),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    
                    // Puntos Papel - Azul
                    if (reward.pointsPapel > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Papel:",
                                fontSize = 12.sp,
                                color = Color(0xFF2196F3),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${reward.pointsPapel} pts",
                                fontSize = 12.sp,
                                color = Color(0xFF2196F3),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Stock: ${reward.stock}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Acción de canje
                if (canRedeem && !isRedeeming) {
                    SmallGradientButton(
                        text = "Canjear",
                        onClick = { onRedeem(totalPoints) },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (isRedeeming) {
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF3E0)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color(0xFF4CAF50),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Procesando canjeo...",
                                fontSize = 12.sp,
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE0E0E0)
                        )
                    ) {
                        Text(
                            text = if (reward.stock <= 0) "Sin stock" else "Sin puntos",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun RedeemSuccessDialog(
    onDismiss: () -> Unit
) {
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
                initialOffsetY = { -it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeIn(animationSpec = tween(600))
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Icono de éxito
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(
                                color = Color(0xFF4CAF50).copy(alpha = 0.1f),
                                shape = RoundedCornerShape(40.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Éxito",
                            modifier = Modifier.size(40.dp),
                            tint = Color(0xFF4CAF50)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Título principal
                    Text(
                        text = "🎉 ¡Felicitaciones!",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mensaje de agradecimiento
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE8F5E9)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "¡Gracias por ser parte del cambio ambiental!",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Tu canjeo ha sido registrado exitosamente y está pendiente de aprobación.",
                                fontSize = 16.sp,
                                color = Color(0xFF2E7D32),
                                textAlign = TextAlign.Center,
                                lineHeight = 24.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Información de contacto
                    Text(
                        text = "📞 Para reclamar tu producto:",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Docentes encargados
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF3E0)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "👨‍🏫 Docentes Encargados:",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Yilber Toro
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Docente",
                                    tint = Color(0xFF4CAF50),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Yilber Toro",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE65100)
                                    )
                                    Text(
                                        text = "Docente Tecnología e Informática",
                                        fontSize = 12.sp,
                                        color = Color(0xFF4CAF50)
                                    )
                                    Text(
                                        text = "Jornada Tarde",
                                        fontSize = 12.sp,
                                        color = Color(0xFF666666)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Rocio Carreño
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Docente",
                                    tint = Color(0xFF4CAF50),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Rocio Carreño",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE65100)
                                    )
                                    Text(
                                        text = "Docente Matemáticas",
                                        fontSize = 12.sp,
                                        color = Color(0xFF4CAF50)
                                    )
                                    Text(
                                        text = "Jornada Tarde",
                                        fontSize = 12.sp,
                                        color = Color(0xFF666666)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Información adicional
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF8F9FA)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "📋 Alternativas:",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF333333)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "• Acércate a la coordinación correspondiente de cada jornada",
                                fontSize = 14.sp,
                                color = Color(0xFF666666),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = "WhatsApp",
                                    tint = Color(0xFF25D366),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "3168262761 por WhatsApp",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF25D366)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Mensaje motivacional
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE3F2FD)
                        )
                    ) {
                        Text(
                            text = "🌱 ¡Sigue reciclando y cuidando nuestro planeta! Cada acción cuenta para un futuro más sostenible.",
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            fontSize = 14.sp,
                            color = Color(0xFF1976D2),
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Botón de cerrar
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(
                            text = "¡Entendido!",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContactInfoDialog(
    onDismiss: () -> Unit
) {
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
                initialOffsetY = { -it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeIn(animationSpec = tween(600))
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Icono de información
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(
                                color = Color(0xFF4CAF50).copy(alpha = 0.1f),
                                shape = RoundedCornerShape(40.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Información",
                            modifier = Modifier.size(40.dp),
                            tint = Color(0xFFFF9800)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Título principal
                    Text(
                        text = "📞 Información de Contacto",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mensaje explicativo
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF3E0)
                        )
                    ) {
                        Text(
                            text = "Para reclamar tus productos canjeados, puedes contactar a los siguientes docentes encargados:",
                            modifier = Modifier.padding(16.dp),
                            fontSize = 16.sp,
                            color = Color(0xFFE65100),
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Docentes encargados
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF8F9FA)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "👨‍🏫 Docentes Encargados:",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF333333)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Yilber Toro
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Docente",
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Yilber Toro",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE65100)
                                        )
                                        Text(
                                            text = "Docente Tecnología e Informática",
                                            fontSize = 14.sp,
                                            color = Color(0xFF4CAF50)
                                        )
                                        Text(
                                            text = "Jornada Tarde",
                                            fontSize = 12.sp,
                                            color = Color(0xFF666666)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Rocio Carreño
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Docente",
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Rocio Carreño",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE65100)
                                        )
                                        Text(
                                            text = "Docente Matemáticas",
                                            fontSize = 14.sp,
                                            color = Color(0xFF4CAF50)
                                        )
                                        Text(
                                            text = "Jornada Tarde",
                                            fontSize = 12.sp,
                                            color = Color(0xFF666666)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Información adicional
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE3F2FD)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "📋 Otras Opciones:",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1976D2)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "• Acércate a la coordinación correspondiente de cada jornada",
                                fontSize = 14.sp,
                                color = Color(0xFF1976D2),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = "WhatsApp",
                                    tint = Color(0xFF25D366),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "3168262761 por WhatsApp",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF25D366)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Botón de cerrar
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF9800)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(
                            text = "¡Entendido!",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RedeemScreenPreview() {
    EcoScanTheme {
        RedeemScreen()
    }
}
