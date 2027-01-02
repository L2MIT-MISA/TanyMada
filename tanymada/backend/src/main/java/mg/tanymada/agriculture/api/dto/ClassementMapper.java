package mg.tanymada.agriculture.api.dto;

import java.util.ArrayList;
import java.util.List;

import mg.tanymada.agriculture.engine.recommendation.ResultatClassement;
import mg.tanymada.agriculture.engine.recommendation.ResultatCulture;
import mg.tanymada.agriculture.engine.scoring.CritereNonEvalue;
import mg.tanymada.agriculture.services.ConseilService;


/**
 * Convertit un ResultatClassement (interne) en ClassementDTO (API).
 * <p>
 * Sépare les scores "internes" (riches) des scores "publics" (allégés).
 */
public final class ClassementMapper {

    private static final ConseilService CONSEIL_SERVICE =
            new ConseilService();


    private ClassementMapper() {
    }

    public static ClassementDTO versDTO(ResultatClassement classement) {

        if (classement == null) {
            return new ClassementDTO();
        }

        ClassementDTO dto = new ClassementDTO();

        dto.setRecommandations(
                convertirListe(classement.getRecommandations())
        );
        dto.setAConfirmer(
                convertirListe(classement.getCulturesAConfirmer())
        );
        dto.setNonEvaluees(
                convertirListe(classement.getCulturesNonEvaluees())
        );

        int total = classement.getClassementComplet() == null
                ? 0 : classement.getClassementComplet().size();
        dto.setNombreTotalEvaluees(total);
       
        return dto;
    }

    private static List<ClassementDTO.CultureResultatDTO> convertirListe(
            List<ResultatCulture> cultures) {

        List<ClassementDTO.CultureResultatDTO> resultat =
                new ArrayList<>();

        if (cultures == null) {
            return resultat;
        }

        for (ResultatCulture c : cultures) {
            resultat.add(convertir(c));
        }

        return resultat;
    }

    private static ClassementDTO.CultureResultatDTO convertir(
            ResultatCulture c) {

        ClassementDTO.CultureResultatDTO dto =
                new ClassementDTO.CultureResultatDTO();

        dto.setCodeCulture(c.getCodeCulture());
        dto.setNomFr(c.getNomFr());
        dto.setDescription(c.getDescription());
        dto.setScoreFinal(c.getScoreFinal());
        dto.setClassement(c.getClassement());
        dto.setStatutRecommandation(c.getStatutRecommandation());
        dto.setCriteresBloquants(c.getCriteresBloquants());
        dto.setScoresGroupes(c.getScoresGroupes());
        dto.setScoreConfiance(c.getScoreConfiance());

       


        // Facteurs limitants : critères évalués avec score < 0.7
        List<String> facteurs = new ArrayList<>();
        if (c.getScoresCriteres() != null) {
            for (var e : c.getScoresCriteres().entrySet()) {
                if (e.getValue() != null && e.getValue() < 0.7) {
                    facteurs.add(e.getKey());
                }
            }
        }
        dto.setFacteursLimitants(facteurs);

        // Critères non évalués (juste les codes, pas les raisons)
        List<String> nonEvalues = new ArrayList<>();
        if (c.getCriteresNonEvalues() != null) {
            for (CritereNonEvalue cn : c.getCriteresNonEvalues()) {
                nonEvalues.add(cn.getCritere());
            }
        }

        dto.setCriteresNonEvalues(nonEvalues);
        dto.setConseils(CONSEIL_SERVICE.conseilsPour(c));


        return dto;
    }
}