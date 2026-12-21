# Personne 1 — Carte & parcelles (package Java)

**Mon espace Java.** Je travaille ici et seulement ici (+ mon script `backend/sql/p1_carte.sql`).
User stories : US-102, 301–304, couches, Fanilo

Chaîne à respecter : **servlet → service → dao → base**.
- Nouvelle table : dans mon script SQL, puis une classe dans `modele/`.
- Nouvelle route : un nouveau `*Servlet` avec `@WebServlet("/api/v1/mon-prefixe/*")`.

Ne pas modifier sans prévenir : `common/`, `00_commun.sql`.
