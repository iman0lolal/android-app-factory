from __future__ import annotations

import argparse
import json
import sys
from datetime import date
from pathlib import Path
from urllib.parse import urlparse

SCHEMA_DIR = Path(__file__).with_name("schemas")
SCHEMAS = {"input": "idea-input.schema.json", "report": "research-report.schema.json"}


def _matches_type(value: object, expected: str) -> bool:
    if expected == "object":
        return isinstance(value, dict)
    if expected == "array":
        return isinstance(value, list)
    if expected == "string":
        return isinstance(value, str)
    if expected == "integer":
        return isinstance(value, int) and not isinstance(value, bool)
    if expected == "number":
        return isinstance(value, (int, float)) and not isinstance(value, bool)
    if expected == "boolean":
        return isinstance(value, bool)
    if expected == "null":
        return value is None
    return True


def _validate(value: object, schema: dict, path: str = "$") -> list[str]:
    errors: list[str] = []
    expected = schema.get("type")
    if expected and not _matches_type(value, expected):
        return [f"{path}: se esperaba {expected}"]
    if "const" in schema and value != schema["const"]:
        errors.append(f"{path}: debe ser {schema['const']!r}")
    if "enum" in schema and value not in schema["enum"]:
        errors.append(f"{path}: valor no permitido {value!r}")

    if isinstance(value, str):
        if len(value) < schema.get("minLength", 0):
            errors.append(f"{path}: longitud inferior a {schema['minLength']}")
        fmt = schema.get("format")
        if fmt == "date":
            try:
                date.fromisoformat(value)
            except ValueError:
                errors.append(f"{path}: se esperaba una fecha YYYY-MM-DD")
        elif fmt == "uri":
            parsed = urlparse(value)
            if parsed.scheme not in {"http", "https"} or not parsed.netloc:
                errors.append(f"{path}: se esperaba una URL http o https")

    if isinstance(value, list):
        if len(value) < schema.get("minItems", 0):
            errors.append(f"{path}: contiene menos elementos de los requeridos")
        item_schema = schema.get("items")
        if item_schema:
            for index, item in enumerate(value):
                errors.extend(_validate(item, item_schema, f"{path}[{index}]"))

    if isinstance(value, dict):
        properties = schema.get("properties", {})
        for name in schema.get("required", []):
            if name not in value:
                errors.append(f"{path}: falta el campo {name!r}")
        if schema.get("additionalProperties") is False:
            for name in value.keys() - properties.keys():
                errors.append(f"{path}: campo no reconocido {name!r}")
        for name, child in properties.items():
            if name in value:
                errors.extend(_validate(value[name], child, f"{path}.{name}"))
    return errors


def _validate_source_refs(report: dict) -> list[str]:
    sources = report.get("sources", [])
    if not isinstance(sources, list):
        return []
    source_ids = [source.get("id") for source in sources if isinstance(source, dict)]
    valid_ids = [source_id for source_id in source_ids if isinstance(source_id, str)]
    errors: list[str] = []
    if len(valid_ids) != len(set(valid_ids)):
        errors.append("$.sources: los identificadores deben ser únicos")
    known = set(valid_ids)
    for group in ("alternatives", "monetization_hypotheses"):
        items = report.get(group, [])
        if not isinstance(items, list):
            continue
        for index, item in enumerate(items):
            if not isinstance(item, dict):
                continue
            refs = item.get("evidence_refs", [])
            if not isinstance(refs, list):
                continue
            for source_id in refs:
                if isinstance(source_id, str) and source_id not in known:
                    errors.append(f"$.{group}[{index}]: fuente inexistente {source_id!r}")
    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description="Valida entradas e informes JSON de Researcher.")
    parser.add_argument("kind", choices=SCHEMAS, help="Tipo de documento: input o report")
    parser.add_argument("file", type=Path, help="Ruta del archivo JSON")
    args = parser.parse_args()

    try:
        value = json.loads(args.file.read_text(encoding="utf-8-sig"))
    except (OSError, json.JSONDecodeError) as exc:
        print(f"No se pudo leer JSON: {exc}", file=sys.stderr)
        return 2

    schema = json.loads((SCHEMA_DIR / SCHEMAS[args.kind]).read_text(encoding="utf-8-sig"))
    errors = _validate(value, schema)
    if args.kind == "report" and isinstance(value, dict):
        errors.extend(_validate_source_refs(value))
    if errors:
        print("Documento no válido:")
        for error in errors:
            print(f"- {error}")
        return 1
    print(f"Documento {args.kind} válido: {args.file}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
