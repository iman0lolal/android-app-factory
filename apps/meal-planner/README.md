# Menú de la Semana

Prototipo Android para planificar comidas de lunes a domingo en un hogar pequeño y preparar una lista de compra.

## Qué permite hacer

- Asignar un plato distinto a comida y cena cada día.
- Cambiar o vaciar las asignaciones.
- Sumar ingredientes compartidos de los platos seleccionados.
- Marcar lo que ya se ha comprado.
- Conservar el plan y las marcas en el almacenamiento privado de la app.

La primera apertura carga un menú de ejemplo para que la lista tenga contenido. Las cantidades son orientativas y deben ajustarse al hogar. No ofrece consejos de salud ni recoge información de salud.

## Privacidad y alcance

No hay cuentas, permisos de red, analítica, servicios externos ni compras. Los datos se guardan en `SharedPreferences` privadas de Android; las copias de seguridad del sistema están desactivadas para esta app. El catálogo y sus cantidades son datos de demostración, no una recomendación nutricional.

`SharedPreferences` evita añadir una dependencia para un plan pequeño y local. Si el producto crece y necesita migraciones o consultas, se podrá reevaluar almacenamiento estructurado.

## Compilar y probar

Desde esta carpeta, en PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.
