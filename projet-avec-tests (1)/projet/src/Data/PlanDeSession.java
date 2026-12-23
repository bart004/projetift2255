package Data;

import Enums.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Le plan d'un étudiant pour une session : les cours choisis et les limites visées.
 */
public class PlanDeSession {

    private Session session;
    private int cibleDeCredits;
    private int plafondDeChargeHeures;
    private StatutPlan statut;
    private Etudiant etudiant;
    private final List<Cours> cours = new ArrayList<>();

    public PlanDeSession(Session session, int cibleDeCredits, int plafondDeChargeHeures, StatutPlan statut) {
        this.session = session;
        this.cibleDeCredits = cibleDeCredits;
        this.plafondDeChargeHeures = plafondDeChargeHeures;
        this.statut = statut;
    }

    /** Constructeur de copie : la liste de cours est copiée (modifier la copie ne touche pas l'original). */
    public PlanDeSession(PlanDeSession plan) {
        this.session = plan.session;
        this.cibleDeCredits = plan.cibleDeCredits;
        this.plafondDeChargeHeures = plan.plafondDeChargeHeures;
        this.statut = plan.statut;
        this.etudiant = plan.etudiant;
        this.cours.addAll(plan.cours);
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public int getCibleDeCredits() {
        return cibleDeCredits;
    }

    public void setCibleDeCredits(int cibleDeCredits) {
        this.cibleDeCredits = cibleDeCredits;
    }

    public int getPlafondDeChargeHeures() {
        return plafondDeChargeHeures;
    }

    public void setPlafondDeChargeHeures(int plafondDeChargeHeures) {
        this.plafondDeChargeHeures = plafondDeChargeHeures;
    }

    public StatutPlan getStatut() {
        return statut;
    }

    public void setStatut(StatutPlan statut) {
        this.statut = statut;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    /** Les cours du plan (tableau de la taille exacte, sans case vide). */
    public Cours[] getCours() {
        return cours.toArray(new Cours[0]);
    }

    public void setCours(Cours[] nouveaux) {
        cours.clear();
        if (nouveaux != null) {
            for (Cours c : nouveaux) {
                if (c != null) {
                    cours.add(c);
                }
            }
        }
    }

    public int getSizeCours() {
        return cours.size();
    }

    public int totalDeCredits() {
        int total = 0;
        for (Cours c : cours) {
            total += c.getCredits();
        }
        return total;
    }

    /** Crédits des seuls cours reconnus par le DIRO. */
    public int creditsReconnus() {
        int total = 0;
        for (Cours c : cours) {
            if (c.isReconnuDIRO()) {
                total += c.getCredits();
            }
        }
        return total;
    }

    public int nbCoursReconnus() {
        int n = 0;
        for (Cours c : cours) {
            if (c.isReconnuDIRO()) {
                n++;
            }
        }
        return n;
    }

    public double chargeHebdomadaire() {
        double total = 0;
        for (Cours c : cours) {
            total += c.chargeHebdomadaire();
        }
        return total;
    }

    public void ajouterCours(Cours coursAjout) {
        if (coursAjout != null) {
            cours.add(coursAjout);
        }
    }

    public boolean contientCours(Cours check) {
        return check != null && cours.contains(check);
    }

    public boolean enleveCours(Cours coursEnleve) {
        return cours.remove(coursEnleve);
    }
}
