package mg.tanymada.p4valorisation.service;

import mg.tanymada.p4valorisation.dao.IndiceMinierDao;
import mg.tanymada.p4valorisation.modele.IndiceMinier;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class MineService
{
    private final IndiceMinierDao dao = new IndiceMinierDao();

    public List<IndiceMinier> tous() throws SQLException
    {
       return dao.findAll();

    }

    public List<IndiceMinier> dansLaZone(List<double[]> polygone) throws SQLException 
    {
        List<IndiceMinier> tousLesIndices = dao.findAll();
        List<IndiceMinier> resultat = new ArrayList<>();

        for (IndiceMinier indice : tousLesIndices) {
            boolean estDedans = pointDansPolygone(
                    indice.getLongitude(),
                    indice.getLatitude(),
                    polygone
            );
            if (estDedans) {
                resultat.add(indice);
            }
        }

        return resultat;
    }

    private boolean pointDansPolygone(double lon, double lat, List<double[]> polygone) 
    {
        boolean dedans = false;
        int n = polygone.size();

        for (int i = 0, j = n - 1; i < n; j = i++) {
            double lonI = polygone.get(i)[0];
            double latI = polygone.get(i)[1];
            double lonJ = polygone.get(j)[0];
            double latJ = polygone.get(j)[1];

            boolean unSommetAuDessus = (latI > lat);
            boolean autreSommetAuDessus = (latJ > lat);
            boolean coteTraverseLaHauteur = (unSommetAuDessus != autreSommetAuDessus);

            if (coteTraverseLaHauteur) {
                double pente = (lonJ - lonI) / (latJ - latI);
                double lonDuCroisement = lonI + pente * (lat - latI);

                boolean croisementADroite = (lon < lonDuCroisement);

                if (croisementADroite) {
                    dedans = !dedans;
                }
            }
        }

        return dedans;
    }
    

}

