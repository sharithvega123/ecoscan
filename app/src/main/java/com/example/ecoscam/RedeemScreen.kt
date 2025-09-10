package com.example.ecoscam

import androidx.compose.animation.animateColorAsState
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
import com.example.ecoscam.ui.theme.EcoScamTheme
import com.example.ecoscam.ui.components.SmallGradientButton
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ecoscam.viewmodel.AuthViewModel
import com.example.ecoscam.viewmodel.AuthViewModelFactory
import com.example.ecoscam.viewmodel.PointsViewModel
import com.example.ecoscam.viewmodel.PointsViewModelFactory
import com.example.ecoscam.viewmodel.PointsState
import com.example.ecoscam.viewmodel.InventoryViewModel
import com.example.ecoscam.viewmodel.InventoryViewModelFactory
import com.example.ecoscam.viewmodel.InventoryState
import com.example.ecoscam.viewmodel.RedeemState
import com.example.ecoscam.data.SessionManager
import com.example.ecoscam.data.RewardItem
import com.example.ecoscam.config.ApiConfig
import coil.compose.AsyncImage



@Composable
fun RedeemScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToSponsors: (Int?) -> Unit = {},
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
    
    // Obtener puntos totales del usuario para las recompensas
    val userPoints = when (pointsState) {
        is PointsState.Success -> pointsViewModel.getTotalPoints()
        else -> 0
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

            // Título y botón de regreso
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
                        color = Color(0xFFFF9800),
                        textAlign = TextAlign.Center
                    )
                    
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color(0xFFFF9800)
                        )
                    }
                }
            }
            
            
            
            // Mostrar puntos por categoría
            item {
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
                                        Color(0xFFE65100) 
                                    else 
                                        Color(0xFFD32F2F),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    is PointsState.Success -> {
                        val puntos = (pointsState as PointsState.Success).puntos
                        
                        // Puntos por categoría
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
                        
                    }
                }
            }
            
            // Lista de recompensas
            when (inventoryState) {
                is InventoryState.Loading -> {
                    item {
                        CircularProgressIndicator(
                            modifier = Modifier.size(50.dp),
                            color = Color(0xFFFF9800)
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
                            userPoints = userPoints,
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

    // Diálogo de éxito para el canje
    if (redeemState is RedeemState.Success) {
        AlertDialog(
            onDismissRequest = { inventoryViewModel.resetRedeemState() },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Éxito",
                        tint = Color(0xFF4CAF50)
                    )
                    Text(
                        text = "¡Canjeo Exitoso!",
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Text(
                    text = (redeemState as RedeemState.Success).message,
                    color = Color(0xFF666666)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { inventoryViewModel.resetRedeemState() }
                ) {
                    Text(
                        text = "Aceptar",
                        color = Color(0xFFFF9800),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        )
    }
}

@Composable
fun RewardCard(
    reward: RewardItem,
    userPoints: Int,
    onRedeem: (Int) -> Unit,
    onNavigateToSponsor: (Int?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Calcular el precio total basado en los puntos de cada categoría
    val totalPoints = reward.pointsAprovechables + reward.pointsNoAprovechables + reward.pointsPapel
    val canRedeem = userPoints >= totalPoints && reward.stock > 0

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
                    .height(180.dp),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = reward.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE65100)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = reward.description,
                    fontSize = 13.sp,
                    color = Color(0xFFFF9800)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Información del patrocinador
                if (reward.patrocinador != null) {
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
                            // Logo del patrocinador (pequeño)
                            if (reward.patrocinador.logo.isNotEmpty()) {
                                AsyncImage(
                                    model = "${ApiConfig.IMAGE_BASE_URL}${reward.patrocinador.logo}",
                                    contentDescription = "Logo de ${reward.patrocinador.nombre}",
                                    modifier = Modifier
                                        .size(32.dp)
                                        .padding(end = 8.dp),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Patrocinador",
                                    tint = Color(0xFFFF9800),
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
                                TextButton(
                                    onClick = { onNavigateToSponsor(reward.patrocinador?.id) },
                                    modifier = Modifier.padding(0.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = reward.patrocinador?.nombre ?: "IDEATECH",
                                        fontSize = 14.sp,
                                        color = Color(0xFFE65100),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (reward.patrocinador?.siglas?.isNotEmpty() == true && reward.patrocinador.siglas != reward.patrocinador.nombre) {
                                    TextButton(
                                        onClick = { onNavigateToSponsor(reward.patrocinador?.id) },
                                        modifier = Modifier.padding(0.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text(
                                            text = reward.patrocinador.siglas,
                                            fontSize = 12.sp,
                                            color = Color(0xFFFF9800)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Píldoras de puntos por categoría
                Column {
                    if (reward.pointsAprovechables > 0) {
                        Text(
                            text = "Aprovechables: ${reward.pointsAprovechables} pts",
                            fontSize = 12.sp,
                            color = Color(0xFF4CAF50)
                        )
                    }
                    if (reward.pointsNoAprovechables > 0) {
                        Text(
                            text = "No Aprovechables: ${reward.pointsNoAprovechables} pts",
                            fontSize = 12.sp,
                            color = Color(0xFFFF9800)
                        )
                    }
                    if (reward.pointsPapel > 0) {
                        Text(
                            text = "Papel: ${reward.pointsPapel} pts",
                            fontSize = 12.sp,
                            color = Color(0xFF2196F3)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Total: $totalPoints pts | Stock: ${reward.stock}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFFF9800)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Acción de canje
                if (canRedeem) {
                    SmallGradientButton(
                        text = "Canjear",
                        onClick = { onRedeem(totalPoints) },
                        modifier = Modifier.fillMaxWidth()
                    )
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


@Preview(showBackground = true)
@Composable
fun RedeemScreenPreview() {
    EcoScamTheme {
        RedeemScreen()
    }
}
