package Regle;

import Data.Cours;
import Data.Creneau;
import Data.PlanDeSession;
import Data.ResultatContrainte;
import Enums.EtatContrainte;

import java.util.ArrayList;
import java.util.List;

public class RegleChevauchement implements RegleProgramme {
    @Override
    public String code() {
        return "CHEVAUCHEMENT";
    }

    /** ROUGE avec, pour chaque conflit, « Chevauchement avec X, mardi 10 h 30-11 h 30 » (X = le cours le plus ancien du plan). */
    @Override
    public ResultatContrainte evaluer(PlanDeSession plan) {
        Cours[] cours = plan.getCours();
        List<String> conflits = new ArrayList<>();
        for (int i = 0; i < cours.length; i++) {
            for (int j = i + 1; j < cours.length; j++) {
                for (Creneau c1 : cours[i].getCreneaus()) {
                    for (Creneau c2 : cours[j].getCreneaus()) {
                        Creneau commun = c1.intersection(c2);
                        if (commun != null) {
                            conflits.add("Chevauchement avec " + cours[i] + ", " + commun.nomJour() + " " + commun.intervalle());
                        }
                    }
                }
            }
        }
        if (conflits.isEmpty()) {
            return new ResultatContrainte(code(), EtatContrainte.VERT, "Respecté", "Aucun chevauchement");
        }
        return new ResultatContrainte(code(), EtatContrainte.ROUGE, "Refusé", String.join("; ", conflits));
    }
}
