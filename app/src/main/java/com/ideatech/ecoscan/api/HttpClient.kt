package com.ideatech.ecoscan.api

import com.ideatech.ecoscan.config.ApiConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

class HttpClient {
    
    companion object {
        private const val CONNECT_TIMEOUT = 30_000L
        private const val READ_TIMEOUT = 30_000L
    }
    
    data class HttpResponse(
        val code: Int,
        val message: String,
        val body: String,
        val isSuccessful: Boolean
    )
    
    suspend fun post(
        endpoint: String,
        body: String,
        headers: Map<String, String> = emptyMap()
    ): HttpResponse {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("HttpClient", "=== INICIANDO PETICIÓN POST ===")
                android.util.Log.d("HttpClient", "Endpoint: $endpoint")
                android.util.Log.d("HttpClient", "URL completa: ${ApiConfig.BASE_URL}$endpoint")
                android.util.Log.d("HttpClient", "Body: $body")
                android.util.Log.d("HttpClient", "Headers: $headers")
                
            val url = URL("${ApiConfig.BASE_URL}$endpoint")
            val connection = url.openConnection() as HttpURLConnection
            
            // Configurar la conexión
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = CONNECT_TIMEOUT.toInt()
            connection.readTimeout = READ_TIMEOUT.toInt()
            
            // Headers por defecto
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Accept", "application/json")
            
            // Headers adicionales
            headers.forEach { (key, value) ->
                connection.setRequestProperty(key, value)
            }
            
            // Enviar el cuerpo de la petición
            if (body.isNotEmpty()) {
                val outputStream = connection.outputStream
                val writer = OutputStreamWriter(outputStream, "UTF-8")
                writer.write(body)
                writer.flush()
                writer.close()
                outputStream.close()
            }
            
            // Leer la respuesta
            val responseCode = connection.responseCode
            val responseMessage = connection.responseMessage
            
            val inputStream = if (responseCode >= 200 && responseCode < 300) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            
            val responseBody = if (inputStream != null) {
                val reader = BufferedReader(InputStreamReader(inputStream, "UTF-8"))
                val response = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()
                response.toString()
            } else {
                ""
            }
            
            connection.disconnect()
            
            HttpResponse(
                code = responseCode,
                message = responseMessage,
                body = responseBody,
                isSuccessful = responseCode >= 200 && responseCode < 300
            )
            
            } catch (e: Exception) {
                android.util.Log.e("HttpClient", "=== ERROR EN PETICIÓN POST ===")
                android.util.Log.e("HttpClient", "Endpoint: $endpoint")
                android.util.Log.e("HttpClient", "Mensaje: ${e.message}")
                android.util.Log.e("HttpClient", "Tipo: ${e.javaClass.simpleName}")
                android.util.Log.e("HttpClient", "Causa: ${e.cause}")
                android.util.Log.e("HttpClient", "Stack trace completo:", e)
                
                // Información adicional del sistema
                try {
                    android.util.Log.e("HttpClient", "Memoria libre: ${Runtime.getRuntime().freeMemory()}")
                    android.util.Log.e("HttpClient", "Memoria total: ${Runtime.getRuntime().totalMemory()}")
                    android.util.Log.e("HttpClient", "Thread: ${Thread.currentThread().name}")
                } catch (ex: Exception) {
                    android.util.Log.w("HttpClient", "Error obteniendo info del sistema: ${ex.message}")
                }
                
                HttpResponse(
                    code = -1,
                    message = e.message ?: "Error desconocido",
                    body = "",
                    isSuccessful = false
                )
            }
        }
    }
    
    suspend fun get(
        endpoint: String,
        headers: Map<String, String> = emptyMap()
    ): HttpResponse {
        return withContext(Dispatchers.IO) {
            try {
            val url = URL("${ApiConfig.BASE_URL}$endpoint")
            val connection = url.openConnection() as HttpURLConnection
            
            // Configurar la conexión
            connection.requestMethod = "GET"
            connection.doInput = true
            connection.connectTimeout = CONNECT_TIMEOUT.toInt()
            connection.readTimeout = READ_TIMEOUT.toInt()
            
            // Headers por defecto
            connection.setRequestProperty("Accept", "application/json")
            
            // Headers adicionales
            headers.forEach { (key, value) ->
                connection.setRequestProperty(key, value)
            }
            
            // Leer la respuesta
            val responseCode = connection.responseCode
            val responseMessage = connection.responseMessage
            
            val inputStream = if (responseCode >= 200 && responseCode < 300) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            
            val responseBody = if (inputStream != null) {
                val reader = BufferedReader(InputStreamReader(inputStream, "UTF-8"))
                val response = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()
                response.toString()
            } else {
                ""
            }
            
            connection.disconnect()
            
            HttpResponse(
                code = responseCode,
                message = responseMessage,
                body = responseBody,
                isSuccessful = responseCode >= 200 && responseCode < 300
            )
            
            } catch (e: Exception) {
                android.util.Log.e("HttpClient", "Error en petición GET: ${e.message}", e)
                HttpResponse(
                    code = -1,
                    message = e.message ?: "Error desconocido",
                    body = "",
                    isSuccessful = false
                )
            }
        }
    }
}
