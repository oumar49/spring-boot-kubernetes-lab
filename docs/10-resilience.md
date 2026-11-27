# 10 — Résilience, scaling et tests de charge

## Scaling manuel

```bash
kubectl -n knote scale deployment/knote --replicas=4
kubectl -n knote get pods -w
```

Vérifier que les mêmes notes et images sont visibles depuis toutes les replicas. Si ce n'est pas le cas, diagnostiquer le stockage objet et MongoDB avant de suspecter le Service.

## HPA

Le HPA CPU exige Metrics Server et des `resources.requests` cohérents. Installer Metrics Server selon sa documentation et créer un HPA `autoscaling/v2`. Ne pas appliquer un HPA sans comprendre les métriques utilisées et les limites du cluster.

## Expériences de panne

- Supprimer un Pod Knote pendant une requête.
- Bloquer temporairement MongoDB et observer readiness/logs.
- Remplir le stockage éphémère du conteneur.
- Provoquer un mauvais tag d'image et diagnostiquer `ImagePullBackOff`.
- Déployer une version défectueuse puis faire `kubectl rollout undo deployment/knote`.

## Charge

```bash
k6 run -e BASE_URL=http://localhost:8080 load/notes.js
```

Comparer p50/p95/p99, taux d'erreur, CPU, mémoire et nombre de replicas. La charge de ce script est volontairement légère ; construire des scénarios réalistes avant toute conclusion.
