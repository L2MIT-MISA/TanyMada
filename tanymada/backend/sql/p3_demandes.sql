-- PERSONNE 3 : table des demandes + données fictives. (À lancer APRÈS 00_commun.sql)
DROP TABLE IF EXISTS demande CASCADE;

CREATE TABLE demande (
    id            VARCHAR(10) PRIMARY KEY,
    type          VARCHAR(20) NOT NULL
        CHECK (type IN ('rattachement','regularisation','succession','mutation')),
    demandeur_id  VARCHAR(10) NOT NULL REFERENCES utilisateur(id),
    parcel_id     VARCHAR(10) NOT NULL REFERENCES parcelle(id),
    message       TEXT,
    etape         VARCHAR(20) NOT NULL DEFAULT 'deposee'
        CHECK (etape IN ('deposee','en_instruction','complement','acceptee','rejetee')),
    motif         TEXT
);

INSERT INTO demande (id, type, demandeur_id, parcel_id, message, etape) VALUES
 ('R-001','rattachement','u2','P-005','Terrain hérité, pas encore sur la carte','deposee');
