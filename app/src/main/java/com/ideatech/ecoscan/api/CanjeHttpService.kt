package com.ideatech.ecoscan.api

import com.ideatech.ecoscan.data.*
import org.json.JSONArray
import org.json.JSONObject

class CanjeHttpService {
    
    private val httpClient = HttpClient()
    
    suspend fun getMisCanjes(token: String, idusuario: Int): Result<MisCanjesResponse> {
        return try {
            android.util.Log.d("CanjeHttpService", "Obteniendo canjes para usuario: $idusuario")
            
            val response = httpClient.get(
                endpoint = "api/miscanjes?idusuario=$idusuario",
                headers = mapOf("Authorization" to "Bearer $token")
            )
            
            android.util.Log.d("CanjeHttpService", "Respuesta recibida - Código: ${response.code}, Exitoso: ${response.isSuccessful}")
            android.util.Log.d("CanjeHttpService", "Cuerpo de respuesta: ${response.body}")
            
            if (response.isSuccessful) {
                if (response.body.isBlank()) {
                    return Result.failure(Exception("La respuesta del servidor fue vacía."))
                }
                
                try {
                    val jsonResponse = JSONObject(response.body)
                    android.util.Log.d("CanjeHttpService", "JSON parseado exitosamente")
                    android.util.Log.d("CanjeHttpService", "Claves disponibles: ${jsonResponse.keys().asSequence().toList()}")
                    
                    val status = jsonResponse.optBoolean("status", false)
                    val canjesArray = jsonResponse.optJSONArray("canjes")
                    
                    if (canjesArray != null) {
                        val canjesList = mutableListOf<CanjeItem>()
                        
                        for (i in 0 until canjesArray.length()) {
                            val itemJson = canjesArray.getJSONObject(i)
                            val item = parseCanjeItem(itemJson)
                            canjesList.add(item)
                        }
                        
                        val misCanjesResponse = MisCanjesResponse(
                            status = status,
                            canjes = canjesList
                        )
                        
                        android.util.Log.d("CanjeHttpService", "Canjes parseados: ${canjesList.size} items")
                        Result.success(misCanjesResponse)
                    } else {
                        android.util.Log.e("CanjeHttpService", "No se encontró array 'canjes' en la respuesta")
                        Result.failure(Exception("Formato de respuesta inválido: falta array 'canjes'"))
                    }
                } catch (e: Exception) {
                    android.util.Log.e("CanjeHttpService", "Error parseando JSON: ${e.message}", e)
                    Result.failure(Exception("Error procesando respuesta del servidor: ${e.message}"))
                }
            } else {
                val errorMessage = when (response.code) {
                    400 -> "Solicitud incorrecta"
                    401 -> "No autorizado"
                    403 -> "Acceso denegado"
                    404 -> "Canjes no encontrados"
                    500 -> "Error interno del servidor"
                    else -> "Error del servidor: ${response.code}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            android.util.Log.e("CanjeHttpService", "Error en getMisCanjes: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    suspend fun canjearProducto(
        token: String,
        productoId: Int,
        canjeadoPor: Int,
        puntosAprovechables: Int,
        puntosNoAprovechables: Int,
        puntosPapel: Int,
        estado: String
    ): Result<CanjeResponse> {
        return try {
            android.util.Log.d("CanjeHttpService", "Canjeando producto: $productoId")
            
            val requestBody = JSONObject().apply {
                put("producto_id", productoId)
                put("canjeado_por", canjeadoPor)
                put("puntos_aprovechables", puntosAprovechables)
                put("puntos_no_aprovechables", puntosNoAprovechables)
                put("puntos_papel", puntosPapel)
                put("estado", estado)
            }.toString()
            
            val response = httpClient.post(
                endpoint = "api/canjear",
                body = requestBody,
                headers = mapOf("Authorization" to "Bearer $token")
            )
            
            android.util.Log.d("CanjeHttpService", "Respuesta de canje - Código: ${response.code}, Exitoso: ${response.isSuccessful}")
            android.util.Log.d("CanjeHttpService", "Cuerpo de respuesta: ${response.body}")
            
            if (response.isSuccessful) {
                if (response.body.isBlank()) {
                    return Result.failure(Exception("La respuesta del servidor fue vacía."))
                }
                
                try {
                    val jsonResponse = JSONObject(response.body)
                    val canjeResponse = CanjeResponse(
                        success = jsonResponse.optBoolean("success", true),
                        message = jsonResponse.optString("message", "Canje realizado exitosamente")
                    )
                    
                    android.util.Log.d("CanjeHttpService", "Canje exitoso: ${canjeResponse.message}")
                    Result.success(canjeResponse)
                } catch (e: Exception) {
                    android.util.Log.e("CanjeHttpService", "Error parseando JSON: ${e.message}", e)
                    Result.failure(Exception("Error procesando respuesta del servidor: ${e.message}"))
                }
            } else {
                val errorMessage = when (response.code) {
                    400 -> "Solicitud incorrecta"
                    401 -> "No autorizado"
                    403 -> "Acceso denegado"
                    404 -> "Producto no encontrado"
                    422 -> "Datos inválidos"
                    500 -> "Error interno del servidor"
                    else -> "Error del servidor: ${response.code}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            android.util.Log.e("CanjeHttpService", "Error en canjearProducto: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    private fun parseCanjeItem(itemJson: JSONObject): CanjeItem {
        val productoJson = itemJson.optJSONObject("producto")
        val producto = if (productoJson != null) {
            val categoriaJson = productoJson.optJSONObject("categoria")
            val patrocinadorJson = productoJson.optJSONObject("patrocinador")
            
            val categoria = if (categoriaJson != null) {
                CanjeCategoria(
                    id = categoriaJson.optInt("id", 0),
                    categoria = categoriaJson.optString("categoria", ""),
                    descripcion = categoriaJson.optString("descripcion", null) ?: null,
                    createdAt = categoriaJson.optString("created_at", ""),
                    updatedAt = categoriaJson.optString("updated_at", "")
                )
            } else {
                CanjeCategoria(0, "", null, "", "")
            }
            
            val patrocinador = if (patrocinadorJson != null) {
                CanjePatrocinador(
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
            } else {
                CanjePatrocinador(0, "", "", "", "", "", "", "", "", "", null, 0, "", "")
            }
            
            CanjeProducto(
                id = productoJson.optInt("id", 0),
                categoriaId = productoJson.optInt("categoria_id", 0),
                producto = productoJson.optString("producto", ""),
                descripcion = productoJson.optString("descripcion", ""),
                puntosAprovechables = productoJson.optInt("puntos_aprovechables", 0),
                puntosNoAprovechables = productoJson.optInt("puntos_no_aprovechables", 0),
                puntosPapel = productoJson.optInt("puntos_papel", 0),
                stock = productoJson.optInt("stock", 0),
                imagen = productoJson.optString("imagen", ""),
                createdAt = productoJson.optString("created_at", ""),
                updatedAt = productoJson.optString("updated_at", ""),
                patrocinadorId = productoJson.optInt("patrocinador_id", 0),
                categoria = categoria,
                patrocinador = patrocinador
            )
        } else {
            CanjeProducto(0, 0, "", "", 0, 0, 0, 0, "", "", "", 0, CanjeCategoria(0, "", null, "", ""), CanjePatrocinador(0, "", "", "", "", "", "", "", "", "", null, 0, "", ""))
        }
        
        return CanjeItem(
            id = itemJson.optInt("id", 0),
            productoId = itemJson.optInt("producto_id", 0),
            canjeadoPor = itemJson.optInt("canjeado_por", 0),
            puntosAprovechables = itemJson.optInt("puntos_aprovechables", 0),
            puntosNoAprovechables = itemJson.optInt("puntos_no_aprovechables", 0),
            puntosPapel = itemJson.optInt("puntos_papel", 0),
            estado = itemJson.optString("estado", ""),
            createdAt = itemJson.optString("created_at", ""),
            updatedAt = itemJson.optString("updated_at", ""),
            producto = producto
        )
    }
}
