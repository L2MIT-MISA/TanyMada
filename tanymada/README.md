# TanyMada — socle de départ (React + TypeScript / Java JEE + PostgreSQL)

Prototype, **données fictives**. Équipe de 4 : chacun a son espace
(une carte sur l'accueil, un dossier front, un package Java, un script SQL).

> Ce socle est un **point de départ** : chaque espace contient UN petit exemple qui montre
> le chemin complet (base → DAO → service → servlet → page React). Le reste est à faire (`TODO`).

## Outils nécessaires
| Outil | Version |
|---|---|
| JDK | 17 ou plus |
| Maven | 3.9+ (ou l'IDE qui le contient : IntelliJ / Eclipse) |
| **Tomcat 10.1** | ⚠️ pas Tomcat 9 (ce projet utilise `jakarta.servlet`, pas `javax.servlet`) |
| PostgreSQL | 14+ |
| Node.js | 20+ |

## 1. Créer SA base de données locale (chacun la sienne)
```bash
psql -U postgres -c "CREATE DATABASE tanymada_dev;"
psql -U postgres -d tanymada_dev -f backend/sql/00_commun.sql
psql -U postgres -d tanymada_dev -f backend/sql/p3_demandes.sql
psql -U postgres -d tanymada_dev -f backend/sql/p4_valorisation.sql
```
(Tu peux aussi coller le contenu de chaque fichier dans l'outil de requêtes de pgAdmin.
Ordre : `00_commun.sql` toujours en premier.)

## 2. Configurer la connexion
Dans `backend/src/main/resources/` : copie `db.properties.example` en **`db.properties`**
et mets ton mot de passe PostgreSQL. Ce fichier n'est jamais envoyé sur Git.

## 3. Lancer le backend (Tomcat, port 8080)
**Avec un IDE (le plus simple)** : importer `backend/` comme projet Maven, ajouter un serveur
Tomcat 10.1, déployer le projet avec le **context path `/tanymada`**, démarrer.

**En ligne de commande** :
```bash
cd backend
mvn clean package
# copier target/tanymada.war dans le dossier webapps de Tomcat, puis démarrer Tomcat
```
Test : http://localhost:8080/tanymada/api/v1/layers/parcels doit afficher du JSON (GeoJSON).

## 4. Lancer le frontend (port 5173)
```bash
cd frontend
npm install
npm run dev
```
Ouvre http://localhost:5173 : **4 cartes**, une par personne. Vite redirige `/api/...` vers Tomcat.

## Comptes de démonstration (code OTP : 123456)
| Rôle | CIN | Téléphone |
|---|---|---|
| Citoyen (Rakoto, 2 terrains) | 101111111111 | 0340000001 |
| Citoyen (Rasoa) | 102222222222 | 0340000002 |
| Agent | 199999999999 | 0340000099 |

## Qui travaille où ?
| Carte | Pers. | Front (React) | Back (Java `mg.tanymada.…`) | SQL |
|---|---|---|---|---|
| 🟢 Carte & parcelles | **P1** | `frontend/src/features/p1-carte` | `p1carte` | `p1_carte.sql` |
| 🔵 Comptes & dossier foncier | **P2** | `frontend/src/features/p2-comptes` | `p2comptes` | `p2_comptes.sql` |
| 🟠 Demandes & console agent | **P3** | `frontend/src/features/p3-demandes` | `p3demandes` | `p3_demandes.sql` |
| 🟣 Agriculture, mines & annonces | **P4** | `frontend/src/features/p4-valorisation` | `p4valorisation` | `p4_valorisation.sql` |

Chaque package Java a la même organisation :
```
p3demandes/
├── modele/    classes Java = les objets (Demande...)
├── dao/       requêtes SQL (JDBC) — rien d'autre
├── service/   règles métier — appelle le DAO
└── servlet/   les routes de l'API — appelle le service, répond en JSON
```

## Structure complète
```
tanymada/
├── backend/
│   ├── pom.xml
│   ├── sql/                         00_commun.sql + 1 script par personne
│   └── src/main/
│       ├── resources/db.properties.example
│       └── java/mg/tanymada/
│           ├── common/              COMMUN : Database, JsonUtil, Auth
│           ├── p1carte/ p2comptes/ p3demandes/ p4valorisation/
├── frontend/src/
│   ├── common/                      COMMUN : accueil, menu, http, types
│   └── features/p1..p4/             UN dossier par personne
├── docs/                            REPARTITION.md, GIT.md, API.md
└── sandbox/personne1..4/            espace PERSO (brouillons)
```

## Les 3 règles qui évitent les conflits
1. **Je ne modifie que mon espace** : mon dossier React, mon package Java, mon script SQL.
   Pas de `web.xml` partagé : chaque servlet déclare son adresse avec `@WebServlet`.
2. **Les dossiers COMMUNS** (`common/`, `00_commun.sql`) : on prévient le groupe avant, branche dédiée.
3. **L'API est un contrat** (`docs/API.md`) : mes préfixes de routes m'appartiennent.

Lis ensuite : `docs/REPARTITION.md`, `docs/GIT.md`, `docs/API.md`.
