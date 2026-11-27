# 12 — Maintenance et actualisation des versions

Le fichier `versions.env` est le point d'entrée des versions. Il ne remplace pas les matrices officielles de compatibilité.

## Procédure mensuelle

1. Lire les release notes Spring Boot, Java, Kubernetes, Kind, Helm, MongoDB et chart monitoring.
2. Vérifier la politique de support Kubernetes et la version de kubectl (±1 minor).
3. Vérifier les images de base et les advisories CVE.
4. Mettre à jour une famille à la fois dans une branche.
5. Lancer tests, build, scan, rendu Kustomize et tests d'intégration.
6. Mettre à jour ce fichier, le README et les captures du site.
7. Conserver le digest et la date de validation.

## Sources officielles à surveiller

- [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html)
- [Kubernetes releases](https://kubernetes.io/releases/)
- [Kubernetes version skew](https://kubernetes.io/releases/version-skew-policy/)
- [Kind releases](https://github.com/kubernetes-sigs/kind/releases)
- [Helm documentation](https://helm.sh/docs/)
- [MongoDB release notes](https://www.mongodb.com/docs/manual/release-notes/)
- [Prometheus Community Helm charts](https://github.com/prometheus-community/helm-charts/releases)
- [Docker multi-stage builds](https://docs.docker.com/build/building/multi-stage/)
- [GitHub Pages](https://docs.github.com/en/pages)

## Réserve sur les patchs

Les patchs de sécurité peuvent sortir après la date de référence de ce dépôt. Ne pas interpréter un numéro exact ici comme une garantie d'être le dernier patch disponible le jour où tu lances le TP. Vérifier le registre et la page de release avant utilisation.
