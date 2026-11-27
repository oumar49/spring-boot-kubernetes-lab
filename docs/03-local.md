# 03 — Exécuter localement

```bash
cp .env.example .env
docker compose up -d mongo minio
docker compose ps
set -a && . ./.env && set +a
./mvnw spring-boot:run
```

Dans un second terminal :

```bash
curl -fsS http://localhost:8080/actuator/health
curl -fsS -X POST http://localhost:8080/api/notes \
  -H 'Content-Type: application/json' \
  -d '{"content":"# Kubernetes Rocks!\nUne note **Markdown**."}'
curl -fsS http://localhost:8080/api/notes
```

Upload d'image :

```bash
curl -i -F 'file=@./docs/assets/sample.png' http://localhost:8080/api/images
```

Créer toi-même `docs/assets/sample.png` ou utilise une image de test libre. Récupérer le chemin retourné et tester `GET`.

Nettoyage : `docker compose down`. Pour supprimer aussi les données locales : `docker compose down -v` (destructif).

**Important :** MinIO Community upstream est archivé et ses binaires historiques ne sont plus maintenus. Cette section sert à reproduire le concept du tutoriel. Ne pas utiliser cette image de démonstration comme dépendance exposée ou production. Le chapitre 07 explique la décision de remplacement.
