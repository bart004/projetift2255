package Regle;

import Data.*;
import Enums.EtatContrainte;
import Services.DepotDonnes;

/**
 * Le programme exige un minimum de cours reconnus (DIRO) dans le plan.
 * Un manque donne ORANGE : un plan en construction est naturellement incomplet.
 */
public class RegleCoursReconnus implements RegleProgramme {
    private final DepotDonnes depot;

    public RegleCoursReconnus() {
        this(new DepotDonnes());
    }

    public RegleCoursReconnus(DepotDonnes depot) {
        this.depot = depot;
    }

    @Override
    public String code() {
        return "COURS_RECONNUS";
    }

    @Override
    public ResultatContrainte evaluer(PlanDeSession plan) {
        Etudiant etudiant = plan.getEtudiant();
        Programme programme = depot.chargerProgramme(etudiant == null ? null : etudiant.getCodeProgramme());
        if (programme == null) {
            return new ResultatContrainte(code(), EtatContrainte.ORANGE, "Attention",
                    "Programme introuvable : les cours reconnus n'ont pas pu être vérifiés");
        }
        int reconnus = 0;
        for (Cours c : plan.getCours()) {
            if (c.isReconnuDIRO()) {
                reconnus++;
            }
        }
        if (reconnus < programme.getCoursReconnuMin()) {
            return new ResultatContrainte(code(), EtatContrainte.ORANGE, "Attention",
                    reconnus + " cours reconnus sur " + programme.getCoursReconnuMin() + " requis");
        }
        return new ResultatContrainte(code(), EtatContrainte.VERT, "Respecté",
                reconnus + " cours reconnus sur " + programme.getCoursReconnuMin() + " requis");
    }
}
