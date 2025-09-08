# Sistema de Puntajes EcoScam

## Descripción

Se ha implementado un sistema completo de puntajes que permite obtener, mostrar y refrescar automáticamente los puntajes del usuario en tiempo real.

## Funcionalidades Implementadas

### 1. Obtención de Puntajes en Login
- Al hacer login, la API devuelve los puntajes del usuario junto con la información de autenticación
- Los puntajes se extraen de la respuesta y se almacenan localmente
- Estructura de respuesta esperada:
```json
{
  "access_token": "...",
  "token_type": "Bearer",
  "puntajes": {
    "status": true,
    "puntos": {
      "aprovechables": 0,
      "no_aprovechables": 0,
      "papel": 0
    }
  },
  "user": {
    "id": 1,
    "name": "Admin",
    "email": "admin@gmail.com",
    ...
  }
}
```

### 2. API de Puntajes Actuales
- Endpoint: `POST /api/obtenerPuntosActuales`
- **Requiere el ID del usuario autenticado en el cuerpo de la solicitud POST**
- Permite obtener los puntajes actuales del usuario específico
- Se usa para refrescar los datos sin necesidad de hacer login nuevamente

### 3. Almacenamiento Local
- Los puntajes se guardan en SharedPreferences para acceso offline
- Fallback a datos locales si la API falla
- Persistencia de datos entre sesiones

### 4. Refrescamiento Automático
- Los puntajes se actualizan automáticamente cada 30 segundos
- Botón manual de refresh en la interfaz
- Indicador visual durante la actualización

## Arquitectura

### Modelos de Datos
- `PuntosData`: Estructura para los 3 tipos de puntajes
- `PuntajesResponse`: Respuesta de la API de puntajes
- `PointsRequest`: Solicitud para obtener puntajes (contiene idusuario)
- `PointsState`: Estados del ViewModel (Loading, Success, Error)

### Componentes
- `PointsRepository`: Maneja las operaciones de API
- `PointsViewModel`: Gestiona el estado y lógica de negocio
- `SessionManager`: Almacenamiento local de puntajes
- `PointsScreen`: Interfaz de usuario actualizada

### Flujo de Datos
1. **Login**: Se obtienen y almacenan los puntajes iniciales junto con el ID del usuario
2. **Carga**: Se cargan los puntajes desde la API usando POST con el ID del usuario en el cuerpo
3. **Refresco**: Actualización automática cada 30 segundos
4. **Fallback**: Si la API falla, se muestran los datos locales

## Uso

### En PointsScreen
```kotlin
val pointsViewModel: PointsViewModel = viewModel(factory = PointsViewModelFactory(context))
val pointsState by pointsViewModel.pointsState.collectAsState()

// Refrescar manualmente
pointsViewModel.refreshPoints()
```

### Estados de la UI
- **Loading**: Muestra un indicador de carga
- **Success**: Muestra los puntajes del usuario
- **Error**: Muestra mensaje de error con fallback a datos locales

## Configuración

### Endpoints
- Base URL: `https://ecoscan.edusiga.com/`
- Login: `api/login`
- Puntajes: `POST api/obtenerPuntosActuales` (con idusuario en el cuerpo)

### Timeouts
- Conexión: 30 segundos
- Lectura: 30 segundos
- Escritura: 30 segundos

### Refresco Automático
- Intervalo: 30 segundos
- Solo cuando el usuario está autenticado

## Beneficios

1. **Tiempo Real**: Los puntajes se mantienen actualizados automáticamente
2. **Offline**: Funciona con datos locales si no hay conexión
3. **Eficiencia**: No requiere relogin para obtener puntajes actualizados
4. **UX**: Indicadores visuales claros del estado de la aplicación
5. **Robustez**: Manejo de errores con fallbacks apropiados
6. **Seguridad**: Solo se pueden obtener puntajes del usuario autenticado

## Consideraciones Técnicas

- Uso de Kotlin Coroutines para operaciones asíncronas
- StateFlow para manejo reactivo del estado
- Repository pattern para separación de responsabilidades
- SharedPreferences para persistencia local
- Manejo de errores con Result<T> pattern
- **El ID del usuario se envía en el cuerpo de la solicitud POST**

## Ejemplo de Llamada a la API

```kotlin
// La API se llama así:
POST /api/obtenerPuntosActuales
Authorization: Bearer 20|gyIHslOpnnfUaHFXLR4NDmgw9PT7410Sq5oZtzdGd4345977
Content-Type: application/json

// Cuerpo de la solicitud:
{
  "idusuario": "1"
}

// Donde:
// - El método es POST
// - El idusuario se envía en el cuerpo de la solicitud
// - El token se obtiene del SessionManager
```

## Estructura de la Solicitud

```kotlin
// Modelo de datos para la solicitud
data class PointsRequest(
    val idusuario: String
)

// Uso en el repositorio
val pointsRequest = PointsRequest(idusuario = userData.id)
val response = authApiService.getCurrentPoints(pointsRequest, "Bearer $token")
```
