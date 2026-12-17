# 04 · Planificación Colaborativa en GitHub Projects y Pipeline CI/CD

> 📌 **Gestión de proyecto validada (IE 3.3.2):** En este proyecto utilizamos **GitHub Projects + GitHub Issues + Auto-Tracker** como herramienta oficial de planificación y seguimiento ágil, **en reemplazo de Trello** (confirmado con el docente), logrando trazabilidad directa entre backlog, commits, Pull Requests y código fuente.

- **Tablero oficial:** [GitHub Projects (AppTioTec · Unidades 2 y 3)](https://github.com/users/NezerkC/projects/5)

---

## 1. Automatización CI/CD Configurada en `.github/`

El repositorio cuenta con tres flujos de trabajo (*workflows*) automáticos en [`.github/workflows/`](../.github/workflows):

| Workflow | Archivo | ¿Qué hace automáticamente? |
| :--- | :--- | :--- |
| **1. Sincronizador de Backlog (GitHub Projects)** | [`.github/workflows/seed-project-backlog.yml`](../.github/workflows/seed-project-backlog.yml) | Crea las etiquetas semánticas (`estado: finalizado`, `estado: en-curso`, `estado: por-hacer`, `prioridad: alta`, capas MVVM) y genera los Issues base de la Unidad 2 sin duplicados. |
| **2. Auto-Tracker & AI Task Coach** | [`.github/workflows/auto-progress-tracker.yml`](../.github/workflows/auto-progress-tracker.yml) | En cada `push` a `main` o ejecución manual, inspecciona el código Kotlin, el backend Spring Boot, `README.md` y `docs/` para las **16 tareas verificables (10 de Unidad 2 + 6 de cierre EFT)**, cierra Issues cumplidos, marca checkboxes `[x]`, asigna al autor y publica el resumen en Actions. |
| **3. Android CI & Backend Spring Boot** | [`.github/workflows/android-ci.yml`](../.github/workflows/android-ci.yml) | En cada `push` o `Pull Request` a `main`, ejecuta en paralelo: **Android (JDK 17)** con `compileDebugKotlin`, `testDebugUnitTest`, `koverVerifyDebug` (cobertura ≥ 80%) y `assembleDebug`; y **Spring Boot (JDK 21)** con `./mvnw test -B`. |
| **4. Plantilla de Tareas** | [`.github/ISSUE_TEMPLATE/tarea-tiotec.yml`](../.github/ISSUE_TEMPLATE/tarea-tiotec.yml) | Formulario estructurado para crear nuevas tareas indicando Guía del AVA y capa arquitectónica. |

Además, el script local [`progreso.ps1`](../progreso.ps1) replica las mismas 16 reglas en Windows PowerShell 5.1 para verificar el avance y el historial de aportes antes de hacer `push`.

---

## 2. Cómo Conectar los Issues al Tablero Visual de GitHub Projects

1. Abrir el tablero oficial [**GitHub Projects (AppTioTec · Unidades 2 y 3)**](https://github.com/users/NezerkC/projects/5) desde el repositorio [`NezerkC/AppTioTec`](https://github.com/NezerkC/AppTioTec).
2. Usar la vista **Board (Kanban)** con columnas `Todo`, `In Progress` y `Done`.
3. Vincular los Issues mediante **`+ Add item` → `Add item from repository`** o automatización integrada *Item closed → Done*.

---

## 3. Estado Actual del Backlog (Unidad 2 + Fase EFT)

- **Unidad 2 (Issues #1–#13):** **100% completada (10/10 tareas técnicas verificadas)**, incluyendo MVVM, Navigation, formularios validados, cuestionario de 4 pilares, animaciones + DataStore, cámara + notificaciones, Room SQLite, historial y asistencia simulada.
- **Unidad 3 / EP4 (PRs #26–#35):** Cuidado Tech con telemetría en vivo, microservicio Spring Boot con H2 persistente, consumo de `endoflife.date`, cobertura Kover y APK release firmado.
- **Cierre EFT (Issues #36–#43 · 6/6 tareas EFT automatizadas):**
  - `[EFT-01]` Endpoint `PUT /api/v1/diagnosticos/{id}` con tests de servicio y controlador + documentación en `README.md`.
  - `[EFT-04]` Excepciones específicas (`ejecutarLlamadaRemota`) y traducción clara en `MensajeError.kt` sin `localizedMessage` crudo.
  - `[EFT-05]` Eliminación remota `DELETE /api/v1/diagnosticos/{id}` desde la app tolerando `404`.
  - `[EFT-06]` Extensión del Autopilot (`auto-progress-tracker.yml`, `progreso.ps1` y documentación de planificación).
  - `[EFT-07]` Paleta propia MD3 TíoTec (`dynamicColor = false`) y test de contraste WCAG 2.1 AA (`>= 4.5:1`).
  - `[EFT-08]` Limpieza de código muerto (`CamaraLauncher.kt`), guía de defensa (`07-Guia-Defensa-EFT.md`), backlog (`08-Backlog-Del-Proyecto.md`) y APK release actualizado.

El detalle completo por Issue y Pull Request está documentado en [`08-Backlog-Del-Proyecto.md`](./08-Backlog-Del-Proyecto.md).

---

## 4. Cómo Consultar Aportes Individuales y Cerrar Tareas

Para evidenciar la participación de cada integrante (IE 3.3.2):

- **En GitHub web:** Pestaña **Insights → Contributors** del repositorio y asignaciones en [GitHub Projects](https://github.com/users/NezerkC/projects/5).
- **En terminal local:**
  ```powershell
  powershell -ExecutionPolicy Bypass -File .\progreso.ps1
  git shortlog -sn --all
  git log --author="NezerkC" --oneline
  git log --author="Daakhen" --oneline
  ```
- **Cierre automático por commit:** Incluir `closes #<numero>` en el mensaje del commit al fusionar en `main`, o dejar que `auto-progress-tracker.yml` valide los criterios en código y cierre el Issue automáticamente.
