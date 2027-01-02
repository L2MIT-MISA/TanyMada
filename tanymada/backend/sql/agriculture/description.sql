-- ============================================================
-- Enrichir le catalogue avec des descriptions
-- ============================================================

-- Riz irrigué
UPDATE agriculture.cultures SET description =
    'Culture céréalière de base à Madagascar, le riz irrigué est cultivé en plaine '
    || 'avec maîtrise de l''eau. Il demande un sol fertile, une température de 20-30°C '
    || 'et une pluviométrie abondante (1500-2000 mm/an). Idéal pour les bas-fonds '
    || 'et les périmètres irrigués.'
WHERE code = 'riz_irrigue';

-- Riz pluvial
UPDATE agriculture.cultures SET description =
    'Riz cultivé sans irrigation, dépendant uniquement des pluies. Moins exigeant '
    || 'en eau que le riz irrigué, il convient aux zones où l''irrigation n''est pas '
    || 'possible. Rendement plus variable.'
WHERE code = 'riz_pluvial';

-- Manioc
UPDATE agriculture.cultures SET description =
    'Tubercule très résistant, cultivé dans toute l''île. Le manioc pousse sur des sols '
    || 'pauvres et supporte la sécheresse. Cycle de 8 à 18 mois. Aliment de base '
    || 'et matière première pour le tapioca.'
WHERE code = 'manioc';

-- Patate douce
UPDATE agriculture.cultures SET description =
    'Légume-racine à croissance rapide (3-5 mois). La patate douce est riche en '
    || 'vitamines A et C. Elle tolère des sols pauvres et une pluviométrie modérée '
    || '(750-2000 mm/an). Cultivée dans les zones tropicales et subtropicales.'
WHERE code = 'patate_douce';

-- Maïs
UPDATE agriculture.cultures SET description =
    'Céréale vivrière et commerciale. Le maïs demande une température chaude (18-33°C) '
    || 'et une bonne pluviométrie (600-1200 mm/an). Utilisé pour l''alimentation humaine '
    || 'et animale.'
WHERE code = 'mais';

-- Canne à sucre
UPDATE agriculture.cultures SET description =
    'Plante industrielle à longue croissance (12-18 mois). La canne à sucre exige '
    || 'une température chaude (24-37°C) et une pluviométrie élevée (1500-2000 mm/an). '
    || 'Source de sucre et de bioéthanol.'
WHERE code = 'canne_a_sucre';

-- Banane
UPDATE agriculture.cultures SET description =
    'Fruit tropical très consommé. Le bananier demande une température chaude '
    || '(23-33°C), une pluviométrie abondante (1200-3600 mm/an) et un sol riche. '
    || 'Fructification en 9-12 mois.'
WHERE code = 'banane';

-- Café
UPDATE agriculture.cultures SET description =
    'Culture commerciale d''altitude. Le café (robusta à Madagascar) préfère une '
    || 'température de 20-30°C, une pluviométrie de 1700-3000 mm/an et une altitude '
    || 'de 400 à 1300 m. Source de revenus d''exportation.'
WHERE code = 'cafe';

-- Vanille
UPDATE agriculture.cultures SET description =
    'Orchidée tropicale d''altitude basse (0-600 m). La vanille demande une '
    || 'pluviométrie élevée (2000-2500 mm/an), une température chaude (21-30°C) '
    || 'et une pollinisation manuelle. Production mondiale concentrée à Madagascar.'
WHERE code = 'vanille';

-- Girofle
UPDATE agriculture.cultures SET description =
    'Épice d''altitude basse (0-900 m). Le giroflier demande une température chaude '
    || '(24-34°C) et une pluviométrie de 1500-3600 mm/an. Les clous de girofle '
    || 'sont récoltés avant maturité.'
WHERE code = 'girofle';

-- Cacao
UPDATE agriculture.cultures SET description =
    'Arbre tropical d''altitude basse (0-900 m). Le cacaoyer demande une température '
    || 'chaude (21-32°C), une pluviométrie élevée (1200-3000 mm/an) et une ombre '
    || 'partielle. Source de chocolat.'
WHERE code = 'cacao';

-- Thé
UPDATE agriculture.cultures SET description =
    'Arbuste d''altitude (800-2200 m). Le théier demande une température fraîche '
    || '(20-30°C), une pluviométrie de 1400-2000 mm/an et un sol acide (pH 4.5-5.5). '
    || 'Récolte des jeunes pousses.'
WHERE code = 'the';

-- Ananas
UPDATE agriculture.cultures SET description =
    'Fruit tropical à croissance lente (12-18 mois). L''ananas demande une '
    || 'température chaude (21-30°C), une pluviométrie de 800-2500 mm/an et un sol '
    || 'bien drainé. Originaire d''Amérique du Sud, cultivé à Madagascar.'
WHERE code = 'ananas';

-- Citron
UPDATE agriculture.cultures SET description =
    'Agrume d''altitude moyenne (0-1500 m). Le citronnier demande une température '
    || 'de 15-28°C, une pluviométrie de 1000-2300 mm/an et un sol bien drainé. '
    || 'Fructification toute l''année.'
WHERE code = 'citron';

-- Mangue
UPDATE agriculture.cultures SET description =
    'Fruit tropical d''altitude basse (0-1200 m). Le manguier demande une '
    || 'température chaude (24-30°C), une pluviométrie de 600-1500 mm/an et une '
    || 'saison sèche pour la fructification. Fruit très consommé.'
WHERE code = 'mangue';

-- Pomme
UPDATE agriculture.cultures SET description =
    'Fruit d''altitude (0-1800 m). Le pommier demande une température fraîche '
    || '(14-27°C) et une pluviométrie de 700-2500 mm/an. Culture possible à '
    || 'Madagascar dans les hautes terres.'
WHERE code = 'pomme';

-- Laitue
UPDATE agriculture.cultures SET description =
    'Légume-feuille à croissance rapide (2-3 mois). La laitue demande une '
    || 'température fraîche (12-21°C), une pluviométrie de 1100-1400 mm/an et un sol '
    || 'riche. Idéale pour les jardins maraîchers.'
WHERE code = 'laitue';

-- Noix de cajou
UPDATE agriculture.cultures SET description =
    'Arbre tropical d''altitude basse (0-1200 m). L''anacardier demande une '
    || 'température chaude (15-35°C), une pluviométrie de 750-1600 mm/an et un sol '
    || 'bien drainé. La noix de cajou est très exportée.'
WHERE code = 'noix_de_cajou';

-- Haricot sec
UPDATE agriculture.cultures SET description =
    'Légumineuse à grains. Le haricot demande une température de 16-25°C, une '
    || 'pluviométrie de 500-2000 mm/an et un sol bien drainé. Source de protéines '
    || 'végétales.'
WHERE code = 'haricot_sec';

-- Haricot vert
UPDATE agriculture.cultures SET description =
    'Légume-fruit. Le haricot vert demande une température de 16-25°C et une '
    || 'pluviométrie de 500-2000 mm/an. Récolte en 2-3 mois.'
WHERE code = 'haricot_vert';

-- Pomme de terre
UPDATE agriculture.cultures SET description =
    'Tubercule d''altitude. La pomme de terre demande une température fraîche '
    || '(15-25°C) et une pluviométrie modérée (500-800 mm/an). Cultivée dans les '
    || 'hautes terres.'
WHERE code = 'pomme_de_terre';