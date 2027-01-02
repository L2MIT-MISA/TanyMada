-- ============================================================
-- TANYMADA AGRICULTURE
-- Migration 2027-01-02 : corrections post-revue
-- ============================================================
-- Ce script :
--   1. Supprime les critères non mesurables
--   2. Rééquilibre les poids des groupes
--   3. Corrige les altitudes erronées
--   4. Déduplique les textures (banane, cafe)
--   5. Améliore les altitudes des cultures stratégiques
--   6. Vérifie la cohérence finale
--
-- ⚠️ ATTENTION : faites un backup AVANT d'exécuter.
--   pg_dump -U <user> -d <db> -t 'agriculture.*' \
--     > backup_avant_corrections.sql
-- ============================================================

SET search_path TO agriculture, public;

BEGIN;

-- ============================================================
-- 1. SUPPRIMER LES CRITÈRES NON MESURABLES
-- ============================================================

-- 1.1 Vérifier les exigences liées à ces critères
--     (si > 0, à investiguer avant de supprimer)
SELECT cr.code, COUNT(ec.id) AS nb_exigences
FROM criteres cr
LEFT JOIN exigences_cultures ec ON ec.critere_id = cr.id
WHERE cr.code IN ('pente', 'distance_eau', 'distance_route', 'argile')
GROUP BY cr.code;

-- 1.2 Supprimer les exigences (au cas où)
DELETE FROM exigences_cultures
WHERE critere_id IN (
    SELECT id FROM criteres
    WHERE code IN ('pente', 'distance_eau', 'distance_route', 'argile')
);

-- 1.3 Supprimer les critères
DELETE FROM criteres
WHERE code IN ('pente', 'distance_eau', 'distance_route', 'argile');

-- 1.4 Supprimer les groupes devenus vides
DELETE FROM groupes_criteres
WHERE code IN ('eau', 'accessibilite');

-- 1.5 Vérifier ce qui reste
-- Attendu : climat, sol, relief
SELECT id, code, nom, poids FROM groupes_criteres ORDER BY id;


-- ============================================================
-- 2. RÉÉQUILIBRER LES POIDS (somme = 1.00)
-- ============================================================
-- Avant : climat 0.30×2, sol 0.25×2 (+ argile), relief 0.15×2 (+ pente),
--         eau 0.15, accessibilite 0.15
-- Après : climat 0.40, sol 0.40, relief 0.20 (somme = 1.00)
--
-- Justification : climat et sol sont les deux facteurs
-- les mieux documentés et mesurables. Le relief (altitude)
-- reste un facteur discriminant mais secondaire.
-- ============================================================

UPDATE groupes_criteres SET poids = 0.40 WHERE code = 'climat';
UPDATE groupes_criteres SET poids = 0.40 WHERE code = 'sol';
UPDATE groupes_criteres SET poids = 0.20 WHERE code = 'relief';

-- Vérifier que la somme = 1.00
SELECT SUM(poids) AS somme_poids FROM groupes_criteres;


-- ============================================================
-- 3. CORRIGER LES ALTITUDES ERRONÉES
-- ============================================================
-- Aubergine : 50 m → 2000 m (plausible Madagascar)
-- Citron    : 500 m → 1500 m
-- ============================================================

UPDATE exigences_cultures
SET borne_c = 2000, borne_d = 2000
WHERE culture_id = (SELECT id FROM cultures WHERE code = 'aubergine')
  AND critere_id = (SELECT id FROM criteres WHERE code = 'altitude');

UPDATE exigences_cultures
SET borne_c = 1500, borne_d = 1500
WHERE culture_id = (SELECT id FROM cultures WHERE code = 'citron')
  AND critere_id = (SELECT id FROM criteres WHERE code = 'altitude');


-- ============================================================
-- 4. DÉDUPLIQUER LES TEXTURES (banane, cafe)
-- ============================================================

-- 4.1 Voir les doublons avant
SELECT c.code AS culture, et.ecoportcode, et.nom_scientifique,
       et.textures_optimales, et.textures_tolerees
FROM exigences_textures_cultures et
JOIN cultures c ON c.id = et.culture_id
WHERE c.code IN ('banane', 'cafe')
ORDER BY c.code, et.ecoportcode;

-- 4.2 Cafe : retirer 749 (arabica), garder 750 (robusta)
DELETE FROM exigences_textures_cultures
WHERE culture_id = (SELECT id FROM cultures WHERE code = 'cafe')
  AND ecoportcode = 749;

-- 4.3 Banane : retirer le doublon
--     ⚠️ ADAPTER le ecoportcode à la ligne à supprimer
--     (voir le SELECT 4.1). Généralement le 2ème.
--     Exécuter d'abord le SELECT, puis adapter le DELETE.
DELETE FROM exigences_textures_cultures
WHERE culture_id = (SELECT id FROM cultures WHERE code = 'banane')
  AND ecoportcode = 7848   -- ← à adapter si besoin
  AND ctid = (
      SELECT ctid FROM exigences_textures_cultures
      WHERE culture_id = (SELECT id FROM cultures WHERE code = 'banane')
        AND ecoportcode = 7848
      LIMIT 1
  );

-- 4.4 Vérifier qu'il n'y a plus de doublon
SELECT c.code, COUNT(*) AS nb_textures
FROM cultures c
JOIN exigences_textures_cultures et ON et.culture_id = c.id
GROUP BY c.code
HAVING COUNT(*) > 1;


