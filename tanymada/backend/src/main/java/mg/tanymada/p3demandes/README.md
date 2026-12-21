# Personne 3 — Demandes & console agent (package Java)

**Mon espace Java.** Je travaille ici et seulement ici (+ mon script `backend/sql/p3_demandes.sql`).
User stories : US-105, 401, 402, 404, 405

Chaîne à respecter : **servlet → service → dao → base**.
- Nouvelle table : dans mon script SQL, puis une classe dans `modele/`.
- Nouvelle route : un nouveau `*Servlet` avec `@WebServlet("/api/v1/mon-prefixe/*")`.

Ne pas modifier sans prévenir : `common/`, `00_commun.sql`.
