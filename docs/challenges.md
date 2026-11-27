# Challenges — se challenger comme un Platform Engineer

## Niveau 1 — Application

- Ajouter pagination et tri serveur.
- Ajouter tests de contrôleur et tests d'intégration MongoDB.
- Sécuriser le rendu Markdown contre XSS.
- Ajouter une suppression cohérente note + image.

## Niveau 2 — Conteneurs et supply chain

- Exécuter en read-only, réduire l'image et produire un SBOM.
- Scanner l'image et corriger les CVE pertinentes.
- Signer l'image avec Cosign et déployer par digest.
- Ajouter une provenance de build.

## Niveau 3 — Kubernetes

- Ajouter NetworkPolicies : Knote parle à MongoDB et stockage objet, pas le navigateur directement.
- Ajouter PodDisruptionBudget et topology spread constraints.
- Créer HPA, tester le scaling et expliquer les limites d'un cluster local.
- Ajouter Gateway API, TLS et cert-manager.

## Niveau 4 — Observabilité et fiabilité

- Créer dashboard Grafana pour RED (Rate, Errors, Duration) et USE (Utilization, Saturation, Errors).
- Définir un SLO 99,5 % et un budget d'erreur.
- Ajouter alertes actionnables.
- Réaliser un game day : panne MongoDB, saturation CPU, rollout cassé.

## Niveau 5 — GitOps / sécurité / cloud

- Installer FluxCD et ESO + Vault.
- Ajouter Kyverno et politiques de signature.
- Déployer sur AKS ou EKS avec stockage managé.
- Documenter coût mensuel, sauvegarde/restauration et procédure de reprise.

Pour chaque challenge, ajouter un fichier `evidence/CHALLENGE-N.md` avec hypothèse, commandes, résultats, captures et conclusion.
