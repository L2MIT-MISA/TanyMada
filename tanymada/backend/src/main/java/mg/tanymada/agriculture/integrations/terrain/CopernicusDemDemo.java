package mg.tanymada.agriculture.integrations.terrain;

public class CopernicusDemDemo {

    public static void main(String[] args) {

        try {

            CopernicusDemClient client =
                    new CopernicusDemClient();

            TerrainData terrain = client.recupererTerrain(
                    -18.91,
                    47.53
            );

            System.out.println("TEST COPERNICUS DEM REUSSI");

            System.out.println(
                    "Altitude centrale : "
                    + terrain.getAltitudeCentre() + " m"
            );

            System.out.println(
                    "Altitude minimale : "
                    + terrain.getAltitudeMin() + " m"
            );

            System.out.println(
                    "Altitude maximale : "
                    + terrain.getAltitudeMax() + " m"
            );

            System.out.println(
                    "Altitude moyenne : "
                    + terrain.getAltitudeMoyenne() + " m"
            );

            System.out.println(
                    "Amplitude du relief : "
                    + terrain.getAmplitudeRelief() + " m"
            );

            System.out.println(
                    "Pente : "
                    + terrain.getPenteDegres() + " degrés"
            );

            System.out.println(
                    "Pente : "
                    + terrain.getPentePourcentage() + " %"
            );

            System.out.println(
                    "Résolution : "
                    + terrain.getResolutionMetres() + " m"
            );

            System.out.println(
                    "Source : " + terrain.getSource()
            );

            System.out.println(
                    "Modèle : " + terrain.getModeleNumerique()
            );

        } catch (Exception e) {

            System.err.println(
                    "ÉCHEC DU TEST COPERNICUS DEM"
            );

            e.printStackTrace();
        }
    }
}