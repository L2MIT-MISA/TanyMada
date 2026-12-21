# Git — simple et commun à tous

## Branches
- `main` : version stable (jamais de travail direct dessus).
- `develop` : où on rassemble le travail de tout le monde.
- `feature/pX-nom-de-la-tache` : une branche par tâche, créée depuis `develop`.
  Exemples : `feature/p1-legende-statuts`, `feature/p3-depot-demande`.

## Mise en place (une seule fois, par le chef de projet)
```bash
git init
git add . && git commit -m "chore: socle de départ"
git branch -M main
git checkout -b develop
git remote add origin <url GitHub>
git push -u origin main develop
```
Sur GitHub : protéger `main` et `develop` (Settings → Branches → exiger une Pull Request).

## Les autres : récupérer le projet
```bash
git clone <url GitHub>
cd tanymada
git checkout develop
```

## Au quotidien
```bash
git checkout develop
git pull                                    # récupérer le travail des autres
git checkout -b feature/p1-legende-statuts
# ... je travaille dans MON espace ...
git add .
git commit -m "feat(p1): afficher la légende des statuts"
git push -u origin feature/p1-legende-statuts
```
Puis sur GitHub : **Pull Request vers `develop`**, relue par au moins 1 personne.

## Après un `git pull`
- Un autre script SQL a changé ? Relance-le sur ta base locale.
- Le `pom.xml` ou `package.json` a changé ? Relance `mvn clean package` / `npm install`.

## Messages de commit
`type(pX): description` — types : `feat`, `fix`, `docs`, `chore`.
Dossiers communs : `feat(common): ...`.

## Avant de pousser
```bash
cd backend && mvn -q compile      # le Java compile
cd frontend && npm run check      # le TypeScript compile
```

## Fichiers qui ne vont JAMAIS dans Git
`db.properties` (ton mot de passe), `target/`, `node_modules/`, `dist/` : déjà dans `.gitignore`.

## Si un conflit apparaît quand même
1. `git pull origin develop` dans ta branche.
2. Ouvre les fichiers marqués `<<<<<<<`, garde les bonnes lignes, supprime les marqueurs.
3. `git add .` puis `git commit`.
4. Si tu hésites : demande à la personne concernée.
