# Puntual

Agenda Android de citas de trabajo con recordatorios (24 h, 12 h, 3 h, 1 h y 10 min antes).
La usa una persona mayor. Fuente de verdad: `docs/PLAN_AGENTE.md`. Avance: `docs/PROGRESO.md`.

## Stack
- Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel + StateFlow.
- Room + KSP (esquemas en `app/schemas`, se suben a git; cambios de esquema con migraciones).
- Inyección manual (`AppContainer`), sin Hilt/Dagger/Koin. Iconos: solo `material-icons-core`.
- Tests: JUnit4 + kotlinx-coroutines-test, fakes a mano (sin Mockito/MockK).
- `com.puntual.agenda`, minSdk 29. Versiones en `gradle/libs.versions.toml`.

## Estructura (`com.puntual.agenda`)
- `appointments/`: `entity`, `repository` (+ `local`), `service`, `controller`, `ui`
- `reminders/`: `entity`, `service`, `receiver`
- `settings/`: `service`, `controller`, `ui`
- `core/`: `database`, `di`, `navigation`, `ui/theme`, `ui/components`, `util`

Dependencias: `ui -> controller -> service -> repository -> DAO`.
- `ui` nunca usa repositorios ni DAOs. Los ViewModels nunca usan `Context`.
- `reminders` no importa nada de `appointments` (usa la interfaz `ReminderAppointmentSource`).

## Reglas de trabajo
- El usuario es principiante y usa Windows: explicar en español sencillo, con pasos numerados.
- Ejecutar solo las fases pedidas y detenerse.
- 100 % local y offline: sin permiso `INTERNET`, sin nube, Firebase, anuncios ni analíticas.
- No inventar versiones ni APIs: consultar fuentes oficiales.
- Textos visibles en `strings.xml` (español, de "tú"). Identificadores en inglés, comentarios en español.
- Git: nunca commit ni push a `main`. Rama `feature/...`, commits pequeños en español,
  push al final y sin abrir el PR (entregar título y descripción sugeridos).

## UX (persona mayor)
- Cuerpo >= 18 sp, títulos >= 24 sp, hora de la cita >= 28 sp en negrita. Probar con fuente al 130 %.
- Botones >= 56 dp de alto, separados >= 12 dp. Icono + texto en acciones importantes.
- Alto contraste (>= 4.5:1), paleta fija sin Material You, nada comunicado solo con color.
- Sin gestos ocultos. Una acción principal por pantalla. Frases cortas.
- Confirmar al eliminar; Snackbar (con "Deshacer" si es sencillo) al marcar hecha o posponer.
- Errores amables junto al campo. Estados vacíos amigables. Etiquetas para TalkBack.
- Fechas en español, hora en formato del sistema. No perder formularios al rotar.

## Verificación (antes de dar una fase por terminada)
```
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebug
```

## Estado y CI
- Fases 1 a 7 completas (ver `docs/PROGRESO.md`). `README.md` explica compilar, instalar y permisos.
- `.github/workflows/android.yml` (PR a `main` y push a `main`): JDK 25 Temurin (lo pide
  `gradle/gradle-daemon-jvm.properties`), corre las 3 tareas y sube el APK `puntual-debug-apk`.
- Respaldo de Android: solo la base de datos (`backup_rules.xml`, `data_extraction_rules.xml`);
  las preferencias no, porque guardan si ya se pidió el permiso de notificaciones.
