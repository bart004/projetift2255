package Services;

import Data.*;
import Enums.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ServicePlanification {
    private final DepotDonnes depot;

    public ServicePlanification() {
        this(new DepotDonnes());
    }

    public ServicePlanification(DepotDonnes depot) {
        this.depot = depot;
    }

    /** Nouveau plan (brouillon) pour l'étudiant, avec comme cible le minimum de crédits de son programme. */
    public PlanDeSession creerPlan(Etudiant etudiant, Session session) {
        Programme programme = depot.chargerProgramme(etudiant.getCodeProgramme());
        int cible = programme == null ? 0 : programme.getCreditsMinParSession();
        PlanDeSession plan = new PlanDeSession(session, cible, -1, StatutPlan.BROUILLON);
        plan.setEtudiant(etudiant);
        return plan;
    }

    /** Le plan enregistré de l'étudiant pour cette session, ou un nouveau plan (non enregistré) s'il n'en a pas. */
    public PlanDeSession planPour(Etudiant etudiant, Session session) {
        for (PlanDeSession p : depot.chargerPlans()) {
            if (p.getSession() == session && p.getEtudiant() != null
                    && java.util.Objects.equals(etudiant.getMatricule(), p.getEtudiant().getMatricule())) {
                p.setEtudiant(etudiant);
                return p;
            }
        }
        return creerPlan(etudiant, session);
    }

    /**
     * Valide le choix d'un cours pour ce plan, sans rien modifier : les cinq règles, plus
     * « cours offert à la session », « pas déjà au plan » et « pas déjà suivi ».
     */
    public ResultatContrainte[] validerCours(PlanDeSession plan, Cours cours) {
        List<ResultatContrainte> res = new ArrayList<>();
        for (ResultatContrainte r : new ServiceValidation(depot).validerChoix(plan, cours)) {
            res.add(r);
        }
        if (!cours.estOfferteEn(plan.getSession())) {
            res.add(new ResultatContrainte("SESSION", EtatContrainte.ROUGE, "REFUS",
                    cours + " n'est pas offert à la session " + plan.getSession()));
        }
        if (plan.contientCours(cours)) {
            res.add(new ResultatContrainte("DOUBLON", EtatContrainte.ROUGE, "REFUS",
                    cours + " est déjà dans le plan"));
        }
        if (plan.getEtudiant() != null && cours.getId() != null && plan.getEtudiant().aSuivi(cours.getId())) {
            res.add(new ResultatContrainte("DEJA_SUIVI", EtatContrainte.ROUGE, "REFUS",
                    cours + " a déjà été suivi"));
        }
        return res.toArray(new ResultatContrainte[0]);
    }

    /** Valide le cours (voir {@link #validerCours}); s'il n'y a aucune contrainte ROUGE, il est ajouté au plan. */
    public ResultatContrainte[] ajouterCours(PlanDeSession plan, Cours cours) {
        ResultatContrainte[] res = validerCours(plan, cours);
        boolean rouge = false;
        for (ResultatContrainte r : res) {
            rouge |= r.getEtat() == EtatContrainte.ROUGE;
        }
        if (!rouge) {
            plan.ajouterCours(cours);
        }
        return res;
    }

    /**
     * Retire le cours du plan si la date limite d'abandon de la session n'est pas dépassée;
     * sinon le plan est inchangé et une contrainte ROUGE l'indique. Renvoie les contraintes du plan résultant.
     */
    public ResultatContrainte[] abandonnerCours(PlanDeSession plan, Cours cours, Date aujourdhui) {
        List<ResultatContrainte> res = new ArrayList<>();
        if (!plan.contientCours(cours)) {
            res.add(new ResultatContrainte("ABANDON", EtatContrainte.ROUGE, "REFUS", cours + " n'est pas dans le plan"));
            return res.toArray(new ResultatContrainte[0]);
        }
        for (Echeance e : new ServiceEcheances(depot).echeancesDeSession(plan.getSession())) {
            if (e.getType() == TypeEcheance.ABANDON && aujourdhui.after(e.getDate())) {
                res.add(new ResultatContrainte("ABANDON", EtatContrainte.ROUGE, "REFUS",
                        "La date limite d'abandon est dépassée"));
                return res.toArray(new ResultatContrainte[0]);
            }
        }
        plan.enleveCours(cours);
        for (ResultatContrainte r : new ServiceValidation(depot).valider(plan)) {
            res.add(r);
        }
        return res.toArray(new ResultatContrainte[0]);
    }

    public void enregistrer(PlanDeSession plan) {
        if (plan.getStatut() == StatutPlan.BROUILLON) {
            plan.setStatut(StatutPlan.ENREGISTRE);
        }
        depot.enregisterPlan(plan);
    }

    private static boolean contientRouge(List<ResultatContrainte> res) {
        for (ResultatContrainte r : res) {
            if (r.getEtat() == EtatContrainte.ROUGE) {
                return true;
            }
        }
        return false;
    }
}
