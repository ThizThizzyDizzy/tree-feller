#!/usr/bin/env bash
set -euo pipefail
project_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)
export MCAUTOTESTER_TARGETS=craftbukkit:1.8
if (($# == 0)); then
    set -- treefeller-option-trees-defaults treefeller-option-tools-trees
fi
exec "$project_dir/test/mcautotester/run.sh" "$@"
