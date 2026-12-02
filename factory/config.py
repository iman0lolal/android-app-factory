from __future__ import annotations

import json
import re
from dataclasses import dataclass
from pathlib import Path


class ConfigError(ValueError):
    """Raised when a project configuration is missing or invalid."""


@dataclass(frozen=True)
class AndroidConfig:
    application_id: str
    min_sdk: int
    compile_sdk: int


@dataclass(frozen=True)
class ProjectConfig:
    schema_version: str
    project_name: str
    display_name: str
    android: AndroidConfig


def load_config(path: Path) -> ProjectConfig:
    try:
        data = json.loads(path.read_text(encoding="utf-8-sig"))
    except OSError as exc:
        raise ConfigError(f"No se pudo leer {path}: {exc}") from None
    except json.JSONDecodeError as exc:
        raise ConfigError(f"JSON inválido en línea {exc.lineno}, columna {exc.colno}.") from None

    if not isinstance(data, dict):
        raise ConfigError("La configuración debe ser un objeto JSON.")
    _allow_only(data, {"schema_version", "project_name", "display_name", "android"}, "configuración")
    if data.get("schema_version") != "1.0":
        raise ConfigError("schema_version debe ser '1.0'.")
    name = data.get("project_name")
    if not isinstance(name, str) or not re.fullmatch(r"[a-z][a-z0-9-]{1,48}", name):
        raise ConfigError("project_name debe usar minúsculas, números o guiones y empezar con una letra.")
    display_name = data.get("display_name", name.replace("-", " ").title())
    if (
        not isinstance(display_name, str)
        or not display_name.strip()
        or len(display_name) > 50
        or any(ord(character) < 32 or ord(character) == 127 for character in display_name)
    ):
        raise ConfigError("display_name debe tener entre 1 y 50 caracteres.")

    android = data.get("android")
    if not isinstance(android, dict):
        raise ConfigError("android debe ser un objeto.")
    _allow_only(android, {"application_id", "min_sdk", "compile_sdk"}, "android")
    app_id = android.get("application_id")
    if not isinstance(app_id, str) or not re.fullmatch(r"[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+", app_id):
        raise ConfigError("android.application_id debe ser un identificador de paquete, por ejemplo com.example.app.")
    min_sdk = android.get("min_sdk")
    compile_sdk = android.get("compile_sdk")
    if not isinstance(min_sdk, int) or isinstance(min_sdk, bool) or min_sdk < 21:
        raise ConfigError("android.min_sdk debe ser un entero igual o superior a 21.")
    if not isinstance(compile_sdk, int) or isinstance(compile_sdk, bool) or compile_sdk < 23:
        raise ConfigError("android.compile_sdk debe ser un entero igual o superior a 23.")
    if min_sdk >= compile_sdk:
        raise ConfigError("android.min_sdk debe ser menor que android.compile_sdk.")
    return ProjectConfig("1.0", name, display_name.strip(), AndroidConfig(app_id, min_sdk, compile_sdk))


def _allow_only(value: dict, allowed: set[str], context: str) -> None:
    unknown = sorted(value.keys() - allowed)
    if unknown:
        raise ConfigError(f"Campos no reconocidos en {context}: {', '.join(unknown)}.")
