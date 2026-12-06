# Cómo ejecutar (desde la carpeta que contiene "flows")

Local, los 18:      maestro test flows/
Local, uno solo:    maestro test flows/CP-01.yaml
Solo un CU:         maestro test flows/ --include-tags=CU-01
Solo exitosos:      maestro test flows/ --include-tags=exitoso
Reporte HTML:       maestro test flows/ --format=html --output=reporte.html

Maestro Cloud:      maestro cloud --api-key TU_API_KEY --app-file app/build/outputs/apk/debug/app-debug.apk flows/
