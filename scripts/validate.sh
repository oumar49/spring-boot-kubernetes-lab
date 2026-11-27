#!/usr/bin/env bash
set -euo pipefail
./mvnw -B clean verify
if command -v kubectl >/dev/null && kubectl config current-context 2>/dev/null | grep -q kind; then
  kubectl kustomize k8s/overlays/kind >/dev/null
fi
echo "Validation completed"
