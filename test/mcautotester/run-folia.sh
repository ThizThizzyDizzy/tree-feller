#!/usr/bin/env bash
set -euo pipefail
# Every Folia release published by PaperMC that TreeFeller's native connectors support.
# Run all existing default sequences, or pass sequence names just as with run.sh.
project_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)
export MCAUTOTESTER_TARGETS="folia:1.19.4 folia:1.20.1 folia:1.20.2 folia:1.20.4 folia:1.20.6 folia:1.21.4 folia:1.21.5 folia:1.21.6 folia:1.21.8 folia:1.21.11 folia:26.1.2 folia:26.2 folia:26.3"
export MCAUTOTESTER_SEQUENCE_TIMEOUT_MS="${MCAUTOTESTER_SEQUENCE_TIMEOUT_MS:-1800000}"
if (($# == 0)); then
    # run.sh owns the default option list; append the Folia integration suite there.
    export MCAUTOTESTER_FOLIA_TESTS=1
fi
exec "$project_dir/test/mcautotester/run.sh" "$@"
