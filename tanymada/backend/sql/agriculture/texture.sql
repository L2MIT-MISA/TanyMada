-- Ajouter le critère texture_sol au groupe sol
INSERT INTO criteres (groupe_id, code, nom, unite, description)
VALUES (
    (SELECT id FROM groupes_criteres WHERE code = 'sol'),
    'texture_sol',
    'Texture du sol',
    'catégorie',
    'Catégorie texturale : LEGERE, MOYENNE, LOURDE, ORGANIQUE.'
)
ON CONFLICT (code) DO NOTHING;