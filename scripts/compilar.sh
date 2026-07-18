#!/usr/bin/env bash
# Compila todo o código-fonte em out/, usando o javac do PATH.
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

# Sem javac no PATH, tenta o JDK apontado por JAVA_HOME (comum em laboratórios).
if ! command -v javac >/dev/null 2>&1 && [ -n "${JAVA_HOME:-}" ]; then
    PATH="$JAVA_HOME/bin:$PATH"
fi

javac -encoding UTF-8 -d out $(find src -name "*.java")
