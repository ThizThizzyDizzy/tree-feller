#!/usr/bin/env bash
set -euo pipefail
# Sponge targets marked working in MCAutoTester's KnownVersions matrix.
# Runs the existing default suites; arguments select individual sequences.
project_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)
export TREEFELLER_SPONGE_TARGETS="sponge:26.2 sponge:1.21.11 sponge:1.21.10 sponge:1.21.9 sponge:1.21.8 sponge:1.21.7 sponge:1.21.6 sponge:1.21.5 sponge:1.21.4 sponge:1.21.3 sponge:1.21.2 sponge:1.21.1 sponge:1.21 sponge:1.20.6 sponge:1.20.4 sponge:1.20.2 sponge:1.20.1 sponge:1.20 sponge:1.19.4 sponge:1.19.3 sponge:1.19.2 sponge:1.18.2 sponge:1.18.1 sponge:1.17.1 sponge:1.16.5 sponge:1.12.2"
exec "$project_dir/test/mcautotester/run.sh" "$@"
