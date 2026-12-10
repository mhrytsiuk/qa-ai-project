#!/usr/bin/env python3
"""PostToolUse quality hook: detects QA anti-patterns and runs Maven Checkstyle."""

import json
import os
import re
import subprocess
import sys

ANTI_PATTERNS = [
    (r"\bThread\.sleep\s*\(", "Forbidden Thread.sleep() detected; use WebDriverWait in BasePage."),
    (r"/html/body", "Brittle absolute XPath (/html/body) detected; use data-test, ID, CSS or relative XPath."),
    (r"\bSystem\.out\.println\s*\(", "System.out.println() detected; use SLF4J Logger instead."),
]

TEST_FILE_ONLY_PATTERNS = [
    (r"\bBy\.(id|xpath|cssSelector|className|name)\s*\(", "Locator By.* found directly in test class; move to Page Object."),
]


def resolve_target_file() -> str | None:
    if len(sys.argv) > 1:
        return sys.argv[1]

    raw = sys.stdin.read().strip()
    if not raw:
        return None
    try:
        payload = json.loads(raw)
    except json.JSONDecodeError:
        return None

    tool_input = payload.get("tool_input", {}) or {}
    return tool_input.get("file_path")


def check_java_file(file_path: str) -> list[str]:
    if not os.path.isfile(file_path):
        return []

    with open(file_path, "r", encoding="utf-8") as fh:
        lines = fh.readlines()

    violations = []
    normalized = file_path.replace("\\", "/")
    is_ui_test = "/ui/" in normalized and normalized.endswith("Test.java")

    for line_no, line in enumerate(lines, start=1):
        for pattern, message in ANTI_PATTERNS:
            if re.search(pattern, line):
                violations.append(f"{file_path}:{line_no}: {message}")
        if is_ui_test:
            for pattern, message in TEST_FILE_ONLY_PATTERNS:
                if re.search(pattern, line):
                    violations.append(f"{file_path}:{line_no}: {message}")

    return violations


def run_checkstyle() -> tuple[int, str]:
    if not os.path.isfile("pom.xml"):
        return 0, ""
    result = subprocess.run(
        ["mvn", "-q", "checkstyle:check"],
        capture_output=True,
        text=True,
        check=False,
    )
    output = (result.stdout + "\n" + result.stderr).strip()
    return result.returncode, output


def main() -> int:
    target_file = resolve_target_file()
    if not target_file or not target_file.endswith(".java"):
        return 0

    violations = check_java_file(target_file)
    if violations:
        sys.stderr.write("[QUALITY HOOK FAILED] QA anti-patterns detected:\n")
        for item in violations:
            sys.stderr.write(f"  - {item}\n")
        return 2

    rc, output = run_checkstyle()
    if rc != 0:
        sys.stderr.write("[QUALITY HOOK FAILED] Maven Checkstyle reported violations:\n")
        sys.stderr.write(output + "\n")
        return 2

    print(f"[QUALITY HOOK PASSED] {target_file} passed anti-pattern checks and Checkstyle.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
