# 01 — Architecture et concepts

## Du monolithe simple à une application distribuable

Le tutoriel original commence avec Knote + MongoDB, écrit les images sur le disque local, puis introduit MinIO. Ce chemin reste pertinent car il met en évidence une erreur classique : un Service équilibre le trafic entre Pods, mais ne synchronise pas leurs systèmes de fichiers.

## Flux d'une note

1. Le navigateur envoie `POST /api/notes` avec du Markdown.
2. Spring valide la requête et transforme le Markdown en HTML.
3. MongoDB persiste la note.
4. La liste est servie par `GET /api/notes`.

## Flux d'une image

1. Le client envoie `POST /api/images` en multipart.
2. L'application valide taille et type déclaré, crée une clé unique et envoie l'objet au stockage S3-compatible.
3. Le client obtient un chemin `/api/images/{key}`.
4. Le stockage objet est partagé entre toutes les replicas.

Attention : le `Content-Type` envoyé par le client n'est pas une preuve du format réel. En production, inspecter la signature du fichier, appliquer une politique antivirus si nécessaire, limiter les formats, contrôler les droits et servir les fichiers avec des headers adaptés.

## Stateless ne veut pas dire sans état

Knote devient stateless du point de vue des fichiers locaux et du processus applicatif. MongoDB et le stockage objet portent toujours un état durable. Leurs sauvegardes, restauration, chiffrement, contrôle d'accès, réplication et plan de reprise sont des sujets distincts.

## Questions de validation

- Que se passe-t-il si le Pod applicatif est supprimé ?
- Que se passe-t-il si MongoDB redémarre ?
- Que se passe-t-il si le PVC est supprimé ?
- Un Service Kubernetes partage-t-il un volume entre replicas ? (Non.)
