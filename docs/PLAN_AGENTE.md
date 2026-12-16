# PLAN PARA EL AGENTE (Claude Code) — App "Puntual"

> **Para el humano:** guarda este archivo en tu repo como `docs/PLAN_AGENTE.md`. El agente lo leerá antes de cada fase.
> **Para el agente:** este documento es tu fuente de verdad. Léelo completo antes de escribir una sola línea de código.

---

## 0. Cómo trabajar (reglas obligatorias para el agente)

### 0.1 Quién es el usuario
- Persona **principiante** en Android Studio, Kotlin, Git y Claude Code. Trabaja en **Windows**.
- Cuando algo falle o necesites que haga algo manual, explícalo en **español sencillo**, con pasos numerados ("haz clic en…", "escribe…", "deberías ver…"). Nada de jerga sin explicar.
- La **persona que usará la app** es de edad avanzada y a veces batalla con la tecnología → la sencillez y la legibilidad mandan sobre cualquier otra consideración (ver sección 3).

### 0.2 Reglas de ejecución
1. **Ejecuta solo las fases que el usuario te pida** en su mensaje. Al terminar, **detente** y entrega el resumen (sección 0.5). No adelantes la siguiente fase.
2. **No inventes versiones ni APIs.** Las librerías de Android cambian rápido. Antes de añadir una dependencia o usar una API que no recuerdes con certeza, consulta la documentación oficial (`developer.android.com`, `kotlinlang.org`) o `maven.google.com`. Usa **la última versión estable** compatible con el proyecto creado por Android Studio.
3. **Compila después de cada bloque significativo** de cambios. Nunca entregues código sin haber ejecutado los comandos de verificación de la fase (sección 0.4).
4. **No agregues** servicios de pago, nube, Firebase, anuncios, analíticas, ni llamadas de red. La app es **100 % local y offline**. **No declares el permiso `INTERNET`.**
5. **No agregues librerías fuera de la lista** de la sección 2.3 sin justificarlo brevemente y sin que sea gratuita y estándar.
6. **Todos los textos visibles** van en `res/values/strings.xml` (español). Cero textos escritos directamente en el código de la UI.
7. **Idioma del código:** identificadores en inglés (`Appointment`, `ReminderScheduler`), **comentarios/KDoc breves en español** (el usuario está aprendiendo), mensajes de commit en español.
8. **Mantén el alcance pequeño:** no refactorices ni "mejores" cosas fuera de la fase. Si ves algo importante fuera de alcance, menciónalo en el resumen.
9. Si una decisión es ambigua y afecta mucho el resultado, **pregunta**; si es menor, elige la opción más simple y anótala en el resumen.
10. **Windows:** usa `.\gradlew.bat` en PowerShell (en Git Bash sirve `./gradlew`). Si Gradle dice que falta `JAVA_HOME`, usa el JDK incluido en Android Studio: `C:\Program Files\Android\Android Studio\jbr` (ver si existe) y dile al usuario cómo configurarlo.
11. **Nunca** subas a git: `local.properties`, carpetas `build/`, `.gradle/`, llaves (`*.jks`, `*.keystore`), ni secretos.

### 0.3 Reglas de Git (flujo con ramas y Pull Requests)
- **Nunca hagas commit ni push directo a `main`.** (El único commit directo a `main` es el inicial, ya hecho por el usuario.)
- Al empezar: `git checkout main`, `git pull`, y crea la rama de la fase: `feature/fase-N-nombre-corto` (si te piden varias fases juntas: `feature/fases-1-2-base-y-datos`).
- Commits **pequeños y frecuentes**, con mensajes claros en español (ej. `Agrega entidad Appointment y DAO con Room`). Un commit por unidad lógica, no uno gigante al final.
- Al terminar: `git push -u origin <rama>`. **No abras el Pull Request tú**; en su lugar entrega al usuario un **título y descripción sugeridos** para pegar en GitHub.
- Antes de cada commit revisa `git status` para no incluir archivos que no corresponden.

### 0.4 Verificación estándar (antes de dar por terminada una fase)
Ejecuta y reporta el resultado (✅/❌) de:
```
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```
A partir de la **Fase 6** añade también `.\gradlew.bat lintDebug`. Si algo falla, **corrígelo**; no entregues con errores. Si un test es imposible de hacer pasar por una razón legítima, explícalo con claridad (no lo borres ni lo desactives en silencio).

