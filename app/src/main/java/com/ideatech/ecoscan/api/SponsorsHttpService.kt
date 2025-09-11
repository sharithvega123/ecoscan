package com.ideatech.ecoscan.api

import com.ideatech.ecoscan.data.*
import org.json.JSONArray
import org.json.JSONObject

class SponsorsHttpService {
    
    private val httpClient = HttpClient()
    
    suspend fun getSponsors(token: String): Result<SponsorsResponse> {
        return try {
            android.util.Log.d("SponsorsHttpService", "Obteniendo patrocinadores...")
            
            val response = httpClient.get(
                endpoint = "api/patrocinadores",
                headers = mapOf("Authorization" to "Bearer $token")
            )
            
            android.util.Log.d("SponsorsHttpService", "Respuesta recibida - Código: ${response.code}, Exitoso: ${response.isSuccessful}")
            android.util.Log.d("SponsorsHttpService", "Cuerpo de respuesta: ${response.body}")
            
            if (response.isSuccessful) {
                if (response.body.isBlank()) {
                    return Result.failure(Exception("La respuesta del servidor fue vacía."))
                }
                
                try {
                    val jsonResponse = JSONObject(response.body)
                    android.util.Log.d("SponsorsHttpService", "JSON parseado exitosamente")
                    android.util.Log.d("SponsorsHttpService", "Claves disponibles: ${jsonResponse.keys().asSequence().toList()}")
                    
                    val status = jsonResponse.optBoolean("status", false)
                    val patrocinadoresArray = jsonResponse.optJSONArray("patrocinadores")
                    
                    if (patrocinadoresArray != null) {
                        val patrocinadoresList = mutableListOf<Patrocinador>()
                        
                        for (i in 0 until patrocinadoresArray.length()) {
                            val itemJson = patrocinadoresArray.getJSONObject(i)
                            val patrocinador = parsePatrocinador(itemJson)
                            patrocinadoresList.add(patrocinador)
                        }
                        
                        val sponsorsResponse = SponsorsResponse(
                            status = status,
                            patrocinadores = patrocinadoresList
                        )
                        
                        android.util.Log.d("SponsorsHttpService", "Patrocinadores parseados: ${patrocinadoresList.size} items")
                        Result.success(sponsorsResponse)
                    } else {
                        android.util.Log.e("SponsorsHttpService", "No se encontró array 'patrocinadores' en la respuesta")
                        Result.failure(Exception("Formato de respuesta inválido: falta array 'patrocinadores'"))
                    }
                } catch (e: Exception) {
                    android.util.Log.e("SponsorsHttpService", "Error parseando JSON: ${e.message}", e)
                    Result.failure(Exception("Error procesando respuesta del servidor: ${e.message}"))
                }
            } else {
                val errorMessage = when (response.code) {
                    400 -> "Solicitud incorrecta"
                    401 -> "No autorizado"
                    403 -> "Acceso denegado"
                    404 -> "Patrocinadores no encontrados"
                    500 -> "Error interno del servidor"
                    else -> "Error del servidor: ${response.code}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            android.util.Log.e("SponsorsHttpService", "Error en getSponsors: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    private fun parsePatrocinador(itemJson: JSONObject): Patrocinador {
        return Patrocinador(
            id = itemJson.optInt("id", 0),
            nombre = itemJson.optString("nombre", ""),
            siglas = itemJson.optString("siglas", ""),
            direccion = itemJson.optString("direccion", ""),
            contacto = itemJson.optString("contacto", ""),
            ciudad = itemJson.optString("ciudad", ""),
            departamento = itemJson.optString("departamento", ""),
            logo = itemJson.optString("logo", ""),
            email = itemJson.optString("email", ""),
            descripcion = itemJson.optString("descripcion", ""),
            web = itemJson.optString("web", null) ?: null,
            estado = itemJson.optInt("estado", 0),
            createdAt = itemJson.optString("created_at", ""),
            updatedAt = itemJson.optString("updated_at", "")
        )
    }
}
