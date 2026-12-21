-- PERSONNE 4 : table des annonces + données fictives. (À lancer APRÈS 00_commun.sql)
DROP TABLE IF EXISTS annonce CASCADE;

CREATE TABLE annonce (
    id           VARCHAR(10) PRIMARY KEY,
    parcel_id    VARCHAR(10) NOT NULL REFERENCES parcelle(id),
    prix_ariary  BIGINT NOT NULL,
    statut       VARCHAR(10) NOT NULL DEFAULT 'active'
        CHECK (statut IN ('active','reservee','retiree'))
);

INSERT INTO annonce VALUES ('A-001','P-001',45000000,'active');

-- Indices miniers (données fictives)
-- ============================================================
-- Indices miniers (données fictives de démonstration)
-- ============================================================

DROP TABLE IF EXISTS indice_minier CASCADE;

CREATE TABLE indice_minier (
    id         VARCHAR(10)  PRIMARY KEY,
    nom        VARCHAR(100) NOT NULL,
    substance  VARCHAR(50)  NOT NULL,
    longitude  NUMERIC(9,6) NOT NULL,
    latitude   NUMERIC(9,6) NOT NULL,
    statut     VARCHAR(25)  NOT NULL
        CHECK (statut IN ('indice', 'permis_recherche', 'permis_exploitation')),
    source     VARCHAR(200) NOT NULL
);

INSERT INTO indice_minier (id, nom, substance, longitude, latitude, statut, source) VALUES
-- Groupe serré autour de Moramanga (pour tester une petite zone)
('M-001', 'Indice de Moramanga Nord',       'graphite',     48.232000, -18.948000, 'indice',             'Donnée fictive de démonstration'),
('M-002', 'Indice de Moramanga Sud',        'graphite',     48.241000, -18.961000, 'permis_recherche',   'Donnée fictive de démonstration'),
('M-003', 'Indice de Moramanga Centre',     'nickel',       48.236000, -18.955000, 'indice',             'Donnée fictive de démonstration'),
('M-004', 'Indice d''Ambatovy',             'cobalt',       48.345000, -18.812000, 'permis_exploitation','Donnée fictive de démonstration'),

-- Région d'Antananarivo / Analamanga
('M-005', 'Indice d''Antsirabe',            'mica',         47.033000, -19.866000, 'indice',             'Donnée fictive de démonstration'),
('M-006', 'Indice de Soamahamanina',        'terres_rares', 46.805000, -19.181000, 'permis_recherche',   'Donnée fictive de démonstration'),
('M-007', 'Indice d''Anjozorobe',           'or',           47.858000, -18.410000, 'indice',             'Donnée fictive de démonstration'),
('M-008', 'Indice de Betafo',               'quartz',       46.853000, -19.837000, 'indice',             'Donnée fictive de démonstration'),

-- Côte Est
('M-009', 'Indice de Toamasina',            'ilmenite',     49.401000, -18.150000, 'permis_recherche',   'Donnée fictive de démonstration'),
('M-010', 'Indice de Vatomandry',           'graphite',     48.973000, -19.332000, 'indice',             'Donnée fictive de démonstration'),
('M-011', 'Indice de Fenerive-Est',         'graphite',     49.407000, -17.388000, 'permis_exploitation','Donnée fictive de démonstration'),

-- Grand Sud
('M-012', 'Indice de Taolagnaro',           'ilmenite',     46.983000, -25.032000, 'permis_exploitation','Donnée fictive de démonstration'),
('M-013', 'Indice de Mandena',              'ilmenite',     47.004000, -24.953000, 'permis_exploitation','Donnée fictive de démonstration'),
('M-014', 'Indice d''Ilakaka',              'saphir',       45.253000, -22.701000, 'permis_recherche',   'Donnée fictive de démonstration'),
('M-015', 'Indice de Sakaraha',             'saphir',       44.960000, -22.904000, 'indice',             'Donnée fictive de démonstration'),

-- Centre-Nord / Alaotra-Mangoro
('M-016', 'Indice d''Andilamena',           'saphir',       48.580000, -17.013000, 'indice',             'Donnée fictive de démonstration'),
('M-017', 'Indice d''Ambatondrazaka',       'or',           48.414000, -17.834000, 'indice',             'Donnée fictive de démonstration'),
('M-018', 'Indice de Didy',                 'graphite',     48.550000, -18.133000, 'permis_recherche',   'Donnée fictive de démonstration'),

-- Nord
('M-019', 'Indice d''Ambilobe',             'or',           48.996000, -13.195000, 'indice',             'Donnée fictive de démonstration'),
('M-020', 'Indice de Nosy Be',              'quartz',       48.264000, -13.317000, 'indice',             'Donnée fictive de démonstration'),
('M-021', 'Indice d''Andapa',               'béryl',        49.636000, -14.653000, 'permis_recherche',   'Donnée fictive de démonstration'),

-- Ouest
('M-022', 'Indice de Mahajanga',            'bauxite',      46.317000, -15.717000, 'indice',             'Donnée fictive de démonstration'),
('M-023', 'Indice de Sambava',              'vanadium',     50.173000, -14.266000, 'indice',             'Donnée fictive de démonstration'),
('M-024', 'Indice de Morondava',            'charbon',      44.283000, -20.283000, 'permis_recherche',   'Donnée fictive de démonstration'),
('M-025', 'Indice de Tuléar',               'étain',        43.667000, -23.350000, 'indice',             'Donnée fictive de démonstration'),
('M-026', 'Indice d''Ihosy',                'rubis',        46.125000, -22.405000, 'indice',             'Donnée fictive de démonstration');