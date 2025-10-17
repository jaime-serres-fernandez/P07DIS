<#
Recorre recursivamente todos los directorios desde la ruta del script (o desde la ruta indicada)
y exporta un JSON con la estructura de directorios (arrays con nombres y rutas). Ideal para que
un LLM lea fácilmente la estructura del proyecto.

Usage:
  # Desde la raíz del repo:
  .\tools\list_dirs.ps1 -Path . -Format json -MaxDepth 5 > dirs.json

  # Obtener texto legible:
  .\tools\list_dirs.ps1 -Path . -Format text

Parámetros:
  -Path: Ruta raíz desde donde listar (default: current directory)
  -Format: 'json' o 'text' (default: json)
  -MaxDepth: Profundidad máxima (default: 10)
#>

param(
    [string] $Path = ".",
    [ValidateSet('json','text')]
    [string] $Format = 'json',
    [int] $MaxDepth = 10
)

function Get-DirectoryTree {
    param(
        [string] $Root,
        [int] $Depth = 0,
        [int] $MaxDepth = 10
    )

    if ($Depth -gt $MaxDepth) { return $null }

    $dirs = Get-ChildItem -Path $Root -Directory -Force -ErrorAction SilentlyContinue | Sort-Object Name
    $items = @()
    foreach ($d in $dirs) {
        $child = Get-DirectoryTree -Root $d.FullName -Depth ($Depth + 1) -MaxDepth $MaxDepth
        $items += [PSCustomObject]@{
            name = $d.Name
            path = (Resolve-Path -LiteralPath $d.FullName).Path
            children = $child
        }
    }
    return $items
}

$rootFull = (Resolve-Path -LiteralPath $Path).Path
$result = [PSCustomObject]@{
    root = $rootFull
    generatedAt = (Get-Date).ToString("o")
    tree = Get-DirectoryTree -Root $rootFull -Depth 0 -MaxDepth $MaxDepth
}

if ($Format -eq 'json') {
    $result | ConvertTo-Json -Depth 100
} else {
    function Print-Tree {
        param($nodes, $indent)
        foreach ($n in $nodes) {
            Write-Output ("$indent- $($n.name) -> $($n.path)")
            if ($n.children) { Print-Tree -nodes $n.children -indent ("  " + $indent) }
        }
    }
    Write-Output "Root: $($result.root)"
    Write-Output "GeneratedAt: $($result.generatedAt)"
    Print-Tree -nodes $result.tree -indent ""
}
