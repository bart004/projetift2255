package Services;

import Data.*;
import Enums.EtatContrainte;
import Enums.Session;
import Enums.StatutPlan;

import java.util.ArrayList;
import java.util.Date;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ServiceEcheances {
    /** Un rappel est émis quand l'échéance tombe dans les 7 jours qui suivent. */
    private static final int JOURS_AVANT_RAPPEL = 7;
    private final DepotDonnes depot;

    public ServiceEcheances() {
        this(new DepotDonnes());
    }

    public ServiceEcheances(DepotDonnes depot) {
        this.depot = depot;
    }

    public Echeance[] echeancesDeSession(Session session) {
        List<Echeance> res = new ArrayList<>();
        for (Echeance e : depot.chargerEcheances()) {
            if (e.getSession() == session) {
                res.add(e);
            }
        }
        return res.toArray(new Echeance[0]);
    }

    /** Échéances à venir (aujourd'hui inclus) dans les {@value #JOURS_AVANT_RAPPEL} prochains jours. */
    public Echeance[] rappelsAEmettre(Date aujourdhui) {
        long limite = aujourdhui.getTime() + JOURS_AVANT_RAPPEL * 24L * 3_600_000L;
        List<Echeance> res = new ArrayList<>();
        for (Echeance e : depot.chargerEcheances()) {
            if (e.getDate() != null && !e.getDate().before(aujourdhui) && e.getDate().getTime() <= limite) {
                res.add(e);
            }
        }
        return res.toArray(new Echeance[0]);
    }

    /**
     * Étudiants dont le plan n'est pas approuvé et qui, soit sont encore en brouillon,
     * soit ont une contrainte ROUGE, alors qu'une échéance de leur session approche.
     */
    public Etudiant[] etudiantsARisque(Date aujourdhui) {
        Set<Session> sessions = EnumSet.noneOf(Session.class);
        for (Echeance e : rappelsAEmettre(aujourdhui)) {
            sessions.add(e.getSession());
        }
        ServiceValidation validation = new ServiceValidation(depot);
        Map<String, Etudiant> res = new LinkedHashMap<>();
        for (PlanDeSession plan : depot.chargerPlans()) {
            if (!sessions.contains(plan.getSession()) || plan.getStatut() == StatutPlan.APPROUVE) {
                continue;
            }
            boolean aRisque = plan.getStatut() == StatutPlan.BROUILLON;
            for (ResultatContrainte r : validation.valider(plan)) {
                if (r.getEtat() == EtatContrainte.ROUGE) {
                    aRisque = true;
                }
            }
            Etudiant e = plan.getEtudiant();
            if (aRisque && e != null) {
                res.put(String.valueOf(e.getMatricule()), e);
            }
        }
        return res.values().toArray(new Etudiant[0]);
    }
}
