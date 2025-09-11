package com.ideatech.ecoscan.api

import com.ideatech.ecoscan.data.*
import org.json.JSONArray
import org.json.JSONObject

class InventoryHttpService {
    
    private val httpClient = HttpClient()
    
    suspend fun getInventory(token: String): Result<InventoryResponse> {
        return try {
            android.util.Log.d("InventoryHttpService", "Obteniendo inventario...")
            
            val response = httpClient.get(
                endpoint = "api/obtenerInventario",
                headers = mapOf(
                    "Authorization" to "Bearer $token",
                    "Accept" to "application/json"
                )
            )
            
            android.util.Log.d("InventoryHttpService", "Respuesta recibida - Código: ${response.code}, Exitoso: ${response.isSuccessful}")
            android.util.Log.d("InventoryHttpService", "Cuerpo de respuesta: ${response.body}")
            
            if (response.isSuccessful) {
                if (response.body.isBlank()) {
                    return Result.failure(Exception("La respuesta del servidor fue vacía."))
                }
                
                try {
                    val jsonResponse = JSONObject(response.body)
                    android.util.Log.d("InventoryHttpService", "JSON parseado exitosamente")
                    android.util.Log.d("InventoryHttpService", "Claves disponibles: ${jsonResponse.keys().asSequence().toList()}")
                    
                    val status = jsonResponse.optBoolean("status", false)
                    val inventarioArray = jsonResponse.optJSONArray("inventario")
                    
                    if (inventarioArray != null) {
                        val inventarioList = mutableListOf<InventoryItem>()
                        
                        for (i in 0 until inventarioArray.length()) {
                            val itemJson = inventarioArray.getJSONObject(i)
                            val item = parseInventoryItem(itemJson)
                            inventarioList.add(item)
                        }
                        
                        val inventoryResponse = InventoryResponse(
                            status = status,
                            inventario = inventarioList
                        )
                        
                        android.util.Log.d("InventoryHttpService", "Inventario parseado: ${inventarioList.size} items")
                        Result.success(inventoryResponse)
                    } else {
                        android.util.Log.e("InventoryHttpService", "No se encontró array 'inventario' en la respuesta")
                        Result.failure(Exception("Formato de respuesta inválido: falta array 'inventario'"))
                    }
                } catch (e: Exception) {
                    android.util.Log.e("InventoryHttpService", "Error parseando JSON: ${e.message}", e)
                    Result.failure(Exception("Error procesando respuesta del servidor: ${e.message}"))
                }
            } else {
                val errorMessage = when (response.code) {
                    400 -> "Solicitud incorrecta"
                    401 -> "No autorizado"
                    403 -> "Acceso denegado"
                    404 -> "Inventario no encontrado"
                    500 -> "Error interno del servidor"
                    else -> "Error del servidor: ${response.code}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            android.util.Log.e("InventoryHttpService", "Error en getInventory: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    private fun parseInventoryItem(itemJson: JSONObject): InventoryItem {
        val categoriaJson = itemJson.optJSONObject("categoria")
        val patrocinadorJson = itemJson.optJSONObject("patrocinador")
        
        val categoria = if (categoriaJson != null) {
            Categoria(
                id = categoriaJson.optInt("id", 0),
                categoria = categoriaJson.optString("categoria", ""),
                descripcion = categoriaJson.optString("descripcion", null) ?: null,
                createdAt = categoriaJson.optString("created_at", ""),
                updatedAt = categoriaJson.optString("updated_at", "")
            )
        } else {
            Categoria(0, "", null, "", "")
        }
        
        val patrocinador = if (patrocinadorJson != null) {
            Patrocinador(
                id = patrocinadorJson.optInt("id", 0),
                nombre = patrocinadorJson.optString("nombre", ""),
                siglas = patrocinadorJson.optString("siglas", ""),
                direccion = patrocinadorJson.optString("direccion", ""),
                contacto = patrocinadorJson.optString("contacto", ""),
                ciudad = patrocinadorJson.optString("ciudad", ""),
                departamento = patrocinadorJson.optString("departamento", ""),
                logo = patrocinadorJson.optString("logo", ""),
                email = patrocinadorJson.optString("email", ""),
                descripcion = patrocinadorJson.optString("descripcion", ""),
                web = patrocinadorJson.optString("web", null) ?: null,
                estado = patrocinadorJson.optInt("estado", 0),
                createdAt = patrocinadorJson.optString("created_at", ""),
                updatedAt = patrocinadorJson.optString("updated_at", "")
            )
        } else null
        
        return InventoryItem(
            id = itemJson.optInt("id", 0),
            categoriaId = itemJson.optInt("categoria_id", 0),
            producto = itemJson.optString("producto", ""),
            descripcion = itemJson.optString("descripcion", ""),
            puntosAprovechables = itemJson.optInt("puntos_aprovechables", 0),
            puntosNoAprovechables = itemJson.optInt("puntos_no_aprovechables", 0),
            puntosPapel = itemJson.optInt("puntos_papel", 0),
            stock = itemJson.optInt("stock", 0),
            imagen = itemJson.optString("imagen", ""),
            patrocinadorId = itemJson.optInt("patrocinador_id", 0).takeIf { it > 0 },
            categoria = categoria,
            patrocinador = patrocinador
        )
    }
}
