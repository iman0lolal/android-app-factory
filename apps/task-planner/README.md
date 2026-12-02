# Android Compose template

Plantilla Android mínima con Kotlin y Jetpack Compose. Versiones fijadas: Android Gradle Plugin 8.13.2, Gradle 8.13, Kotlin 2.3.20, Compose BOM 2025.10.00, Activity Compose 1.11.0 y SDK 36. El JDK de compilación se fija en Java 17; el JDK 21 instalado es compatible.

Desde esta carpeta, en PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

La primera ejecución descarga Gradle y las dependencias públicas de Android. No requiere instalar Gradle globalmente ni usar cuentas de pago. El APK de depuración se genera en `app/build/outputs/apk/debug/`.
