-- ============================================================
-- VÉRIFICATION POST-MIGRATION
-- ============================================================
-- À exécuter après la migration 2027-01-02_corrections.sql
-- Tous les SELECT doivent retourner les résultats attendus.
-- ============================================================

SET search_path TO agriculture, public;

\echo '=== 1. Groupes et poids (attendu : 3 groupes, somme 1.00) ==='
SELECT code, nom, poids FROM groupes_criteres ORDER BY id;
SELECT SUM(poids) AS somme_poids FROM groupes_criteres;

\echo '=== 2. Critères par groupe (attendu : 5 critères) ==='
SELECT cr.code AS critere, gc.code AS groupe, gc.poids
FROM criteres cr
JOIN groupes_criteres gc ON gc.id = cr.groupe_id
ORDER BY gc.id, cr.id;

\echo '=== 3. Critères supprimés (attendu : 0 ligne) ==='
SELECT code FROM criteres
WHERE code IN ('pente', 'distance_eau', 'distance_route', 'argile');

\echo '=== 4. Groupes supprimés (attendu : 0 ligne) ==='
SELECT code FROM groupes_criteres
WHERE code IN ('eau', 'accessibilite');

\echo '=== 5. Cultures avec 4 critères (attendu : 0 ligne) ==='
SELECT c.code, COUNT(DISTINCT cr.code) AS nb
FROM cultures c
JOIN exigences_cultures ec ON ec.culture_id = c.id
JOIN criteres cr ON cr.id = ec.critere_id
WHERE c.active = TRUE
  AND cr.code IN ('temperature_moyenne', 'pluviometrie_annuelle', 'ph', 'altitude')
GROUP BY c.code
HAVING COUNT(DISTINCT cr.code) != 4;

\echo '=== 6. Doublons texture (attendu : 0 ligne) ==='
SELECT c.code, COUNT(*) AS nb
FROM cultures c
JOIN exigences_textures_cultures et ON et.culture_id = c.id
GROUP BY c.code
HAVING COUNT(*) > 1;

\echo '=== 7. Altitudes corrigées ==='
SELECT c.code, ec.borne_a, ec.borne_b, ec.borne_c, ec.borne_d
FROM exigences_cultures ec
JOIN cultures c ON c.id = ec.culture_id
JOIN criteres cr ON cr.id = ec.critere_id
WHERE cr.code = 'altitude'
  AND c.code IN ('aubergine', 'citron', 'cafe', 'vanille', 'the', 'girofle', 'cacao', 'sisal')
ORDER BY c.code;

\echo '=== 8. Altitudes suspectes restantes (< 1000m) ==='
SELECT c.code, ec.borne_c AS altitude_max
FROM exigences_cultures ec
JOIN cultures c ON c.id = ec.culture_id
JOIN criteres cr ON cr.id = ec.critere_id
WHERE cr.code = 'altitude' AND ec.borne_c < 1000
ORDER BY ec.borne_c;

\echo '=== 9. Critère texture_sol présent ? ==='
SELECT cr.code, gc.code AS groupe
FROM criteres cr
JOIN groupes_criteres gc ON gc.id = cr.groupe_id
WHERE cr.code = 'texture_sol';