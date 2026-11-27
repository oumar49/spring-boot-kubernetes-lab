# 11 — Sécurité et GitOps (extensions)

## Sécurité applicative et Kubernetes

- Exécution non-root, `allowPrivilegeEscalation: false`, `readOnlyRootFilesystem`, capabilities drop, seccomp RuntimeDefault.
- Requests/limits, quotas, Pod Security Standards et NetworkPolicies.
- Images minimales, patchées, scannées et déployées par digest.
- Secrets chiffrés au repos côté cluster, RBAC minimal, rotation et audit.
- External Secrets Operator + Vault ou gestionnaire cloud pour éviter les secrets statiques dans Git.
- Kyverno ou Gatekeeper pour appliquer des politiques d'admission.

Les manifests du TP contiennent un secret local de démonstration. Il est acceptable uniquement dans un cluster local jetable.

## GitOps avec FluxCD

Extension à réaliser après le déploiement manuel :

1. Installer Flux avec les commandes officielles adaptées à la version courante.
2. Créer une `GitRepository` pointant vers ton dépôt.
3. Créer une `Kustomization` vers `k8s/overlays/kind` ou un overlay dédié.
4. Modifier une replica ou une ressource dans Git et observer la réconciliation.
5. Introduire une dérive manuelle dans le cluster et vérifier qu'elle est corrigée.
6. Mettre en place la promotion dev/staging/prod et la gestion des secrets.

Ne pas stocker de secret en clair dans Git. Pour un cluster réel, séparer les droits CI (build/push) et les droits de déploiement.
