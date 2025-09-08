# Sistema de Autenticación EcoScan con Laravel Sanctum

Este proyecto implementa un sistema completo de autenticación usando Laravel Sanctum para la validación de usuarios y protección de rutas.

## 🚀 **Características Implementadas**

### **Autenticación:**
- ✅ **Login con Laravel Sanctum** - Validación mediante API
- ✅ **Registro de usuarios** - Accesible sin autenticación
- ✅ **Almacenamiento seguro de tokens** - Persistencia en SharedPreferences
- ✅ **Protección de rutas** - Solo acceso después del login
- ✅ **Gestión de sesión** - Estado de autenticación persistente
- ✅ **Logout** - Cierre de sesión con invalidación del token

### **Seguridad:**
- 🔐 **Tokens Bearer** - Autenticación estándar de Laravel Sanctum
- 🛡️ **Rutas protegidas** - Middleware de autenticación en Android
- 🔒 **Persistencia segura** - Tokens almacenados localmente
- 🚫 **Acceso restringido** - Interfaces principales solo para usuarios autenticados

## 📱 **Flujo de Navegación**

```
1. App Inicia → Verifica sesión existente
   ↓
2. Si NO hay sesión → Pantalla de Autenticación (Login/Registro)
   ↓
3. Si HAY sesión → Pantalla Principal (Points)
   ↓
4. Usuario puede navegar entre: Points ↔ Redeem
   ↓
5. Logout → Limpia sesión → Vuelve a Autenticación
```

## 🔧 **Configuración de Laravel Sanctum**

### **1. Instalación en Laravel:**
```bash
composer require laravel/sanctum
php artisan vendor:publish --provider="Laravel\Sanctum\SanctumServiceProvider"
php artisan migrate
```

### **2. Configuración en `config/sanctum.php`:**
```php
'stateful' => explode(',', env('SANCTUM_STATEFUL_DOMAINS', sprintf(
    '%s%s',
    'localhost,localhost:3000,127.0.0.1,127.0.0.1:8000,::1',
    env('APP_URL') ? ','.parse_url(env('APP_URL'), PHP_URL_HOST) : ''
))),
```

### **3. Middleware en `app/Http/Kernel.php`:**
```php
protected $middlewareGroups = [
    'api' => [
        \Laravel\Sanctum\Http\Middleware\EnsureFrontendRequestsAreStateful::class,
        'throttle:api',
        \Illuminate\Routing\Middleware\SubstituteBindings::class,
    ],
];
```

### **4. Rutas de API en `routes/api.php`:**
```php
use App\Http\Controllers\Auth\AuthController;

Route::prefix('auth')->group(function () {
    Route::post('/login', [AuthController::class, 'login']);
    Route::post('/register', [AuthController::class, 'register']);
    
    Route::middleware('auth:sanctum')->group(function () {
        Route::post('/logout', [AuthController::class, 'logout']);
        Route::get('/user', [AuthController::class, 'user']);
    });
});
```

### **5. Controlador de Autenticación:**
```php
<?php

namespace App\Http\Controllers\Auth;

use App\Http\Controllers\Controller;
use App\Models\User;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Illuminate\Validation\ValidationException;

class AuthController extends Controller
{
    public function login(Request $request)
    {
        $request->validate([
            'email' => 'required|email',
            'password' => 'required',
        ]);

        $user = User::where('email', $request->email)->first();

        if (! $user || ! Hash::check($request->password, $user->password)) {
            throw ValidationException::withMessages([
                'email' => ['Las credenciales proporcionadas son incorrectas.'],
            ]);
        }

        $token = $user->createToken('auth-token')->plainTextToken;

        return response()->json([
            'success' => true,
            'message' => 'Login exitoso',
            'data' => [
                'user' => [
                    'id' => $user->id,
                    'name' => $user->name,
                    'email' => $user->email,
                    'points' => $user->points ?? 0,
                ],
                'token' => $token,
            ]
        ]);
    }

    public function register(Request $request)
    {
        $request->validate([
            'name' => 'required|string|max:255',
            'email' => 'required|string|email|max:255|unique:users',
            'password' => 'required|string|min:8|confirmed',
        ]);

        $user = User::create([
            'name' => $request->name,
            'email' => $request->email,
            'password' => Hash::make($request->password),
            'points' => 0,
        ]);

        $token = $user->createToken('auth-token')->plainTextToken;

        return response()->json([
            'success' => true,
            'message' => 'Usuario registrado exitosamente',
            'data' => [
                'user' => [
                    'id' => $user->id,
                    'name' => $user->name,
                    'email' => $user->email,
                    'points' => $user->points,
                ],
                'token' => $token,
            ]
        ]);
    }

    public function logout(Request $request)
    {
        $request->user()->currentAccessToken()->delete();

        return response()->json([
            'success' => true,
            'message' => 'Sesión cerrada exitosamente'
        ]);
    }

    public function user(Request $request)
    {
        $user = $request->user();

        return response()->json([
            'success' => true,
            'message' => 'Perfil de usuario obtenido',
            'data' => [
                'user' => [
                    'id' => $user->id,
                    'name' => $user->name,
                    'email' => $user->email,
                    'points' => $user->points ?? 0,
                ],
                'token' => $request->bearerToken(),
            ]
        ]);
    }
}
```

