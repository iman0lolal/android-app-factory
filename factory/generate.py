from __future__ import annotations

import json
import os
import re
import shutil
import tempfile
from html import escape
from pathlib import Path

from factory.config import ProjectConfig


REPOSITORY_ROOT = Path(__file__).resolve().parents[1]
TEMPLATE_ROOT = REPOSITORY_ROOT / "templates" / "android-compose"
TEMPLATE_PACKAGE = "com.example.androidappfactory"


class GeneratorError(ValueError):
    """Raised when a template cannot be generated safely."""


def generate_project(config: ProjectConfig, destination: Path, *, repository_root: Path = REPOSITORY_ROOT) -> Path:
    root = repository_root.resolve()
    target = destination if destination.is_absolute() else root / destination
    target = target.resolve()
    if target == root or not target.is_relative_to(root):
        raise GeneratorError("La ruta de salida debe permanecer dentro del repositorio.")
    if target.exists() or target.is_symlink():
        raise GeneratorError(f"La ruta ya existe y no se sobrescribirá: {target}")
    if not TEMPLATE_ROOT.is_dir():
        raise GeneratorError(f"No se encontró la plantilla Android: {TEMPLATE_ROOT}")

    target.parent.mkdir(parents=True, exist_ok=True)
    staging = Path(tempfile.mkdtemp(prefix=".factory-generate-", dir=target.parent))
    staged_project = staging / config.project_name
    try:
        ignored = shutil.ignore_patterns(
            ".gradle",
            "build",
            "*.log",
            "local.properties",
            ".idea",
            "captures",
            ".externalNativeBuild",
            ".cxx",
        )
        shutil.copytree(TEMPLATE_ROOT, staged_project, ignore=ignored)
        _move_kotlin_packages(staged_project, config.android.application_id, staging)
        _customize_project(staged_project, config)
        os.rename(staged_project, target)
    except GeneratorError:
        raise
    except (OSError, UnicodeError) as exc:
        raise GeneratorError(f"No se pudo generar el proyecto ({type(exc).__name__}).") from None
    finally:
        shutil.rmtree(staging, ignore_errors=True)
    return target


def _move_kotlin_packages(project: Path, application_id: str, staging: Path) -> None:
    new_package_parts = Path(*application_id.split("."))
    old_package_parts = Path(*TEMPLATE_PACKAGE.split("."))
    for source_set in ("main", "test"):
        java_root = project / "app" / "src" / source_set / "java"
        old_package = java_root / old_package_parts
        new_package = java_root / new_package_parts
        if not old_package.is_dir():
            raise GeneratorError(f"La plantilla no contiene el paquete esperado: {old_package}")
        if old_package == new_package:
            continue

        temporary_package = staging / f"package-{source_set}"
        temporary_package.mkdir()
        for source in old_package.rglob("*"):
            if source.is_file():
                copied = temporary_package / source.relative_to(old_package)
                copied.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(source, copied)
        shutil.rmtree(old_package)
        new_package.mkdir(parents=True, exist_ok=True)
        for source in temporary_package.rglob("*"):
            if source.is_file():
                target = new_package / source.relative_to(temporary_package)
                target.parent.mkdir(parents=True, exist_ok=True)
                shutil.move(str(source), target)
        shutil.rmtree(temporary_package)


def _customize_project(project: Path, config: ProjectConfig) -> None:
    app_id = config.android.application_id
    display_name = config.display_name
    kotlin_string = json.dumps(display_name, ensure_ascii=False).replace("$", "\\$")
    replacements = {
        'namespace = "com.example.androidappfactory"': f'namespace = "{app_id}"',
        'applicationId = "com.example.androidappfactory"': f'applicationId = "{app_id}"',
        'rootProject.name = "android-compose-template"': f'rootProject.name = "{config.project_name}"',
        "    compileSdk = 36": f"    compileSdk = {config.android.compile_sdk}",
        "        minSdk = 23": f"        minSdk = {config.android.min_sdk}",
        "        targetSdk = 36": f"        targetSdk = {config.android.compile_sdk}",
        'Text("Android App Factory"': f"Text({kotlin_string}",
        'greetingMessage("Researcher")': f"greetingMessage({kotlin_string})",
    }
    for path in project.rglob("*"):
        if not path.is_file() or path.suffix not in {".kts", ".kt", ".xml", ".md"}:
            continue
        text = path.read_text(encoding="utf-8-sig")
        if path.suffix == ".kt" and text.startswith("package "):
            text = re.sub(r"^package [^\r\n]+", f"package {app_id}", text, count=1)
        for old, new in replacements.items():
            if old.startswith("Text(") or old.startswith("greetingMessage("):
                if path.name != "MainActivity.kt":
                    continue
            text = text.replace(old, new)
        if path.name == "strings.xml":
            text = re.sub(
                r"(<string name=\"app_name\">).*?(</string>)",
                lambda match: match.group(1) + escape(display_name, quote=False) + match.group(2),
                text,
                count=1,
            )
        path.write_text(text, encoding="utf-8", newline="\n")
