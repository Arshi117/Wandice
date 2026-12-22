#!/usr/bin/env python3
"""The one check command: documents, format, lint and tests.

Usage:
    python3 scripts/check.py

Runs every part even when one fails, side by side where they do not depend on each other.
Exit 0 = all passed. What each part proves: docs/agents/validation.md.
"""

import os
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
STUDIO_JAVA = Path(r"C:\Program Files\Android\Android Studio\jbr")

DOCUMENTS = [sys.executable, "scripts/verify_ai_document_authority.py"]
APP_TASKS = ["ktlintCheck", ":app:lintDebug", ":core:test", ":app:testDebugUnitTest"]


def gradle_command():
    """One Gradle run for format, lint and tests: they run side by side, and --continue reports every failure."""
    wrapper = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
    return [str(wrapper), "--console=plain", "--quiet", "--continue", *APP_TASKS]


def environment():
    """Android Studio's own Java and SDK folder, so the check does not depend on the shell's settings."""
    env = dict(os.environ)
    if STUDIO_JAVA.is_dir():
        env["JAVA_HOME"] = str(STUDIO_JAVA)
    if "ANDROID_HOME" not in env and os.environ.get("LOCALAPPDATA"):
        env["ANDROID_HOME"] = str(Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk")
    return env


def main():
    gradle = subprocess.Popen(gradle_command(), cwd=ROOT, env=environment())
    documents_failed = subprocess.run(DOCUMENTS, cwd=ROOT).returncode != 0
    app_failed = gradle.wait() != 0
    failed = [name for name, bad in (("documents", documents_failed), ("format, lint or tests", app_failed)) if bad]
    if failed:
        print(f"\nFAILED: {'; '.join(failed)} (the messages above name the task)")
        sys.exit(1)
    print("\nok: documents, format, lint, tests")


if __name__ == "__main__":
    main()
