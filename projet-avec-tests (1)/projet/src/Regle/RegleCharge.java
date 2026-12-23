package Regle;

import Data.PlanDeSession;
import Data.ResultatContrainte;
import Enums.EtatContrainte;

/**
 * La charge de travail estimée du plan (3 h par crédit) ne doit pas dépasser le plafond choisi
 * par l'étudiant. Un dépassement est un avertissement (ORANGE), pas un refus. Un plafond ≤ 0
 * signifie « pas de plafond ».
 */
public class RegleCharge implements RegleProgramme {
    @Override
    public String code() {
        return "CHARGE";
    }

    @Override
    public ResultatContrainte evaluer(PlanDeSession plan) {
        int plafond = plan.getPlafondDeChargeHeures();
        double charge = plan.chargeHebdomadaire();
        if (plafond <= 0) {
            return new ResultatContrainte(code(), EtatContrainte.VERT, "Respecté",
                    "Charge estimée " + heures(charge) + " h (aucun plafond défini)");
        }
        if (charge > plafond) {
            return new ResultatContrainte(code(), EtatContrainte.ORANGE, "Attention",
                    "Charge estimée " + heures(charge) + " h > plafond " + plafond + " h");
        }
        return new ResultatContrainte(code(), EtatContrainte.VERT, "Respecté",
                "Charge estimée " + heures(charge) + " h (plafond " + plafond + " h)");
    }

    static String heures(double h) {
        return h == Math.rint(h) ? String.valueOf((long) h) : String.valueOf(h);
    }
}
