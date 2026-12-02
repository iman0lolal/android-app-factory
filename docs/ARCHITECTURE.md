# Arquitectura inicial

## Vista lógica

```text
Idea
  |
  v
Researcher Agent
  |-- instrucciones
  |-- modelo (proveedor por decidir)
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

## Primer agente: Researcher

No será simplemente un prompt que devuelve texto. Para aprender el concepto de agente, tendrá:

1. Una meta concreta: evaluar una idea de aplicación.
2. Instrucciones y límites.
3. Herramientas explícitas (inicialmente búsqueda/investigación solo cuando se configure un proveedor).
4. Un esquema de salida validable.
5. Trazas de pasos y herramientas.
6. Criterio de parada y revisión humana.

No debe inventar tamaño de mercado, descargas, ingresos ni datos de competidores. Cada afirmación externa deberá tener fuente y fecha cuando se habilite la investigación web.

## Principios de seguridad

- Las herramientas tienen permisos mínimos.
- Los argumentos se validan antes de ejecutar acciones.
- Las salidas externas se tratan como datos no confiables.
- Las acciones irreversibles o públicas requieren aprobación.
- Los secretos nunca se incluyen en prompts, logs o commits.

## Entrega inicial de Researcher

La especificación detallada y sus ejemplos viven en `agents/researcher/README.md`. El primer entregable define contratos JSON de entrada y salida y un validador local de biblioteca estándar. Incluye `agents/researcher/run.py`, que invoca Codex CLI con la sesión ChatGPT existente y búsqueda web. No usa claves ni API facturada por separado; consume el cupo incluido en el plan. La ejecución es temporal, de solo lectura y valida la respuesta antes de guardarla.
