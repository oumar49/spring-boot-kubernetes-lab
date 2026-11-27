# Knote — Spring Boot & Kubernetes Cloud Native Lab

> Un parcours pratique et progressif : application → conteneur → CI → Kubernetes → observabilité → GitOps.

Ce dépôt modernise le fil conducteur du tutoriel *Developing and deploying Spring Boot microservices on Kubernetes* (Mauricio Salatino, mars 2022). L'application Knote permet de créer des notes Markdown et de joindre des images. Le dépôt conserve cette histoire pédagogique, mais adopte une base technique et des pratiques d'exploitation contemporaines.

**Statut :** laboratoire pédagogique, pas une architecture de production prête à l'emploi. Les données locales sont jetables et les secrets d'exemple ne doivent jamais être réutilisés en production.

## Objectifs d'apprentissage

- Développer une application Java/Spring Boot avec persistance MongoDB et stockage objet S3-compatible.
- Comprendre les limites du stockage local et la différence entre statelessness et haute disponibilité.
- Construire une image OCI multi-stage, non-root et reproductible.
- Automatiser tests, build, scan et publication avec GitHub Actions et GHCR.
- Déployer sur Kubernetes avec Kustomize, probes, ressources, sécurité et stockage persistant.
- Observer l'application et le cluster avec Prometheus, Grafana et Spring Boot Actuator.
- Challenger le déploiement : charge, panne, rollout, rollback, autoscaling et GitOps.

## Parcours recommandé

| Étape | Travail | Résultat attendu |
|---|---|---|
| 00 | Préparer l'environnement | Docker, Java, Maven, kubectl, Kind, Helm |
| 01 | Comprendre l'architecture | Diagrammes et flux de données |
| 02 | Développer Knote | API notes, Markdown, upload image |
| 03 | Tester et exécuter localement | Tests + MongoDB + stockage S3-compatible |
| 04 | Conteneuriser | Image OCI multi-stage, utilisateur non-root |
| 05 | CI/CD | GitHub Actions, GHCR, Trivy |
| 06 | Kubernetes fondamental | Deployment, Service, ConfigMap, Secret, probes |
| 07 | État et persistance | StatefulSet MongoDB, PVC, stockage objet |
| 08 | Exposition réseau | Gateway API (extension) ou port-forward de base |
| 09 | Observabilité | Prometheus, Grafana, ServiceMonitor |
| 10 | Résilience et scaling | HPA, tests de charge, chaos manuel |
| 11 | Sécurité et GitOps | Kyverno/ESO/FluxCD en extensions |
| 12 | Cloud (facultatif) | Transposition AKS/EKS, coûts et nettoyage |

Le script `mvnw` fourni est un bootstrap shell léger de la distribution Maven, pas le wrapper officiel généré par le plugin Maven Wrapper.

Le guide de démarrage rapide est [`START-HERE.md`](START-HERE.md). Le détail de chaque TP se trouve dans [`docs/`](docs/index.md). Le site web est publié avec MkDocs Material et GitHub Pages.

## Architecture cible

```mermaid
flowchart LR
  U[Browser / curl] --> GW[Gateway API / local port-forward]
  GW --> APP[Knote Spring Boot]
  APP --> DB[(MongoDB)]
  APP --> OBJ[(S3-compatible object storage)]
  APP --> ACT[Actuator / Prometheus endpoint]
  PROM[Prometheus] --> ACT
  GRAF[Grafana] --> PROM
```

MongoDB stocke les métadonnées et le contenu Markdown. Les images sont envoyées dans un stockage objet. Les Pods Knote ne conservent aucun fichier utilisateur local : plusieurs replicas peuvent donc servir les mêmes objets. MongoDB et le stockage objet restent des composants stateful dont la sauvegarde, la réplication et la disponibilité doivent être traitées séparément.

## Versions de référence

Les versions sont centralisées dans [`versions.env`](versions.env). Référence documentaire : **27 novembre 2026**. Les versions des outils évoluent ; avant une session, relire les pages officielles référencées dans `docs/00-prerequisites.md` et `docs/12-maintenance.md`.