### 0.5 Formato del resumen final de cada ejecución
1. Qué hiciste (lista corta).
2. Resultado de la verificación (comandos y ✅/❌).
3. **Cómo probarlo el usuario** (pasos concretos en Android Studio / teléfono).
4. Decisiones que tomaste o dudas pendientes.
5. Rama creada + **título y descripción sugeridos para el Pull Request**.
6. Marca la fase como completada en `docs/PROGRESO.md`.

### 0.6 Archivo `CLAUDE.md`
En la **Fase 1** crea `CLAUDE.md` en la raíz con un resumen **corto** (≤ 60 líneas) de: qué es la app, el stack, la estructura de paquetes, las reglas de la sección 0 y 3, y los comandos de verificación. Sirve para que futuras sesiones recuerden el contexto sin releer todo.

---

## 1. Resumen de la app

**Nombre:** **Puntual** (agenda de citas de trabajo con recordatorios confiables).
**Idea:** una agenda **muy simple** para una sola persona. Registra citas con cliente(s), fecha, hora, situación y comentarios, y **avisa con notificaciones** 24 h, 12 h, 3 h, 1 h y 10 min antes.

**Package / applicationId:** `com.puntual.agenda` (ya definido al crear el proyecto en Android Studio; no lo cambies).
**minSdk 29 (Android 10)**, `targetSdk`/`compileSdk` = los que traiga la plantilla estable más reciente. Si el usuario avisa que el teléfono de destino es más antiguo, se baja `minSdk` (mínimo 26) sin romper nada.

### 1.1 Funcionalidades (alcance completo)
| # | Funcionalidad | Detalle |
|---|---|---|
| F1 | **Crear cita** | Campos: **fecha**, **hora**, **cliente(s)** (texto libre; varios nombres separados por coma o "y"), **situación** (texto corto, ej. "Esperando documentos"), **comentarios** (texto largo opcional). |
| F2 | **Ver citas actuales** | Lista "Citas" (pendientes), ordenada por fecha, agrupada por día (Hoy / Mañana / fecha). Las pendientes con fecha ya pasada aparecen arriba como **"Vencidas"** en color de alerta. |
| F3 | **Ver detalle** | Pantalla con todos los datos, los avisos programados y botones grandes de acción. |
| F4 | **Modificar** | Editar cualquier campo; los avisos se reprograman solos. |
| F5 | **Posponer** | Opciones rápidas: "Mañana, misma hora", "En una semana", "Elegir otra fecha y hora". Incrementa `postponedCount`. Avisos se reprograman. |
| F6 | **Marcar como hecha** | Pasa a la pestaña "Hechas" y **cancela sus avisos**. Se puede "Volver a pendiente". |
| F7 | **Eliminar** | Con diálogo de confirmación en lenguaje claro. Cancela sus avisos. |
| F8 | **Notificaciones** | 24 h, 12 h, 3 h, 1 h y 10 min antes (solo las que aún estén en el futuro). Sobreviven a reinicio del teléfono, cierre de la app y modo ahorro de batería (ver Fase 5). |
| F9 | **Ajustes y ayuda** | Estado de permisos (notificaciones, alarmas exactas, batería) con botones para arreglarlos, y botón "Probar notificación". |

### 1.2 Fuera de alcance (NO hacer)
Backend, base de datos en la nube, inicio de sesión, Swagger, APIs de terceros, Firebase, colas, multi-idioma (solo español, pero con `strings.xml`), widgets, calendarios externos, recurrencia de citas, múltiples usuarios.

---

## 2. Arquitectura y stack

### 2.1 Screaming Architecture
La estructura **grita lo que hace la app** (citas, recordatorios, ajustes), no el framework. Dentro de cada funcionalidad, capas explícitas:

```
com.puntual.agenda
├── PuntualApp.kt              // Application: crea el AppContainer
├── MainActivity.kt            // Única Activity; aloja la navegación Compose
│
├── appointments/              // FUNCIONALIDAD: citas
│   ├── entity/                // Entities: Appointment (@Entity de Room), AppointmentStatus
│   ├── repository/            // Repositories: AppointmentRepository (interfaz),
│   │   └── local/             //   RoomAppointmentRepository, AppointmentDao
│   ├── service/               // Services: AppointmentService (reglas de negocio),
│   │                          //   AppointmentValidator, AppointmentReminderSource (adaptador)
│   ├── controller/            // Controllers = ViewModels: AppointmentListViewModel,
│   │                          //   AppointmentFormViewModel, AppointmentDetailViewModel
│   └── ui/                    // Vistas/UI (Compose): pantallas y componentes
│
├── reminders/                 // FUNCIONALIDAD: recordatorios/notificaciones
│   ├── entity/                // ReminderOffset, PlannedReminder, ReminderTarget
│   ├── service/               // ReminderPlanner (lógica pura), ReminderScheduler (interfaz),
│   │                          //   AlarmReminderScheduler (AlarmManager), ReminderNotifier,
│   │                          //   ReminderAppointmentSource (interfaz)
│   └── receiver/              // ReminderReceiver, BootReceiver (BroadcastReceivers)
│
├── settings/                  // FUNCIONALIDAD: ajustes y diagnóstico de permisos
│   ├── service/               // PermissionsStatusService
│   ├── controller/            // SettingsViewModel
│   └── ui/                    // SettingsScreen
│
└── core/                      // Compartido y sin lógica de negocio
    ├── database/              // AppDatabase (Room)
    ├── di/                    // AppContainer (inyección manual de dependencias)
    ├── navigation/            // Rutas y NavHost
    ├── ui/theme/              // Tema accesible (colores, tipografía)
    ├── ui/components/         // Componentes reutilizables (botones grandes, diálogos…)
    └── util/                  // Formateo de fechas/horas, constantes
```

