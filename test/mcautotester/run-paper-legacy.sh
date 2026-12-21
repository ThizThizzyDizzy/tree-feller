#!/usr/bin/env bash
set -euo pipefail
project_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)
export TREEFELLER_LEGACY_PAPER_TARGETS="${MCAUTOTESTER_TARGETS:-paper:1.7.10 paper:1.8.8 paper:1.9.4 paper:1.10.2 paper:1.11.2 paper:1.12.2}"
if (($# == 0)); then
    set -- treefeller-option-trees-defaults treefeller-option-controls-commands-toggle
fi
exec "$project_dir/test/mcautotester/run.sh" "$@"