- Java 25 LTS ; Spring Boot 4.2.0 ; Maven Wrapper.
- Kubernetes 1.37.x ; Kind v0.33.0 ; Helm 3.x.
- MongoDB 8.0.x (branche stable à support long, patch à actualiser).
- Pour l'objet : MinIO est conservé comme étude de cas historique S3-compatible, **mais son dépôt communautaire a été archivé le 25 avril 2026 et les binaires communautaires ne sont plus maintenus**. Ne pas l'adopter comme nouveau choix de production. Voir la note de migration vers un service S3 maintenu dans `docs/07-object-storage.md`.
- kube-prometheus-stack : chart 94.1.0 (vérifier les prérequis Kubernetes avant upgrade).

Les tags illustratifs sont épinglés autant que possible. Pour une supply chain plus forte, remplacer les tags par des digests vérifiés et activer Dependabot/Renovate.

## Démarrage recommandé : tout faire localement avec Kind

**Aucun compte AWS/Azure, aucune carte bancaire et aucun cluster cloud ne sont nécessaires.** Le parcours principal se termine sur Kind.

Prérequis : Docker fonctionnel, Kind, kubectl et JDK 25. Sous Windows, exécuter les commandes depuis Ubuntu WSL2 avec l'intégration Docker Desktop activée.

```bash
# Depuis la racine du dépôt
./mvnw -B clean verify
./scripts/start-kind-lab.sh
```

Le script construit l'image `knote:dev`, la charge directement dans Kind, déploie Knote + MongoDB + le stockage objet pédagogique et attend la disponibilité des workloads.

- Application : http://localhost:8080
- Health : http://localhost:8080/actuator/health
- Prometheus endpoint : http://localhost:8080/actuator/prometheus

Commandes utiles :

```bash
kubectl -n knote get pods,svc,pvc
kubectl -n knote logs deploy/knote --all-pods=true -f
kubectl -n knote scale deploy/knote --replicas=3
./scripts/stop-kind-lab.sh
```

Le guide complet est dans [`docs/06-kubernetes.md`](docs/06-kubernetes.md). EKS et AKS sont des extensions facultatives, pas des prérequis.

### Exécuter l'application sans Kubernetes (étape de développement)

```bash
cp .env.example .env
docker compose up -d mongo minio
set -a && . ./.env && set +a
./mvnw spring-boot:run
```

L'API écoute également sur `http://localhost:8080`. Le stockage MinIO est conservé uniquement pour suivre l'exercice historique ; lire `docs/07-object-storage.md` avant de le considérer pour un usage autre que le laboratoire.

Le profil local et le manifeste Kubernetes incluent MinIO uniquement pour reproduire le parcours historique. Son upstream communautaire étant archivé, ce composant est un exemple jetable : lire impérativement `docs/07-object-storage.md` avant usage. La configuration stockage est isolée derrière une interface.

## Structure

```text
app/                  application Spring Boot
k8s/                  manifests Kubernetes + Kustomize
observability/        valeurs Helm et dashboards
scripts/              commandes répétitives
load/                 scénario k6
.github/workflows/    CI, publication GHCR, Pages
 docs/                tutoriel MkDocs pas à pas
```

## Contribuer à son propre apprentissage

Ne copie-colle pas uniquement les commandes. Pour chaque TP : (1) formule une hypothèse, (2) exécute, (3) observe, (4) provoque une panne contrôlée, (5) explique le résultat, (6) consigne une preuve (capture, logs ou sortie CLI). Les challenges sont dans `docs/challenges.md`.

## Licence et attribution

Le tutoriel original est de Mauricio Salatino / LearnKube (mars 2022). Ce dépôt est une réécriture pédagogique indépendante ; il ne reproduit pas les extraits de code propriétaires du tutoriel. Les composants tiers conservent leurs licences respectives. Voir `NOTICE.md`.
