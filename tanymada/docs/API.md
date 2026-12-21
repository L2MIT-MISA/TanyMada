# Contrat API — base : `http://localhost:8080/tanymada/api/v1`

Le front appelle `/api/v1/...` ; Vite redirige vers Tomcat automatiquement.
Connexion : en-tête `Authorization: Bearer <token>` (géré par `common/http.ts`).
Erreurs : `{ "message": "texte lisible" }` avec un code HTTP (400, 401, 403, 404, 409, 500).

Les noms des champs JSON = les attributs des classes `modele/` = `frontend/src/common/types.ts`.

| Méthode | Route | Accès | Propriétaire | État |
|---|---|---|---|---|
| GET | `/layers/parcels` | Public (GeoJSON) | P1 | ✅ exemple |
| GET | `/parcels/{id}/summary` | Public (sans propriétaire) | P1 | TODO |
| POST | `/auth/otp` | Public | P2 | ✅ exemple |
| POST | `/auth/verify` | Public | P2 | ✅ exemple |
| GET | `/me/parcels` | Connecté | P2 | TODO |
| GET | `/requests` | Connecté | P3 | ✅ exemple |
| POST | `/requests` | Connecté | P3 | TODO |
| GET | `/agent/requests` | Agent | P3 | TODO |
| PATCH | `/agent/requests/{id}` | Agent | P3 | TODO |
| GET | `/agriculture/advice?parcelId=` | Public | P4 | TODO |
| GET | `/mining/indices?parcelId=` | Public | P4 | TODO |
| GET | `/listings` | Public | P4 | ✅ exemple |
| POST | `/listings` | Titulaire | P4 | TODO |

Les pages React de départ appellent déjà ces routes : tant qu'une route est « TODO »,
la page affiche une erreur. C'est normal : c'est ton travail de la faire fonctionner.

## Règles
- Chaque personne possède ses **préfixes** (`/layers`, `/auth`, `/requests`, `/agriculture`...).
  Ne pas déclarer de `@WebServlet` sous le préfixe d'un autre.
- Ajouter une route dans son préfixe : OK, on met à jour ce tableau. Changer/supprimer une route existante : prévenir l'équipe.
- Jamais de `ownerId` ni de CIN dans une réponse publique.
