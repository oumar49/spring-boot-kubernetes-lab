# 02 — Développer l'application Spring Boot

## Lire le code

- `KnoteApplication` : point d'entrée.
- `Note` : document MongoDB.
- `NoteRepository` : repository Spring Data.
- `NoteController` : API HTTP et rendu Markdown.
- `ObjectStorage` : port applicatif indépendant du fournisseur.
- `MinioObjectStorage` : adaptateur pédagogique de compatibilité avec le tutoriel original, avec retries bornés à l’écriture.

Le code privilégie une API JSON et une page HTML statique minimale, plutôt qu'un moteur de templates serveur. Cela simplifie l'observation de l'API et les tests `curl` sans perdre le scénario de prise de notes.

## Endpoints

| Méthode | Endpoint | Rôle |
|---|---|---|
| GET | `/api/notes` | lister les notes |
| POST | `/api/notes` | créer une note Markdown |
| POST | `/api/images` | téléverser une image multipart (`file`) |
| GET | `/api/images/{key}` | récupérer une image |
| GET | `/actuator/health` | état global |
| GET | `/actuator/health/readiness` | readiness |
| GET | `/actuator/health/liveness` | liveness |
| GET | `/actuator/prometheus` | métriques Prometheus |

## Lancer les tests et comprendre les dépendances

```bash
./mvnw clean verify
```

Le laboratoire doit être complété par des tests d'intégration MongoDB et stockage objet avant toute utilisation non pédagogique. Les tests présents illustrent les contraintes de validation ; ils ne prétendent pas couvrir toute la logique métier.

## Challenge

Ajouter : pagination, identifiant d'auteur, validation du Markdown, suppression de note et suppression de l'objet associé, tests d'intégration, gestion centralisée des erreurs (`ProblemDetail`), limites de débit et authentification.

### Sécurité Markdown

Le rendu CommonMark produit du HTML, puis Jsoup applique une allowlist `basicWithImages`. Cela réduit les risques XSS mais ne remplace pas une revue de sécurité, une CSP, la validation des URLs d'images et des tests XSS.