-- ============================================================
-- 5. AMÉLIORER LES ALTITUDES DES CULTURES STRATÉGIQUES
-- ============================================================
-- Remplacer [0, 0, X, X] (demi-trapèze) par [a, b, c, d]
-- (vrai trapèze avec optimal).
--
-- Sources : littérature agronomique (CIRAD, IRD, FAO)
-- ============================================================

-- 5.1 Café (robusta) : 400-1000 optimal, 0-1300 supportable
--     (Coffea canephora - culture de basse à moyenne altitude)
UPDATE exigences_cultures
SET borne_a = 0, borne_b = 400, borne_c = 1000, borne_d = 1300
WHERE culture_id = (SELECT id FROM cultures WHERE code = 'cafe')
  AND critere_id = (SELECT id FROM criteres WHERE code = 'altitude');

-- 5.2 Vanille : 0-500 optimal, 0-600 supportable
--     (Vanilla planifolia - plaines côtières humides)
UPDATE exigences_cultures
SET borne_a = 0, borne_b = 0, borne_c = 500, borne_d = 600
WHERE culture_id = (SELECT id FROM cultures WHERE code = 'vanille')
  AND critere_id = (SELECT id FROM criteres WHERE code = 'altitude');

-- 5.3 Thé : 800-2000 optimal, 0-2200 supportable
--     (Camellia sinensis - hautes terres)
UPDATE exigences_cultures
SET borne_a = 0, borne_b = 800, borne_c = 2000, borne_d = 2200
WHERE culture_id = (SELECT id FROM cultures WHERE code = 'the')
  AND critere_id = (SELECT id FROM criteres WHERE code = 'altitude');

-- 5.4 Girofle : 0-600 optimal, 0-900 supportable
--     (Eugenia aromatica - plaines côtières)
UPDATE exigences_cultures
SET borne_a = 0, borne_b = 0, borne_c = 600, borne_d = 900
WHERE culture_id = (SELECT id FROM cultures WHERE code = 'girofle')
  AND critere_id = (SELECT id FROM criteres WHERE code = 'altitude');

-- 5.5 Cacao : 0-600 optimal, 0-900 supportable
--     (Theobroma cacao - plaines chaudes et humides)
UPDATE exigences_cultures
SET borne_a = 0, borne_b = 0, borne_c = 600, borne_d = 900
WHERE culture_id = (SELECT id FROM cultures WHERE code = 'cacao')
  AND critere_id = (SELECT id FROM criteres WHERE code = 'altitude');

-- 5.6 Sisal : déjà un vrai trapèze [0, 0, 1800, 2000] → garder
--     (vérification seulement)
SELECT c.code, ec.borne_a, ec.borne_b, ec.borne_c, ec.borne_d
FROM exigences_cultures ec
JOIN cultures c ON c.id = ec.culture_id
JOIN criteres cr ON cr.id = ec.critere_id
WHERE cr.code = 'altitude'
  AND c.code IN ('cafe', 'vanille', 'the', 'girofle', 'cacao', 'sisal')
ORDER BY c.code;


-- ============================================================
-- 6. VÉRIFIER LA COHÉRENCE FINALE
-- ============================================================

-- 6.1 Liste des critères avec leur groupe
SELECT cr.code AS critere, gc.code AS groupe, gc.poids
FROM criteres cr
JOIN groupes_criteres gc ON gc.id = cr.groupe_id
ORDER BY gc.id, cr.id;

-- 6.2 Somme des poids (attendu : 1.00)
SELECT SUM(poids) AS somme_poids FROM groupes_criteres;

-- 6.3 Toutes les cultures ont-elles altitude/temp/pluie/ph ?
SELECT c.code, COUNT(DISTINCT cr.code) AS nb_criteres
FROM cultures c
JOIN exigences_cultures ec ON ec.culture_id = c.id
JOIN criteres cr ON cr.id = ec.critere_id
WHERE c.active = TRUE
  AND cr.code IN ('temperature_moyenne', 'pluviometrie_annuelle', 'ph', 'altitude')
GROUP BY c.code
HAVING COUNT(DISTINCT cr.code) != 4;
-- Attendu : 0 lignes

-- 6.4 Plus de doublon texture
SELECT c.code, COUNT(*) AS nb_textures
FROM cultures c
JOIN exigences_textures_cultures et ON et.culture_id = c.id
GROUP BY c.code
HAVING COUNT(*) > 1;
-- Attendu : 0 lignes

-- 6.5 Altitudes suspectes (< 1000m)
SELECT c.code, ec.borne_c AS altitude_max
FROM exigences_cultures ec
JOIN cultures c ON c.id = ec.culture_id
JOIN criteres cr ON cr.id = ec.critere_id
WHERE cr.code = 'altitude' AND ec.borne_c < 1000
ORDER BY ec.borne_c;
-- Attendu : vanille (600), pamplemousse (800), girofle (900), cacao (900)

COMMIT;

-- ============================================================
-- FIN DE LA MIGRATION
-- ============================================================
-- Si un problème survient, rollback :
--   ROLLBACK;
-- Ou restaurer le backup :
--   psql -U <user> -d <db> < backup_avant_corrections.sql
-- ============================================================
