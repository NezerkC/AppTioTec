# ==============================================================================
# AppTioTec - Asistente Local de Avance y Tareas (Unidad 2 + EFT - DSY1105)
# Uso en terminal de Android Studio: .\progreso.ps1
# ==============================================================================

$ErrorActionPreference = "SilentlyContinue"
$srcDir = Join-Path $PSScriptRoot "app\src\main\java\cl\duoc\tiotec"
$uiDir = Join-Path $srcDir "ui"
$docsDir = Join-Path $PSScriptRoot "docs"
$backendDir = Join-Path $PSScriptRoot "backend\src\main\java\cl\duoc\tiotec\backend"
$buildGradlePath = Join-Path $PSScriptRoot "app\build.gradle.kts"
$readmePath = Join-Path $PSScriptRoot "README.md"

$ktFiles = Get-ChildItem -Path $srcDir -Recurse -Filter "*.kt"
$allCode = ($ktFiles | ForEach-Object { Get-Content $_.FullName -Raw -Encoding UTF8 }) -join "`n"

$uiFiles = Get-ChildItem -Path $uiDir -Recurse -Filter "*.kt"
$navFile = Join-Path $srcDir "Navigation.kt"
$uiCode = (($uiFiles | ForEach-Object { Get-Content $_.FullName -Raw -Encoding UTF8 }) -join "`n") + "`n" + (Get-Content $navFile -Raw -Encoding UTF8)

$buildGradle = if (Test-Path $buildGradlePath) { Get-Content $buildGradlePath -Raw -Encoding UTF8 } else { "" }
$readmeCode = if (Test-Path $readmePath) { Get-Content $readmePath -Raw -Encoding UTF8 } else { "" }

$repoPath = Join-Path $srcDir "repository\TioTecRepository.kt"
$vmPath = Join-Path $srcDir "viewmodel\TioTecViewModel.kt"
$apiPath = Join-Path $srcDir "data\remote\TioTecApiService.kt"
$colorPath = Join-Path $srcDir "theme\Color.kt"
$themePath = Join-Path $srcDir "theme\Theme.kt"
$camaraLauncherPath = Join-Path $uiDir "components\CamaraLauncher.kt"
$diagControllerPath = Join-Path $backendDir "controller\DiagnosticoController.java"
$diagServicePath = Join-Path $backendDir "service\DiagnosticoService.java"

$repoCode = if (Test-Path $repoPath) { Get-Content $repoPath -Raw -Encoding UTF8 } else { "" }
$vmCode = if (Test-Path $vmPath) { Get-Content $vmPath -Raw -Encoding UTF8 } else { "" }
$apiCode = if (Test-Path $apiPath) { Get-Content $apiPath -Raw -Encoding UTF8 } else { "" }
$colorCode = if (Test-Path $colorPath) { Get-Content $colorPath -Raw -Encoding UTF8 } else { "" }
$themeCode = if (Test-Path $themePath) { Get-Content $themePath -Raw -Encoding UTF8 } else { "" }
$camaraLauncherCode = if (Test-Path $camaraLauncherPath) { Get-Content $camaraLauncherPath -Raw -Encoding UTF8 } else { "" }
$diagControllerCode = if (Test-Path $diagControllerPath) { Get-Content $diagControllerPath -Raw -Encoding UTF8 } else { "" }
$diagServiceCode = if (Test-Path $diagServicePath) { Get-Content $diagServicePath -Raw -Encoding UTF8 } else { "" }

$mensajeErrorPath = Join-Path $srcDir "data\remote\MensajeError.kt"
$contrasteTestPath = Join-Path $PSScriptRoot "app\src\test\java\cl\duoc\tiotec\ui\components\ColoresRiesgoContrasteTest.kt"