### 2.2 Regla de dependencias (¡estricta!)
```
ui  →  controller (ViewModel)  →  service  →  repository  →  database/DAO
                         \__________ entity (usada por todas las capas) __________/
```
- `ui` **nunca** habla con repositorios ni DAOs; solo con ViewModels.
- Los ViewModels **nunca** usan `Context` ni APIs de Android de sistema (AlarmManager, NotificationManager…).
- Un `service` no importa nada de `ui` ni `controller`.
- **Inversión de dependencias entre funcionalidades:** `appointments` usa la **interfaz** `ReminderScheduler` (definida en `reminders/service`). `reminders` **no importa nada de `appointments`**: para leer citas define su propia interfaz `ReminderAppointmentSource` (con `ReminderTarget(id, clients, startAtMillis, situation)`), que implementa `appointments/service/AppointmentReminderSource` y se conecta en `AppContainer`.
- Los `BroadcastReceiver` obtienen sus dependencias de `(applicationContext as PuntualApp).container`.

### 2.3 Stack (todo gratuito y estándar)
| Necesidad | Tecnología |
|---|---|
| Lenguaje / UI | Kotlin + Jetpack Compose + Material 3 |
| Navegación | Navigation Compose |
| Estado | ViewModel + `StateFlow` + `collectAsStateWithLifecycle` |
| Persistencia | **Room** (SQLite local) con **KSP** como procesador |
| Asincronía | Kotlin Coroutines / Flow |
| Inyección | **Manual** (`AppContainer` + `viewModelFactory { initializer { … } }`). **No usar Hilt/Dagger/Koin** (menos piezas = menos errores). |
| Avisos | `AlarmManager` (exactos) + `NotificationManagerCompat` |
| Pruebas | JUnit4 + `kotlinx-coroutines-test` (+ fakes escritos a mano; **sin** Mockito/MockK) |
| CI | GitHub Actions |
| Iconos | Solo los incluidos en `material-icons-core` (no añadir `material-icons-extended`) |

Gestiona versiones con el **version catalog** (`gradle/libs.versions.toml`) que ya trae la plantilla.
> Nota de compatibilidad: KSP, Room, Kotlin y el plugin de Android deben ser compatibles entre sí. Consulta las notas oficiales de Room/KSP vigentes. Si aparece un conflicto, resuélvelo con la combinación oficialmente soportada y **documéntalo** en el resumen; no degrades versiones a ciegas.

---

## 3. Requisitos de UX (persona mayor) — aplican a TODAS las pantallas

1. **Texto grande:** cuerpo ≥ **18 sp**, títulos ≥ 24 sp, hora de la cita ≥ 28 sp en negrita. Usar siempre `sp` (respeta el tamaño de fuente del sistema). Probar que no se rompa con fuente al 130 %.
2. **Botones grandes:** alto ≥ **56 dp**, área táctil ≥ 48 dp, separación ≥ 12 dp entre botones.
3. **Texto + icono** siempre en acciones importantes. Nunca solo un icono sin etiqueta.
4. **Alto contraste:** relación ≥ 4.5:1 (ideal 7:1). **Sin colores dinámicos** del sistema (Material You): usar paleta propia fija. No transmitir información solo con color (la "Vencida" lleva el texto "Vencida").
5. **Cero gestos ocultos:** nada de "deslizar para borrar" ni pulsaciones largas obligatorias. Todo con botones visibles.
6. **Pocas decisiones por pantalla.** Una acción principal por pantalla, destacada.
7. **Lenguaje cotidiano, frases cortas.** Ej.: "¿Eliminar esta cita? Ya no podrá recuperarla." con botones "Sí, eliminar" / "No, conservar".
8. **Confirmación** en acciones destructivas (eliminar). Para marcar como hecha y posponer, mensaje breve de confirmación (Snackbar) con acción "Deshacer" cuando sea sencillo.
9. **Mensajes de error junto al campo**, claros y amables ("Escribe el nombre del cliente"). Nunca códigos ni excepciones.
10. **Estados vacíos amigables:** "Aún no tienes citas. Toca «Nueva cita» para empezar."
11. Fechas en español: "martes 16 de diciembre" y horas en el formato del teléfono (12/24 h según ajuste del sistema).
12. Etiquetas de accesibilidad (`contentDescription`/`semantics`) en elementos interactivos para TalkBack.
13. Orientación: vertical; que no se pierda lo escrito en un formulario al rotar o al abrir el selector de fecha (usar estado en ViewModel / `rememberSaveable`).

