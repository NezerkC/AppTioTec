# 07 · Guía de Defensa EFT · AppTioTec

Guía práctica y fiel al código real del proyecto **AppTioTec** (*TíoTec Preventivo · MCmovil SpA*) para la **Evaluación Final Transversal (EFT)** de DSY1105.

---

## 1. Mapa de Evidencia contra la Rúbrica EFT

| Criterio EFT | Evidencia implementada | Archivos clave |
| :--- | :--- | :--- |
| **IE 1.3.1 (4%) · Manejo de errores** | Captura específica en `TioTecRepository` con `ejecutarLlamadaRemota` + traducción clara en `MensajeError.desde(e)` sin `catch (e: Exception)` ni `localizedMessage` crudo. | `data/remote/MensajeError.kt`, `repository/TioTecRepository.kt`, `viewmodel/TioTecViewModel.kt`, `Navigation.kt` |
| **IE 3.1.1 · Material Design 3 y diseño** | Paleta propia de marca TíoTec, `dynamicColor = false` justificado por identidad visual y accesibilidad, contraste WCAG 2.1 AA (`>= 4.5:1`) validado por test automático. | `theme/Color.kt`, `theme/Theme.kt`, `ui/components/ColoresRiesgo.kt`, `ColoresRiesgoContrasteTest.kt` |
| **IE 3.1.2 · Microservicio Spring Boot** | API REST con JPA + **H2 persistente en archivo** (`./data/tiotec`) y CRUD completo (`GET/POST/PUT/DELETE`) tanto para **Dispositivos** como para **Diagnósticos**. | `backend/.../controller/*`, `service/*`, `model/*`, `exception/ManejadorErrores.java` |
| **IE 3.1.3 · Integración Room ↔ Retrofit** | Sincronización local/remota para dispositivos y diagnósticos (incluyendo `DELETE` remoto de diagnósticos con `404` tolerado). | `TioTecApiService.kt`, `TioTecRepository.kt`, `TioTecViewModel.kt`, `TioTecDatabase.kt` |
| **IE 3.1.4 · API externa solo lectura** | Consumo de `https://endoflife.date/api/v1/products/android/` con cliente Retrofit separado (`EndOfLifeClient`), sin escribir en Room ni en Spring Boot. | `EndOfLifeApi.kt`, `model/SoporteAndroid.kt`, `ui/perfil/PerfilScreen.kt` |
| **IE 3.2.1 · Tests unitarios y cobertura** | **99 tests unitarios** en la app con **89.01%** de cobertura Kover (mínimo 80%) + **28 tests** en el backend Spring Boot + CI dual en GitHub Actions. | `app/src/test/`, `backend/src/test/`, `.github/workflows/android-ci.yml` |
| **IE 3.3.1 · APK release firmado** | Keystore `app/release-tiotec.jks`, bloque `signingConfigs` en `app/build.gradle.kts`, APK entregable en `entrega/AppTioTec-v1.0-release.apk`. | `app/build.gradle.kts`, `app/release-tiotec.jks`, `entrega/AppTioTec-v1.0-release.apk` |
| **IE 3.3.2 (7%) · Planificación y aportes** | **GitHub Projects + Issues + Auto-Tracker** validados en reemplazo de Trello, con trazabilidad automática en `auto-progress-tracker.yml` y `progreso.ps1`. | `https://github.com/users/NezerkC/projects/5`, `progreso.ps1`, `docs/08-Backlog-Del-Proyecto.md` |

---

## 2. Detalle por Criterio y Qué Explicar

