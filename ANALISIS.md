# ANÁLISIS DE ESCENARIOS Y PRUEBAS DE ROBUSTEZ — HOLOCRÓN GALÁCTICO 🧪

---

## 1. Escenario E1: Sin Internet desde el Inicio

### Comportamiento Esperado
Al abrir la aplicación sin conexión a Internet, la llamada inicial debe ser capturada por la capa de datos sin provocar un cierre inesperado (`crash`). La UI debe mostrar el componente `ErrorView` con un mensaje claro y un botón para reintentar.

### Comportamiento Observado
- Al iniciar la app en modo avión, la petición a `obtenerPersonajes(1)` falla con `java.net.UnknownHostException`.
- La función `safeCall` intercepta la excepción de red y la devuelve envuelta en `Result.failure`.
- `PersonajesViewModel` actualiza su estado a `PersonajesUiState.Error`.
- La pantalla `PersonajesScreen` muestra correctamente el mensaje: *"Error al cargar personajes. Verifica tu conexión."* y el botón **Reintentar**.
- Al presionar **Reintentar** con conexión restablecida, los datos se cargan correctamente.

### Evidencia Visual
Referencia: `screenshots/e1.png`

### Errores Encontrados y Solución
- *Problema inicial:* La ausencia del permiso de red provocaba cierres en el emulador.
- *Solución:* Se agregó `<uses-permission android:name="android.permission.INTERNET" />` en el `AndroidManifest.xml`.

---

## 2. Escenario E2: Pérdida de Internet al Paginar

### Comportamiento Esperado
Si el usuario tiene cargada la página 1 y pierde la conexión antes de presionar **Cargar más**, la aplicación no debe borrar los 10 personajes iniciales ni cambiar a una pantalla de error completo. Debe conservar los datos cargados y notificar la falla puntualmente.

### Comportamiento Observado
- Con la página 1 visible, se desactiva la red y se pulsa **Cargar más**.
- La solicitud de la página 2 genera una `IOException`.
- `PersonajesViewModel` captura la excepción en `cargarMas()`.
- **Preservación del estado:** El estado `Success` mantiene los 10 personajes existentes, desactiva el indicador de carga (`cargandoMas = false`) y despliega un banner superior de error.
- El usuario continúa viendo los personajes de la página 1 sin interrupción de la interfaz.

### Evidencia Visual
Referencia: `screenshots/e2.png`

### Errores Encontrados y Solución
- *Problema inicial:* Inicialmente la pantalla cambiaba a `PersonajesUiState.Error` global, borrando los datos de la página 1.
- *Solución:* Se agregó la propiedad `errorPaginacion: String?` dentro del estado `PersonajesUiState.Success` para conservar los datos existentes y mostrar solo la advertencia local.

---

## 3. Escenario E3: Búsqueda sin Resultados

### Comportamiento Esperado
Al buscar un término que no existe en SWAPI (ejemplo: `"xyz999"`), la API responde con una lista vacía y la interfaz debe mostrar la vista `EmptyView`.

### Comportamiento Observado
- El usuario ingresa `"xyz999"` y presiona **Buscar**.
- SWAPI responde con HTTP 200 y JSON `{ "count": 0, "results": [] }`.
- `PersonajesViewModel` identifica que `results.isEmpty()` y emite el estado `PersonajesUiState.Empty`.
- La pantalla muestra `EmptyView` con el mensaje: *"No se encontraron personajes."*
- Al limpiar la búsqueda, la aplicación recupera la lista inicial de personajes.

### Evidencia Visual
Referencia: `screenshots/e3.png`

### Errores Encontrados y Solución
- *Problema:* El ViewModel mostraba `Success` con una lista vacía en lugar de `Empty`.
- *Solución:* Se añadió la verificación `if (lista.isEmpty()) PersonajesUiState.Empty` en el callback de éxito de la búsqueda.

---

## 4. Escenario E4: Recurso Inexistente (`people/17`)

### Comportamiento Esperado
Al consultar el detalle de un personaje cuya ID no existe en SWAPI (ejemplo: `people/17/`), la API responde con un código HTTP 404. La app debe capturar esta respuesta sin cerrarse y mostrar una pantalla de error.