**Paleta sugerida (ajustable si se verifica el contraste):** primario azul profundo `#1F4E79`, sobre-primario blanco, fondo `#FFFFFF`/`#F7F9FC`, texto `#1B1B1F`, alerta/vencida rojo oscuro `#B3261E`, éxito verde oscuro `#1B6B3A`.

---

## 4. Modelo de datos

### 4.1 `Appointment` (Entity de Room, tabla `appointments`)
| Campo | Tipo | Notas |
|---|---|---|
| `id` | `Int` PK autoGenerate | Se usa para calcular request codes de alarmas |
| `clients` | `String` | Obligatorio, no vacío |
| `startAtMillis` | `Long` | Instante absoluto (epoch ms UTC). Mostrar con `ZoneId.systemDefault()` |
| `situation` | `String` | Opcional (por defecto `""`) |
| `comments` | `String` | Opcional (por defecto `""`) |
| `status` | `AppointmentStatus` (`PENDING`, `DONE`) | Room guarda el enum por nombre |
| `postponedCount` | `Int` | Por defecto 0 |
| `createdAtMillis`, `updatedAtMillis` | `Long` | |
| `completedAtMillis` | `Long?` | Solo si `DONE` |

`AppDatabase`: versión 1, `exportSchema = true` (carpeta `app/schemas`, que **sí** se sube a git). Si en el futuro cambia el esquema, usar migraciones (no `fallbackToDestructiveMigration`, para no borrar citas del usuario).

### 4.2 Recordatorios (en `reminders/entity`)
```kotlin
enum class ReminderOffset(val minutesBefore: Long, val index: Int) {
    HOURS_24(24 * 60, 0),
    HOURS_12(12 * 60, 1),
    HOURS_3(3 * 60, 2),
    HOURS_1(60, 3),
    MINUTES_10(10, 4),
}
```
- `PlannedReminder(offset, triggerAtMillis)`.
- **Request code** de cada alarma = `appointmentId * 10 + offset.index` (único y reproducible; permite cancelar sin guardar nada extra).
- `ReminderPlanner.plan(startAtMillis, nowMillis): List<PlannedReminder>` es una **función pura** que devuelve solo los avisos cuyo `triggerAtMillis > nowMillis`.

---

## 5. Fases

> Cada fase indica: **Objetivo → Tareas → Criterios de aceptación → Rama sugerida**. El usuario te dirá qué fases ejecutar. Al terminar cada una, actualiza `docs/PROGRESO.md` (checklist simple de fases).

---

### FASE 1 — Base del proyecto y arquitectura
**Rama:** `feature/fase-1-base`
**Punto de partida:** el usuario ya creó el proyecto con la plantilla "Empty Activity" (Compose) de Android Studio, `com.puntual.agenda`, minSdk 29, Kotlin DSL, y lo subió a `main`.

