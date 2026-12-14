#!/usr/bin/env bash
set -euo pipefail
# Fabric, Quilt, and Legacy Fabric targets marked working in MCAutoTester's KnownVersions matrix.
# Runs the existing default suites; arguments select individual sequences.
project_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)
export TREEFELLER_FABRIC_TARGETS="${MCAUTOTESTER_TARGETS:-fabric:26.2 fabric:1.21.11 fabric:1.21.10 fabric:1.21.9 fabric:1.21.8 fabric:1.21.7 fabric:1.21.6 fabric:1.21.5 fabric:1.21.4 fabric:1.21.3 fabric:1.21.2 fabric:1.21.1 fabric:1.21 fabric:1.20.6 fabric:1.20.5 fabric:1.20.4 fabric:1.20.3 fabric:1.20.2 fabric:1.20.1 fabric:1.20 fabric:1.19.4 fabric:1.19.3 fabric:1.19.2 fabric:1.19.1 fabric:1.19 fabric:1.18.2 fabric:1.18.1 fabric:1.18 fabric:1.17.1 fabric:1.17 fabric:1.16.5 fabric:1.16.4 fabric:1.16.3 fabric:1.16.2 fabric:1.16.1 fabric:1.16 fabric:1.15.2 fabric:1.15.1 fabric:1.15 fabric:1.14.4 fabric:1.14.3 fabric:1.14.2 fabric:1.14.1 fabric:1.14 quilt:1.21.10 quilt:1.21.9 quilt:1.21.8 quilt:1.21.7 quilt:1.21.6 quilt:1.21.5 quilt:1.21.4 quilt:1.21.3 quilt:1.21.2 quilt:1.21.1 quilt:1.21 quilt:1.20.6 quilt:1.20.5 quilt:1.20.4 quilt:1.20.3 quilt:1.20.2 quilt:1.20.1 quilt:1.20 quilt:1.19.4 quilt:1.19.3 quilt:1.19.2 quilt:1.19.1 quilt:1.19 quilt:1.18.2 legacy_fabric:1.7.10}"
exec "$project_dir/test/mcautotester/run.sh" "$@"
