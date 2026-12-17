# 08 · Backlog del Proyecto · AppTioTec

Resumen completo de trazabilidad del proyecto en **GitHub Issues**, **Pull Requests** y [**GitHub Projects (AppTioTec · Unidades 2 y 3)**](https://github.com/users/NezerkC/projects/5), organizado por fase evolutiva.

---

## 1. Fase Unidad 2 — MVP Base en Android (Issues #1–#13)

| Issue / PR | Título | Estado | Responsable | Evidencia / Archivos clave |
| :--- | :--- | :--- | :--- | :--- |
| **#1** | `[Tarea 01 · Guía 7]` Levantamiento de Requerimientos y Reglas de Negocio | Finalizado | `@NezerkC` | `docs/01-Caso-Oficial-TioTec.md`, `docs/02-Requerimientos-y-Reglas-Negocio.md` |
| **#2** | `[Tarea 02 · Guía 7]` Configuración Inicial Compose y MVVM | Finalizado | `@NezerkC` | `app/build.gradle.kts`, paquetes `model/`, `repository/`, `viewmodel/`, `ui/` |
| **#3** | `[Tarea 03 · Guía 7]` Modelos de Dominio, Repositorio y `TioTecViewModel` | Finalizado | `@NezerkC` | `model/*.kt`, `TioTecRepository.kt`, `TioTecViewModel.kt` |
| **#4** | `[Tarea 04 · Guía 8 y 9]` Dashboard Principal Material 3 | Finalizado | `@Daakhen` / `@NezerkC` | `ui/main/MainScreen.kt`, `ColoresRiesgo.kt` |
| **#5** | `[Tarea 05 · Guía 10]` Navegación Estructurada (`Scaffold`, `TopAppBar`, `NavigationBar`) | Finalizado | `@NezerkC` | `Navigation.kt`, `NavigationConfigTest.kt` |
| **#6** (PR #14) | `[Tarea 06 · Guía 11]` Perfil Ficticio y Dispositivos con Validación Reactiva | Finalizado | `@Daakhen` | `ui/perfil/PerfilScreen.kt`, `ValidadorFormularios.kt` |
| **#7** (PR #15) | `[Tarea 07 · Guía 11]` Cuestionario Preventivo de 4 Pilares | Finalizado | `@Daakhen` | `ui/evaluacion/EvaluacionScreen.kt`, `CuestionarioScreen.kt` |
| **#8** (PR #18) | `[Tarea 08 · Guía 12]` Animaciones Declarativas y DataStore | Finalizado | `@NezerkC` | `PreferenciasDataStore.kt`, `AnimatedVisibility`, `animateColorAsState` |
| **#9** (PR #17) | `[Tarea 09 · Guía 13]` Recursos Nativos: Cámara y Notificaciones | Finalizado | `@Daakhen` | `nativo/CamaraHelper.kt`, `nativo/NotificacionHelper.kt` |
| **#10** (PR #19) | `[Tarea 10 · Act. 2.5]` Persistencia Local con Room Database (SQLite) | Finalizado | `@NezerkC` | `data/local/TioTecDatabase.kt`, `TioTecDao.kt`, `*Entity.kt` |
| **#11** (PR #16) | Historial Preventivo de Evaluaciones | Finalizado | `@Daakhen` | `ui/historial/HistorialScreen.kt` |
| **#12** (PR #20) | Solicitudes de Asistencia Técnica Simulada (Caso 3.2) | Finalizado | `@NezerkC` | `ui/asistencia/AsistenciaScreen.kt`, `SolicitudAsistenciaEntity.kt` |
| **#13** (PR #21) | Limpieza de entrega y documentación Unidad 2 | Finalizado | `@NezerkC` | `README.md`, limpieza de scripts y tests |

---

## 2. Fase Unidad 3 / EP4 — Microservicio Spring Boot, API Externa, Kover y Firma APK (PRs #26–#35)

| Issue / PR | Título | Estado | Responsable | Evidencia / Archivos clave |
| :--- | :--- | :--- | :--- | :--- |
| **PR #26** | Implementación inicial Unidad 3 (Cuidado Tecnológico) | Fusionado | `@NezerkC` | `ui/cuidado/CuidadoTechScreen.kt`, `HardwareSaludHelper.kt`, `BienestarDigitalHelper.kt` |
| **PR #27** | Monitor de telemetría de sistema en vivo | Fusionado | `@NezerkC` | `TelemetriaSistemaHelper.kt`, `TelemetriaSistemaTest.kt` |
| **#28** (PR #29) | Estabilización de hardware, API Spring Boot y release | Fusionado | `@NezerkC` | `DiagnosticoHardwareDao.kt`, `TioTecApiService.kt`, `RetrofitClient.kt` |
| **#30** (PR #31) | Menú hamburguesa lateral y barra de navegación | Fusionado | `@NezerkC` | `Navigation.kt` (`ModalNavigationDrawer` + 4 destinos inferiores) |
| **PR #32** | Corrección CRUD Room ↔ Retrofit y URL dinámica | Fusionado | `@NezerkC` | `TioTecRepository.kt`, `TioTecRepositoryCrudYApiTest.kt` |
| **PR #34 / #35** | Microservicio Spring Boot, API `endoflife.date`, Kover >= 80%, APK release firmado y CI dual | Fusionado | `@Daakhen` / `@NezerkC` | `backend/`, `EndOfLifeApi.kt`, `SoporteAndroid.kt`, `release-tiotec.jks`, `android-ci.yml`, `06-Guia-Estudio-EP4-EP5.md` |

---

## 3. Fase Cierre EFT — Robustez, CRUD Completo, Identidad MD3 y Autopilot (Issues #36–#43, PRs #44–#48)

| Issue / PR | Título | Estado | Responsable | Evidencia / Archivos clave |
| :--- | :--- | :--- | :--- | :--- |
| **#36** (`EFT-01`, PR #46) | Completar CRUD de diagnósticos: `PUT` con servicio y tests | Finalizado | `@NezerkC` | `DiagnosticoService.java`, `DiagnosticoController.java`, `DiagnosticoServiceTest.java`, `DiagnosticoControllerTest.java`, `README.md` |
| **#37 / #38** | Revisión de arquitectura, brechas EFT y planificación de cierre | Finalizado | `@NezerkC` | Definición de issues EFT (`#36`–`#43`) y tablero GitHub Projects |
| **#39** (`EFT-04`, PR #44) | Excepciones específicas con mensajes claros en la UI | Finalizado | `@NezerkC` | `MensajeError.kt`, `TioTecRepository.kt` (`ejecutarLlamadaRemota`), `TioTecViewModel.kt`, `Navigation.kt`, `MensajeErrorTest.kt`, `ExcepcionesRemotasViewModelTest.kt` |
| **#40** (`EFT-05`, PR #45) | Eliminar diagnósticos también en el servidor (`DELETE` desde la app) | Finalizado | `@NezerkC` | `TioTecApiService.kt`, `TioTecRepository.kt`, `TioTecViewModel.kt`, `FakesTioTec.kt`, `AsistenciaYDiagnosticosRemotosTest.kt` |
| **#42** (`EFT-07`, PR #47) | Paleta propia de marca TíoTec MD3 (`dynamicColor = false`) y contraste WCAG AA | Finalizado | `@NezerkC` | `theme/Color.kt`, `theme/Theme.kt`, `ColoresRiesgo.kt`, `ColoresRiesgoContrasteTest.kt` |
| **#41** (`EFT-06`, PR #48) | Actualizar GitHub Projects Autopilot (`auto-progress-tracker.yml`, `progreso.ps1`, docs) | Finalizado | `@NezerkC` | `.github/workflows/auto-progress-tracker.yml`, `progreso.ps1`, `docs/04-Planificacion-GitHub-Projects-y-CI.md` |
| **#43** (`EFT-08`, PR #48) | Limpieza de código muerto, guía de defensa EFT, backlog y APK release actualizado | Finalizado | `@NezerkC` | `CamaraLauncher.kt`, `docs/07-Guia-Defensa-EFT.md`, `docs/08-Backlog-Del-Proyecto.md`, `README.md`, `entrega/AppTioTec-v1.0-release.apk` |

---

## 4. Fase Pulido Final EFT — Telemetría Real, Room v3, Limpieza y APK Final (Issues #49–#55, PRs #56–#59)

| Issue / PR | Título | Estado | Responsable | Evidencia / Archivos clave |
| :--- | :--- | :--- | :--- | :--- |
| **#49** (`EFT-09`, PR #56) | Telemetría real del dispositivo en Inicio | Finalizado | `@NezerkC` | `TelemetriaSistemaHelper.kt` (`obtenerTelemetria`), `TioTecViewModel.kt`, `Navigation.kt` (`MainNavigation`), `TioTecViewModelCuidadoTechTest.kt` |
| **#50** (`EFT-10`, PR #56) | Semáforo de Inicio con paleta unificada WCAG 2.1 AA | Finalizado | `@NezerkC` | `MainScreen.kt` (`coloresDe(nivel)`), `ColoresRiesgoContrasteTest.kt` |
| **#53** (`EFT-13`, PR #57) | Monitoreo en vivo conectado en *Cuidado Tech* y limpieza de campos sin fuente | Finalizado | `@NezerkC` | `CuidadoTechScreen.kt` (`TarjetaMonitoreoEnVivo`, refresco cada 5 s), `TioTecViewModel.kt`, `TioTecViewModelCuidadoTechTest.kt` |
| **#54** (`EFT-14`, PR #57) | Persistencia de respuestas del cuestionario en Room v3 | Finalizado | `@NezerkC` | `EvaluacionEntity.kt` (`respuestasSerializadas`), `TioTecDatabase.kt` (`MIGRATION_2_3`), `EvaluacionEntityTest.kt`, `RoomSinDatosFantasmaTest.kt` |
| **#52** (`EFT-12`, PR #58) | Documentación de firma del APK como decisión académica | Finalizado | `@NezerkC` | `README.md`, `docs/07-Guia-Defensa-EFT.md` |
| **#55** (`EFT-15`, PR #58) | Limpieza de código y archivos sin uso | Finalizado | `@NezerkC` | Eliminación de `NavigationKeys.kt`, Navigation3, `MainScreen()`, `CamaraLauncher.kt`, `backup_rules.xml`, `.idea/`; añadido `app/proguard-rules.pro` |
| **#51** (`EFT-11`, PR #59) | Regeneración y verificación de firma del APK release final | Finalizado | `@NezerkC` | `entrega/AppTioTec-v1.0-release.apk`, `docs/08-Backlog-Del-Proyecto.md` |
