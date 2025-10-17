# LIST_DIRS tools

Este directorio contiene herramientas para generar un listado completo de los directorios del proyecto, pensado para que un LLM o cualquier herramienta pueda consumir la estructura desde la raíz.

Archivos:
- `list_dirs.ps1` — Script PowerShell que recorre recursivamente desde la ruta indicada y genera JSON o texto legible.

Uso recomendado (Windows PowerShell):

1) Generar JSON (fácilmente parseable por un LLM):

```powershell
# Ejecuta desde la raíz del repo
.\tools\list_dirs.ps1 -Path . -Format json -MaxDepth 10 > dirs.json
```

2) Mostrar texto legible en consola:

```powershell
.\tools\list_dirs.ps1 -Path . -Format text -MaxDepth 4
```

Consejos para LLMs:
- Si quieres que el LLM analice la estructura, pásale el contenido de `dirs.json`.
- Para evitar demasiado texto, ajusta `-MaxDepth`.

Ejemplo de salida JSON resumida:

{
  "root": "C:\\Users\\taller\\...",
  "generatedAt": "2025-10-16T...",
  "tree": [
    { "name": "src", "path": "...\\src", "children": [ ... ] },
    { "name": "data", "path": "...\\data", "children": [] }
  ]
}

