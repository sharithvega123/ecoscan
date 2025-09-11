package com.ideatech.ecoscan.data

import com.google.gson.annotations.SerializedName

data class InventoryResponse(
    // La API devuelve { "status": true, "inventario": [ ... ] }
    @SerializedName("status") val status: Boolean,
    @SerializedName("inventario") val inventario: List<InventoryItem>
)

data class InventoryItem(
    val id: Int,
    @SerializedName("categoria_id") val categoriaId: Int,
    val producto: String,
    val descripcion: String,
    @SerializedName("puntos_aprovechables") val puntosAprovechables: Int,
    @SerializedName("puntos_no_aprovechables") val puntosNoAprovechables: Int,
    @SerializedName("puntos_papel") val puntosPapel: Int,
    val stock: Int,
    val imagen: String,
    @SerializedName("patrocinador_id") val patrocinadorId: Int?,
    val categoria: Categoria,
    val patrocinador: Patrocinador?
)

data class Categoria(
    val id: Int,
    val categoria: String,
    val descripcion: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

// Modelo para mostrar en la UI
data class RewardItem(
    val id: Int,
    val name: String,
    val description: String,
    val pointsAprovechables: Int,
    val pointsNoAprovechables: Int,
    val pointsPapel: Int,
    val stock: Int,
    val imageUrl: String,
    val categoriaId: Int,
    val patrocinador: Patrocinador?
)


