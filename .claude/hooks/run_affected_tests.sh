#!/usr/bin/env bash
set -euo pipefail

if [ ! -f "pom.xml" ]; then
  exit 0
fi

TARGET_TEST="${1:-}"

echo "[VERIFICATION HOOK] Running Checkstyle..."
mvn -q checkstyle:check

if [ -n "$TARGET_TEST" ]; then
  echo "[VERIFICATION HOOK] Running targeted test: ${TARGET_TEST}"
  mvn -q test -Dtest="${TARGET_TEST}" -Dheadless=true
else
  CHANGED_TESTS=$(git status --porcelain 2>/dev/null \
    | awk '{print $2}' \
    | grep -E 'Test\.java$' \
    | xargs -I{} basename {} .java \
    | paste -sd ',' - || true)

  if [ -n "$CHANGED_TESTS" ]; then
    echo "[VERIFICATION HOOK] Running modified tests: ${CHANGED_TESTS}"
    mvn -q test -Dtest="${CHANGED_TESTS}" -Dheadless=true
  else
    echo "[VERIFICATION HOOK] Running full verification suite..."
    mvn -q test -Dheadless=true
  fi
fi

echo "[VERIFICATION HOOK] Verification succeeded."
