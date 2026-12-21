# Personne 4 — Agriculture, mines & annonces (package Java)

**Mon espace Java.** Je travaille ici et seulement ici (+ mon script `backend/sql/p4_valorisation.sql`).
User stories : US-107, 108, 201–205

Chaîne à respecter : **servlet → service → dao → base**.
- Nouvelle table : dans mon script SQL, puis une classe dans `modele/`.
- Nouvelle route : un nouveau `*Servlet` avec `@WebServlet("/api/v1/mon-prefixe/*")`.

Ne pas modifier sans prévenir : `common/`, `00_commun.sql`.
