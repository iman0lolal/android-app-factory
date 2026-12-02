[CmdletBinding()]
param(
    [string]$OutputPath = (Join-Path (Get-Location) "environment-report.txt")
)

$ErrorActionPreference = "Continue"
$lines = New-Object System.Collections.Generic.List[string]

function Add-Line([string]$Text) {
    $lines.Add($Text)
    Write-Output $Text
}

function Get-CommandInfo([string]$Name, [string[]]$VersionArgs = @("--version")) {
    $cmd = Get-Command $Name -ErrorAction SilentlyContinue
    if (-not $cmd) {
        return [PSCustomObject]@{ Status = "NO DETECTADO"; Path = ""; Version = "" }
    }

    $path = $cmd.Source
    $version = ""
    try {
        $raw = & $Name @VersionArgs 2>&1 | Select-Object -First 2
        $version = ($raw | ForEach-Object { "$_" }) -join " "
    } catch {
        $version = "Detectado; no se pudo leer versión"
    }
    return [PSCustomObject]@{ Status = "DETECTADO"; Path = $path; Version = $version }
}

Add-Line "ANDROID APP FACTORY - DIAGNOSTICO WINDOWS"
Add-Line ("Fecha: " + (Get-Date -Format "yyyy-MM-dd HH:mm:ss zzz"))
Add-Line ("Equipo: " + $env:COMPUTERNAME)
Add-Line ("Usuario Windows: " + $env:USERNAME)
Add-Line ("PowerShell: " + $PSVersionTable.PSVersion)
Add-Line ""

$checks = @(
    @{ Name = "git"; Args = @("--version") },
    @{ Name = "python"; Args = @("--version") },
    @{ Name = "py"; Args = @("--version") },
    @{ Name = "codex"; Args = @("--version") },
    @{ Name = "java"; Args = @("-version") },
    @{ Name = "gradle"; Args = @("--version") },
    @{ Name = "adb"; Args = @("version") },
    @{ Name = "sdkmanager"; Args = @("--version") },
    @{ Name = "node"; Args = @("--version") },
    @{ Name = "npm"; Args = @("--version") },
    @{ Name = "gh"; Args = @("--version") }
)

Add-Line "=== COMANDOS ==="
foreach ($item in $checks) {
    $info = Get-CommandInfo -Name $item.Name -VersionArgs $item.Args
    Add-Line ("[{0}] {1}" -f $info.Status, $item.Name)
    if ($info.Path) { Add-Line ("  Ruta: " + $info.Path) }
    if ($info.Version) { Add-Line ("  Version: " + $info.Version) }
}

Add-Line ""
Add-Line "=== VARIABLES DE ENTORNO ==="
foreach ($name in @("JAVA_HOME", "ANDROID_HOME", "ANDROID_SDK_ROOT")) {
    $value = [Environment]::GetEnvironmentVariable($name)
    if ($value) { Add-Line ("{0}={1}" -f $name, $value) }
    else { Add-Line ("{0}=NO DEFINIDA" -f $name) }
}

Add-Line ""
Add-Line "=== RUTAS ANDROID CONOCIDAS ==="
$candidates = @(
    (Join-Path $env:LOCALAPPDATA "Android\Sdk"),
    (Join-Path $env:ProgramFiles "Android\Android Studio"),
    (Join-Path $env:LOCALAPPDATA "Programs\Android Studio")
) | Where-Object { $_ -and $_.Trim() -ne "" }

foreach ($path in $candidates) {
    if (Test-Path $path) { Add-Line ("[EXISTE] " + $path) }
    else { Add-Line ("[NO ENCONTRADA] " + $path) }
}

Add-Line ""
Add-Line "=== NOTAS ==="
Add-Line "Este diagnóstico es de solo lectura: no instala, actualiza ni modifica herramientas."
Add-Line "La detección por PATH no garantiza que una herramienta esté configurada correctamente."
Add-Line "Revisar manualmente Android Studio, SDK Manager, licencias y versiones compatibles."
Add-Line "No se han consultado ni mostrado tokens, contraseñas ni claves privadas."

$parent = Split-Path -Parent $OutputPath
if ($parent -and -not (Test-Path $parent)) {
    New-Item -ItemType Directory -Path $parent -Force | Out-Null
}
$lines | Set-Content -Path $OutputPath -Encoding UTF8
Write-Output ""
Write-Output ("Informe guardado en: " + $OutputPath)
