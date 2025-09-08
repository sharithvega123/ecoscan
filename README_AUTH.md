# Sistema de Autenticación EcoScan

Este proyecto incluye un sistema completo de autenticación con interfaces de inicio de sesión y registro, conectado a una API REST.

## Características

- **Pantalla de Login**: Interfaz moderna para iniciar sesión
- **Pantalla de Registro**: Formulario de registro de nuevos usuarios
- **Integración con API**: Conectado a endpoints REST para validación
- **Navegación fluida**: Transiciones entre pantallas de autenticación y la aplicación principal
- **Validación de formularios**: Verificación de campos obligatorios y contraseñas
- **Manejo de errores**: Gestión de errores de red y validación
- **Diseño moderno**: UI/UX con Material Design 3 y Jetpack Compose

## Configuración de la API

### 1. Cambiar la URL de la API

Edita el archivo `app/src/main/java/com/example/ecoscam/config/ApiConfig.kt`:

```kotlin
object ApiConfig {
    // Cambia esta URL por la URL de tu API real
    const val BASE_URL = "https://tu-api-real.com/"
    
    // Endpoints
    const val LOGIN_ENDPOINT = "auth/login"
    const val REGISTER_ENDPOINT = "auth/register"
    
    // Timeouts en segundos
    const val CONNECT_TIMEOUT = 30L
    const val READ_TIMEOUT = 30L
    const val WRITE_TIMEOUT = 30L
}
```

### 2. Estructura de la API

Tu API debe tener los siguientes endpoints:

#### POST /auth/login
**Request:**
```json
{
    "email": "usuario@ejemplo.com",
    "password": "contraseña123"
}
```

**Response:**
```json
{
    "success": true,
    "message": "Login exitoso",
    "token": "jwt_token_aqui",
    "user": {
        "id": "user_id",
        "name": "Nombre Usuario",
        "email": "usuario@ejemplo.com",
        "points": 100
    }
}
```

#### POST /auth/register
**Request:**
```json
{
    "name": "Nombre Usuario",
    "email": "usuario@ejemplo.com",
    "password": "contraseña123",
    "confirmPassword": "contraseña123"
}
```

**Response:**
```json
{
    "success": true,
    "message": "Usuario registrado exitosamente",
    "token": "jwt_token_aqui",
    "user": {
        "id": "user_id",
        "name": "Nombre Usuario",
        "email": "usuario@ejemplo.com",
        "points": 0
    }
}
```

## Estructura del Proyecto

```
app/src/main/java/com/example/ecoscam/
├── data/
│   └── UserModels.kt          # Modelos de datos para autenticación
├── api/
│   ├── AuthApiService.kt      # Interface de la API
│   └── NetworkModule.kt       # Configuración de Retrofit
├── repository/
│   └── AuthRepository.kt      # Repositorio para operaciones de autenticación
├── viewmodel/
│   └── AuthViewModel.kt       # ViewModel para la lógica de negocio
├── config/
│   └── ApiConfig.kt           # Configuración centralizada de la API
├── LoginScreen.kt             # Pantalla de inicio de sesión
├── RegisterScreen.kt          # Pantalla de registro
└── MainActivity.kt            # Actividad principal con navegación
```

## Flujo de Navegación

1. **Login** (pantalla inicial) → **Register** o **Main App**
2. **Register** → **Main App** o volver a **Login**
3. **Main App** → Pantallas de la aplicación (Points, Redeem, etc.)

## Dependencias Agregadas

- **Retrofit**: Cliente HTTP para llamadas a la API
- **OkHttp**: Cliente HTTP subyacente
- **Gson**: Conversión JSON
- **Coroutines**: Programación asíncrona
- **ViewModel**: Gestión del estado de la UI

## Personalización

### Cambiar Colores del Tema

Edita los colores en `LoginScreen.kt` y `RegisterScreen.kt`:

```kotlin
Brush.verticalGradient(
    colors = listOf(
        Color(0xFF4CAF50),  // Color superior
        Color(0xFF2E7D32)   // Color inferior
    )
)
```

### Modificar Validaciones

Edita las validaciones en `AuthViewModel.kt`:

```kotlin
if (password.length < 6) {
    _authState.value = AuthResult.Error("La contraseña debe tener al menos 6 caracteres")
    return
}
```

## Permisos

El archivo `AndroidManifest.xml` ya incluye el permiso de internet necesario:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

## Pruebas

Para probar el sistema:

1. Cambia la URL de la API en `ApiConfig.kt`
2. Asegúrate de que tu API esté funcionando
3. Ejecuta la aplicación
4. Prueba el registro de un nuevo usuario
5. Prueba el inicio de sesión con el usuario creado

## Notas Importantes

- La aplicación maneja automáticamente los errores de red
- Los tokens JWT se almacenan en la respuesta pero no se persisten automáticamente
- Considera implementar persistencia de tokens para mantener la sesión
- Las contraseñas se envían en texto plano - considera usar HTTPS en producción
- Los timeouts están configurados a 30 segundos por defecto