$tasks = @(
    @{
        Id = "Tarea 01 (Guia 7)"
        Title = "Levantamiento de Requerimientos y Reglas de Negocio (TioTec)"
        Done = (Test-Path "$docsDir\01-Caso-Oficial-TioTec.md") -and (Test-Path "$docsDir\02-Requerimientos-y-Reglas-Negocio.md")
        Guide = "Documentar el caso oficial TioTec y las reglas RN-01 a RN-04 en docs/."
    },
    @{
        Id = "Tarea 02 (Guia 7)"
        Title = "Configuracion Inicial Android Studio, Compose y Carpetas MVVM"
        Done = (Test-Path "$srcDir\model") -and (Test-Path "$srcDir\viewmodel") -and (Test-Path "$srcDir\repository")
        Guide = "Crear los paquetes model/, repository/, viewmodel/ y ui/ dentro de cl.duoc.tiotec."
    },
    @{
        Id = "Tarea 03 (Guia 7)"
        Title = "Modelos de Dominio, Repositorio y TioTecViewModel (StateFlow)"
        Done = $allCode.Contains("class TioTecViewModel") -and $allCode.Contains("StateFlow<TioTecUiState>")
        Guide = "Implementar TioTecViewModel con MutableStateFlow y reglas RN-01 / RN-02."
    },
    @{
        Id = "Tarea 04 (Guia 8-9)"
        Title = "Dashboard Principal Material 3 y Semaforo de Riesgo"
        Done = $uiCode.Contains("NivelRiesgo") -and $uiCode.Contains("Card(")
        Guide = "En ui/main/MainScreen.kt, conectar TioTecViewModel y mostrar una Card Material 3 con el ultimo Nivel de Riesgo (Bajo/Medio/Alto), total de dispositivos y acciones pendientes."
    },
    @{
        Id = "Tarea 05 (Guia 10)"
        Title = "Navegacion Estructurada (Scaffold, TopAppBar y NavigationBar)"
        Done = $uiCode.Contains("Scaffold(") -and ($uiCode.Contains("NavigationBar(") -or $uiCode.Contains("NavigationBarItem(")) -and $uiCode.Contains("TopAppBar(")
        Guide = "Implementar Scaffold con TopAppBar institucional y NavigationBar inferior con 4 secciones: Inicio, Evaluar, Checklist y Perfil/Equipos."
    },
    @{
        Id = "Tarea 06 (Guia 11)"
        Title = "Formularios Validados de Perfil Ficticio y Dispositivos"
        Done = $uiCode.Contains("OutlinedTextField(") -and $uiCode.Contains("agregarDispositivo(") -and $uiCode.Contains("actualizarPerfil(")
        Guide = "Crear pantalla de Perfil y Dispositivos con OutlinedTextField y mostrar state.errorFormulario en tiempo real cuando falten datos (RN-03)."
    },
    @{
        Id = "Tarea 07 (Guia 11)"
        Title = "Pantalla Interactiva del Cuestionario Preventivo (4 Pilares)"
        Done = $uiCode.Contains("seleccionarRespuesta(") -and $uiCode.Contains("finalizarEvaluacion(")
        Guide = "Renderizar la lista state.preguntas en la UI con sus opciones y boton 'Finalizar Evaluacion' que invoque viewModel.finalizarEvaluacion()."
    },
    @{
        Id = "Tarea 08 (Guia 12)"
        Title = "Animaciones Declarativas y Persistencia con DataStore"
        Done = ($uiCode.Contains("AnimatedVisibility") -or $uiCode.Contains("animateColorAsState")) -and ($allCode.Contains("DataStore") -or $buildGradle.Contains("datastore"))
        Guide = "Agregar AnimatedVisibility / animateColorAsState al diagnostico y configurar Preferences DataStore para guardar el perfil ficticio."
    },
    @{
        Id = "Tarea 09 (Guia 13)"
        Title = "Recursos Nativos: Camara para Dispositivos y Notificaciones"
        Done = $allCode.Contains("rememberLauncherForActivityResult") -and ($allCode.Contains("TakePicturePreview") -or $allCode.Contains("TakePicture") -or $allCode.Contains("RequestPermission"))
        Guide = "Integrar rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) en nativo/CamaraHelper.kt y alerta con NotificationCompat."
    },
    @{
        Id = "Tarea 10 (Act. 2.5)"
        Title = "Persistencia Local Relacional con Room Database (SQLite)"
        Done = $allCode.Contains("@Entity") -and $allCode.Contains("@Dao") -and $allCode.Contains("@Database")
        Guide = "Configurar Room (@Entity, @Dao, @Database) para almacenar evaluaciones, dispositivos y checklist en SQLite."
    },
    @{
        Id = "EFT-01 (Issue #36)"
        Title = "CRUD completo de diagnosticos: PUT con servicio y test"
        Done = $diagControllerCode.Contains("@PutMapping") -and $diagServiceCode.Contains("actualizar(") -and $readmeCode.Contains("/api/v1/diagnosticos/{id}") -and $readmeCode.Contains('| `PUT` | `/api/v1/diagnosticos/{id}`')
        Guide = "Implementar PUT /api/v1/diagnosticos/{id} en DiagnosticoController y DiagnosticoService, con tests y tabla en README.md."
    },
    @{
        Id = "EFT-04 (Issue #39)"
        Title = "Excepciones especificas con mensajes claros en la UI"
        Done = (Test-Path $mensajeErrorPath) -and (-not $repoCode.Contains("catch (e: Exception)")) -and (-not $vmCode.Contains("localizedMessage"))
        Guide = "Crear MensajeError.kt, capturar excepciones especificas en TioTecRepository y traducir errores en TioTecViewModel."
    },
    @{
        Id = "EFT-05 (Issue #40)"
        Title = "Eliminar diagnosticos tambien en el servidor (DELETE desde app)"
        Done = $apiCode.Contains('@DELETE("api/v1/diagnosticos/{id}")') -and $repoCode.Contains("fun eliminarDiagnosticoRemoto")
        Guide = "Agregar DELETE de diagnosticos en TioTecApiService y eliminarDiagnosticoRemoto en TioTecRepository."
    },
    @{
        Id = "EFT-06 (Issue #41)"
        Title = "Planificacion GitHub Projects Autopilot y documentacion"
        Done = $readmeCode.Contains("github.com/users/NezerkC/projects/5") -and (Test-Path "$docsDir\04-Planificacion-GitHub-Projects-y-CI.md") -and (Test-Path (Join-Path $PSScriptRoot "progreso.ps1"))
        Guide = "Documentar GitHub Projects en reemplazo de Trello y mantener sincronizados auto-progress-tracker.yml y progreso.ps1."
    },
    @{
        Id = "EFT-07 (Issue #42)"
        Title = "Paleta de colores propia MD3 y contraste WCAG AA"
        Done = (-not $colorCode.Contains("Purple80")) -and $themeCode.Contains("dynamicColor: Boolean = false") -and (Test-Path $contrasteTestPath)
        Guide = "Definir paleta propia TioTec en Color.kt, desactivar dynamicColor por defecto y validar contraste WCAG AA en ColoresRiesgoContrasteTest.kt."
    },
    @{
        Id = "EFT-08 (Issue #43)"
        Title = "Limpieza de codigo muerto, guia de defensa EFT y backlog"
        Done = (-not $camaraLauncherCode.Contains("rememberLauncherForActivityResult")) -and (Test-Path "$docsDir\07-Guia-Defensa-EFT.md") -and (Test-Path "$docsDir\08-Backlog-Del-Proyecto.md")
        Guide = "Eliminar launcher sin uso en CamaraLauncher.kt y crear 07-Guia-Defensa-EFT.md y 08-Backlog-Del-Proyecto.md."
    }
)

