package Regle;

import Data.*;
import Enums.EtatContrainte;
import Enums.StatutEtudiant;
import Services.DepotDonnes;

/**
 * Le total des crédits du plan et la cible ne doivent pas dépasser le maximum du programme
 * (qui dépend du statut : régulier ou échange). Le minimum (temps plein) est vérifié par
 * {@link RegleTempsPlein}.
 */
public class RegleCredits implements RegleProgramme {
    private final DepotDonnes depot;

    public RegleCredits() {
        this(new DepotDonnes());
    }

    public RegleCredits(DepotDonnes depot) {
        this.depot = depot;
    }

    @Override
    public String code() {
        return "CREDITS";
    }

    @Override
    public ResultatContrainte evaluer(PlanDeSession plan) {
        Etudiant etudiant = plan.getEtudiant();
        Programme programme = depot.chargerProgramme(etudiant == null ? null : etudiant.getCodeProgramme());
        if (programme == null) {
            return new ResultatContrainte(code(), EtatContrainte.ORANGE, "Attention",
                    "Programme introuvable : les crédits n'ont pas pu être vérifiés");
        }
        StatutEtudiant statut = etudiant == null ? StatutEtudiant.REGULIER : etudiant.getStatut();
        int limite = programme.limiteDeCredits(statut);
        int total = plan.totalDeCredits();

        if (total > limite || plan.getCibleDeCredits() > limite) {
            return new ResultatContrainte(code(), EtatContrainte.ROUGE, "Refusé",
                    "Trop de crédits : " + Math.max(total, plan.getCibleDeCredits()) + " pour un maximum de " + limite);
        }
        return new ResultatContrainte(code(), EtatContrainte.VERT, "Respecté",
                total + " crédits (maximum " + limite + ")");
    }
}
