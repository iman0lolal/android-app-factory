[CmdletBinding()]
param()

$ErrorActionPreference = "Stop"

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    throw "Git no está disponible en PATH. Ejecuta primero el diagnóstico y configura Git."
}

if (-not (Test-Path "README.md")) {
    throw "Ejecuta este script desde la raíz de android-app-factory (no se encuentra README.md)."
}

if (Test-Path ".git") {
    Write-Output "El repositorio Git ya está inicializado."
} else {
    git init
    if ($LASTEXITCODE -ne 0) { throw "git init ha fallado." }
    git branch -M main
    if ($LASTEXITCODE -ne 0) { throw "No se pudo establecer la rama main." }
    Write-Output "Repositorio Git local inicializado en la rama main."
}

Write-Output ""
Write-Output "Estado actual:"
git status --short --branch
Write-Output ""
Write-Output "Siguiente paso: revisa los archivos y realiza el primer commit manualmente cuando estés conforme:"
Write-Output '  git add .'
Write-Output '  git commit -m "chore: bootstrap Android App Factory"'
