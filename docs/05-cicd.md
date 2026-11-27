# 05 — CI/CD avec GitHub Actions et GHCR

Deux workflows sont fournis :

- `ci.yml` : compilation, tests et rendu Kustomize sur pull request et push.
- `image.yml` : build multi-plateforme potentiel, tags de branche/sha/version, publication GHCR, scan Trivy.

Après avoir créé ton dépôt, vérifier `Settings → Actions → General` et les permissions de workflow. Le `GITHUB_TOKEN` reçoit uniquement `packages: write` dans le job de publication. Le package peut être privé au premier push : configurer sa visibilité dans GitHub Packages.

## Contrôles supplémentaires recommandés

1. Déclencher les tests d'intégration avec services MongoDB et stockage objet éphémère.
2. Valider les manifests avec `kubeconform` et `kustomize build`.
3. Ajouter un scan IaC (Checkov ou Trivy config).
4. Produire un SBOM SPDX/CycloneDX.
5. Signer les images et vérifier la signature à l'admission.
6. Déployer en environnement de test puis promouvoir le même digest.

Les références `uses: action@vN` facilitent la lecture mais ne sont pas un pin immuable. Pour une supply chain renforcée, épingler les Actions par SHA complet et automatiser leur mise à jour.
