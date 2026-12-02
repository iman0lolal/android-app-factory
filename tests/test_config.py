import json
import tempfile
import unittest
from pathlib import Path

from factory.config import ConfigError, load_config


class ProjectConfigTests(unittest.TestCase):
    def write_config(self, value: object) -> Path:
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        path = Path(temporary.name) / "factory.json"
        path.write_text(json.dumps(value), encoding="utf-8")
        return path

    def test_loads_valid_project_config(self) -> None:
        config = load_config(self.write_config({
            "schema_version": "1.0",
            "project_name": "android-app-factory",
            "display_name": "Android App Factory",
            "android": {"application_id": "com.example.androidappfactory", "min_sdk": 23, "compile_sdk": 36},
        }))
        self.assertEqual(config.android.compile_sdk, 36)
        self.assertEqual(config.android.min_sdk, 23)
        self.assertEqual(config.display_name, "Android App Factory")

    def test_rejects_unknown_fields(self) -> None:
        value = {"schema_version": "1.0", "project_name": "factory-app", "android": {"application_id": "com.example.app", "min_sdk": 23, "compile_sdk": 36}, "token": "never"}
        with self.assertRaisesRegex(ConfigError, "Campos no reconocidos"):
            load_config(self.write_config(value))

    def test_rejects_invalid_package_id(self) -> None:
        value = {"schema_version": "1.0", "project_name": "factory-app", "android": {"application_id": "com.Example.app", "min_sdk": 23, "compile_sdk": 36}}
        with self.assertRaisesRegex(ConfigError, "application_id"):
            load_config(self.write_config(value))

    def test_min_sdk_must_be_less_than_compile_sdk(self) -> None:
        value = {"schema_version": "1.0", "project_name": "factory-app", "android": {"application_id": "com.example.app", "min_sdk": 36, "compile_sdk": 36}}
        with self.assertRaisesRegex(ConfigError, "menor"):
            load_config(self.write_config(value))


if __name__ == "__main__":
    unittest.main()
