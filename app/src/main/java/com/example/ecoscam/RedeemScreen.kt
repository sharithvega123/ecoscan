package com.example.ecoscam

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecoscam.ui.theme.EcoScamTheme

data class RewardItem(
    val id: Int,
    val name: String,
    val points: Int,
    val description: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RedeemScreen(
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Lista de recompensas disponibles
    val rewards = remember {
        listOf(
            RewardItem(1, "Descuento 10%", 100, "Descuento en tu próxima compra", Icons.Default.ShoppingCart),
            RewardItem(2, "Café Gratis", 250, "Un café gratis en nuestros aliados", Icons.Default.ShoppingCart),
            RewardItem(3, "Producto Premium", 500, "Acceso a producto premium por 1 mes", Icons.Default.Star),
            RewardItem(4, "Descuento 20%", 750, "Descuento especial del 20%", Icons.Default.ShoppingCart),
            RewardItem(5, "Pack Eco-Friendly", 1000, "Kit completo de productos ecológicos", Icons.Default.Star)
        )
    }
    
    var userPoints by remember { mutableIntStateOf(1250) }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(
                    text = "Canjear Puntos",
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Volver"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
        
        // LazyColumn que contiene todo el contenido scrolleable
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Puntos disponibles como primer item
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Puntos disponibles:",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "$userPoints pts",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            // Lista de recompensas
            items(rewards) { reward ->
                RewardCard(
                    reward = reward,
                    userPoints = userPoints,
                    onRedeem = { points ->
                        if (userPoints >= points) {
                            userPoints -= points
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun RewardCard(
    reward: RewardItem,
    userPoints: Int,
    onRedeem: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val canRedeem = userPoints >= reward.points
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (canRedeem) 
                MaterialTheme.colorScheme.surface 
            else 
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono
            Icon(
                imageVector = reward.icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = if (canRedeem) 
                    MaterialTheme.colorScheme.primary 
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Información de la recompensa
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = reward.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (canRedeem) 
                        MaterialTheme.colorScheme.onSurface 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
                Text(
                    text = reward.description,
                    fontSize = 12.sp,
                    color = if (canRedeem) 
                        MaterialTheme.colorScheme.onSurfaceVariant 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${reward.points} pts",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            // Botón de canjear
            Button(
                onClick = { onRedeem(reward.points) },
                enabled = canRedeem,
                modifier = Modifier.height(36.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (canRedeem) "Canjear" else "Sin puntos",
                    fontSize = 12.sp
                )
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
