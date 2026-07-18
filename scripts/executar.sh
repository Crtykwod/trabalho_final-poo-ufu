#!/usr/bin/env bash
# Compila (se necessário) e executa o jogo. Passe --demo para semente fixa.
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

if [ ! -d out ]; then
    ./scripts/compilar.sh
fi

java -cp out rpg.app.Principal "$@"
