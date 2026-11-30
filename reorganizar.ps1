# Reorganiza el repo de Acceso a Datos por evaluaciones y temas.
# Usa "git mv" para que se conserve el historial de cada proyecto.
# Ejecutar con IntelliJ CERRADO, desde la carpeta raiz del repo:
#   powershell -ExecutionPolicy Bypass -File .\reorganizar.ps1

Set-Location -LiteralPath $PSScriptRoot

if (-not (Test-Path '.git')) { throw 'Este script debe estar en la raiz del repo (donde esta .git).' }
if (-not (Get-Command git -ErrorAction SilentlyContinue)) { throw 'No encuentro git en el PATH.' }

$t1 = '1-Evaluacion/Tema-1-Ficheros'
$t2 = '1-Evaluacion/Tema-2-JDBC'
New-Item -ItemType Directory -Force -Path $t1, $t2 | Out-Null

$movimientos = [ordered]@{
    'Practica_Integradora' = $t1
    'ACDT-JDBC'            = $t2
    'ConexionJDBC'         = $t2
    'Cierre_Comisiones'    = $t2
}

foreach ($proyecto in $movimientos.Keys) {
    $destino = "$($movimientos[$proyecto])/$proyecto"
    if (Test-Path $proyecto) {
        Write-Host "Moviendo $proyecto -> $destino"
        git mv $proyecto $destino
        if ($LASTEXITCODE -ne 0) { throw "git mv fallo con $proyecto" }
        # Lo que no estaba versionado (target, etc.) se queda atras: lo movemos a mano
        if (Test-Path $proyecto) {
            Get-ChildItem -LiteralPath $proyecto -Force | Move-Item -Destination $destino -Force
            Remove-Item -LiteralPath $proyecto -Recurse -Force
        }
    } else {
        Write-Host "No encuentro $proyecto (quizas ya estaba movido), lo salto."
    }
}

# Copia duplicada de la practica de flotas descargada de GitHub
$duplicado = 'Practica-Gestion-de-Flotas-Vicente-Espadas-main'
if (Test-Path $duplicado) {
    Write-Host "Quitando la copia duplicada $duplicado"
    git rm -r -q --ignore-unmatch $duplicado
    if (Test-Path $duplicado) { Remove-Item -LiteralPath $duplicado -Recurse -Force }
}

# Dejar de versionar compilados y config local (ya estan en .gitignore)
git ls-files |
    Where-Object { $_ -match '(^|/)target/|\.idea/(workspace|dataSources\.local)\.xml$' } |
    ForEach-Object { git rm -q --cached -- $_ }

# Actualizar las rutas de los pom.xml que IntelliJ tiene registradas
$misc = '.idea/misc.xml'
if (Test-Path $misc) {
    $xml = [IO.File]::ReadAllText((Resolve-Path $misc))
    $xml = $xml -replace '\s*<option value="\$PROJECT_DIR\$/Practica-Gestion-de-Flotas-Vicente-Espadas-main/pom.xml" />', ''
    foreach ($proyecto in $movimientos.Keys) {
        $xml = $xml.Replace("`$PROJECT_DIR`$/$proyecto/pom.xml", "`$PROJECT_DIR`$/$($movimientos[$proyecto])/$proyecto/pom.xml")
    }
    [IO.File]::WriteAllText((Resolve-Path $misc), $xml, (New-Object Text.UTF8Encoding($false)))
}

git add -A
git commit -m "Reorganizacion del repo por evaluaciones y temas"
if ($LASTEXITCODE -ne 0) { throw 'El commit ha fallado, revisa git status.' }

Write-Host ""
Write-Host "Listo. Revisa el resultado con 'git status' / 'git log --stat -1' y luego haz 'git push'."
Write-Host "Al abrir IntelliJ: panel Maven -> 'Reload All Maven Projects'."
Write-Host "Puedes borrar este script cuando quieras (git rm reorganizar.ps1)."
