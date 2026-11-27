# 07 — Stockage objet : MinIO, décision et alternatives

## Pourquoi le stockage local échoue

Avec deux replicas, une image enregistrée dans le filesystem d'un Pod n'existe pas nécessairement dans l'autre. Le Service route les requêtes vers les endpoints prêts ; il ne réplique pas les fichiers. Un volume `ReadWriteOnce` n'est pas un stockage partagé multi-nœuds universel et un PVC ne doit pas être utilisé comme raccourci pour ignorer la conception du stockage.

## Point d'actualité majeur (2026)

Le tutoriel de 2022 recommande MinIO. Or le dépôt `minio/minio` a été archivé le **25 avril 2026** et le projet annonce que la Community Edition n'est plus distribuée sous forme de binaires précompilés ; les binaires historiques ne reçoivent plus de mises à jour. Le vieux tag MinIO fourni ici sert uniquement à reproduire l'exercice, sans garantie de maintenance ou de sécurité.

Pour un nouveau laboratoire, choisir une cible S3 compatible maintenue :

- service managé (AWS S3, Azure Blob via adaptateur compatible, Cloudflare R2) pour apprendre le modèle objet réel ;
- un serveur S3 local maintenu et audité, sélectionné après vérification de ses releases, licence, politique de sécurité et compatibilité SDK ;
- tests applicatifs contre un service S3 éphémère compatible, avec une suite de contrats.

L'application encapsule le stockage derrière `ObjectStorage`. Le challenge consiste à ajouter un adaptateur AWS SDK v2 `S3Client`, puis à remplacer MinIO sans modifier le contrôleur métier.

## Contrat S3 à tester

- création du bucket (provisionné par IaC, pas par le compte applicatif en production) ;
- PUT avec Content-Type ;
- GET et streaming ;
- taille maximale ;
- objet absent ;
- erreurs transitoires et retry avec backoff ;
- chiffrement au repos, lifecycle, versioning, sauvegarde et contrôle d'accès.

Ne pas exposer les identifiants S3 dans ConfigMap, logs, manifests versionnés ou paramètres de ligne de commande.
