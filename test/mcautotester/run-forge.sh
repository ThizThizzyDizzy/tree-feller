#!/usr/bin/env bash
set -euo pipefail
# Forge and NeoForge targets marked working in MCAutoTester's KnownVersions matrix.
# Runs the existing default suites; arguments select individual sequences.
project_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)
export TREEFELLER_FORGE_TARGETS="${MCAUTOTESTER_TARGETS:-forge:26.2 forge:1.21.11 forge:1.21.10 forge:1.21.9 forge:1.21.8 forge:1.21.7 forge:1.21.6 forge:1.21.5 forge:1.21.4 forge:1.21.3 forge:1.21.1 forge:1.21 forge:1.20.6 forge:1.20.4 forge:1.20.3 forge:1.20.2 forge:1.20.1 forge:1.20 forge:1.19.4 forge:1.19.3 forge:1.19.2 forge:1.19.1 forge:1.19 forge:1.18.2 forge:1.18.1 forge:1.18 forge:1.17.1 forge:1.16.5 forge:1.16.2 forge:1.16.1 forge:1.15.2 forge:1.15.1 forge:1.15 forge:1.14.4 forge:1.14.3 forge:1.14.2 forge:1.13.2 forge:1.12.2 forge:1.12.1 forge:1.12 forge:1.11.2 forge:1.11 forge:1.10.2 forge:1.10 forge:1.9.4 forge:1.9 forge:1.8.9 forge:1.8.8 forge:1.8 forge:1.7.10 neoforge:26.2 neoforge:1.21.11 neoforge:1.21.10 neoforge:1.21.9 neoforge:1.21.8 neoforge:1.21.7 neoforge:1.21.6 neoforge:1.21.5 neoforge:1.21.4 neoforge:1.21.3 neoforge:1.21.2 neoforge:1.21.1 neoforge:1.21 neoforge:1.20.6 neoforge:1.20.5 neoforge:1.20.4 neoforge:1.20.3 neoforge:1.20.2}"
exec "$project_dir/test/mcautotester/run.sh" "$@"
