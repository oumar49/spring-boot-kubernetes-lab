# 09 — Observabilité : Prometheus et Grafana

Spring Boot Actuator + Micrometer exposent `/actuator/prometheus`. Le ServiceMonitor permet à Prometheus Operator de découvrir le Service Knote.

## Installer la stack

```bash
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm repo update
helm upgrade --install monitoring prometheus-community/kube-prometheus-stack \
  --version 94.1.0 --namespace monitoring --create-namespace \
  -f observability/values.yaml
kubectl apply -f k8s/observability/servicemonitor.yaml
```

Vérifier les versions de chart et les CRDs avec `helm show chart prometheus-community/kube-prometheus-stack --version 94.1.0` avant installation ; la version du chart est distincte de celle de Prometheus et Grafana.

Accès local (dans un terminal) :

```bash
kubectl -n monitoring port-forward svc/monitoring-grafana 3000:80
kubectl -n monitoring port-forward svc/monitoring-kube-prometheus-prometheus 9090:9090
```

Grafana : `http://localhost:3000`. Le mot de passe d'exemple doit être changé et ne doit pas être commité dans un environnement partagé.

## Métriques à explorer

- JVM : heap, GC, threads, classes chargées.
- HTTP : requêtes, codes, latence, exceptions.
- Processus et système : CPU, mémoire.
- Kubernetes : redémarrages, disponibilité, saturation CPU/mémoire, PVC.

Ne crée pas de labels à forte cardinalité (ID utilisateur, ID note, URL brute). Ajouter des SLO : disponibilité, latence p95/p99, taux d'erreur. Une métrique n'est utile que si elle conduit à une décision opérationnelle.
