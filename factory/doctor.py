from __future__ import annotations

import os
import shutil
import subprocess
import sys
from pathlib import Path


def _version(command: list[str]) -> str | None:
    try:
        result = subprocess.run(command, capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=10, check=False)
    except (OSError, subprocess.TimeoutExpired):
        return None
    if result.returncode != 0:
        return None
    text = (result.stdout + " " + result.stderr).strip().splitlines()
    return text[0].strip() if text else "disponible"


def inspect_environment() -> tuple[list[str], list[str]]:
    lines = [f"Python: {sys.version.split()[0]}"]
    problems: list[str] = []

    java = shutil.which("java")
    if java:
        version = _version([java, "-version"])
        lines.append(f"Java: {version or 'no ejecutable'} ({java})")
        if not version:
            problems.append("Java está en PATH pero no pudo arrancar.")
    else:
        problems.append("No se encontró java en PATH.")

    sdk_value = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    sdk = Path(sdk_value) if sdk_value else None
    if sdk and sdk.is_dir():
        lines.append(f"Android SDK: {sdk}")
        for relative, label in ((Path("platform-tools") / "adb.exe", "ADB"), (Path("cmdline-tools") / "latest" / "bin" / "sdkmanager.bat", "SDK Manager")):
            path = sdk / relative
            if path.is_file():
                version = _version([str(path), "version"] if label == "ADB" else [str(path), "--version"])
                lines.append(f"{label}: {version or 'disponible'}")
            else:
                problems.append(f"Falta {label}: {path}.")
        platforms = sdk / "platforms"
        builds = sdk / "build-tools"
        if platforms.is_dir():
            lines.append("Plataformas: " + (", ".join(sorted(path.name for path in platforms.iterdir() if path.is_dir())) or "ninguna"))
        else:
            problems.append("Falta la carpeta platforms del Android SDK.")
        if builds.is_dir():
            lines.append("Build Tools: " + (", ".join(sorted(path.name for path in builds.iterdir() if path.is_dir())) or "ninguna"))
        else:
            problems.append("Falta la carpeta build-tools del Android SDK.")
    else:
        problems.append("ANDROID_HOME/ANDROID_SDK_ROOT no apunta a un Android SDK disponible.")

    codex = shutil.which("codex")
    if codex:
        login = _version([codex, "login", "status"])
        lines.append(f"Codex CLI: {login or 'instalado; sesión no confirmada'}")
    else:
        problems.append("No se encontró Codex CLI en PATH.")
    return lines, problems
