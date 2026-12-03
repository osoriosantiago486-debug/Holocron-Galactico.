# INVESTIGACIÓN TÉCNICA — HOLOCRÓN GALÁCTICO 📜

---

## Tema 1: Arquitectura recomendada por Google

Google recomienda la **arquitectura en capas desacopladas**:
1. **Capa de UI (`UI Layer`):** Compuesta por la interfaz declarativa (`PersonajesScreen`, `HomeScreen`) y los contenedores de estado (`PersonajesViewModel`). Muestra los datos y reacciona a eventos del usuario.
2. **Capa de Datos (`Data Layer`):** Contiene el repositorio (`StarWarsRepository`) y fuentes de datos (`StarWarsApiService`). Su función es obtener, guardar y modificar datos sin depender de la UI.
3. **Capa de Dominio (`Domain Layer` - Opcional):** Encapsula lógica de negocio compleja reutilizable (casos de uso). Se justifica en aplicaciones grandes para evitar duplicación entre ViewModels.

**Separación de responsabilidades:** Evita acoplamiento. La UI no debe realizar peticiones HTTP ni transformar datos directamente; la capa de datos desconoce la existencia de la interfaz gráfica.

**Clases del proyecto:** `HomeScreen`, `StarWarsRepository`, `RetrofitClient`.

*Fuentes oficiales:*
- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/architecture/data-layer

---

## Tema 2: MVVM y flujo de datos unidireccional (UDF)

**ViewModel y cambios de configuración:** `PersonajesViewModel` retiene el estado de la pantalla ante rotaciones porque su ciclo de vida está ligado al `ViewModelStoreOwner`, sobrevivendo a la destrucción de la `Activity`.

**Flujo Unidireccional de Datos (UDF):** El estado fluye hacia abajo (ViewModel → Composable) y los eventos fluyen hacia arriba (UI → ViewModel). En Jetpack Compose garantiza que la pantalla sea una función pura del estado emitido, eliminando inconsistencias visuales.

**Inmutabilidad del estado:** Se expone `StateFlow<PersonajesUiState>` de solo lectura desde un `MutableStateFlow` privado. La inmutabilidad garantiza hilos seguros (`thread-safe`), previene modificaciones no autorizadas fuera del ViewModel y activa la recomposición eficiente de Compose únicamente cuando el estado cambia.

**Clases del proyecto:** `PersonajesViewModel`, `DetalleViewModel`, `PeliculasViewModel`.

*Fuentes oficiales:*
- https://developer.android.com/topic/libraries/architecture/viewmodel
- https://developer.android.com/topic/architecture/ui-layer/stateholders

---

## Tema 3: Repository, DTO y Mapper

**Single Source of Truth:** `StarWarsRepository` centraliza el acceso a los datos, aislando a los ViewModels de la procedencia del dato (red HTTP o caché).

**DTO vs. Modelo de Dominio:** 
- **DTO (`PersonajeDto`):** Refleja exactamente la estructura del JSON entregado por la API (cadenas como `"172"`, `"unknown"`, `"1,358"`).
- **Modelo de Dominio (`Personaje`):** Representa datos limpios, tipados y listos para la UI (`id`, `nombre`, `genero`).
- **Separación:** Evita que cambios en la API rompan la interfaz de la aplicación.

**Rol del Mapper (`StarWarsMappers`):** Transforma `PersonajeDto` a `Personaje`, extrayendo el ID desde la URL (`url.trimEnd('/').substringAfterLast('/')`) y reemplazando valores inconsistentes como `"unknown"` o `"n/a"` por textos descriptivos ("Desconocido").

**Clases del proyecto:** `StarWarsRepository`, `PersonajeDto`, `Personaje`, `StarWarsMappers`.

*Fuentes oficiales:*
- https://developer.android.com/topic/architecture/data-layer#repository-pattern
- https://developer.android.com/topic/architecture/data-layer#data-models

---

## Tema 4: Modelado de estados de UI

**Sealed Interface:** Usar `sealed interface PersonajesUiState` limita las variantes posibles en tiempo de compilación, exigiendo una evaluación exhaustiva (`when`) en Compose sin necesidad de bloques `else`.

**Representación de estados:**
- `Loading`: Operación asíncrona en curso (`LoadingView`).
- `Success`: Datos cargados listos para mostrar (`LazyColumn`).
- `Error`: Falla procesada con mensaje claro (`ErrorView`).
- `Empty`: Respuesta exitosa pero sin coincidencias (`EmptyView`).

**Preservación de lista en paginación:** Al fallar la página 2, destruir la lista existente frustraría al usuario. `PersonajesViewModel` captura el error, mantiene los elementos de la página 1 en `Success` y notifica la falla mediante `errorPaginacion`, garantizando la continuidad de uso.

**Clases del proyecto:** `PersonajesUiState`, `DetalleUiState`, `PeliculasUiState`, `EstadosComunes.kt`.

*Fuentes oficiales:*
- https://developer.android.com/topic/architecture/ui-layer/stateholders#ui-state
- https://kotlinlang.org/docs/sealed-classes.html

---

## Tema 5: Coroutines, concurrencia estructurada y peticiones paralelas

**Structured Concurrency:** Garantiza que las corrutinas se ejecuten dentro de un `CoroutineScope` vinculado al ciclo de vida (`viewModelScope`). Si la pantalla se destruye, todas las corrutinas activas se cancelan automáticamente, previniendo fugas de memoria.

**`async`/`await` vs `awaitAll`:** `async` individual suspende secuencialmente si se llama `.await()` inmediatamente. Al usar `filmUrls.map { async { ... } }.awaitAll()` dentro de `coroutineScope`, las peticiones HTTP del planeta y las películas se ejecutan en paralelo, reduciendo la latencia al tiempo del recurso más lento.

**Re-lanzamiento de `CancellationException`:** Si un bloque `catch (e: Exception)` atrapa `CancellationException`, detiene la propagación del mecanismo de cancelación de Kotlin Coroutines. Es obligatorio relanzarla para liberar recursos adecuadamente.

**Clases del proyecto:** `StarWarsRepository` (en `obtenerDetalle`), `DetalleViewModel`.

*Fuentes oficiales:*
- https://kotlinlang.org/docs/coroutines-basics.html#structured-concurrency
- https://kotlinlang.org/docs/exception-handling.html#cancellation-and-exceptions

---

## Tema 6: Manejo de errores en red

**`IOException` vs `HttpException`:**
- **`IOException`:** Ocurre sin conexión a Internet, por tiempo de espera o fallo DNS (error de transporte).
- **`HttpException`:** La red funciona pero el servidor responde con error HTTP (ejemplo: HTTP 404 para `people/17/`).

**`Result<T>` y `safeCall`:** `safeCall` envuelve llamadas en un bloque `try-catch`, captura excepciones, relanza `CancellationException` y devuelve `Result.success(datos)` o `Result.failure(excepcion)`, estandarizando el manejo sin exponer excepciones crudas.

**Prevención de cierres inesperados (crashes):** Se logra no dejando excepciones no controladas. El repositorio retorna `Result<T>` y el ViewModel transforma el fallo en un estado `UiState.Error`, manteniendo la estabilidad de la aplicación.

**Clases del proyecto:** `StarWarsRepository` (`safeCall`), `PersonajesViewModel`, `RetrofitClient`.

*Fuentes oficiales:*
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices#exception-handling
- https://square.github.io/retrofit/
