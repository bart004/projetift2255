package Services;

import Data.*;
import Enums.*;
import Regle.*;

import java.util.ArrayList;
import java.util.List;

public class ServiceValidation {
    private final DepotDonnes depot;

    public ServiceValidation() {
        this(new DepotDonnes());
    }

    public ServiceValidation(DepotDonnes depot) {
        this.depot = depot;
    }

    /** Évalue les cinq règles, dans l'ordre : blocs, chevauchement, cours reconnus, crédits, préalables. */
    public ResultatContrainte[] valider(PlanDeSession plan) {
        return evaluer(plan, true);
    }

    /** Valide le plan tel qu'il serait avec {@code choix} en plus (le plan reçu n'est pas modifié). */
    public ResultatContrainte[] validerChoix(PlanDeSession plan, Cours choix) {
        PlanDeSession planTemp = new PlanDeSession(plan);
        planTemp.ajouterCours(choix);
        return evaluer(planTemp, true);
    }

    /**
     * Valide la demande d'un étudiant pour une activité : on évalue son plan (le premier plan trouvé,
     * sinon un plan vide) auquel on ajoute l'activité s'il s'agit d'un cours. Les préalables ne
     * sont vérifiés que pour les cours.
     */
    public ResultatContrainte[] validerDemande(Etudiant etudiant, Activite activite) {
        PlanDeSession plan = new PlanDeSession(planDe(etudiant));
        plan.setEtudiant(etudiant);
        boolean estCours = activite.getType() == TypeActivite.COURS;
        if (estCours) {
            Cours cours = activite.versCours();
            if (cours != null) {
                plan.ajouterCours(cours);
            }
        }
        return evaluer(plan, estCours);
    }

    /** Plans de la session qui ont au moins une contrainte ROUGE. */
    public PlanDeSession[] planNonConformes(Session session) {
        List<PlanDeSession> res = new ArrayList<>();
        for (PlanDeSession plan : depot.chargerPlans()) {
            if (plan.getSession() != session) {
                continue;
            }
            for (ResultatContrainte r : valider(plan)) {
                if (r.getEtat() == EtatContrainte.ROUGE) {
                    res.add(plan);
                    break;
                }
            }
        }
        return res.toArray(new PlanDeSession[0]);
    }

    private ResultatContrainte[] evaluer(PlanDeSession plan, boolean avecPrealables) {
        List<RegleProgramme> regles = new ArrayList<>();
        regles.add(new RegleBlocs(depot));
        regles.add(new RegleChevauchement());
        regles.add(new RegleCoursReconnus(depot));
        regles.add(new RegleCredits(depot));
        if (avecPrealables) {
            regles.add(new ReglePrealables());
        }
        ResultatContrainte[] res = new ResultatContrainte[regles.size()];
        for (int i = 0; i < res.length; i++) {
            res[i] = regles.get(i).evaluer(plan);
        }
        return res;
    }

    private PlanDeSession planDe(Etudiant etudiant) {
        for (PlanDeSession p : depot.chargerPlans()) {
            if (p.getEtudiant() != null && etudiant.getMatricule() != null
                    && etudiant.getMatricule().equals(p.getEtudiant().getMatricule())) {
                return p;
            }
        }
        return new PlanDeSession(Session.AUTOMNE, 0, -1, StatutPlan.BROUILLON);
    }
}