### 2.1 IE 1.3.1 (4%) — Manejo de Excepciones Específicas y Mensajes Claros
- **Problema resuelto:** Antes se usaba `catch (e: Exception)` / `runCatching` genérico (que incluso podía atrapar `CancellationException` de corrutinas) y se mostraba `e.localizedMessage` crudo en pantalla (por ejemplo `Failed to connect to /10.0.2.2:8080`).
- **Solución real en el código:**
  - `TioTecRepository.ejecutarLlamadaRemota` (`repository/TioTecRepository.kt`) captura únicamente excepciones específicas: `SocketTimeoutException`, `IOException`, `HttpException`, `JsonSyntaxException`, `JsonParseException` e `IllegalArgumentException`. Si una corrutina se cancela (`CancellationException`), no se traga.
  - En `eliminarDispositivoRemoto` y `eliminarDiagnosticoRemoto`, un HTTP `404` cuenta como éxito (el recurso ya no está en el servidor) y cualquier otro código `!isSuccessful` lanza `HttpException(respuesta)` para ser traducido uniformemente.
  - `MensajeError.desde(e)` (`data/remote/MensajeError.kt`) evalúa `SocketTimeoutException` **antes** que `IOException` (porque hereda de `InterruptedIOException -> IOException`) y devuelve mensajes en español comprensibles para el usuario:
    - Timeout -> `"El servidor no respondió a tiempo"`
    - Red (`IOException` / `ConnectException` / `UnknownHostException`) -> `"No se pudo conectar. Revisa que el servidor esté encendido"`
    - HTTP 400 -> `"Los datos enviados no son válidos (error 400)"`
    - HTTP 404 -> `"El recurso solicitado no existe en el servidor (error 404)"`
    - HTTP 5xx -> `"Error interno del servidor (XXX). Intenta más tarde"`
    - JSON malformado (`JsonSyntaxException` / `JsonParseException`) -> `"Respuesta inesperada del servidor"`
    - URL inválida (`IllegalArgumentException`) -> `"La dirección del servidor no es válida"`
  - En `Navigation.kt`, los errores de `state.errorFormulario` en `SeccionNavegacion.CUIDADO` se muestran automáticamente en `snackbarHostState` y luego se limpian con `viewModel.limpiarMensajes()`, sin interferir con la visualización inline en `INICIO` o `EVALUAR`.

**Guion de demo en vivo (IE 1.3.1):**
1. Con el backend **apagado**, abrir *Perfil* y registrar o sincronizar un dispositivo -> la app guarda en Room y muestra `"Guardado solo en el teléfono: No se pudo conectar. Revisa que el servidor esté encendido"`.
2. Ir a *Cuidado -> Spring Boot API*, escribir una URL sin esquema (`url_invalida`) y presionar *Subir Actual* -> aparece el Snackbar `"No se pudo sincronizar con Spring Boot: La dirección del servidor no es válida"` sin crash.
3. Volver a `http://10.0.2.2:8080/` con el backend apagado y consultar -> `"Error al consultar Spring Boot: No se pudo conectar. Revisa que el servidor esté encendido"`.

### 2.2 IE 3.1.1 — Material Design 3, Identidad de Marca y Contraste WCAG AA
- Se eliminaron por completo los colores de plantilla de Android Studio (`Purple80`, `Pink40`, etc.).
- `theme/Color.kt` define la paleta propia **TíoTec Preventivo**:
  - Primario: azul ciber-confianza (`#155FA0` / `TioTecBlue40`).
  - Secundario: teal preventivo (`#00695C` / `TioTecTeal40`).
  - Terciario: ámbar alerta (`#8C5000` / `TioTecAmber40`).
  - Error: rojo crítico (`#BA1A1A` / `TioTecRed40`).
  - Neutros claros (`#F8F9FC`) y oscuros (`#111418`).
- En `theme/Theme.kt`, `dynamicColor: Boolean = false` está desactivado por defecto y documentado en KDoc: TíoTec prioriza identidad visual institucional y legibilidad garantizada sobre colores heredados del fondo de pantalla del dispositivo.
- En `ui/components/ColoresRiesgo.kt`, `NivelRiesgo.MEDIO` se ajustó a `texto = Color(0xFFBF360C)` sobre `fondo = Color(0xFFFFF8E1)` (subiendo el contraste a ~6.5:1) y `ColoresRiesgoContrasteTest.kt` calcula la luminancia relativa sRGB W3C WCAG 2.1 verificando razón `>= 4.5:1` en los 3 niveles del semáforo y en los pares principales Light y Dark.