**Tareas**
1. **Verifica el entorno:** `git status`, `.\gradlew.bat assembleDebug` sobre el proyecto tal cual. Si falla por JDK/SDK, guía al usuario (regla 0.2.10). Revisa que `.gitignore` excluya `local.properties`, `build/`, `.gradle/`, `*.jks`, `*.keystore`.
2. Crea `CLAUDE.md` (sección 0.6) y `docs/PROGRESO.md`.
3. **Dependencias** (version catalog): Room (runtime, ktx, compiler vía KSP), plugin KSP, Navigation Compose, `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`, `kotlinx-coroutines-test` (test). Configura la ubicación del esquema de Room (`app/schemas`).
4. **Nombre y recursos:** `app_name` = "Puntual". Crea `strings.xml` organizado por secciones con comentarios.
5. **Estructura de paquetes** exactamente como la sección 2.1 (puedes dejar archivos con solo la declaración/placeholder donde aún no haya lógica, pero cada carpeta debe existir con contenido real o un archivo mínimo útil; **no** dejes carpetas vacías ni `.gitkeep` innecesarios si ya tienen código).
6. **Tema accesible** (`core/ui/theme`): paleta de la sección 3, tipografía grande, **sin** dynamic color. Soporta modo oscuro con paleta propia de buen contraste, o fuerza tema claro (elige lo más simple y documenta).
7. **Componentes base** (`core/ui/components`): `BigButton` (principal/secundario/peligro, alto ≥ 56 dp, icono+texto), `SectionHeader`, `EmptyState`, `ConfirmDialog`.
8. **`PuntualApp` + `AppContainer`:** esqueleto de inyección manual (por ahora vacío o con lo mínimo) y registro en el `AndroidManifest`.
9. **Navegación** (`core/navigation`): `NavHost` con rutas: `citas`, `hechas`, `ajustes`, `cita/nueva`, `cita/{id}`, `cita/{id}/editar`. Barra inferior con 3 pestañas **con texto grande**: "Citas", "Hechas", "Ajustes". Pantallas **placeholder** con su título.
10. Elimina el código de ejemplo de la plantilla (`Greeting`, etc.) y los tests de ejemplo que ya no apliquen.

### FASE 2 — Capa de datos (Entity + DAO + Repository)
**Rama:** `feature/fase-2-datos` (o la combinada que indique el usuario)

**Tareas**
1. `AppointmentStatus`, `Appointment` (sección 4.1).
2. `AppointmentDao` (`appointments/repository/local`): `observePending(): Flow<List<Appointment>>` (orden por `startAtMillis` ASC), `observeDone()` (orden por `completedAtMillis` DESC), `observeById(id): Flow<Appointment?>`, `getById(id)`, `getPendingList()` (suspend, para reprogramar), `insert` (devuelve `Long`), `update`, `deleteById`.
3. `AppDatabase` (`core/database`) y construcción en `AppContainer` (una sola instancia).
4. `AppointmentRepository` (interfaz, en `appointments/repository`) + `RoomAppointmentRepository`. Sin lógica de negocio aquí, solo acceso a datos.
5. Un `FakeAppointmentRepository` en `src/test` (en memoria) para las pruebas de fases siguientes.

**Criterios de aceptación**
- Compila y `assembleDebug` ✅. Esquema `app/schemas/.../1.json` generado y versionado.
- Prueba unitaria del fake o de utilidades puras si aplica (no hace falta emulador).
- Los DAOs **no** se exponen fuera de `repository/local` salvo a través del repositorio.
> (Prueba de DAO con Room en dispositivo = opcional; no requerida.)

---

### FASE 3 — Servicios de negocio y planificador de recordatorios
**Rama:** `feature/fase-3-servicios`

**Tareas**
1. **`reminders/entity`:** `ReminderOffset`, `PlannedReminder`, `ReminderTarget`.
2. **`ReminderPlanner`** (lógica pura, sin Android): `plan(startAtMillis, nowMillis)` → lista ordenada solo de avisos futuros.
3. **Interfaces** en `reminders/service`: `ReminderScheduler { schedule(target: ReminderTarget); cancel(appointmentId: Int); rescheduleAll(targets: List<ReminderTarget>) }` y `ReminderAppointmentSource { suspend fun findById(id: Int): ReminderTarget?; suspend fun allPending(): List<ReminderTarget> }`.
   - Por ahora usa un `NoOpReminderScheduler` real (no hace nada) conectado en `AppContainer`; la implementación con `AlarmManager` llega en la Fase 5.
4. **`AppointmentValidator`:** `clients` no vacío (tras `trim`), fecha/hora presente; **no permitir fecha/hora pasada** al crear o al cambiar la fecha. Devuelve errores **por campo** (sin excepciones).
5. **`AppointmentService`** (`appointments/service`), con un reloj inyectable (`Clock`/`() -> Long`) para poder probar:
   - `create(input)`, `update(id, input)`, `markDone(id)`, `reopen(id)`, `postpone(id, newStartAtMillis)` (incrementa `postponedCount`), `delete(id)`, y flujos `observePending()`, `observeDone()`, `observe(id)`.
   - **Regla:** cada cambio que afecte a la fecha/estado **reprograma o cancela** avisos vía `ReminderScheduler` (`create/update/postpone/reopen` → programar; `markDone/delete` → cancelar).
   - `rescheduleAllReminders()` → vuelve a programar todas las pendientes.
6. `AppointmentReminderSource` (adaptador) que implementa `ReminderAppointmentSource` usando el repositorio.

