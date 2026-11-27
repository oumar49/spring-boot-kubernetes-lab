# Créer le dépôt GitHub et publier le tutoriel Web

## 1. Créer le dépôt

1. Connecte-toi à GitHub.
2. Clique sur `+` → `New repository`.
3. Nom suggéré : `spring-boot-kubernetes-lab`.
4. Description : `Hands-on Cloud Native lab: Spring Boot, Docker, Kubernetes, CI/CD and observability`.
5. Choisis `Public` si tu veux partager le site Pages et le code ; sinon `Private` et vérifie les possibilités Pages de ton offre.
6. Ne coche pas l'option d'ajout automatique README, `.gitignore` ou licence : le dossier local les contient déjà.
7. Crée le dépôt.

## 2. Préparer le dossier local

Décompresse l'archive, ouvre un terminal dans le dossier `spring-boot-kubernetes-lab`, puis :

```bash
git init -b main
git add .
git status
git commit -m "feat: initial Spring Boot Kubernetes learning lab"
```

Avant le commit, vérifier qu'aucun `.env`, mot de passe réel, certificat ou clé privée n'est présent.

## 3. Relier et pousser

Remplace `TON-USERNAME` par ton identifiant GitHub :

```bash
git remote add origin https://github.com/TON-USERNAME/spring-boot-kubernetes-lab.git
git remote -v
git push -u origin main
```

Authentifie-toi avec GitHub CLI (`gh auth login`) ou le mécanisme HTTPS/SSH recommandé par GitHub. Ne mets jamais un Personal Access Token dans l'URL ou dans le dépôt.

## 4. Activer GitHub Pages

Le workflow `.github/workflows/pages.yml` construit le site MkDocs et publie son artefact via GitHub Actions.

1. Dans le dépôt : `Settings` → `Pages`.
2. Dans `Build and deployment`, choisir `GitHub Actions` comme source.
3. Modifier `mkdocs.yml` : remplacer `REPLACE_OWNER` et `REPLACE_REPO` par ton compte et le nom du dépôt.
4. Modifier `site_url` et `repo_url` de la même façon.
5. Commit/push les modifications.
6. Ouvrir l'onglet `Actions`, vérifier le workflow `publish-docs`.
7. Une fois terminé, le site sera accessible à l'adresse `https://TON-USERNAME.github.io/spring-boot-kubernetes-lab/`.

Le site est public par défaut. Ne jamais publier de secrets, données personnelles ou fichiers de configuration privés dans le dépôt Pages.

## 5. Vérifier le site en local (facultatif)

```bash
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements-docs.txt
mkdocs serve
```

Ouvrir `http://127.0.0.1:8000`.

## 6. Après le premier push

- Vérifier `Actions` : CI verte, workflow Pages vert.
- Vérifier `Packages` : package GHCR après un push main/tag.
- Mettre le package en public si tu souhaites que les utilisateurs puissent tirer l'image sans authentification.
- Ajouter une description, topics (`spring-boot`, `kubernetes`, `cloud-native`, `devops`, `platform-engineering`) et une image sociale au dépôt.
- Créer une release `v1.0.0` lorsque le premier parcours est réellement validé.


## Démarrer le laboratoire Kubernetes après le premier push

Le déploiement principal se fait localement avec Kind ; EKS/AKS sont facultatifs. Après avoir cloné le dépôt sur ta machine :

```bash
git clone https://github.com/TON-USERNAME/spring-boot-kubernetes-lab.git
cd spring-boot-kubernetes-lab
./mvnw -B clean verify
./scripts/start-kind-lab.sh
```

Ouvre ensuite http://localhost:8080. Vérifie le cluster avec `kubectl -n knote get pods,svc,pvc`. Pour arrêter et supprimer le cluster et ses données de démonstration : `./scripts/stop-kind-lab.sh`. Le guide de référence est `docs/06-kubernetes.md`.
