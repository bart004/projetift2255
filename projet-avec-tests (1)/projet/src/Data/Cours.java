package Data;

import Enums.*;

import java.util.Objects;

public class Cours {
    private String id;
    private int credits;
    private Session[] sessionOffertes;
    private Creneau[] creneaus;
    private String[] prealables;
    private boolean reconnuDIRO;

    public Cours(String id, int credits, Session[] sessionOffertes, String[] prealables, Creneau[] creneaus, boolean reconnuDIRO) {
        this.id = id;
        this.credits = credits;
        this.sessionOffertes = sessionOffertes == null ? new Session[0] : sessionOffertes;
        this.prealables = prealables == null ? new String[0] : prealables;
        this.creneaus = creneaus == null ? new Creneau[0] : creneaus;
        this.reconnuDIRO = reconnuDIRO;
    }

    /** Ancien constructeur (sans identifiant). */
    public Cours(int credits, Session[] sessionOffertes, String[] prealables, Creneau[] creneaus, boolean reconnuDIRO) {
        this(null, credits, sessionOffertes, prealables, creneaus, reconnuDIRO);
    }

    /** Heures de travail estimées par semaine pour un crédit (cours + travail personnel). */
    public static final int HEURES_PAR_CREDIT = 3;

    /** Charge de travail hebdomadaire estimée : {@value #HEURES_PAR_CREDIT} h par crédit (un cours de 3 crédits = 9 h). */
    public double chargeHebdomadaire() {
        return credits * (double) HEURES_PAR_CREDIT;
    }

    /** Heures passées en classe par semaine : somme de la durée des créneaux. */
    public double heuresDeClasse() {
        int minutes = 0;
        for (Creneau c : creneaus) {
            minutes += c.dureeMinutes();
        }
        return minutes / 60.0;
    }

    /** « Ne compte pas pour le DIRO » pour un cours non reconnu, sinon une chaîne vide. */
    public String marqueDIRO() {
        return reconnuDIRO ? "" : "Ne compte pas pour le DIRO";
    }

    public boolean estOfferteEn(Session session) {
        for (Session s : sessionOffertes) {
            if (s == session) {
                return true;
            }
        }
        return false;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Session[] getSessionOffertes() {
        return sessionOffertes;
    }

    public void setSessionOffertes(Session[] sessionOffertes) {
        this.sessionOffertes = sessionOffertes == null ? new Session[0] : sessionOffertes;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public Creneau[] getCreneaus() {
        return creneaus;
    }

    public void setCreneaus(Creneau[] creneaus) {
        this.creneaus = creneaus == null ? new Creneau[0] : creneaus;
    }

    public String[] getPrealables() {
        return prealables;
    }

    public void setPrealables(String[] prealables) {
        this.prealables = prealables == null ? new String[0] : prealables;
    }

    public boolean isReconnuDIRO() {
        return reconnuDIRO;
    }

    public void setReconnuDIRO(boolean reconnuDIRO) {
        this.reconnuDIRO = reconnuDIRO;
    }

    /** Deux cours avec un identifiant sont égaux si leurs identifiants le sont; sinon, identité. */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cours) || id == null) {
            return false;
        }
        return id.equals(((Cours) o).id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(id);
    }

    @Override
    public String toString() {
        return id == null ? "Cours(sans id)" : id;
    }
}