$doneCount = ($tasks | Where-Object { $_.Done }).Count
$total = $tasks.Count
$pct = [math]::Round(($doneCount / $total) * 100)

Write-Host ""
Write-Host "======================================================================" -ForegroundColor Cyan
Write-Host "  ESTADO AUTOMATICO DE APPTIOTEC (UNIDAD 2 + EFT): $pct% ($doneCount/$total Tareas)" -ForegroundColor Cyan
Write-Host "======================================================================" -ForegroundColor Cyan
Write-Host ""

$nextTask = $null
foreach ($t in $tasks) {
    if ($t.Done) {
        Write-Host "  [LISTO]     $($t.Id): $($t.Title)" -ForegroundColor Green
    } elseif ($null -eq $nextTask) {
        $nextTask = $t
        Write-Host "  [EN CURSO]  $($t.Id): $($t.Title)" -ForegroundColor Yellow
    } else {
        Write-Host "  [PENDIENTE] $($t.Id): $($t.Title)" -ForegroundColor DarkGray
    }
}

Write-Host ""
if ($null -ne $nextTask) {
    Write-Host "----------------------------------------------------------------------" -ForegroundColor Yellow
    Write-Host "  QUE TOCA HACER AHORA ($($nextTask.Id)):" -ForegroundColor Yellow
    Write-Host "  $($nextTask.Guide)" -ForegroundColor White
    Write-Host ""
    Write-Host "  Nota: Al hacer 'git push origin main', GitHub Actions cerrara la tarea" -ForegroundColor Gray
    Write-Host "        automaticamente y asignara el autor del push en GitHub Projects." -ForegroundColor Gray
    Write-Host "----------------------------------------------------------------------" -ForegroundColor Yellow
} else {
    Write-Host "  [EXITO] Todas las tareas de Unidad 2 y cierre EFT estan completadas!" -ForegroundColor Green
}

Write-Host ""
Write-Host "======================================================================" -ForegroundColor Cyan
Write-Host "  QUIEN HIZO QUE (HISTORIAL DE APORTES EN GIT)" -ForegroundColor Cyan
Write-Host "======================================================================" -ForegroundColor Cyan
Write-Host "  Resumen de commits por integrante:" -ForegroundColor White
$authors = git -C $PSScriptRoot shortlog -sn --all
foreach ($line in $authors) {
    Write-Host "   -> $($line.Trim()) commits" -ForegroundColor Green
}
Write-Host ""
Write-Host "  Ultimos 5 avances registrados:" -ForegroundColor White
$recentCommits = git -C $PSScriptRoot log -n 5 --pretty=format:"   [%h] %ad | %an: %s" --date=short
foreach ($c in $recentCommits) {
    Write-Host $c -ForegroundColor Gray
}
Write-Host "======================================================================" -ForegroundColor Cyan
Write-Host ""