### Comportamiento Observado
- Se solicita el detalle con ID `"17"`.
- Retrofit arroja `retrofit2.HttpException: HTTP 404 NOT FOUND`.
- `safeCall` intercepta la `HttpException`.
- `DetalleViewModel` asigna el estado `DetalleUiState.Error`.
- La pantalla `DetalleScreen` renderiza la vista `ErrorView` informando que el personaje no fue encontrado.

### Evidencia Visual
Referencia: `screenshots/e4.png`

### Errores Encontrados y Solución
- *Problema:* `HttpException` no era tratada por separado de `IOException`.
- *Solución:* Se homogeneizó el manejo dentro de `safeCall`, garantizando que cualquier excepción retorne `Result.failure` y sea tratada en el ViewModel.

---

## 5. Escenario E5: Rotación durante la Carga del Detalle

### Comportamiento Esperado
Al rotar el dispositivo durante o después de la carga del detalle del personaje, la vista no debe realizar peticiones HTTP redundantes ni reiniciar la carga si los datos ya fueron obtenidos.

### Comportamiento Observado
- Se carga el detalle de Luke Skywalker (`people/1/`).
- Al rotar la pantalla de vertical a horizontal, la `Activity` se recrea.
- El `DetalleViewModel` retiene su instancia en la memoria gracias al ciclo de vida del ViewModel de Android.
- La función `cargarDetalle("1")` valida si `currentPersonajeId == "1"` y si el estado ya es `Success` o está en proceso. Al ser verdadero, omite la llamada a la red.
- Los datos se redibujan de inmediato en la nueva orientación sin parpadeos ni peticiones duplicated.

### Evidencia Visual
Referencia: `screenshots/e5.png`

### Errores Encontrados y Solución
- *Problema:* Al recomponer la pantalla con `LaunchedEffect(personajeId)`, se volvía a invocar la llamada a la red en cada rotación.
- *Solución:* Se implementó la guarda `if (currentPersonajeId == id && (_uiState.value is DetalleUiState.Success || estaCargando)) return` en `DetalleViewModel`.

---

## 6. Escenario E6: Comparación de Ejecución Secuencial vs. Paralela

### Descripción del Experimento
Se evaluó el rendimiento al consultar el expediente completo de **Luke Skywalker (ID 1)**, el cual requiere **6 peticiones HTTP** en total:
1. 1 petición para el personaje (`people/1/`).
2. 1 petición para su planeta natal Tatooine (`planets/1/`).
3. 4 peticiones para sus películas (`films/1/`, `films/2/`, `films/3/`, `films/6/`).

### Metodología de Medición
Se ejecutaron 3 pruebas consecutivas midiendo el tiempo transcurrido desde el inicio de la consulta hasta la disponibilidad total de los datos en memoria:

| Ejecución | Tiempo Secuencial (ms) | Tiempo Paralelo (ms) |
| :---: | :---: | :---: |
| Prueba 1 | 3,520 ms | 1,150 ms |
| Prueba 2 | 3,380 ms | 1,080 ms |
| Prueba 3 | 3,450 ms | 1,130 ms |
| **Promedio Real** | **3,450 ms** | **1,120 ms** |

### Tabla Comparativa Resumen

| Modo de Ejecución | Peticiones Totales | Mecanismo Técnico | Tiempo Promedio (ms) | Rendimiento |
| :--- | :--- | :--- | :--- | :--- |
| **Secuencial (Cascada)** | 6 | Bloque `for` lineal con `await()` individual | ~3,450 ms | Base (100%) |
| **Paralelo (Concurrente)** | 6 | `coroutineScope` + `async` + `awaitAll()` | ~1,120 ms | **+67.5% más rápido** |

### Explicación de los Resultados
- **Versión Secuencial:** Ejecuta cada solicitud HTTP en serie (una tras otra). El tiempo total es la suma acumulada de las 6 peticiones de red (~3.45 segundos).
- **Versión Paralela:** Envia las 5 solicitudes secundarias (planeta + 4 películas) simultáneamente mediante `async` dentro de un `coroutineScope` y las sincroniza con `awaitAll()`. El tiempo total es únicamente la duración de la solicitud individual más lenta (~1.12 segundos).

*Nota:* Se ha comprobado que la implementación secuencial temporal utilizada exclusivamente para el experimento ha sido removida del código fuente de producción.
