package com.ideatech.ecoscan.repository

import com.ideatech.ecoscan.api.AuthHttpService
import com.ideatech.ecoscan.data.AuthResult

class AuthRepository {
    // Usamos el nuevo servicio HTTP que reemplaza Retrofit
    private val authHttpService: AuthHttpService = AuthHttpService()

    suspend fun login(email: String): AuthResult {
        return authHttpService.login(email)
    }

    suspend fun register(name: String, email: String, password: String, confirmPassword: String, sexo: String? = null, grado: String? = null, jornada: String? = null): AuthResult {
        return authHttpService.register(name, email, password, confirmPassword, sexo, grado, jornada)
    }

    suspend fun logout(token: String): Boolean {
        return authHttpService.logout(token)
    }
}
