from contextlib import redirect_stdout
from io import StringIO
import tempfile
import unittest
from pathlib import Path

from factory.cli import main


class FactoryCliTests(unittest.TestCase):
    def test_config_check_reports_valid_file(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            path = Path(temporary) / "factory.json"
            path.write_text('{"schema_version":"1.0","project_name":"factory-app","android":{"application_id":"com.example.app","min_sdk":23,"compile_sdk":36}}', encoding="utf-8")
            output = StringIO()
            with redirect_stdout(output):
                result = main(["config-check", str(path)])
        self.assertEqual(result, 0)
        self.assertIn("Configuración válida", output.getvalue())


if __name__ == "__main__":
    unittest.main()