### 2.3 IE 3.1.2, 3.1.3 y 3.1.4 — Spring Boot, CRUD Completo y API Externa
- **Microservicio (`backend/`):**
  - `DispositivoController` + `DispositivoService`: `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`.
  - `DiagnosticoController` + `DiagnosticoService`: `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` (actualiza todos los campos editables manteniendo intacto el `id` de la ruta y validando con `@Valid`).
  - Persistencia H2 en archivo (`./data/tiotec`) para no perder datos al reiniciar el servidor.
- **Integración Android (`TioTecRepository` + `TioTecViewModel`):**
  - Dispositivos: crear, editar (`PUT` con fallback `POST` si el servidor devuelve `404`), listar/descargar conservando `fotoUri` local, y eliminar.
  - Diagnósticos: guardar en Room, subir (`POST`), consultar (`GET`), y eliminar sincronizadamente de Room y del servidor (`DELETE /api/v1/diagnosticos/{id}`, tolerando `404` cuando nunca se había subido).
- **API externa (`EndOfLifeApi.kt`):**
  - Cliente Retrofit independiente apuntando a `https://endoflife.date/`, solo lectura, sin persistencia en Room ni Spring Boot.

### 2.4 IE 3.2.1 — Pruebas Unitarias, Cobertura Kover y CI Dual
- **App Android:** **99 tests unitarios** (JUnit 4 + `kotlinx-coroutines-test` + Fakes en memoria) y **89.01%** de cobertura de líneas medida con **Kover** (`minBound(80)` en `app/build.gradle.kts`).
- **Microservicio Spring Boot:** **28 tests** (JUnit 5 + Mockito en `ServiceTest` + `MockMvc` con `@SpringBootTest` y H2 en memoria en `ControllerTest`).
- **GitHub Actions (`.github/workflows/android-ci.yml`):** Ejecuta ambos proyectos en paralelo en cada push/PR a `main`: JDK 17 para Android (`compileDebugKotlin`, `testDebugUnitTest`, `koverVerifyDebug`, `assembleDebug`) y JDK 21 para Spring Boot (`./mvnw test -B`).

### 2.5 IE 3.3.1 — APK Release Firmado
- Keystore: `app/release-tiotec.jks` (alias `tiotec_release`).
- Configuración: bloque `signingConfigs.release` en `app/build.gradle.kts` (soporta `keystore.properties` externo o respaldo para evaluación).
- Entregable actualizado: `entrega/AppTioTec-v1.0-release.apk`.
- Verificación de firma:
  ```powershell
  & "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0\apksigner.bat" verify --verbose --print-certs entrega\AppTioTec-v1.0-release.apk
  ```

