# Researcher: diseño inicial

## Objetivo

Evaluar una idea de aplicación y devolver un informe estructurado que ayude a decidir qué investigar o validar después. Researcher no decide por el usuario ni presenta conjeturas como hechos.

## Conceptos en esta implementación

- **Modelo:** Codex ejecutado en el equipo mediante la sesión de ChatGPT ya iniciada. No se configura `OPENAI_API_KEY` ni se llama a la API facturada por separado.
- **Prompt e instrucciones:** objetivo, contexto y límites que guiarán al modelo cuando se conecte. Este documento define esas reglas; por sí solo no ejecuta un agente.
- **Agente:** `run.py` conecta modelo, instrucciones, herramienta web permitida, estado de la ejecución y un criterio de parada. El validador local también puede ejecutarse por separado.
- **Herramientas:** búsqueda web de Codex en modo de solo lectura. Cada fuente se incluye en el resultado; debe revisarse si respalda realmente la afirmación.
- **Estado/memoria:** idea, hallazgos, fuentes y trazas viven en la ejecución y el informe local. No hay memoria persistente compartida entre ejecuciones.
- **Bucle:** validar idea → consultar web → redactar JSON estructurado → validar esquema y citas → guardar informe nuevo o detenerse con error.

## Límites

- No inventar tamaño de mercado, descargas, ingresos, competencia ni resultados de experimentos.
- Marcar monetización y oportunidades como hipótesis si no hay evidencia.
- Citar cada hallazgo externo con una fuente y fecha de consulta.
- Separar hechos aportados por el usuario, observaciones con fuentes e hipótesis.
- No ejecutar cambios, publicar, contactar personas ni gastar dinero.
- Si faltan datos o fuentes, decirlo y reducir la confianza.
- La recomendación es orientativa; la decisión final corresponde a una persona.

## Contrato

`schemas/idea-input.schema.json` define la entrada y `schemas/research-report.schema.json` el informe. Los ejemplos están en `examples/researcher/`. El validador de la biblioteca estándar verifica estructura, formatos sencillos y referencias a fuentes; no comprueba que una fuente sea verdadera o que respalde realmente una afirmación.

## Límites operativos y decisiones pendientes

1. El uso depende del cupo incluido en ChatGPT/Codex; no compres créditos ni habilites facturación si se agota.
2. Elegir fuentes preferentes y revisar manualmente las citas y su pertinencia.
3. Decidir si una ejecución podrá pedir aclaraciones o solo reportar información faltante.

## Integración con Codex

`run.py` invoca el Codex CLI ya instalado, autenticado con ChatGPT. Usa la búsqueda web activa de Codex (`--search`), exige salida JSON según el esquema del informe, ejecuta en modo `read-only` y borra la sesión temporal al terminar. No usa `OPENAI_API_KEY` ni llama a la API de OpenAI facturada por separado; si detecta una clave o endpoint API en el entorno, se detiene.

La ejecución consume el cupo de uso de Codex incluido en el plan de ChatGPT. Si ese cupo se agota, no compres créditos ni habilites facturación para continuar. La idea se envía al modelo de Codex para elaborar el informe. El programa no guarda el informe si no pasa el esquema o si no contiene fuentes citadas, y no sobrescribe salidas existentes.

```powershell
python .\agents\researcher\run.py .\examples\researcher\idea-input.json .\researcher-reports\report.json
```

La integración ya se ejecutó con el ejemplo y el informe pasó la validación local. Las fuentes y sus enlaces todavía deben revisarse: la validación comprueba formato y referencias, no que cada fuente respalde fielmente cada afirmación.
