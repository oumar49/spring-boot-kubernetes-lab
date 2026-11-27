# START HERE — Lancer le laboratoire Knote

Ce guide est le chemin heureux pour démarrer. **Kind est le cluster Kubernetes de référence.** Tu n'as pas besoin d'AWS, d'Azure, d'EKS, d'AKS ni d'une carte bancaire.

## A. Préparer la machine

Sur Windows, ouvre Ubuntu dans WSL2 et active l'intégration Docker Desktop pour cette distribution. Sur Linux/macOS, utilise un terminal Bash avec Docker démarré.

Vérifie :

```bash
docker version
docker info
java -version       # Java 25
./mvnw -version
kind version
kubectl version --client
helm version        # nécessaire pour les TPs monitoring
```

Ressources conseillées : 4 CPU, 8 Go RAM minimum (12–16 Go recommandés), 20 Go libres.

## B. Récupérer le dépôt

Après avoir créé le repository GitHub :

```bash
mkdir -p ~/projects
cd ~/projects
git clone https://github.com/TON-USERNAME/spring-boot-kubernetes-lab.git
cd spring-boot-kubernetes-lab
```

Si tu travailles à partir de l'archive ZIP, décompresse-la puis place-toi dans le dossier `spring-boot-kubernetes-lab`.

## C. Valider l'application avant Kubernetes

```bash
./mvnw -B clean verify
```

Le build doit se terminer avec `BUILD SUCCESS`.

## D. Créer et déployer sur Kind

```bash
./scripts/start-kind-lab.sh
```

Le script crée le cluster `knote-lab` si nécessaire, construit `knote:dev`, charge l'image dans Kind, applique les ressources Kubernetes et attend les workloads.

Ouvre ensuite :

- Application : http://localhost:8080
- Health : http://localhost:8080/actuator/health
- Métriques : http://localhost:8080/actuator/prometheus

## E. Jouer avec Kubernetes

```bash
kubectl config current-context
kubectl get nodes -o wide
kubectl -n knote get pods,svc,pvc
kubectl -n knote get pods -w
kubectl -n knote logs deploy/knote --all-pods=true -f
```

Teste le scaling :

```bash
kubectl -n knote scale deployment/knote --replicas=3
kubectl -n knote rollout status deployment/knote
kubectl -n knote get pods -l app.kubernetes.io/name=knote
```

Crée des notes et téléverse une image dans l'application, recharge la page, puis observe les logs et les Pods.

## F. Monitoring

Après avoir réussi le déploiement de base, suis `docs/09-observability.md` pour installer kube-prometheus-stack avec Helm. Le monitoring est un TP suivant, pas une condition pour démarrer Knote.

## G. Arrêter / nettoyer

```bash
./scripts/stop-kind-lab.sh
```

Cette commande supprime le cluster Kind et ses volumes locaux : les données de démonstration seront perdues.

## H. Parcours conseillé

1. `docs/00-prerequisites.md` — environnement
2. `docs/01-architecture.md` — architecture et flux
3. `docs/02-application.md` — code Spring Boot
4. `docs/03-local.md` — exécution locale
5. `docs/04-container.md` — image OCI
6. `docs/05-cicd.md` — CI/CD et GHCR
7. `docs/06-kubernetes.md` — Kind et Kubernetes
8. `docs/07-object-storage.md` — stockage objet
9. `docs/08-networking.md` — exposition réseau
10. `docs/09-observability.md` — Prometheus et Grafana
11. `docs/10-resilience.md` — résilience et scaling
12. `docs/11-security-gitops.md` — sécurité et GitOps
13. `docs/challenges.md` — exercices de consolidation

EKS et AKS ne sont que des extensions facultatives après validation complète sur Kind.
