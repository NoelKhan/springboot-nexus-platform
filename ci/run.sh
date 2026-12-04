#!/usr/bin/env bash
# Local CI for springboot-nexus-platform. The pre-push gate, the Mac runner and
# the public copy's ci.yml all run this script.
#   bash ci/run.sh --fast   check (mvn verify, shell syntax)
#   bash ci/run.sh          adds services (Compose infrastructure, every service from its jar;
#                           needs Docker, Java 21, Maven)
# STAGES=a,b limits the run to those stages.
set -euo pipefail
# shellcheck source=/dev/null
. "$(dirname "$0")/lib.sh"
ci_init "$@"

# check-project.sh takes the project folder relative to the git root: in the
# monorepo that is "springboot-nexus-platform", in the public copy it is ".".
check() {
  local project
  project=$(git rev-parse --show-prefix)
  project=${project%/}
  bash .github/scripts/check-project.sh "${project:-.}"
}

# smoke.sh already brings compose down in its own EXIT trap; this one also
# covers the script being killed before that trap is set.
services() {
  trap 'docker compose down -v >/dev/null 2>&1 || true' EXIT
  bash .github/scripts/smoke.sh
}

ci_stage check check
ci_docker_stage services services
ci_finish
