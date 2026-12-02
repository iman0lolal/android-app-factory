from __future__ import annotations

import argparse
import sys
from pathlib import Path

from factory.config import ConfigError, load_config
from factory.doctor import inspect_environment


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(prog="factory", description="Herramientas locales de Android App Factory.")
    commands = parser.add_subparsers(dest="command", required=True)
    commands.add_parser("doctor", help="Revisa el entorno local de Android App Factory")
    config_parser = commands.add_parser("config-check", help="Valida un archivo de configuración JSON")
    config_parser.add_argument("file", type=Path)
    args = parser.parse_args(argv)

    if args.command == "doctor":
        lines, problems = inspect_environment()
        print("=== Android App Factory: doctor ===")
        for line in lines:
            print(f"[OK] {line}")
        for problem in problems:
            print(f"[FALTA] {problem}")
        print("Entorno listo." if not problems else f"Revisar {len(problems)} elemento(s).")
        return 0 if not problems else 1

    try:
        config = load_config(args.file)
    except ConfigError as exc:
        print(f"Configuración no válida: {exc}", file=sys.stderr)
        return 1
    print(f"Configuración válida: {config.project_name} ({config.android.application_id})")
    return 0
