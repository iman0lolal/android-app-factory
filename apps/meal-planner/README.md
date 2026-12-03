# Mesa Mía

Prototipo Android local para elegir los platos que apetecen y convertirlos en un menú con su receta y lista de compra.

## Flujo

1. Elige un menú de 3, 5 o 7 días.
2. Los platos aparecen en orden aleatorio en cada nueva selección. Desliza a la derecha para guardarlo o a la izquierda para pasarlo; también puedes usar los botones.
3. El catálogo incluye 17 platos. Cuando hayas visto todos, vuelven a aparecer los que pasaste —los que ya guardaste no vuelven— hasta completar los días elegidos.
4. La app coloca los platos elegidos en el menú, uno por día.
5. Abre cada receta para ver ingredientes, cantidades y pasos.
6. La lista agrupa ingredientes repetidos y permite marcar lo que ya está en la cesta.

La selección, el menú y las marcas de compra se guardan en el almacenamiento privado de la app. Las fotos están empaquetadas en `app/src/main/res/drawable-nodpi`; no se usa red, cuenta, analítica ni SDK de pagos.

## Catálogo y privacidad

El catálogo y las cantidades son demostrativos y se calculan para dos raciones por receta. No son consejo nutricional ni se adaptan automáticamente a alergias. La primera apertura no crea un menú de ejemplo: la persona elige los platos.

Las fotos se sirven desde archivos locales para que el flujo funcione sin conexión. Sus autores, licencias y fuentes están en [PHOTO_CREDITS.md](PHOTO_CREDITS.md) y se muestran en el detalle de cada receta.

## Compilar y probar

Desde esta carpeta, en PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug lintDebug
```

El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.
