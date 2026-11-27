# 04 — Conteneuriser correctement

Le Dockerfile est multi-stage : Maven/JDK ne se retrouvent pas dans l'image runtime. Le processus s'exécute en non-root et le runtime contient un JRE.

```bash
./mvnw -B clean package -DskipTests
docker build -t knote:dev .
docker image inspect knote:dev
docker run --rm -p 8080:8080 \
  -e MONGO_URI='mongodb://host.docker.internal:27017/knote' \
  -e S3_ENDPOINT='http://host.docker.internal:9000' knote:dev
```

Sur Linux, `host.docker.internal` peut nécessiter `--add-host=host.docker.internal:host-gateway`. Préférer Compose pour le réseau local.

## À challenger

- Comparer taille de l'image et nombre de couches.
- `docker run --read-only` et vérifier les répertoires temporaires.
- `docker inspect` pour vérifier UID, ports et variables.
- Générer SBOM, signer l'image (Cosign) et déployer par digest plutôt que par tag mutable.
- Ne jamais copier `.env`, clés cloud ou secrets dans le contexte de build.