## 📱 **Configuración en Android**

### **1. Cambiar URL de la API:**
Edita `app/src/main/java/com/example/ecoscam/config/ApiConfig.kt`:
```kotlin
const val BASE_URL = "https://tu-api-laravel.com/"
```

### **2. Verificar endpoints:**
Los endpoints ya están configurados para Laravel Sanctum:
- `POST /api/auth/login` - Login
- `POST /api/auth/register` - Registro
- `POST /api/auth/logout` - Logout (requiere token)
- `GET /api/auth/user` - Perfil de usuario (requiere token)

## 🔐 **Estructura de Respuestas de la API**

### **Login/Registro Exitoso:**
```json
{
    "success": true,
    "message": "Login exitoso",
    "data": {
        "user": {
            "id": "1",
            "name": "Usuario Ejemplo",
            "email": "usuario@ejemplo.com",
            "points": 100
        },
        "token": "1|abcdef123456..."
    }
}
```

### **Error de Validación:**
```json
{
    "success": false,
    "message": "Las credenciales proporcionadas son incorrectas."
}
```

## 🛡️ **Protección de Rutas en Android**

### **Rutas Públicas (sin autenticación):**
- `/auth` - Pantalla de login/registro

### **Rutas Protegidas (requieren autenticación):**
- `/points` - Pantalla principal de puntos
- `/redeem` - Pantalla de canje de recompensas

### **Implementación de Protección:**
```kotlin
@Composable
fun ProtectedRoute(
    content: @Composable () -> Unit
) {
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(context))
    val sessionState by authViewModel.sessionState.collectAsState()
    
    when (sessionState) {
        is SessionState.Authenticated -> content()
        is SessionState.Unauthenticated -> // Redirigir a login
        is SessionState.Loading -> // Mostrar loading
    }
}
```

## 🔄 **Gestión de Sesión**

### **Almacenamiento:**
- **SharedPreferences** para persistencia local
- **Tokens Bearer** para autenticación en API
- **Estado de sesión** sincronizado con el backend

### **Operaciones:**
- **Login** → Guarda token y datos de usuario
- **Registro** → Guarda token y datos de usuario
- **Logout** → Limpia token y datos localmente + invalida en backend
- **Verificación** → Comprueba token válido al iniciar app

## 🚀 **Pruebas del Sistema**

### **1. Configurar API Laravel:**
- Instalar Sanctum
- Configurar rutas y controlador
- Ejecutar migraciones

### **2. Configurar Android:**
- Cambiar URL de la API
- Verificar endpoints

### **3. Probar Flujo:**
- Registro de nuevo usuario
- Login con usuario existente
- Navegación entre pantallas protegidas
- Logout y verificación de protección

## 📝 **Notas Importantes**

- **HTTPS obligatorio** en producción para tokens
- **Tokens expiran** según configuración de Sanctum
- **Refresh tokens** se pueden implementar para mayor seguridad
- **Validación de email** recomendada en Laravel
- **Rate limiting** configurado en Sanctum por defecto

## 🔧 **Solución de Problemas**

### **Error 419 (CSRF):**
- Verificar configuración de Sanctum
- Asegurar que las rutas estén en grupo `api`

### **Token inválido:**
- Verificar formato Bearer en headers
- Comprobar expiración del token
- Verificar middleware de autenticación

### **CORS issues:**
- Configurar `config/cors.php` en Laravel
- Verificar dominios permitidos en Sanctum
