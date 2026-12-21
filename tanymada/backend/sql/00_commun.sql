-- COMMUN : tables lues par tout le monde + données FICTIVES de démonstration.
-- Modifier ce fichier = prévenir l'équipe.

DROP TABLE IF EXISTS parcelle CASCADE;
DROP TABLE IF EXISTS utilisateur CASCADE;

CREATE TABLE utilisateur (
    id         VARCHAR(10) PRIMARY KEY,
    nom        VARCHAR(100) NOT NULL,
    cin        VARCHAR(12)  NOT NULL UNIQUE,
    telephone  VARCHAR(15)  NOT NULL,
    role       VARCHAR(10)  NOT NULL CHECK (role IN ('citoyen', 'agent'))
);

CREATE TABLE parcelle (
    id                VARCHAR(10) PRIMARY KEY,
    commune           VARCHAR(100) NOT NULL,
    surface_ha        NUMERIC(10,2) NOT NULL,
    statut            VARCHAR(20) NOT NULL
        CHECK (statut IN ('titre','certifie','en_cours','non_formalise','litige','domaine_etat')),
    source            VARCHAR(200) NOT NULL,
    date_source       DATE NOT NULL,
    fiabilite         VARCHAR(10) NOT NULL CHECK (fiabilite IN ('haute','moyenne','faible')),
    approximatif      BOOLEAN NOT NULL,
    owner_id          VARCHAR(10) REFERENCES utilisateur(id),
    geometrie_geojson TEXT NOT NULL   -- GeoJSON en texte (PostGIS viendra plus tard)
);

INSERT INTO utilisateur VALUES
 ('u1','Rakoto Jean','101111111111','0340000001','citoyen'),
 ('u2','Rasoa Marie','102222222222','0340000002','citoyen'),
 ('u3','Randria Paul','103333333333','0340000003','citoyen'),
 ('a1','Agent Domaines','199999999999','0340000099','agent');

INSERT INTO parcelle VALUES
 ('P-001','Ambohidratrimo',2.5,'titre','Donnée fictive de démonstration','2026-12-01','moyenne',false,'u1',
  '{"type":"Polygon","coordinates":[[[47.43,-18.82],[47.434,-18.82],[47.434,-18.816],[47.43,-18.816],[47.43,-18.82]]]}'),
 ('P-002','Moramanga',4.0,'certifie','Donnée fictive de démonstration','2026-12-01','faible',true,'u1',
  '{"type":"Polygon","coordinates":[[[48.23,-18.95],[48.234,-18.95],[48.234,-18.946],[48.23,-18.946],[48.23,-18.95]]]}'),
 ('P-003','Antsirabe',1.2,'en_cours','Donnée fictive de démonstration','2026-12-01','faible',true,'u2',
  '{"type":"Polygon","coordinates":[[[47.03,-19.87],[47.034,-19.87],[47.034,-19.866],[47.03,-19.866],[47.03,-19.87]]]}'),
 ('P-004','Ambatolampy',3.1,'litige','Donnée fictive de démonstration','2026-12-01','faible',true,'u3',
  '{"type":"Polygon","coordinates":[[[47.42,-19.38],[47.424,-19.38],[47.424,-19.376],[47.42,-19.376],[47.42,-19.38]]]}'),
 ('P-005','Ambohidratrimo',0.8,'non_formalise','Donnée fictive de démonstration','2026-12-01','faible',true,'u2',
  '{"type":"Polygon","coordinates":[[[47.46,-18.85],[47.464,-18.85],[47.464,-18.846],[47.46,-18.846],[47.46,-18.85]]]}');
