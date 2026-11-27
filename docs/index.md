# Bienvenue dans le laboratoire Knote

Ce site accompagne le dépôt GitHub. Suis les étapes dans l'ordre et garde les manifests et les commandes sous les yeux.

## Démarrage sans cloud

Le parcours Kubernetes utilise **Kind**. EKS et AKS sont des extensions facultatives : aucun compte cloud n’est requis pour aller au bout. Depuis la racine du dépôt, lance `./scripts/start-kind-lab.sh`, puis ouvre [http://localhost:8080](http://localhost:8080). Le détail des commandes et du dépannage se trouve dans [06 — Kubernetes avec Kind](06-kubernetes.md).

## Le contrat pédagogique

À la fin, tu dois être capable d'expliquer et de démontrer : comment une requête HTTP arrive jusqu'au Pod ; comment une note est persistée ; pourquoi un fichier sur le disque du conteneur disparaît ; pourquoi les replicas doivent partager un stockage objet ; comment Kubernetes sait qu'un Pod est prêt ; comment les métriques sont collectées ; et comment diagnostiquer une panne.

**Règle :** ne passe pas à l'étape suivante tant que tu ne sais pas expliquer le résultat de la précédente sans relire le tutoriel.

[Commencer par les prérequis →](00-prerequisites.md)