**Pruebas unitarias obligatorias (JUnit, sin emulador):**
- `ReminderPlanner`: cita en 30 h → 5 avisos; en 5 h → 3 (3 h, 1 h, 10 min); en 2 h → 2; en 30 min → 1; en 5 min → 0; **exactamente** en el borde (`trigger == now`) → no se incluye; orden ascendente por hora.
- `AppointmentValidator`: cliente vacío o solo espacios, fecha pasada, caso válido.
- `AppointmentService` con `FakeAppointmentRepository` y un `FakeReminderScheduler`: crear programa; editar reprograma; posponer cambia fecha, suma contador y reprograma; marcar hecha cancela; eliminar cancela; reabrir reprograma.

**Criterios de aceptación:** todos los tests ✅; la capa `service` no importa nada de `android.*` salvo lo estrictamente inevitable (idealmente nada).

---

### FASE 4 — Pantallas (UI) y controladores (ViewModels)
**Rama:** `feature/fase-4-pantallas`

**Tareas**
1. **ViewModels** (`appointments/controller`) creados con `viewModelFactory { initializer { … } }` tomando dependencias de `AppContainer`:
   - `AppointmentListViewModel`: `uiState` con vencidas / hoy / mañana / resto agrupadas por día (función pura `groupByDay` **con test**), y lista de hechas.
   - `AppointmentFormViewModel`: crea/edita; campos, errores por campo, fecha/hora seleccionadas; carga si recibe `id`.
   - `AppointmentDetailViewModel`: observa la cita; acciones hecha / reabrir / posponer / eliminar; calcula la lista de **avisos** usando `ReminderPlanner` (muestra cuáles están programados y cuáles ya pasaron).
2. **Pantalla "Citas"** (inicio): encabezado "Vencidas" (si hay), luego por día. Tarjeta grande por cita: **hora** (grande y en negrita), **cliente(s)**, **situación** como etiqueta, y "Vencida" si aplica. Botón flotante **extendido "Nueva cita"** (texto + icono). Estado vacío amigable.
3. **Pantalla "Hechas":** lista de citas hechas (más recientes primero) con la opción de abrirlas y "Volver a pendiente".
4. **Formulario Nueva/Editar cita:** campos en este orden: Cliente(s) → Fecha → Hora → Situación → Comentarios → botón grande **"Guardar cita"**. Fecha y hora con **selectores de Material 3** (`DatePicker`, `TimePicker` dentro de diálogo; hora respeta formato 12/24 h del sistema), mostrando el valor elegido como texto grande ("Fecha: martes 16 de diciembre"). Valores por defecto al crear: mañana a las 9:00. Errores junto al campo. Al guardar con éxito vuelve a la lista con mensaje "Cita guardada".
5. **Detalle de cita:** datos completos; sección **"Avisos"** (ej. "✔ 1 hora antes — 3:30 p. m." / "Ya pasó: 3 horas antes"); botones grandes: **"Marcar como hecha"** (principal), **"Posponer"**, **"Editar"**, **"Eliminar"** (peligro, con confirmación).
6. **Posponer:** diálogo con 3 opciones grandes: "Mañana, a la misma hora", "En una semana, a la misma hora", "Elegir otra fecha y hora" (abre los selectores).
7. Navegación completa entre pantallas; el botón/gesto Atrás funciona de forma natural; la lista **se actualiza sola** (Flow).
8. Previews de Compose (`@Preview`) para las pantallas principales (útil para el usuario).

**Criterios de aceptación**
- Flujo manual completo funciona en teléfono: crear → ver en lista → abrir detalle → editar → posponer → marcar hecha → ver en "Hechas" → reabrir → eliminar.
- Cumple la sección 3 (texto grande, botones ≥ 56 dp, sin gestos ocultos).
- Tests ✅ (incluye `groupByDay`). `assembleDebug` ✅.
- Los datos persisten al cerrar y volver a abrir la app.

---

### FASE 5 — Notificaciones (la parte más importante)
**Rama:** `feature/fase-5-notificaciones`

**Tareas**
1. **Manifiesto** — permisos exactos:
   ```xml
   <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
   <uses-permission android:name="android.permission.USE_EXACT_ALARM" />
   <uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" android:maxSdkVersion="32" />
   <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
   ```
   (`USE_EXACT_ALARM` aplica en Android 13+ y se concede sola a apps de calendario/agenda; `SCHEDULE_EXACT_ALARM` cubre Android 12–12L. **No** declarar `INTERNET`.) Verifica en la documentación vigente que esta combinación sigue siendo la correcta; si cambió, ajusta y avísalo.