### 2.6 IE 3.3.2 (7%) — Planificación en GitHub Projects y Aportes Individuales
- **Tablero oficial:** [GitHub Projects (AppTioTec · Unidades 2 y 3)](https://github.com/users/NezerkC/projects/5), validado con el docente en reemplazo de Trello.
- **Automatización:** `.github/workflows/auto-progress-tracker.yml` (en GitHub Actions) y `.\progreso.ps1` (en local) inspeccionan el código fuente real, verifican las 16 tareas (10 de Unidad 2 + 6 de cierre EFT), cierran issues cumplidos y muestran el avance por integrante.
- **Comandos exactos para mostrar aportes individuales en la defensa:**
  ```powershell
  git shortlog -sn --all
  git log --author="NezerkC" --oneline -n 15
  git log --author="Daakhen" --oneline -n 15
  powershell -ExecutionPolicy Bypass -File .\progreso.ps1
  ```
  También en GitHub web: pestaña **Insights → Contributors** del repositorio `NezerkC/AppTioTec`.

---

## 3. Guion de Defensa en Vivo (Paso a Paso)

1. **Mostrar planificación y aportes (2 min):** Abrir [GitHub Projects](https://github.com/users/NezerkC/projects/5) y ejecutar `.\progreso.ps1` + `git shortlog -sn --all` en la terminal para demostrar trazabilidad completa y aportes por integrante.
2. **Levantar backend y verificar pruebas (2 min):**
   - `Set-Location backend; .\mvnw.cmd test` (mostrar 28/28 tests pasando).
   - `.\mvnw.cmd spring-boot:run` para dejar el servidor escuchando en `http://localhost:8080`.
3. **Ejecutar pruebas y cobertura Android (2 min):**
   - `.\gradlew testDebugUnitTest koverVerifyDebug koverLogDebug` (mostrar 99 tests en verde y 89.01% de cobertura Kover >= 80%).
4. **Demo funcional en el emulador (4 min):**
   - Mostrar la nueva paleta azul/teal de TíoTec (sin colores dinámicos del wallpaper).
   - En *Perfil*, consultar soporte Android (`endoflife.date`), registrar y editar un dispositivo y verificarlo en `/api/v1/dispositivos` o H2 Console.
   - En *Cuidado → Persistencia Room / Spring Boot API*, guardar un diagnóstico, subirlo (`POST`), eliminarlo y verificar que también desaparece del servidor (`DELETE`).
   - **Apagar el backend** y repetir una acción remota para demostrar **IE 1.3.1**: la app no crashea y muestra el mensaje claro de `MensajeError` en español.
5. **Mostrar APK firmado (1 min):** Enseñar `app/build.gradle.kts` (`signingConfigs`), `entrega/AppTioTec-v1.0-release.apk` y la captura `docs/capturas/apk-firmado.png`.

---

## 4. Preguntas Frecuentes de Defensa

- **¿Por qué `ejecutarLlamadaRemota` no usa `catch (e: Exception)` ni `runCatching`?**
  Porque `catch (e: Exception)` y `runCatching` atrapan `CancellationException` de Kotlin Coroutines, rompiendo la cancelación estructurada, además de ocultar fallos de programación bajo un mensaje genérico. Capturar explícitamente excepciones de red, HTTP, JSON y URL inválida permite traducir cada causa con `MensajeError.desde(e)` sin interferir con corrutinas.
- **¿Por qué `SocketTimeoutException` va antes que `IOException` en `MensajeError.kt`?**
  Porque `SocketTimeoutException` hereda de `InterruptedIOException`, que a su vez hereda de `IOException`. Si `IOException` estuviera primero, el timeout nunca se distinguiría de un error genérico de conexión.
- **¿Por qué `dynamicColor = false` en `AppTioTecTheme`?**
  Para preservar la identidad visual de TíoTec Preventivo (azul ciber-confianza + teal preventivo) y garantizar que las combinaciones de colores cumplan contraste WCAG 2.1 AA (`>= 4.5:1`) en todos los dispositivos Android 12+, sin depender del fondo de pantalla del usuario.
- **¿Cómo aseguran que eliminar un diagnóstico en la app no falle si nunca se subió al servidor?**
  `TioTecRepository.eliminarDiagnosticoRemoto` considera HTTP `404` como resultado exitoso (el recurso ya no existe en el servidor), manteniendo consistencia con `eliminarDispositivoRemoto` y evitando errores falsos cuando el usuario trabaja offline.
- **¿Cómo se reemplaza Trello en este proyecto?**
  Con **GitHub Projects** conectado directamente a los **Issues** y **Pull Requests** del repositorio, automatizado con `auto-progress-tracker.yml` y `progreso.ps1`, lo que garantiza trazabilidad directa entre código real, commits, PRs y tablero Kanban.
- **¿Por qué las claves de firma y el `.jks` están en el repositorio?** *(IE 3.3.1)*
  Es una decisión académica deliberada (**Opción 1**): mantener `app/release-tiotec.jks` y las credenciales de respaldo en `app/build.gradle.kts` permite que el docente y la CI compilen `.\gradlew assembleRelease` de inmediato sin pedir archivos externos, manteniendo soporte prioritario para `keystore.properties` local (ignorado en `.gitignore`). En un entorno de producción real, ni el keystore ni sus contraseñas se versionan en Git: se inyectan mediante secretos de CI/CD (GitHub Actions Secrets / Vault) y la firma definitiva de tienda se delega a **Google Play App Signing** con una *upload key* revocable.
