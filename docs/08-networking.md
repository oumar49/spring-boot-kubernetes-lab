# 08 — Réseau et exposition

Le parcours de base expose l'application par NodePort mappé sur Kind afin de limiter les prérequis. En cluster réel, préférer un contrôleur Gateway API ou Ingress maintenu, avec TLS, DNS, politiques réseau et limites de débit.

## Extension Gateway API

1. Installer les CRDs Gateway API correspondant à la version du contrôleur choisi.
2. Installer un contrôleur (ex. Envoy Gateway) selon sa matrice de compatibilité Kubernetes.
3. Définir `GatewayClass`, `Gateway` et `HTTPRoute` vers le Service `knote`.
4. Ajouter cert-manager et un issuer adapté pour TLS.
5. Vérifier `kubectl get gateway,httproute -A` et les conditions `Accepted` / `Programmed`.

Ne pas mélanger les versions des CRDs, du contrôleur et de Kubernetes. Les manifests Gateway API sont volontairement une extension à générer selon les versions réellement validées au moment du TP.
