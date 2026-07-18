#!/usr/bin/env bash
# Compila (se necessário) e executa o jogo. Passe --demo para semente fixa.
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

# Sem java no PATH, tenta o JDK apontado por JAVA_HOME (comum em laboratórios).
if ! command -v java >/dev/null 2>&1 && [ -n "${JAVA_HOME:-}" ]; then
    PATH="$JAVA_HOME/bin:$PATH"
fi

if [ ! -d out ]; then
    ./scripts/compilar.sh
fi

java -cp out rpg.app.Principal "$@"
