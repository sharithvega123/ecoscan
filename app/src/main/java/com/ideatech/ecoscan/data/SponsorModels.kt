package com.ideatech.ecoscan.data

import com.google.gson.annotations.SerializedName

// API Response structure for /patrocinadores endpoint
data class SponsorsResponse(
    val status: Boolean,
    val patrocinadores: List<Patrocinador>
)

// Individual sponsor data model
data class Patrocinador(
    val id: Int,
    val nombre: String,
    val siglas: String,
    val direccion: String,
    val contacto: String,
    val ciudad: String,
    val departamento: String,
    val logo: String,
    val email: String,
    val descripcion: String,
    val web: String?,
    val estado: Int,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

// UI State for sponsors screen
sealed class SponsorsState {
    object Loading : SponsorsState()
    data class Success(val sponsors: List<Patrocinador>) : SponsorsState()
    data class Error(val message: String) : SponsorsState()
}
