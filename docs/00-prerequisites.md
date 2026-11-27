# 00 — Préparer l'environnement

## Matériel recommandé

- 4 CPU disponibles, 8 Go de RAM minimum (12–16 Go confortables), 20 Go libres.
- Docker Engine sous Linux/WSL2 ou Docker Desktop sous Windows/macOS.
- Terminal Bash ; sous Windows, utiliser Ubuntu dans WSL2 pour les commandes du parcours.

## Outils et vérifications

| Outil | Référence | Vérification |
|---|---|---|
| Git | stable | `git --version` |
| JDK | 25 LTS | `java -version` |
| Maven | 3.9.x ou Maven Wrapper | `./mvnw -version` |
| Docker | stable | `docker version` puis `docker run --rm hello-world` |
| kubectl | ±1 version mineure du serveur | `kubectl version --client` |
| Kind | v0.33.0 | `kind version` |
| Helm | Helm 3 stable | `helm version` |
| k6 (bonus) | stable | `k6 version` |

Téléchargements officiels : [Java](https://jdk.java.net/25/), [Docker](https://docs.docker.com/get-docker/), [kubectl](https://kubernetes.io/docs/tasks/tools/), [Kind](https://kind.sigs.k8s.io/docs/user/quick-start/), [Helm](https://helm.sh/docs/intro/install/), [k6](https://grafana.com/docs/k6/latest/set-up/install-k6/).

## Windows + WSL2

1. Installer WSL2 et Ubuntu depuis les instructions Microsoft.
2. Installer Docker Desktop, activer l'intégration WSL pour la distribution Ubuntu.
3. Cloner le dépôt dans le système de fichiers Linux (`~/projects`), pas sous `/mnt/c`, pour de meilleures performances.
4. Installer Java 25, Git, kubectl, Kind et Helm dans Ubuntu.
5. Vérifier `docker context ls` et `docker info` depuis Ubuntu.

Ne lance pas un deuxième daemon Docker dans WSL si tu utilises l'intégration Docker Desktop : choisis un seul moteur.

## macOS

Docker Desktop ou un moteur compatible doit être opérationnel. Installer les CLIs avec les méthodes officielles (Homebrew possible), puis vérifier que `kind` utilise le bon contexte Docker.

## Linux

Installer Docker Engine depuis le dépôt officiel de la distribution, configurer les permissions du groupe `docker` en comprenant qu'il confère des privilèges élevés, puis installer les CLIs.

## Créer le cluster local

```bash
kind create cluster --config kind/cluster.yaml --wait 120s
kubectl cluster-info --context kind-knote-lab
kubectl get nodes -o wide
kubectl version
```

Le node image est volontairement épinglé en 1.37.0 pour Kind v0.33.0. Le serveur peut être en patch inférieur au dernier patch de la branche : vérifie la compatibilité et mets à jour l'image Kind de façon contrôlée.

## Dépannage rapide

- `Cannot connect to the Docker daemon` : vérifier Docker Desktop/Engine et le contexte Docker.
- `kind create cluster` bloque : vérifier RAM, proxy, VPN, espace disque et ports.
- `kubectl` cible un mauvais cluster : `kubectl config get-contexts` puis `kubectl config use-context kind-knote-lab`.
- Image `ImagePullBackOff` : vérifier le nom, le tag, le registry, les droits et les événements du Pod.
