# Scripts SQL

| Fichier | Qui | Contenu |
|---|---|---|
| `00_commun.sql` | commun | tables `utilisateur`, `parcelle` + données fictives. **À lancer en premier.** |
| `p1_carte.sql` | P1 | tes tables (vide au départ) |
| `p2_comptes.sql` | P2 | tes tables (vide au départ) |
| `p3_demandes.sql` | P3 | table `demande` |
| `p4_valorisation.sql` | P4 | table `annonce` |

- Chaque script commence par `DROP TABLE IF EXISTS` : on peut le relancer pour repartir de zéro.
- Ne modifie que TON script. Une colonne à ajouter dans une table commune ? Parles-en au groupe.
- Les géométries sont stockées en texte GeoJSON pour l'instant (PostGIS viendra plus tard).
