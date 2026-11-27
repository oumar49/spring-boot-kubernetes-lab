#!/usr/bin/env bash
set -euo pipefail
if ! kind get clusters | grep -qx 'knote-lab'; then
  kind create cluster --config kind/cluster.yaml --wait 180s
else
  echo "Cluster knote-lab déjà présent"
fi
kubectl config use-context kind-knote-lab >/dev/null
kubectl cluster-info --context kind-knote-lab
kubectl get nodes -o wide
