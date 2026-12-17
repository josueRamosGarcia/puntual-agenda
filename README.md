# Puntual

Agenda de citas de trabajo para Android, muy sencilla, que **te avisa antes de cada cita**.
Está pensada para una persona mayor: letra grande, botones grandes, pocas decisiones por pantalla
y nada escondido.

Funciona **100 % en el teléfono**: no usa internet, no tiene cuentas, ni anuncios, ni analíticas.

## Capturas

> Aquí irán las capturas de pantalla. (Pendiente: se agregan después en la carpeta `docs/capturas/`.)

## Qué hace

- **Crear citas** con cliente(s), fecha, hora, situación y comentarios.
- **Ver las citas pendientes**, agrupadas por día (Hoy, Mañana, otras fechas). Las que ya pasaron salen
  arriba como **Vencidas**.
- **Buscar** por nombre de cliente o por situación.
- **Ver el detalle**, **editar**, **posponer** (mañana, en una semana u otra fecha) y **eliminar** con confirmación.
- **Marcar como hecha** (pasa a la pestaña "Hechas") y **volver a pendiente**.
- **Avisos** (notificaciones) **24 h, 12 h, 3 h, 1 h y 10 min antes** de cada cita. Solo se programan los que
  todavía no han pasado. Al editar, posponer, marcar como hecha o eliminar, los avisos se ajustan solos.
- **Ajustes y ayuda**: muestra si los permisos están bien, con botones para arreglarlos, y un botón
  "Probar notificación".

## Arquitectura

El código está organizado por **lo que hace la app** (citas, recordatorios, ajustes) y, dentro de cada
parte, en capas. Cada capa solo habla con la de abajo:

```
 ui (pantallas Compose)
  └─▶ controller (ViewModels)
        └─▶ service (reglas de negocio)
              └─▶ repository (acceso a datos)
                    └─▶ Room / SQLite (DAO)
```

```
com.puntual.agenda
├── appointments/   citas: entity · repository (+ local) · service · controller · ui
├── reminders/      avisos: entity · service · receiver
├── settings/       ajustes y permisos: service · controller · ui
└── core/           compartido: database · di · navigation · ui (tema y componentes) · util
```

Reglas importantes:

- Las pantallas nunca tocan la base de datos; los ViewModels nunca usan `Context`.
- `reminders` **no conoce** a `appointments`: lee las citas a través de la interfaz `ReminderAppointmentSource`,
  que se conecta en `AppContainer` (inyección manual, sin Hilt ni Dagger).

```mermaid
flowchart LR
    UI[Pantallas] --> VM[ViewModels]
    VM --> S[AppointmentService]
    S --> R[(Room)]
    S -- ReminderScheduler --> A[AlarmManager]
    A -- hora del aviso --> RR[ReminderReceiver]
    RR -- ReminderAppointmentSource --> S
    RR --> N[Notificación]
    B[BootReceiver] -- reprograma al reiniciar --> A
```

Tecnologías: Kotlin, Jetpack Compose (Material 3), Navigation Compose, ViewModel + StateFlow,
Room + KSP, AlarmManager y pruebas con JUnit 4 + kotlinx-coroutines-test. Las versiones están en
`gradle/libs.versions.toml`.

## Cómo compilar

Necesitas **Android Studio** (trae el SDK de Android). El proyecto pide **JDK 25**; Gradle lo descarga solo
la primera vez si no lo tienes. Desde la carpeta del proyecto, en PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

El APK queda en `app\build\outputs\apk\debug\app-debug.apk`.

Para correr las pruebas y la revisión de calidad:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
```

En Mac o Linux usa `./gradlew` en lugar de `.\gradlew.bat`.

## Cómo instalar el APK en un teléfono

1. Consigue el archivo `app-debug.apk`: compílalo como se explica arriba, o descárgalo desde GitHub
   (pestaña **Actions** → la última ejecución verde → sección **Artifacts** → `puntual-debug-apk`; viene
   dentro de un `.zip`).
2. Pasa el APK al teléfono (cable USB, Drive, WhatsApp, etc.).
3. En el teléfono abre el archivo. Si Android lo pide, permite **instalar apps de esta fuente**.
4. Abre **Puntual** y acepta el permiso de notificaciones cuando la app lo explique.
5. Entra a **Ajustes** y revisa que todo salga con ✔. Toca **Probar notificación** para comprobar el sonido.

También puedes instalarlo con el teléfono conectado desde Android Studio (botón ▶ **Run**).

## Permisos que usa y por qué

| Permiso | Para qué sirve |
|---|---|
| `POST_NOTIFICATIONS` | Mostrar los avisos de las citas (Android 13 o más). |
| `USE_EXACT_ALARM` | Que el aviso llegue a la hora exacta (Android 13 o más; se concede solo a apps de agenda). |
| `SCHEDULE_EXACT_ALARM` | Lo mismo en Android 12 y 12L; ahí la persona lo activa en Ajustes si hace falta. |
| `RECEIVE_BOOT_COMPLETED` | Volver a programar los avisos cuando se reinicia el teléfono. |

**No pide `INTERNET`**: la app no puede enviar ni recibir nada por la red.

En algunos teléfonos (según la marca) conviene permitir que Puntual funcione **sin restricciones de batería**.
La pantalla **Ajustes** tiene un botón que lleva a ese ajuste.

## Limitaciones

- **Los datos viven solo en el teléfono.** Si se pierde, se rompe o se borra la app, se pierden las citas.
- Android puede copiar las citas a la copia de seguridad de la cuenta de Google del teléfono (si la persona
  la tiene activada) y restaurarlas en un teléfono nuevo. Es una función del sistema, no de Puntual, y no hay
  garantía de que exista una copia.
- No hay citas repetidas (recurrentes), calendarios externos ni varios usuarios.
- Solo está en español.
- Es un APK de pruebas (`debug`), no está en Google Play.

## Documentación del proyecto

- [`docs/PLAN_AGENTE.md`](docs/PLAN_AGENTE.md): el plan completo por fases.
- [`docs/PROGRESO.md`](docs/PROGRESO.md): qué fases están terminadas.
- [`CLAUDE.md`](CLAUDE.md): resumen corto para las sesiones de Claude Code.

## Integración continua

El archivo [`.github/workflows/android.yml`](.github/workflows/android.yml) ejecuta en cada Pull Request hacia
`main` (y en cada push a `main`): `testDebugUnitTest`, `lintDebug` y `assembleDebug`. Si todo sale bien,
sube el APK como artefacto `puntual-debug-apk`; si algo falla, sube los reportes.
