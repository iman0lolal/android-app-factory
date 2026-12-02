# Android App Factory

Fábrica personal para investigar, diseñar, construir, probar y preparar la publicación de varias aplicaciones Android con ayuda de IA.

**Objetivo:** reutilizar infraestructura y automatizaciones sin convertir las aplicaciones en clones de escaso valor. Cada app debe tener una propuesta, funcionalidad, identidad y ficha propias.

## Estado del proyecto

- [x] Definición inicial del proyecto y arquitectura.
- [x] Auditoría del entorno Windows: JDK 21, Android Studio, SDK y ADB comprobados.
- [x] Repositorio Git inicializado en `main` y sincronizado con el remoto público `iman0lolal/android-app-factory`.
- [x] Base del orquestador Python: configuración, CLI `doctor` y `config-check`.
- [x] Generador local desde la plantilla Compose.
- [x] Primer agente didáctico: `Researcher`, ejecutado mediante sesión Codex de ChatGPT.
- [x] Plantilla Android Kotlin + Jetpack Compose.
- [x] Prueba unitaria y APK debug compilados localmente.
- [x] Piloto elegido: planificador semanal de comidas para hogares pequeños.
- [x] Prototipo local Compose con plan semanal, ingredientes sumados y lista guardada en el dispositivo.
- [x] CI remoto en push y pull request, con runner público gratuito y acciones fijadas por SHA.
- [x] CI remoto verificado en GitHub Actions con build Android y pruebas aprobados.
- [x] Propuesta de contrato Premium documentada sin SDK ni pagos.
- [ ] Validar el prototipo con usuarios antes de decidir si existe un beneficio Premium.
- [ ] Integración de suscripciones con RevenueCat en sandbox.
- [ ] Preparación de publicación en Google Play.

## Principios

1. **Aprender construyendo:** Codex implementa, pero explica decisiones, conceptos y cambios.
2. **Primero una vertical slice:** demostrar el flujo completo con una app piloto antes de escalar.
3. **No asumir instalaciones:** auditar Windows antes de instalar o actualizar herramientas.
4. **Seguridad por defecto:** no guardar tokens, claves de firma, contraseñas ni archivos privados en Git.
5. **Autonomía con límites:** los agentes pueden investigar, proponer y ejecutar tareas locales acotadas; publicación, pagos, compras y cambios destructivos requieren aprobación humana.
6. **Calidad y diferenciación:** reutilizar componentes técnicos, no duplicar aplicaciones sin valor propio.
7. **Coste controlado:** empezar con herramientas gratuitas y servicios en sus planes gratuitos.

## Arquitectura prevista

- `factory/`: orquestador y lógica común.
- `agents/`: agentes especializados; el primero será `Researcher`.
- `templates/android-compose/`: plantilla Android común.
- `apps/`: manifiestos y configuración de cada producto.
- `docs/`: decisiones, arquitectura y planes.
- `scripts/`: diagnóstico y utilidades locales.

La primera versión evitará introducir un framework multiagente complejo. Empezaremos con un agente Python pequeño, herramientas explícitas, entradas/salidas estructuradas y trazas legibles. Después podremos añadir coordinación multiagente si aporta valor.

## Comandos locales

Desde la carpeta del repositorio, PowerShell:

```powershell
python -m factory doctor
python -m factory config-check factory.json
python -m factory generate --config examples/apps/task-planner.json
python -m factory generate --config examples/apps/meal-planner.json
```

`generate` crea `apps/<project_name>` desde `templates/android-compose`. Se niega a sobrescribir una carpeta o escribir fuera del repositorio, y excluye cachés y registros locales. La app generada puede compilarse con `apps/<project_name>/gradlew.bat testDebugUnitTest assembleDebug`.

El piloto actual está en `apps/meal-planner`. Su alcance local y sus decisiones de privacidad están en `apps/meal-planner/README.md`.

## Stack validado para la Fase 1

| Área | Elección inicial | Cuándo incorporarla |
|---|---|---|
| Agente/orquestador | Python estándar y Codex CLI con sesión ChatGPT | Fase inicial |
| Datos locales | JSON al principio; SQLite cuando haga falta | Fase inicial |
| Android | Kotlin + Jetpack Compose | Plantilla y app generada compiladas localmente |
| Construcción | Gradle 8.13 + Android Gradle Plugin 8.13.2 | Versiones fijadas y build local verificado |
| Suscripciones | Google Play Billing + RevenueCat | Cuando exista una app piloto |
| Analítica/errores | Firebase Analytics + Crashlytics | Cuando haya un producto que medir |
| CI | GitHub Actions | Tras conseguir builds reproducibles |
| Publicación | Fastlane / Google Play Developer API | Tras validar el flujo manual |

La plantilla fija Android Gradle Plugin 8.13.2, Gradle 8.13, Kotlin 2.3.20, Compose BOM 2025.10.00, Activity Compose 1.11.0 y SDK 36. AGP 8.13 soporta hasta API 36.1; la combinación se verificó con el JDK 21 instalado. Se mantuvo una generación anterior de Compose porque las dependencias más nuevas pedían SDK 37 y AGP 9.1.

## Puesta en marcha en Windows

El checkout actual está en `X:\android-app-factory`. Abre esa carpeta en Codex o PowerShell. Para clonar una copia nueva:

```powershell
git clone https://github.com/iman0lolal/android-app-factory.git
Set-Location .\android-app-factory
```

1. Ejecutar el diagnóstico:

   ```powershell
   .\scripts\diagnose-windows.ps1
   ```

2. Revisar `environment-report.txt`.
3. Si se descargó como ZIP en vez de clonar, inicializar Git local:

   ```powershell
   .\scripts\initialize-repo.ps1
   ```

4. Abrir la carpeta en Codex y pedirle que lea `AGENTS.md`, `docs/PHASE_1_PLAN.md` y `environment-report.txt` antes de modificar nada. La instalación actual usa Android Studio con su JDK 21 integrado y el SDK local; `JAVA_HOME`, `ANDROID_HOME` y `ANDROID_SDK_ROOT` están configurados para el usuario de Windows.

## Seguridad

No subir nunca:

- `local.properties`
- `google-services.json`
- archivos `.jks`, `.keystore` o claves privadas
- `.env` con secretos
- tokens de GitHub, RevenueCat o Google Play
- datos personales de testers

Las credenciales de CI se guardarán en GitHub Actions Secrets cuando llegue el momento.

## Documentación

- [Plan de Fase 1](docs/PHASE_1_PLAN.md)
- [Arquitectura inicial](docs/ARCHITECTURE.md)
- [Instrucciones para Codex](AGENTS.md)
- [Diseño inicial de Researcher](agents/researcher/README.md)
- [Diseño de monetización sin pagos](docs/MONETIZATION_DESIGN.md)
- [Primer encargo para Codex](CODEX_FIRST_TASK.md)

## Nota sobre Google Play

La cuenta de desarrollador del proyecto está sujeta al requisito de prueba cerrada aplicable a cuentas personales creadas después del 13 de noviembre de 2023: al menos 12 testers inscritos continuamente durante 14 días antes de solicitar acceso a producción. La fábrica puede ayudar a coordinar y documentar pruebas reales, pero no debe simular testers ni actividad.
