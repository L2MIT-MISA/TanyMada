# Répartition des tâches (4 personnes)

Chaque personne fait **base de données + Java + React** de son domaine : une fonctionnalité de bout en bout.
Sa carte sur l'accueil mène à son espace React (`/p1`, `/p2`, `/p3`, `/p4`).

| | Domaine | User stories du cahier |
|---|---|---|
| **P1** | Carte & parcelles | US-102, 301, 302, 303, 304 ; couches de la carte ; Fanilo (feu du terrain) |
| **P2** | Comptes & dossier foncier | US-101, 102, 103, 104, 106 |
| **P3** | Demandes & console agent | US-105, 401, 402, 404, 405 ; assistant de régularisation (version simple) |
| **P4** | Agriculture, mines & annonces | US-107, 108, 201, 202, 204, 205 |

## Ce que contient mon espace
| Couche | Où | Mon rôle |
|---|---|---|
| Table SQL | `backend/sql/pX_....sql` | créer MES tables et mes données fictives |
| Modèle | `pXxxx/modele/` | une classe Java par table |
| DAO | `pXxxx/dao/` | les requêtes SQL |
| Service | `pXxxx/service/` | les règles métier |
| Servlet | `pXxxx/servlet/` | les routes de l'API (`@WebServlet`) |
| Pages React | `features/pX-.../` | les écrans + `api.ts` pour appeler MES routes |

## Ce qui est commun
- Java : `common/Database` (connexion), `common/JsonUtil` (JSON), `common/Auth` (lecture du token).
- SQL : `00_commun.sql` (tables `utilisateur` et `parcelle`).
- React : `common/` (accueil, menu, `http.ts`, `useFetch.ts`, `types.ts`).
- Règle : petite modification, branche `feature/common-xxx`, relue par les 3 autres.
- Réunion de 15 min par semaine.

## Lire les tables des autres, oui. Les modifier, non.
- Tout le monde peut faire `SELECT` sur `parcelle` et `utilisateur` **depuis son propre DAO**
  (exemple : P2 écrit sa requête « mes terrains » dans son `UtilisateurDao`, pas dans celui de P1).
- Besoin d'une nouvelle colonne dans une table commune ? On en parle au groupe.

## Personne n'attend personne
- Le faux login (token = id utilisateur) et les données fictives existent déjà.
- Chacun a sa base locale `tanymada_dev` : ce que je casse chez moi ne casse rien chez les autres.
- Quand j'ajoute une table, je l'ajoute dans MON script SQL : les autres le relancent après un `git pull`.

## Ordre conseillé
1. Semaine 1 : installer, lancer, comprendre l'exemple de son espace, ajouter une petite chose à soi.
2. Semaines 2-4 : réaliser ses user stories (une branche par tâche).
3. Fin : démo des 4 parcours (carte, connexion, demande, annonces/conseil).

> Le prototype n'utilise que des données **fictives**. Aucune vraie donnée dans Git.
