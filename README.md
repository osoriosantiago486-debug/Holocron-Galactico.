# Holocrón Galáctico 🌌

**Holocrón Galáctico** es una aplicación nativa de Android desarrollada en **Kotlin** con **Jetpack Compose** que consume la API REST pública de Star Wars ([SWAPI](https://swapi.dev/api/)) para explorar personajes, expedientes detallados y el catálogo cinematográfico de la saga.

---

## 🛠️ Tecnologías Utilizadas

- **Lenguaje:** Kotlin 2.2.10
- **UI:** Jetpack Compose (BOM 2026.02.01) + Material Design 3
- **Arquitectura:** MVVM (Model-View-ViewModel) + Clean Architecture
- **Inyección de Dependencias:** Manual mediante `AppContainer` y `Application`
- **Red HTTP:** Retrofit 2.11.0 + Gson 2.11.0
- **Concurrencia:** Kotlin Coroutines 1.7.3 (`coroutineScope`, `async`, `awaitAll`)
- **Navegación:** Navigation Compose 2.7.7

---

## 🏛️ Arquitectura y Estructura de Paquetes

```text
com.santiagoosorio.holocron/
├── MainActivity.kt               # Punto de entrada de la actividad principal
├── HolocronApp.kt                # Clase Application que inicializa AppContainer
├── di/
│   └── AppContainer.kt           # Contenedor de inyección de dependencias manual
├── data/
│   ├── remote/
│   │   ├── RetrofitClient.kt     # Instancia Singleton de Retrofit y Gson
│   │   ├── StarWarsApiService.kt # Interfaz con las declaraciones de endpoints
│   │   └── dto/                  # Data Transfer Objects (PageDto, PersonajeDto, PlanetaDto, PeliculaDto)
│   ├── mapper/
│   │   └── StarWarsMappers.kt    # Funciones de transformación y limpieza de datos
│   ├── model/                    # Modelos de dominio (Personaje, DetallePersonaje, Pelicula, PersonajePage)
│   └── repository/
│       └── StarWarsRepository.kt # Fuente única de verdad y manejo seguro con safeCall
└── ui/
    ├── navigation/
    │   └── HolocronNavHost.kt    # Grafo de navegación centralizado
    ├── home/                     # Pantalla de inicio
    ├── personajes/               # Listado de personajes, ViewModel y UiState
    ├── detalle/                  # Expediente del personaje, ViewModel y UiState
    ├── peliculas/                # Catálogo de películas, ViewModel y UiState
    ├── components/               # Componentes reutilizables (LoadingView, ErrorView, EmptyView)
    └── theme/                    # Colores y tema oscuro de Star Wars
```

---

## 📱 Funcionamiento de las Cuatro Pantallas

1. **HomeScreen (`home`):**
   - Pantalla principal de bienvenida al Holocrón Galáctico.
   - Presenta accesos directos mediante botones hacia las secciones de **Personajes** y **Películas**.

2. **PersonajesScreen (`personajes`):**
   - Listado paginado de personajes mostrando nombre y género.
   - Paginación por bloques mediante el botón **"Cargar más"** (deshabilitado cuando `next == null`).
   - Barra de búsqueda interactiva con botón **"Buscar"**.
   - Manejo completo de estados visuales: `Loading`, `Success`, `Error` (con botón Reintentar) y `Empty` (cuando no hay coincidencias).

3. **DetalleScreen (`detalle/{id}`):**
   - Expediente del personaje mostrando: altura (cm), peso (kg), año de nacimiento, género, planeta natal y títulos de películas asociadas.
   - Ejecución paralela eficiente: obtiene el planeta natal y las películas de forma simultánea con `coroutineScope` y `awaitAll()`.
   - Prevención de peticiones duplicadas ante rotaciones de pantalla mediante `DetalleViewModel`.

4. **PeliculasScreen (`peliculas`):**
   - Muestra el número de episodio, título, director y fecha de estreno.
   - Ordenadas estrictamente por episodio del **Episodio 1 al 6**.

---

## 📸 Capturas de Pantalla

Las capturas de pantalla de la aplicación se encuentran en la carpeta `screenshots/`:

| HomeScreen | PersonajesScreen | DetalleScreen | PeliculasScreen |
| :---: | :---: | :---: | :---: |
| ![HomeScreen](screenshots/home.png) | ![PersonajesScreen](screenshots/personajes.png) | ![DetalleScreen](screenshots/detalle.png) | ![PeliculasScreen](screenshots/peliculas.png) |

---

## 🔌 Contrato de la API

URL Base: `https://swapi.dev/api/`

### 1. Mapeo de Campos de Personajes

| Campo JSON (`PersonajeDto`) | Tipo JSON | Campo Dominio (`Personaje` / `DetallePersonaje`) | Tipo Dominio | Transformación / Limpieza |
| :--- | :--- | :--- | :--- | :--- |
| `name` | String | `nombre` | String | Reemplaza nulos o vacíos por `"Sin nombre"` |
| `height` | String | `altura` | String | Agrega sufijo `"cm"` o convierte `"unknown"` a `"Desconocida"` |
| `mass` | String | `peso` | String | Agrega sufijo `"kg"` (soporta comas ej. `"1,358"`) o `"Desconocido"` |
| `birth_year` | String | `anioNacimiento` | String | Convierte `"unknown"` / `"n/a"` a `"Desconocido"` |
| `gender` | String | `genero` | String | Convierte `"unknown"` / `"n/a"` a `"Desconocido"` |
| `homeworld` | String (URL) | `planetaNatal` | String | Extrae ID de URL y realiza petición a `planets/{id}/` |
| `films` | List<String> | `titulosPeliculas` | List<String> | Extrae IDs y consulta títulos concurrentemente |
| `url` | String (URL) | `id` | String | Extrae el identificador numérico de la URL |

### 2. Comportamiento Observado de Endpoints y Respuestas

- **Respuesta de `people/?page=9` y significado de `next`:**
  - SWAPI contiene un total de 82 personajes. La página 9 retorna los últimos 2 personajes (`count: 82`, `previous: "https://swapi.dev/api/people/?page=8"`).
  - El campo `next` retorna `null`. Esto indica que se ha alcanzado el **final de la paginación** y no existen más páginas disponibles. El botón "Cargar más" se oculta en la UI.

- **Código HTTP de `people/17/`:**
  - La petición a `GET https://swapi.dev/api/people/17/` responde con un código de estado **HTTP 404 NOT FOUND**.
  - La aplicación intercepta el `HttpException` mediante `safeCall()` y muestra un mensaje de error amigable en `DetalleScreen` sin colapsar la aplicación.

- **Identificadores No Consecutivos:**
  - Los JSON de SWAPI no contienen un atributo clave `id`. El identificador debe extraerse dinámicamente de la propiedad `url` (ejemplo: `https://swapi.dev/api/people/1/` → `"1"`). Existen saltos en la numeración (como la ausencia del ID 17), por lo que la aplicación consulta directamente por ID extraído.

- **Orden de las Películas:**
  - La API de SWAPI retorna el endpoint `GET /films/` ordenado por fecha de lanzamiento original.
  - La aplicación filtra y ordena la lista internamente mediante `.sortedBy { it.episodio }`, presentando el catálogo en **orden cronológico por episodio (del Episodio 1 al 6)**.
