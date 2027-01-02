-- ============================================================
-- ALTITUDES DES CULTURES STRATÉGIQUES À MADAGASCAR
-- ============================================================
-- Sources :
--   - CIRAD (café, cacao, vanille)
--   - IRD (thé, girofle)
--   - FAO Ecocrop (compléments)
--
-- Format : [a, b, c, d] = trapèze
--   a = borne basse éliminatoire
--   b = borne basse optimale
--   c = borne haute optimale
--   d = borne haute éliminatoire
-- ============================================================

SET search_path TO agriculture, public;

BEGIN;

-- Table temporaire des altitudes stratégiques
CREATE TEMP TABLE altitudes_strategiques (
    code_culture VARCHAR(50),
    a NUMERIC(15,5),
    b NUMERIC(15,5),
    c NUMERIC(15,5),
    d NUMERIC(15,5),
    source VARCHAR(100)
) ON COMMIT DROP;

INSERT INTO altitudes_strategiques VALUES
    ('cafe',       0,  400, 1000, 1300, 'CIRAD/Coffea canephora'),
    ('vanille',    0,    0,  500,  600, 'CIRAD/Vanilla planifolia'),
    ('the',        0,  800, 2000, 2200, 'IRD/Camellia sinensis'),
    ('girofle',    0,    0,  600,  900, 'IRD/Eugenia aromatica'),
    ('cacao',      0,    0,  600,  900, 'CIRAD/Theobroma cacao'),
    ('sisal',      0,    0, 1800, 2000, 'FAO/Agave sisalana (déjà OK)'),
    ('palmier_a_huile', 0, 0, 500, 1300, 'CIRAD/Elaeis guineensis'),
    ('poivre_noir',     0, 0, 900, 2000, 'CIRAD/Piper nigrum');

-- Appliquer
UPDATE exigences_cultures ec
SET borne_a = s.a,
    borne_b = s.b,
    borne_c = s.c,
    borne_d = s.d
FROM altitudes_strategiques s,
     cultures c,
     criteres cr
WHERE ec.culture_id = c.id
  AND c.code = s.code_culture
  AND ec.critere_id = cr.id
  AND cr.code = 'altitude';

-- Vérification
SELECT c.code, ec.borne_a, ec.borne_b, ec.borne_c, ec.borne_d
FROM exigences_cultures ec
JOIN cultures c ON c.id = ec.culture_id
JOIN criteres cr ON cr.id = ec.critere_id
WHERE cr.code = 'altitude'
  AND c.code IN (SELECT code_culture FROM altitudes_strategiques)
ORDER BY c.code;

COMMIT;