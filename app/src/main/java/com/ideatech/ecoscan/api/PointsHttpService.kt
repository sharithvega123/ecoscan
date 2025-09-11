package com.ideatech.ecoscan.api

import com.ideatech.ecoscan.data.*
import org.json.JSONObject

class PointsHttpService {
    
    private val httpClient = HttpClient()
    
    suspend fun getCurrentPoints(token: String, idusuario: String): Result<PuntajesResponse> {
        return try {
            android.util.Log.d("PointsHttpService", "Obteniendo puntos para usuario: $idusuario")
            
            val requestBody = JSONObject().apply {
                put("idusuario", idusuario)
            }.toString()
            
            val response = httpClient.post(
                endpoint = "api/obtenerPuntosActuales",
                body = requestBody,
                headers = mapOf("Authorization" to "Bearer $token")
            )
            
            android.util.Log.d("PointsHttpService", "Respuesta recibida - Código: ${response.code}, Exitoso: ${response.isSuccessful}")
            android.util.Log.d("PointsHttpService", "Cuerpo de respuesta: ${response.body}")
            
            if (response.isSuccessful) {
                if (response.body.isBlank()) {
                    return Result.failure(Exception("La respuesta del servidor fue vacía."))
                }
                
                try {
                    val jsonResponse = JSONObject(response.body)
                    android.util.Log.d("PointsHttpService", "JSON parseado exitosamente")
                    android.util.Log.d("PointsHttpService", "Claves disponibles: ${jsonResponse.keys().asSequence().toList()}")
                    
                    val status = jsonResponse.optBoolean("status", false)
                    val puntosJson = jsonResponse.optJSONObject("puntos")
                    
                    if (puntosJson != null) {
                        val puntos = PuntosData(
                            aprovechables = puntosJson.optInt("aprovechables", 0),
                            noAprovechables = puntosJson.optInt("no_aprovechables", 0),
                            papel = puntosJson.optInt("papel", 0)
                        )
                        
                        val puntajesResponse = PuntajesResponse(
                            status = status,
                            puntos = puntos
                        )
                        
                        android.util.Log.d("PointsHttpService", "Puntos parseados: aprovechables=${puntos.aprovechables}, no_aprovechables=${puntos.noAprovechables}, papel=${puntos.papel}")
                        Result.success(puntajesResponse)
                    } else {
                        android.util.Log.e("PointsHttpService", "No se encontró objeto 'puntos' en la respuesta")
                        Result.failure(Exception("Formato de respuesta inválido: falta objeto 'puntos'"))
                    }
                } catch (e: Exception) {
                    android.util.Log.e("PointsHttpService", "Error parseando JSON: ${e.message}", e)
                    Result.failure(Exception("Error procesando respuesta del servidor: ${e.message}"))
                }
            } else {
                val errorMessage = when (response.code) {
                    400 -> "Solicitud incorrecta"
                    401 -> "No autorizado"
                    403 -> "Acceso denegado"
                    404 -> "Usuario no encontrado"
                    500 -> "Error interno del servidor"
                    else -> "Error del servidor: ${response.code}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            android.util.Log.e("PointsHttpService", "Error en getCurrentPoints: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    suspend fun redeemCode(token: String, codigo: String, idUsuario: Int): Result<RedeemResponse> {
        return try {
            android.util.Log.d("PointsHttpService", "Canjeando código: $codigo para usuario: $idUsuario")
            
            val requestBody = JSONObject().apply {
                put("codigo", codigo)
                put("idusuario", idUsuario)
            }.toString()
            
            val response = httpClient.post(
                endpoint = "api/capturas/canjear",
                body = requestBody,
                headers = mapOf(
                    "Authorization" to "Bearer $token",
                    "Accept" to "application/json"
                )
            )
            
            android.util.Log.d("PointsHttpService", "Respuesta de canje - Código: ${response.code}, Exitoso: ${response.isSuccessful}")
            android.util.Log.d("PointsHttpService", "Cuerpo de respuesta: ${response.body}")
            
            if (response.isSuccessful) {
                if (response.body.isBlank()) {
                    return Result.failure(Exception("La respuesta del servidor fue vacía."))
                }
                
                try {
                    val jsonResponse = JSONObject(response.body)
                    android.util.Log.d("PointsHttpService", "JSON parseado exitosamente")
                    android.util.Log.d("PointsHttpService", "Claves disponibles: ${jsonResponse.keys().asSequence().toList()}")
                    
                    val message = jsonResponse.optString("message", "")
                    val capturaJson = jsonResponse.optJSONObject("captura")
                    val materialJson = jsonResponse.optJSONObject("material")
                    val categoriaJson = jsonResponse.optJSONObject("categoria")
                    val puntajeAdicional = jsonResponse.optInt("puntaje_adicional", 0)
                    
                    if (capturaJson != null && materialJson != null && categoriaJson != null) {
                        val captura = parseCaptura(capturaJson, materialJson, categoriaJson)
                        val material = parseMaterial(materialJson, categoriaJson)
                        val categoria = parseCategoria(categoriaJson)
                        
                        val redeemResponse = RedeemResponse(
                            message = message,
                            captura = captura,
                            material = material,
                            categoria = categoria,
                            puntaje_adicional = puntajeAdicional
                        )
                        
                        android.util.Log.d("PointsHttpService", "Canje exitoso: $message, puntos adicionales: $puntajeAdicional")
                        Result.success(redeemResponse)
                    } else {
                        android.util.Log.e("PointsHttpService", "Faltan campos requeridos en la respuesta")
                        Result.failure(Exception("Formato de respuesta inválido: faltan campos requeridos"))
                    }
                } catch (e: Exception) {
                    android.util.Log.e("PointsHttpService", "Error parseando JSON: ${e.message}", e)
                    Result.failure(Exception("Error procesando respuesta del servidor: ${e.message}"))
                }
            } else {
                val errorMessage = when (response.code) {
                    400 -> "Solicitud incorrecta"
                    401 -> "No autorizado"
                    403 -> "Acceso denegado"
                    404 -> "Código no encontrado"
                    422 -> "Datos inválidos"
                    500 -> "Error interno del servidor"
                    else -> "Error del servidor: ${response.code}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            android.util.Log.e("PointsHttpService", "Error en redeemCode: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    private fun parseCaptura(capturaJson: JSONObject, materialJson: JSONObject, categoriaJson: JSONObject): Captura {
        val material = parseMaterial(materialJson, categoriaJson)
        
        return Captura(
            id = capturaJson.optInt("id", 0),
            codigo = capturaJson.optString("codigo", ""),
            materialId = capturaJson.optInt("material_id", 0),
            puntos = capturaJson.optInt("puntos", 0),
            canjeadoPor = capturaJson.optInt("canjeado_por", 0),
            createdAt = capturaJson.optString("created_at", ""),
            updatedAt = capturaJson.optString("updated_at", ""),
            material = material
        )
    }
    
    private fun parseMaterial(materialJson: JSONObject, categoriaJson: JSONObject): Material {
        val categoria = parseCategoria(categoriaJson)
        
        return Material(
            id = materialJson.optInt("id", 0),
            categoriaId = materialJson.optInt("categoria_id", 0),
            material = materialJson.optString("material", ""),
            puntos = materialJson.optInt("puntos", 0),
            descripcion = materialJson.optString("descripcion", null) ?: null,
            createdAt = materialJson.optString("created_at", ""),
            updatedAt = materialJson.optString("updated_at", ""),
            categoria = categoria
        )
    }
    
    private fun parseCategoria(categoriaJson: JSONObject): Categoria {
        return Categoria(
            id = categoriaJson.optInt("id", 0),
            categoria = categoriaJson.optString("categoria", ""),
            descripcion = categoriaJson.optString("descripcion", null) ?: null,
            createdAt = categoriaJson.optString("created_at", ""),
            updatedAt = categoriaJson.optString("updated_at", "")
        )
    }
}
