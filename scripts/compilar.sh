#!/usr/bin/env bash
# Compila todo o código-fonte em out/, usando o javac do PATH.
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

javac -encoding UTF-8 -d out $(find src -name "*.java")
