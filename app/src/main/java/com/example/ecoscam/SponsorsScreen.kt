package com.example.ecoscam

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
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
import com.example.ecoscam.ui.theme.EcoScamTheme

data class Sponsor(
    val id: Int,
    val name: String,
    val description: String,
    val category: String,
    val logo: String = ""
)

@Composable
fun SponsorsScreen(
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Lista de patrocinadores ficticios
    val sponsors = remember {
        listOf(
            Sponsor(
                id = 1,
                name = "EcoTech Solutions",
                description = "Empresa líder en tecnología sostenible y soluciones ambientales innovadoras.",
                category = "Tecnología Verde"
            ),
            Sponsor(
                id = 2,
                name = "Green Energy Corp",
                description = "Especialistas en energías renovables y eficiencia energética para empresas.",
                category = "Energía Renovable"
            ),
            Sponsor(
                id = 3,
                name = "Sustainable Foods",
                description = "Productos alimenticios orgánicos y prácticas agrícolas sostenibles.",
                category = "Alimentación Sostenible"
            ),
            Sponsor(
                id = 4,
                name = "Clean Water Initiative",
                description = "Proyectos de purificación de agua y conservación de recursos hídricos.",
                category = "Conservación del Agua"
            ),
            Sponsor(
                id = 5,
                name = "EcoTransport",
                description = "Transporte público eléctrico y soluciones de movilidad sostenible.",
                category = "Transporte Verde"
            ),
            Sponsor(
                id = 6,
                name = "Green Building Co",
                description = "Construcción ecológica y arquitectura sostenible para el futuro.",
                category = "Construcción Sostenible"
            ),
            Sponsor(
                id = 7,
                name = "WasteZero",
                description = "Gestión inteligente de residuos y economía circular.",
                category = "Gestión de Residuos"
            ),
            Sponsor(
                id = 8,
                name = "Climate Action Fund",
                description = "Fondo de inversión enfocado en proyectos de acción climática.",
                category = "Finanzas Verdes"
            )
        )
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
                        text = "Patrocinadores",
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

            // Descripción
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Nuestros Aliados Verdes",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Empresas comprometidas con el medio ambiente que apoyan nuestra misión de crear un mundo más sostenible.",
                            fontSize = 14.sp,
                            color = Color(0xFFE65100),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Lista de patrocinadores
            items(sponsors) { sponsor ->
                SponsorCard(sponsor = sponsor)
            }
        }
    }
}

@Composable
fun SponsorCard(
    sponsor: Sponsor,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono de empresa
            Card(
                modifier = Modifier.size(60.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9)
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Business,
                        contentDescription = "Empresa",
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Información del patrocinador
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = sponsor.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE65100)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = sponsor.category,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFFF9800)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = sponsor.description,
                    fontSize = 13.sp,
                    color = Color(0xFF666666),
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SponsorsScreenPreview() {
    EcoScamTheme {
        SponsorsScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun SponsorCardPreview() {
    EcoScamTheme {
        SponsorCard(
            sponsor = Sponsor(
                id = 1,
                name = "EcoTech Solutions",
                description = "Empresa líder en tecnología sostenible y soluciones ambientales innovadoras.",
                category = "Tecnología Verde"
            )
        )
    }
}

