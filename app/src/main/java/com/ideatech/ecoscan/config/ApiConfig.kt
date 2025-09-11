package com.ideatech.ecoscan.config

object ApiConfig {
    // Cambia esta URL por la URL de tu API Laravel
    // Para desarrollo local, puedes usar:
    // - http://10.0.2.2:8000 (si usas el emulador de Android)
    // - http://localhost:8000 (si usas un dispositivo físico)
    // - http://tu-ip-local:8000 (si usas un dispositivo físico en la misma red)
    // Producción (HTTPS)
    const val BASE_URL = "https://ecoscan.edusiga.com/"
    
    // Laravel Sanctum Endpoints
    const val LOGIN_ENDPOINT = "api/login"
    const val REGISTER_ENDPOINT = "api/register"
    const val LOGOUT_ENDPOINT = "api/auth/logout"
    const val USER_PROFILE_ENDPOINT = "api/auth/user"
    
    // Inventory Endpoints
    const val INVENTORY_ENDPOINT = "api/obtenerInventario"
    const val IMAGE_BASE_URL = "https://ecoscan.edusiga.com/storage/"
    const val CANJEAR_ENDPOINT = "api/canjear"
    
    // Headers
    const val AUTHORIZATION_HEADER = "Authorization"
    const val BEARER_PREFIX = "Bearer "
    const val ACCEPT_HEADER = "Accept"
    const val CONTENT_TYPE_HEADER = "Content-Type"
    const val APPLICATION_JSON = "application/json"
    
    // Timeouts en segundos
    const val CONNECT_TIMEOUT = 30L
    const val READ_TIMEOUT = 30L
    const val WRITE_TIMEOUT = 30L
}

