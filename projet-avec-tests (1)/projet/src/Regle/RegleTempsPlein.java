package Regle;

import Data.*;
import Enums.EtatContrainte;
import Services.DepotDonnes;

import java.util.ArrayList;
import java.util.List;

/**
 * Temps plein = au moins {@code creditsMinParSession} crédits (12 dans l'exemple du programme).
 * Avertit (ORANGE) dans deux cas :
 * <ul>
 *   <li>temps partiel : le plan compte moins de crédits que le seuil;</li>
 *   <li>plafond de charge incompatible : à 3 h par crédit et 3 crédits par cours, le plafond permet
 *       trop peu de cours pour atteindre le seuil.</li>
 * </ul>
 */
public class RegleTempsPlein implements RegleProgramme {
    public static final int CREDITS_PAR_COURS = 3;

    private final DepotDonnes depot;

    public RegleTempsPlein() {
        this(new DepotDonnes());
    }

    public RegleTempsPlein(DepotDonnes depot) {
        this.depot = depot;
    }

    @Override
    public String code() {
        return "TEMPS_PLEIN";
    }

    @Override
    public ResultatContrainte evaluer(PlanDeSession plan) {
        Etudiant etudiant = plan.getEtudiant();
        Programme programme = depot.chargerProgramme(etudiant == null ? null : etudiant.getCodeProgramme());
        if (programme == null) {
            return new ResultatContrainte(code(), EtatContrainte.ORANGE, "Attention",
                    "Programme introuvable : le temps plein n'a pas pu être vérifié");
        }
        int seuil = programme.getCreditsMinParSession();
        int total = plan.totalDeCredits();
        List<String> avertissements = new ArrayList<>();
        if (total < seuil) {
            avertissements.add("Temps partiel : " + total + " crédits sur " + seuil
                    + ". Cela peut avoir une incidence sur les prêts et bourses et sur le permis d'études.");
        }
        String incompatible = messagePlafondIncompatible(plan.getPlafondDeChargeHeures(), seuil);
        if (incompatible != null) {
            avertissements.add(incompatible);
        }
        if (avertissements.isEmpty()) {
            return new ResultatContrainte(code(), EtatContrainte.VERT, "Respecté", "Temps plein : " + total + " crédits");
        }
        return new ResultatContrainte(code(), EtatContrainte.ORANGE, "Attention", String.join(" ", avertissements));
    }

    /** Message si le plafond (en heures) ne permet pas d'atteindre le seuil de temps plein; sinon null. */
    public static String messagePlafondIncompatible(int plafondHeures, int seuilCredits) {
        if (plafondHeures <= 0) {
            return null;
        }
        int heuresParCours = CREDITS_PAR_COURS * Cours.HEURES_PAR_CREDIT;
        int nbCours = plafondHeures / heuresParCours;
        if (nbCours * CREDITS_PAR_COURS >= seuilCredits) {
            return null;
        }
        return "Avec " + plafondHeures + " h par semaine : " + nbCours + " cours maximum ("
                + (nbCours * heuresParCours) + " h), sous le seuil de " + seuilCredits + " crédits du temps plein";
    }
}
