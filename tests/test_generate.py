import tempfile
import unittest
from pathlib import Path

from factory.config import AndroidConfig, ProjectConfig
from factory.generate import GeneratorError, generate_project


REPOSITORY_ROOT = Path(__file__).resolve().parents[1]


class ProjectGeneratorTests(unittest.TestCase):
    def make_config(self) -> ProjectConfig:
        return ProjectConfig(
            "1.0",
            "task-planner",
            'Plan & "Organiza"',
            AndroidConfig("org.example.tasks", 24, 35),
        )

    def test_generates_a_customized_project_without_overwriting(self) -> None:
        with tempfile.TemporaryDirectory(dir=REPOSITORY_ROOT) as temporary:
            output = Path(temporary) / "task-planner"
            generated = generate_project(self.make_config(), output)

            gradle = (generated / "app" / "build.gradle.kts").read_text(encoding="utf-8")
            activity_path = generated / "app" / "src" / "main" / "java" / "org" / "example" / "tasks" / "MainActivity.kt"
            test_path = generated / "app" / "src" / "test" / "java" / "org" / "example" / "tasks" / "GreetingMessageTest.kt"
            strings = (generated / "app" / "src" / "main" / "res" / "values" / "strings.xml").read_text(encoding="utf-8")

            self.assertEqual(generated, output)
            self.assertIn('namespace = "org.example.tasks"', gradle)
            self.assertIn('applicationId = "org.example.tasks"', gradle)
            self.assertIn("minSdk = 24", gradle)
            self.assertIn("compileSdk = 35", gradle)
            self.assertIn("targetSdk = 35", gradle)
            self.assertTrue(activity_path.is_file())
            self.assertTrue(test_path.is_file())
            self.assertIn('package org.example.tasks', activity_path.read_text(encoding="utf-8"))
            self.assertIn('greetingMessage("Researcher")', test_path.read_text(encoding="utf-8"))
            self.assertIn('Plan &amp; "Organiza"', strings)
            self.assertTrue((generated / "gradlew.bat").is_file())
            self.assertFalse((generated / ".gradle").exists())
            self.assertFalse((generated / "app" / "build").exists())
            self.assertFalse((generated / "gradle-build.log").exists())
            self.assertFalse((generated / "app" / "src" / "main" / "java" / "com" / "example" / "androidappfactory").exists())

    def test_refuses_to_overwrite_an_existing_directory(self) -> None:
        with tempfile.TemporaryDirectory(dir=REPOSITORY_ROOT) as temporary:
            destination = Path(temporary) / "already-here"
            destination.mkdir()
            sentinel = destination / "keep.txt"
            sentinel.write_text("keep", encoding="utf-8")

            with self.assertRaisesRegex(GeneratorError, "no se sobrescribirá"):
                generate_project(self.make_config(), destination)

            self.assertEqual(sentinel.read_text(encoding="utf-8"), "keep")

    def test_refuses_paths_outside_repository(self) -> None:
        outside = REPOSITORY_ROOT.parent / "factory-generator-outside"
        with self.assertRaisesRegex(GeneratorError, "dentro del repositorio"):
            generate_project(self.make_config(), outside)


if __name__ == "__main__":
    unittest.main()
