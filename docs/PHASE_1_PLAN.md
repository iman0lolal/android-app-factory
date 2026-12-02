# Fase 1 — Fundamentos reproducibles

**Objetivo:** dejar una base local y versionada desde la que podamos crear aplicaciones y aprender a construir agentes, sin gastar dinero ni integrar servicios externos antes de necesitarlos.

**Duración orientativa:** 3–5 sesiones de trabajo, dependiendo del estado real del PC. No es una promesa de calendario.

**Estado a 2026-12-03:** auditoría, base Python, Researcher, generador local, plantilla Android Compose y prototipo local `apps/meal-planner` completados; `main` está en un remoto GitHub público. El workflow se ejecuta en push, pull request o manualmente, con acciones oficiales fijadas por SHA y runner Ubuntu estándar gratuito para repositorios públicos. El job remoto anterior terminó correctamente con pruebas y build aprobados. No se ha pagado ni activado facturación.

La propuesta genérica de entitlements está documentada sin dependencias ni pagos. El piloto de comidas ya existe como prototipo local; probarlo con usuarios y decidir si merece una función Premium quedan pendientes.

## Alcance

### 1. Auditoría del entorno

- Ejecutar `scripts/diagnose-windows.ps1`.
- Revisar Git, Python, Codex, Android Studio, JDK, Android SDK, ADB y variables de entorno.
- Identificar versiones y rutas.
- No instalar ni actualizar software hasta decidir qué falta.

**Aceptación:** informe local `environment-report.txt` revisado; inventario con estado detectado/no detectado/no comprobado.

### 2. Repositorio y normas

- Inicializar Git en la carpeta del proyecto.
- Revisar `.gitignore`.
- Confirmar rama principal `main`.
- Crear primer commit solo después de revisar los archivos.
- Conectar GitHub cuando la cuenta/repositorio estén disponibles.

**Aceptación:** `git status` limpio después del commit inicial; ningún secreto ni archivo local sensible versionado.

### 3. Esqueleto del Factory Core

- Crear paquete Python `factory`.
- Añadir CLI mínima con `--help` y `doctor`.
- Añadir configuración de proyecto validada.
- Mantener la primera versión con biblioteca estándar siempre que sea razonable.
- Añadir tests básicos.
- Implementar generación local desde una configuración validada, sin sobrescribir destinos existentes ni permitir rutas fuera del repositorio.

**Aceptación:** cumplida localmente: la CLI ofrece `doctor`, `config-check` y `generate`; el generador personaliza una app Compose y los tests pasan.

### 4. Primer agente: Researcher (diseño, no autonomía ilimitada)

Diseñar un agente que reciba una idea de app y produzca un informe estructurado:
- problema y público objetivo;
- propuesta de valor;
- alternativas y competencia que deben investigarse;
- hipótesis de monetización por suscripción;
- riesgos de políticas/privacidad;
- experimentos de validación;
- recomendación y nivel de confianza.

Se define el contrato de entrada/salida, las herramientas permitidas y el formato de trazas. Implementado con Codex CLI usando el inicio de sesión ChatGPT existente, búsqueda web de solo lectura y sin clave API; está sujeto al cupo del plan.

**Aceptación:** cumplida localmente: esquema JSON validable, ejemplos, validación de referencias y un informe real validado. No inventar métricas ni presentar hipótesis como hechos.

### 5. Preparación Android (solo tras validar el entorno)

- Elegir versiones compatibles de Android Studio, JDK, Android Gradle Plugin, Gradle y Kotlin.
- Crear una app Compose mínima que compile.
- Definir estructura por módulos solo si el tamaño real lo justifica.
- Crear configuración independiente por app.
- Añadir pruebas básicas.

**Aceptación:** cumplida: `testDebugUnitTest assembleDebug` terminó correctamente en local y GitHub Actions. El workflow verifica Python, los esquemas de Researcher y el build de la app generada.

### 6. Preparación de monetización (sin pagos reales)

- Definir interfaz común de entitlement/Premium.
- Documentar productos mensuales/anuales por app.
- Diseñar paywall con opción de restaurar compras y enlaces legales.
- Integrar RevenueCat únicamente en sandbox cuando exista una app piloto y las cuentas estén preparadas.
- Nunca almacenar claves en el repositorio.

La propuesta inicial del contrato común y del paywall vive en `docs/MONETIZATION_DESIGN.md`. El piloto elegido es `apps/meal-planner`; el SDK, los productos y el paywall quedan pendientes de validar el producto y su beneficio Premium.

**Aceptación:** flujo de acceso Premium comprobable en entorno de pruebas; sin transacciones reales durante la Fase 1.

## Fuera de alcance

- Publicación en producción.
- Automatización de reseñas, instalaciones o testers.
- Sistema multiagente autónomo.
- Dashboard complejo.
- Backend propio para funciones que puedan resolverse localmente.
- Campañas de adquisición pagadas.
- Cambios automáticos de precios o productos.

## Orden recomendado

1. Auditoría.
2. Git y documentación.
3. Esqueleto Python y tests.
4. Diseño del agente Researcher.
5. Validación del toolchain Android.
6. App Compose mínima.
7. Contrato de monetización y sandbox.

## Riesgos y controles

| Riesgo | Control |
|---|---|
| Incompatibilidad de JDK/Gradle/AGP | Fijar versiones compatibles y documentarlas |
| Exceso de arquitectura prematura | Primera versión pequeña, sin framework multiagente |
| Exposición de credenciales | `.gitignore`, variables locales y secretos de CI |
| Costes de IA inesperados | Límites de uso y aprobación antes de llamadas de pago |
| Aplicaciones repetitivas | Revisión de valor y diferenciación por producto |
| Pruebas de Play inválidas | Testers reales y seguimiento transparente |

## Entregables de la Fase 1

- Repositorio Git local.
- README y documentación de arquitectura.
- Informe de entorno Windows.
- CLI Python inicial y tests.
- Especificación del agente Researcher.
- App Android Compose mínima compilable.
- Decisión documentada sobre monetización sandbox.
