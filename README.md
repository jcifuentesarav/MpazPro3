# MPAZ PRO 3° — Apoyo Didáctico y Seguimiento del Aprendizaje

Aplicación Android desarrollada en Kotlin y Jetpack Compose para el caso **"MPAZ PRO 3°"** (Escuela Escritora Marcela Paz, Sección 007). Permite gestionar contenidos curriculares por perfil (UTP, Docente y Estudiante), realizar actividades y evaluaciones, generar/validar informes pedagógicos y usar recursos nativos de Android.

---

## Funcionalidades implementadas (Entrega 3)

### 1. Acceso y validación de formularios
- **Login por perfil** (`LoginScreen`): validación campo por campo con íconos (`CheckCircle` / `Error`), mensajes de error claros y control de visibilidad de clave.
- **Validación en formularios**:
  - `DetalleContenidoUtpScreen`: exige observación mínima de 5 caracteres al rechazar un contenido, con íconos de validación.
  - `PlanificacionDocenteScreen`: valida selección de objetivos aprobados y rango de intentos (1 a 10) con íconos y retroalimentación visual.

### 2. Módulos por perfil
- **Jefatura UTP**: listado con filtros por asignatura y estado (`ContenidosUtpScreen`) y aprobación/rechazo con observaciones (`DetalleContenidoUtpScreen`).
- **Docente**:
  - Panel de asignaciones del curso (`PanelDocenteScreen`).
  - Planificación de contenidos aprobados y máximo de intentos (`PlanificacionDocenteScreen`).
  - Resultados del curso (`ResultadosCursoScreen`) con selector del contenido que el docente está revisando, barras de progreso animadas, exportación a CSV y compartir resumen.
  - **Informe pedagógico** (`InformeDocenteScreen`):
    - Genera el informe **para el contenido seleccionado por el docente** (sin usar `"C2"` fijo por defecto).
    - Avisa en pantalla mediante `AvisoBanner` y `Snackbar` cuando el estudiante no tiene respuestas, cuando el informe ya está validado o si el usuario no es docente (sin `println`).
    - **Animaciones** en generación y transición de estado (`Borrador → Validado`) con cambio de color, ícono y escala (`AnimatedContent`, `AnimatedVisibility`, `animateColorAsState`).
- **Estudiante**:
  - Mis actividades asignadas con progreso (`InicioEstudianteScreen`).
  - Material de estudio con **audio de apoyo** (`MaterialScreen`).
  - Desafíos ordenados por dificultad con retroalimentación animada (`DesafiosScreen`).
  - Evaluación final respetando el máximo de intentos (`EvaluacionFinalScreen`).
  - Revisión de respuestas correctas/incorrectas (`RevisionRespuestasScreen`).

### 3. Recursos nativos de Android y permisos
1. **Notificaciones locales (`NotificationCompat` + `NotificationManager`)**: al validar un informe pedagógico, se solicita el permiso en tiempo de ejecución `POST_NOTIFICATIONS` (Android 13+ / API 33+) y se envía una notificación local del sistema (`util/NotificacionHelper.kt`).
2. **Compartir informe y resultados (`Intent.ACTION_SEND`)**: permite compartir el informe pedagógico o los resultados del curso mediante la hoja nativa de Android (`util/CompartirHelper.kt`).
3. **Exportar resultados (`ActivityResultContracts.CreateDocument`)**: guarda los resultados del curso en formato `.csv` en el almacenamiento elegido por el usuario.
4. **Audio de apoyo (`TextToSpeech`)**: lectura en voz alta del material didáctico en español con botón de reproducir/detener (`util/AudioApoyoHelper.kt`).

---

## Usuarios de prueba (datos ficticios en `MockData.kt`)

| Perfil | Usuario | Clave |
|---|---|---|
| Jefatura UTP | `utp@mpazpro3.cl` | `utp123` |
| Docente 3° básico A | `docente.3basicoA@mpazpro3.cl` | `docente123` |
| Estudiante | `est001` | `1234` |

*(Se mantiene temporalmente el acceso rápido "Modo desarrollo" en `LoginScreen` para facilitar pruebas durante la revisión.)*

---

## Estructura del proyecto (`app/src/main/java/com/mpazpro3/app/`)

| Carpeta | Contenido |
|---|---|
| `model/` | Entidades del dominio (`Contenido`, `RecursoDidactico`, `Actividad`, `Asignacion`, `Estudiante`, `SeguimientoAvance`, `InformeDocente`, `Usuario`, `Perfil`). |
| `data/` | `MockData.kt` con datos ficticios de prueba y `data/local/PersistenciaPendiente.kt`. |
| `viewmodel/` | `MpazProViewModel.kt` (lógica de negocio, `StateFlow`, avisos de interfaz `AvisoUi`). |
| `navigation/` | `AppNavigation.kt` (rutas y flujo por perfil). |
| `ui/components/` | `BarraSuperior`, `SelectorDesplegable`, `AvisoBanner`. |
| `ui/screen/` | Pantallas de Login, UTP, Docente y Estudiante. |
| `util/` | `NotificacionHelper`, `CompartirHelper`, `AudioApoyoHelper`. |

---

## Cómo ejecutar el proyecto

1. Clonar el repositorio y abrir la carpeta raíz (`MpazPro3`) en Android Studio.
2. Esperar que finalice Gradle Sync.
3. Ejecutar la configuración **app** en un emulador o dispositivo Android (minSdk 24, targetSdk 35).

---

## Pendiente para la próxima entrega (Semana 9 / Entrega final)

- Implementar la persistencia local con **Room** (`@Entity`, `@Dao`, `@Database`) y **DataStore** siguiendo la guía en `data/local/PersistenciaPendiente.kt`, para conservar el progreso e informes entre sesiones.
- Retirar el bloque de "Modo desarrollo" de `LoginScreen.kt` antes de la entrega final.
