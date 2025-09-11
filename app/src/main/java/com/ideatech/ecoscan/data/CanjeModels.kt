package com.ideatech.ecoscan.data

import com.google.gson.annotations.SerializedName

data class MisCanjesResponse(
    @SerializedName("status")
    val status: Boolean,
    @SerializedName("canjes")
    val canjes: List<CanjeItem>
)

data class CanjeItem(
    @SerializedName("id")
    val id: Int,
    @SerializedName("producto_id")
    val productoId: Int,
    @SerializedName("canjeado_por")
    val canjeadoPor: Int,
    @SerializedName("puntos_aprovechables")
    val puntosAprovechables: Int,
    @SerializedName("puntos_no_aprovechables")
    val puntosNoAprovechables: Int,
    @SerializedName("puntos_papel")
    val puntosPapel: Int,
    @SerializedName("estado")
    val estado: String,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String,
    @SerializedName("producto")
    val producto: CanjeProducto
)

data class CanjeProducto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("categoria_id")
    val categoriaId: Int,
    @SerializedName("producto")
    val producto: String,
    @SerializedName("descripcion")
    val descripcion: String,
    @SerializedName("puntos_aprovechables")
    val puntosAprovechables: Int,
    @SerializedName("puntos_no_aprovechables")
    val puntosNoAprovechables: Int,
    @SerializedName("puntos_papel")
    val puntosPapel: Int,
    @SerializedName("stock")
    val stock: Int,
    @SerializedName("imagen")
    val imagen: String,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String,
    @SerializedName("patrocinador_id")
    val patrocinadorId: Int,
    @SerializedName("categoria")
    val categoria: CanjeCategoria,
    @SerializedName("patrocinador")
    val patrocinador: CanjePatrocinador
)

data class CanjeCategoria(
    @SerializedName("id")
    val id: Int,
    @SerializedName("categoria")
    val categoria: String,
    @SerializedName("descripcion")
    val descripcion: String?,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

data class CanjePatrocinador(
    @SerializedName("id")
    val id: Int,
    @SerializedName("nombre")
    val nombre: String,
    @SerializedName("siglas")
    val siglas: String,
    @SerializedName("direccion")
    val direccion: String,
    @SerializedName("contacto")
    val contacto: String,
    @SerializedName("ciudad")
    val ciudad: String,
    @SerializedName("departamento")
    val departamento: String,
    @SerializedName("logo")
    val logo: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("descripcion")
    val descripcion: String,
    @SerializedName("web")
    val web: String?,
    @SerializedName("estado")
    val estado: Int,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

