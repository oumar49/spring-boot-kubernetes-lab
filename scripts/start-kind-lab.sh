#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

command -v docker >/dev/null || { echo "ERREUR: Docker est requis." >&2; exit 1; }
command -v kind >/dev/null || { echo "ERREUR: Kind est requis." >&2; exit 1; }
command -v kubectl >/dev/null || { echo "ERREUR: kubectl est requis." >&2; exit 1; }

if ! docker info >/dev/null 2>&1; then
  echo "ERREUR: le moteur Docker n'est pas démarré ou inaccessible." >&2
  exit 1
fi

if ! kind get clusters | grep -qx 'knote-lab'; then
  echo "==> Création du cluster Kind knote-lab"
  kind create cluster --config kind/cluster.yaml --wait 180s
else
  echo "==> Cluster Kind knote-lab déjà présent"
fi

kubectl config use-context kind-knote-lab >/dev/null

echo "==> Construction de l'image Knote"
docker build -t knote:dev .

echo "==> Chargement de l'image dans Kind"
kind load docker-image knote:dev --name knote-lab

echo "==> Déploiement de MongoDB, MinIO pédagogique et Knote"
kubectl apply -k k8s/overlays/kind

echo "==> Attente des StatefulSets"
kubectl -n knote rollout status statefulset/mongo --timeout=240s
kubectl -n knote rollout status statefulset/minio --timeout=240s

echo "==> Attente du Deployment Knote"
kubectl -n knote rollout status deployment/knote --timeout=240s

echo
kubectl -n knote get pods,svc,pvc
cat <<'MSG'

Laboratoire déployé.
URL : http://localhost:8080
Santé : http://localhost:8080/actuator/health
Métriques : http://localhost:8080/actuator/prometheus

Pour suivre les Pods : kubectl -n knote get pods -w
Pour les logs :       kubectl -n knote logs deploy/knote -f
Pour supprimer :      ./scripts/stop-kind-lab.sh
MSG
