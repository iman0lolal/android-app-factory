# Arquitectura inicial

## Vista lógica

```text
Idea
  |
  v
Researcher Agent
  |-- instrucciones
  |-- modelo (Codex con sesión ChatGPT)
  |-- herramientas explícitas
  |-- estado/trazas
  v
Informe estructurado
  |
  v
App Specification (JSON validado)
  |
  v
Project Generator
  |
  +--> Android Kotlin + Compose template
  +--> Configuración por aplicación
  +--> Tests y build
  |
  v
Quality Gate
  |
  v
Preparación de release (requiere aprobación)
```

## Separación de responsabilidades

- **Factory Core:** orquestación, configuración, validación y trazas.
- **Agentes:** tareas acotadas con instrucciones y herramientas declaradas.
- **Plantillas:** código Android compartido.
- **Apps:** manifiestos y recursos propios de cada producto.
- **Integraciones:** RevenueCat, Firebase y Google Play, aisladas detrás de interfaces/configuración.

## Researcher

No será simplemente un prompt que devuelve texto. Para aprender el concepto de agente, tendrá:

1. Una meta concreta: evaluar una idea de aplicación.
2. Instrucciones y límites.
3. Herramienta explícita de búsqueda web, de solo lectura.
4. Un esquema de salida validable.
5. Trazas de pasos y herramientas.
6. Criterio de parada, validación local y revisión humana.

No debe inventar tamaño de mercado, descargas, ingresos ni datos de competidores. Cada afirmación externa deberá tener fuente y fecha cuando se habilite la investigación web.

## Principios de seguridad

- Las herramientas tienen permisos mínimos.
- Los argumentos se validan antes de ejecutar acciones.
- Las salidas externas se tratan como datos no confiables.
- Las acciones irreversibles o públicas requieren aprobación.
- Los secretos nunca se incluyen en prompts, logs o commits.

## Entrega inicial de Researcher

La especificación detallada y sus ejemplos viven en `agents/researcher/README.md`. El primer entregable define contratos JSON de entrada y salida y un validador local de biblioteca estándar. Incluye `agents/researcher/run.py`, que invoca Codex CLI con la sesión ChatGPT existente y búsqueda web. No usa claves ni API facturada por separado; consume el cupo incluido en el plan. La ejecución es temporal, de solo lectura y valida la respuesta antes de guardarla.

## Generador de proyectos

`factory generate` valida un manifiesto JSON, copia la plantilla Compose, adapta nombre visible, identificador Android y paquete Kotlin, y guarda el resultado dentro del repositorio. La salida debe ser una carpeta nueva: nunca sobrescribe un proyecto existente y no copia cachés ni registros locales. La configuración de muestra es `examples/apps/task-planner.json`.

## Entitlements y suscripciones

El piloto actual es `apps/meal-planner`: mantiene plan y lista de compra en almacenamiento privado local, sin cuenta, red ni SDK de pago. La propuesta de interfaz común sin pagos y sus límites están en `docs/MONETIZATION_DESIGN.md`. No se añade un SDK de compra hasta validar el prototipo y definir un beneficio Premium; cualquier integración futura deberá probarse en sandbox.
