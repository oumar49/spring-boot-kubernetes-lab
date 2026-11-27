# 06 — Déployer sur Kubernetes avec Kind

**Kind est le chemin principal et obligatoire du tutoriel.** Il permet de terminer tout le parcours Kubernetes localement, sans compte cloud, carte bancaire, cluster managé ni configuration EKS/AKS. EKS et AKS sont des extensions facultatives décrites à la fin de ce chapitre.

## 1. Ce que nous déployons

- `Deployment/knote` : deux replicas de l'application Spring Boot.
- `Service/knote` : service HTTP interne, exposé localement par un NodePort.
- `StatefulSet/mongo` + PVC : MongoDB et ses données persistantes.
- `StatefulSet/minio` + PVC : stockage objet de laboratoire, conservé pour reproduire le scénario historique.
- `ConfigMap` et `Secret` : configuration et identifiants de laboratoire.

> **Note MinIO :** ce manifeste est un support historique de laboratoire, pas une recommandation de nouveau déploiement de production. Consulte [07 — Stockage objet](07-object-storage.md) pour le contexte de maintenance et les alternatives.

## 2. Prérequis

Docker doit être démarré. Les commandes suivantes doivent fonctionner :

```bash
docker version
docker info
kind version
kubectl version --client
```

Le cluster est défini dans `kind/cluster.yaml`. Le port `30080` du NodePort est mappé vers le port `8080` de ta machine.

## 3. Démarrage en une commande

Depuis la racine du dépôt :

```bash
./scripts/start-kind-lab.sh
```

Ce script :

1. vérifie que Docker, Kind et kubectl sont disponibles ;
2. crée le cluster `knote-lab` s'il n'existe pas ;
3. construit l'image `knote:dev` ;
4. charge cette image dans le cluster Kind ;
5. applique les manifests Kustomize de `k8s/overlays/kind` ;
6. attend MongoDB, MinIO puis Knote ;
7. affiche les Pods, Services et PVC.

L'image applicative est chargée directement dans Kind : aucun push vers Docker Hub ou GHCR n'est nécessaire pour ce premier déploiement.

## 4. Vérifier et utiliser l'application

Ouvre : [http://localhost:8080](http://localhost:8080)

Contrôle également :

```bash
kubectl config current-context
kubectl get nodes -o wide
kubectl -n knote get pods -o wide
kubectl -n knote get svc,pvc
kubectl -n knote rollout status deployment/knote
curl -fsS http://localhost:8080/actuator/health
curl -fsS http://localhost:8080/actuator/prometheus | head
```

Crée plusieurs notes, joins une image et recharge la page. Vérifie ensuite que les deux replicas Knote sont disponibles :

```bash
kubectl -n knote get pods -l app.kubernetes.io/name=knote
kubectl -n knote scale deployment/knote --replicas=3
kubectl -n knote rollout status deployment/knote
```

## 5. Comprendre et diagnostiquer

```bash
kubectl -n knote get all,pvc
kubectl -n knote describe pod -l app.kubernetes.io/name=knote
kubectl -n knote logs deployment/knote --all-pods=true --tail=100
kubectl -n knote get events --sort-by=.lastTimestamp
kubectl -n knote logs statefulset/mongo --tail=100
kubectl -n knote logs statefulset/minio --tail=100
```

Pour suivre les événements en direct :

```bash
kubectl -n knote get pods -w
```

## 6. Arrêter et recommencer

Pour supprimer les ressources et le cluster Kind :

```bash
./scripts/stop-kind-lab.sh
```

La suppression du cluster supprime aussi les volumes locaux de ce cluster : les données de démonstration sont perdues. Pour conserver le cluster et simplement supprimer les ressources applicatives, utilise :

```bash
kubectl delete -k k8s/overlays/kind
```

Puis redéploie avec `./scripts/start-kind-lab.sh` (le script recréera les ressources manquantes et réutilisera l'image).

## 7. Dépannage courant

| Symptôme | Vérification / correction |
|---|---|
| `Cannot connect to the Docker daemon` | Démarrer Docker Desktop/Engine et vérifier `docker info` depuis le même terminal. |
| `ImagePullBackOff` pour Knote | `kind load docker-image knote:dev --name knote-lab`, puis `kubectl -n knote rollout restart deployment/knote`. |
| `localhost:8080` ne répond pas | Vérifier `kubectl -n knote get pods,svc`, le mapping dans `kind/cluster.yaml` et les logs. |
| PVC `Pending` | Vérifier `kubectl get storageclass` et les événements du PVC. Kind installe normalement une StorageClass locale. |
| Knote n'est pas Ready | Lire `kubectl -n knote describe pod` et les logs ; vérifier MongoDB et les variables de configuration. |
| Port 8080 déjà utilisé | Libérer le port local ou modifier `hostPort` dans `kind/cluster.yaml`, puis recréer le cluster. |

## 8. Extensions facultatives : EKS et AKS

Une fois tous les TPs réussis sur Kind, tu peux transposer les manifests vers un cluster managé :

- **Amazon EKS** : identité IAM, réseau/VPC, node groups, EBS CSI, load balancer controller, ECR ou GHCR, coûts et suppression des ressources.
- **Azure AKS** : identité Microsoft Entra, Azure CNI, Azure Disk/Files CSI, Azure Container Registry ou GHCR, ingress/Gateway et coûts.

Les manifests applicatifs restent un point de départ, mais stockage, exposition réseau, identité, secrets, classes de stockage et politiques doivent être adaptés. EKS/AKS ne sont pas nécessaires pour terminer le tutoriel et ne doivent être créés qu'après estimation des coûts.
