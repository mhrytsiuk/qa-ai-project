#!/usr/bin/env python3
"""PreToolUse guardrail: blocks hardcoded secrets and dangerous shell commands."""

import json
import re
import sys

SECRET_PATTERNS = [
    (r"sk-[A-Za-z0-9]{20,}", "OpenAI/Stripe-style API key"),
    (r"ghp_[A-Za-z0-9]{20,}", "GitHub Personal Access Token"),
    (r"AKIA[0-9A-Z]{16}", "AWS Access Key ID"),
    (r"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----", "Private cryptographic key"),
    (r"Bearer\s+[A-Za-z0-9\-._~+/]{16,}=*", "Hardcoded Bearer token"),
    (
        r"(?i)(?:api[_-]?key|auth[_-]?token|access[_-]?token|secret[_-]?key)\s*[:=]\s*[\"'][A-Za-z0-9\-._/+]{10,}[\"']",
        "Hardcoded secret/API key assignment",
    ),
]

DANGEROUS_BASH_PATTERNS = [
    (r"rm\s+-rf\s+/(?:\s|$)", "Destructive root deletion (rm -rf /)"),
    (r"git\s+push\s+.*--force", "Force push to remote repository"),
    (r"git\s+reset\s+--hard", "Destructive git reset --hard"),
    (r"chmod\s+777\b", "Insecure permissions (chmod 777)"),
]


def inspect_text(content: str, patterns: list[tuple[str, str]]) -> list[str]:
    findings = []
    for regex, description in patterns:
        if re.search(regex, content):
            findings.append(description)
    return findings


def main() -> int:
    raw = sys.stdin.read().strip()
    if not raw:
        return 0

    try:
        payload = json.loads(raw)
    except json.JSONDecodeError:
        return 0

    tool_name = payload.get("tool_name", "")
    tool_input = payload.get("tool_input", {}) or {}

    if tool_name == "Bash":
        command = tool_input.get("command", "")
        dangerous = inspect_text(command, DANGEROUS_BASH_PATTERNS)
        secrets = inspect_text(command, SECRET_PATTERNS)
        violations = dangerous + secrets
        if violations:
            sys.stderr.write(
                f"[SECURITY GUARDRAIL BLOCKED] Unsafe Bash command: {', '.join(violations)}\n"
            )
            return 2

    if tool_name in {"Write", "Edit"}:
        content = tool_input.get("content", "") or tool_input.get("new_string", "")
        file_path = tool_input.get("file_path", "<unknown>")
        violations = inspect_text(content, SECRET_PATTERNS)
        if violations:
            sys.stderr.write(
                f"[SECURITY GUARDRAIL BLOCKED] Potential secret in {file_path}: {', '.join(violations)}\n"
                "Use environment variables (System.getenv) instead of hardcoded secrets.\n"
            )
            return 2

    return 0


if __name__ == "__main__":
    sys.exit(main())
