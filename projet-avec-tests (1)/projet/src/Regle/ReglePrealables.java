package Regle;

import Data.*;
import Enums.EtatContrainte;

import java.util.ArrayList;
import java.util.List;

/** Chaque cours du plan doit avoir tous ses préalables dans les cours déjà suivis de l'étudiant. */
public class ReglePrealables implements RegleProgramme {
    @Override
    public String code() {
        return "PREALABLES";
    }

    /**
     * ROUGE avec « Préalable manquant : X » (ou « Préalables manquants : X, Y »); seuls les préalables
     * réellement manquants sont nommés. Si plusieurs cours posent problème, chaque message est précédé du cours.
     */
    @Override
    public ResultatContrainte evaluer(PlanDeSession plan) {
        Etudiant etudiant = plan.getEtudiant();
        List<String> problemes = new ArrayList<>();
        List<Cours> fautifs = new ArrayList<>();
        List<List<String>> manquantsParCours = new ArrayList<>();
        for (Cours cours : plan.getCours()) {
            List<String> manquants = new ArrayList<>();
            for (String id : cours.getPrealables()) {
                if (etudiant == null || !etudiant.aSuivi(id)) {
                    manquants.add(id);
                }
            }
            if (!manquants.isEmpty()) {
                fautifs.add(cours);
                manquantsParCours.add(manquants);
            }
        }
        for (int i = 0; i < fautifs.size(); i++) {
            List<String> m = manquantsParCours.get(i);
            String msg = (m.size() == 1 ? "Préalable manquant : " : "Préalables manquants : ") + String.join(", ", m);
            problemes.add(fautifs.size() > 1 ? fautifs.get(i) + " — " + msg : msg);
        }
        if (problemes.isEmpty()) {
            return new ResultatContrainte(code(), EtatContrainte.VERT, "Respecté", "Tous les préalables sont satisfaits");
        }
        return new ResultatContrainte(code(), EtatContrainte.ROUGE, "Refusé", String.join("; ", problemes));
    }
}