2. **Canal de notificación** `appointment_reminders` ("Recordatorios de citas"), importancia **alta**, con sonido y vibración, creado al iniciar `PuntualApp`.
3. **`AlarmReminderScheduler`** (implementa `ReminderScheduler`, usa `AlarmManager`):
   - Para cada `PlannedReminder` (de `ReminderPlanner`): `PendingIntent.getBroadcast` con **request code = `id*10 + offset.index`**, `FLAG_IMMUTABLE or FLAG_UPDATE_CURRENT`, extras `appointmentId` y `offsetIndex`.
   - Programar con `setExactAndAllowWhileIdle`. Si en Android 12+ `canScheduleExactAlarms()` es `false`, usar `setAndAllowWhileIdle` como respaldo (avisos aproximados) y que `PermissionsStatusService` lo reporte.
   - `cancel(id)`: cancela los 5 request codes de esa cita (exista o no la alarma).
   - `schedule` primero hace `cancel` (idempotente); `rescheduleAll` recorre todas las pendientes.
4. **`ReminderReceiver`** (no exportado): con `goAsync()` + corrutina, busca la cita vía `ReminderAppointmentSource`; **si no existe o ya no está pendiente, no muestra nada**; si sí, delega en `ReminderNotifier`.
5. **`ReminderNotifier`:** notificación con título tipo **"Cita en 3 horas"** / **"Cita en 10 minutos"** / **"Cita en 24 horas"**, texto grande (`BigTextStyle`): cliente(s), hora de la cita ("hoy 4:30 p. m.") y situación. `setCategory(CATEGORY_REMINDER)`, prioridad alta, `setAutoCancel(true)`. **Al tocarla abre la pantalla de detalle** de esa cita (`PendingIntent.getActivity` con `FLAG_IMMUTABLE`, `MainActivity` en `singleTop`, manejar `onNewIntent`). ID de notificación = request code (cada aviso es independiente).
6. **`BootReceiver`:** escucha `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `TIME_SET`, `TIMEZONE_CHANGED` y `SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED` → `rescheduleAll`. Además, `MainActivity.onStart`/`PuntualApp` ejecuta `rescheduleAllReminders()` como red de seguridad (es idempotente).
7. **Reemplaza `NoOpReminderScheduler`** por `AlarmReminderScheduler` en `AppContainer`.
8. **Permiso de notificaciones (Android 13+):** al abrir la app por primera vez muestra una **pantalla/diálogo explicativo en lenguaje claro** ("Para avisarte antes de cada cita necesito permiso para enviar notificaciones") y **luego** solicita `POST_NOTIFICATIONS`. Si lo niegan, muestra en la pantalla "Citas" un **banner visible y amable** ("Las notificaciones están apagadas. Toca aquí para activarlas") que lleve a ajustes.
9. **Pantalla "Ajustes"** (`settings/`): `PermissionsStatusService` + `SettingsViewModel` + UI con filas grandes:
   - **Notificaciones:** ✔ Activadas / ⚠ Apagadas → botón "Activar" (abre el permiso o los ajustes de notificaciones de la app).
   - **Avisos puntuales (alarmas exactas):** ✔ / ⚠ → botón que abre `ACTION_REQUEST_SCHEDULE_EXACT_ALARM` (Android 12–12L) o los ajustes de la app.
   - **Ahorro de batería:** texto claro ("En algunos teléfonos conviene permitir que Puntual funcione sin restricciones de batería") + botón que abre `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` (con respaldo a los detalles de la app). **No** uses `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`.
   - **"Probar notificación ahora"**: muestra de inmediato una notificación de ejemplo (sirve para que el usuario compruebe sonido y visibilidad).
   - Versión de la app.
10. **Pruebas unitarias:** (la lógica de `AlarmManager` no se prueba en JVM) — asegúrate de que el cálculo de request codes y la selección de avisos futuros esté en funciones puras con test (`requestCode(id, offset)`, `ReminderPlanner`). Añade test del texto/título según offset si lo extraes como función pura.

**Criterios de aceptación (el usuario los verificará en su teléfono)**
- Crear una cita que empiece en ~11 min → llega el aviso "en 10 minutos" a los ~1 min.
- Crear cita que empiece en ~62 min → llega el aviso de "1 hora" a los ~2 min y luego el de 10 minutos.
- Con la app **cerrada** (quitada de recientes) y con la **pantalla bloqueada**, el aviso llega.
- Tras **reiniciar** el teléfono, los avisos pendientes siguen llegando.
- **Editar/posponer** una cita: **no** llegan avisos de la hora anterior; sí llegan los de la nueva.
- **Marcar hecha / eliminar:** ya no llega ningún aviso de esa cita.
- Tocar la notificación abre el **detalle** de la cita correcta.
- `testDebugUnitTest` ✅ y `assembleDebug` ✅.

---

### FASE 6 — Pulido, accesibilidad y calidad
**Rama:** `feature/fase-6-pulido`

**Tareas**
1. **Revisión de la sección 3** pantalla por pantalla; corrige incumplimientos (tamaños, contrastes, etiquetas, textos duros).
2. **Icono de la app** (adaptive icon vectorial sencillo: campana o reloj sobre fondo azul) y nombre "Puntual".
3. **Manejo de errores:** que ninguna operación de BD tumbe la app; mensajes amables en `Snackbar`.
4. **Estados:** carga, vacío, error en cada lista.
5. **Búsqueda simple (opcional, solo si es sencilla):** campo "Buscar cliente" en "Citas" que filtre por texto en clientes/situación. Si añade complejidad o riesgo, omítela y dilo.
6. **Barrido de strings:** revisar ortografía en español (tildes, signos ¿ ?), consistencia de tono (tratar de "tú").
7. **`lintDebug`** sin errores. Corrige o suprime con justificación los avisos relevantes.
8. **Pruebas:** completar huecos de cobertura en la lógica pura (planner, validator, service, grouping, formateo de fechas).
9. Revisa que **`INTERNET` no esté declarado** y que no haya llamadas de red.

**Criterios de aceptación:** `testDebugUnitTest`, `lintDebug`, `assembleDebug` ✅; revisión de accesibilidad documentada en el resumen (qué se revisó y qué se ajustó).

---

### FASE 7 — CI/CD, documentación y APK
**Rama:** `feature/fase-7-ci-docs`

**Tareas**
1. **GitHub Actions** `.github/workflows/android.yml`, en `pull_request` hacia `main` y en `push` a `main`:
   - `actions/checkout`, `actions/setup-java` (distribución Temurin, **versión de JDK que exige el plugin de Android del proyecto**, normalmente 17 o superior), `gradle/actions/setup-gradle`, `chmod +x gradlew`.
   - Ejecuta `./gradlew testDebugUnitTest lintDebug assembleDebug`.
   - Sube como artefacto el APK (`app/build/outputs/apk/debug/*.apk`, nombre `puntual-debug-apk`) y, si falla, los reportes de tests/lint.
   - Usa las versiones mayores vigentes de cada acción (verifícalas en su documentación; no copies versiones antiguas de memoria).
2. **`README.md`** en la raíz (español): qué es Puntual, capturas (si el usuario las agrega luego, deja el apartado), funcionalidades, **diagrama simple de la arquitectura** (puede ser bloque de texto/Mermaid), cómo compilar (`.\gradlew.bat assembleDebug`), cómo instalar el APK en un teléfono, permisos que usa y por qué, y **limitaciones** (datos solo locales; si se pierde el teléfono se pierden las citas).
3. **Respaldo básico (opcional, solo si es sencillo y 100 % local):** confirmar que `allowBackup` y las reglas de respaldo de Android no rompen nada. **No** implementar nube.
4. Verificación final completa: `testDebugUnitTest`, `lintDebug`, `assembleDebug`, y comprobar que el workflow es válido (sintaxis YAML correcta).
5. Actualiza `CLAUDE.md` y `docs/PROGRESO.md` al estado final.

**Criterios de aceptación:** el workflow queda listo; al abrir el PR en GitHub debe correr en verde y producir el artefacto APK (lo verificará el usuario en la pestaña Actions).

---

## 6. Checklist global de calidad (para la revisión final)
- [ ] Estructura de paquetes igual a la sección 2.1 y reglas de dependencia de la 2.2 respetadas.
- [ ] Ninguna pantalla accede a repositorios/DAO; ningún ViewModel usa `Context`.
- [ ] Sin textos duros en código de UI; todo en `strings.xml`.
- [ ] Sin permiso `INTERNET`, sin dependencias de nube/analítica.
- [ ] Avisos: 24 h, 12 h, 3 h, 1 h, 10 min; solo futuros; cancelados al editar/hacer/borrar; reprogramados al reiniciar.
- [ ] Sección 3 (UX para persona mayor) cumplida.
- [ ] Tests unitarios pasan; `lintDebug` y `assembleDebug` pasan.
- [ ] Historial de git con ramas por fase y commits pequeños; nada en `main` salvo el commit inicial.
- [ ] `README.md`, `CLAUDE.md`, `docs/PROGRESO.md` al día.
