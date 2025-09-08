# EcoScan - Aplicación Android

## Descripción
EcoScan es una aplicación Android que permite a los usuarios iniciar sesión usando solo su correo electrónico, consultando una API Laravel para la autenticación.

## Características
- **Login simplificado**: Solo requiere correo electrónico (sin contraseña)
- **Autenticación con API**: Integración con Laravel Sanctum
- **Gestión de sesiones**: Manejo automático de tokens de autenticación
- **Interfaz moderna**: Diseño con Jetpack Compose y Material Design 3

## Configuración de la API

### 1. Configurar la URL de la API
Edita el archivo `app/src/main/java/com/example/ecoscam/config/ApiConfig.kt` y cambia la `BASE_URL` según tu configuración:

```kotlin
const val BASE_URL = "http://tu-servidor:puerto/"
```

**Opciones comunes:**
- **Emulador Android**: `http://10.0.2.2:8000/`
- **Dispositivo físico (misma red)**: `http://tu-ip-local:8000/`
- **Servidor remoto**: `https://tu-dominio.com/`

### 2. Endpoints de la API
La aplicación espera los siguientes endpoints en tu API Laravel:

- `POST /api/auth/login` - Login del usuario
- `POST /api/auth/register` - Registro de usuario
- `POST /api/auth/logout` - Logout del usuario
- `POST /api/auth/user` - Obtener perfil del usuario

### 3. Formato de respuesta esperado
Para el login, la API debe devolver:

```json
{
    "accessToken": "token-jwt-aqui",
    "tokenType": "Bearer",
    "user": {
        "id": "1",
        "name": "Nombre del Usuario",
        "email": "usuario@ejemplo.com",
        "points": 0
    }
}
```

## Estructura del Proyecto

```
app/src/main/java/com/example/ecoscam/
├── api/                    # Servicios de API (Retrofit)
├── config/                 # Configuración de la aplicación
├── data/                   # Modelos de datos y gestión de sesión
├── repository/             # Repositorios para acceso a datos
├── ui/                     # Componentes de UI y tema
├── viewmodel/              # ViewModels para la lógica de negocio
├── LoginScreen.kt          # Pantalla de login
├── RegisterScreen.kt       # Pantalla de registro
├── PointsScreen.kt         # Pantalla de puntos
├── RedeemScreen.kt         # Pantalla de canje
└── MainActivity.kt         # Actividad principal
```

## Dependencias Principales

- **Jetpack Compose**: UI moderna y declarativa
- **Retrofit**: Cliente HTTP para llamadas a API
- **Coroutines**: Programación asíncrona
- **ViewModel**: Arquitectura MVVM
- **Navigation**: Navegación entre pantallas

## Cómo usar

### 1. Compilar y ejecutar
```bash
./gradlew build
./gradlew installDebug
```

### 2. Configurar la API
- Asegúrate de que tu servidor Laravel esté ejecutándose
- Verifica que la URL en `ApiConfig.kt` sea correcta
- Confirma que los endpoints de la API estén funcionando

### 3. Probar el login
- Abre la aplicación
- Ingresa un correo electrónico válido
- La aplicación consultará la API para verificar el usuario

## Solución de Problemas

### Error de conexión
- Verifica que la URL de la API sea correcta
- Confirma que el servidor esté ejecutándose
- Revisa los logs de la aplicación para más detalles

### Error de autenticación
- Verifica que el endpoint `/api/auth/login` esté funcionando
- Confirma que el formato de respuesta sea el esperado
- Revisa los logs del servidor Laravel

### Problemas de compilación
- Ejecuta `./gradlew clean` y luego `./gradlew build`
- Verifica que todas las dependencias estén sincronizadas
- Confirma que estés usando la versión correcta de Android Studio

## Personalización

### Cambiar colores del tema
Edita `app/src/main/java/com/example/ecoscam/ui/theme/Color.kt`

### Modificar la interfaz
Edita los archivos de pantalla en el directorio raíz

### Agregar nuevas funcionalidades
- Crea nuevos ViewModels en el directorio `viewmodel/`
- Agrega nuevos endpoints en `AuthApiService.kt`
- Implementa la lógica en los repositorios correspondientes

## Soporte
Para reportar problemas o solicitar nuevas funcionalidades, crea un issue en el repositorio del proyecto.

