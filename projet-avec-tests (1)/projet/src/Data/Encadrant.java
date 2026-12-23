package Data;

import java.util.Date;

public class Encadrant {
    private String id;
    private String nom;
    private int capacite;
    private int delaiDeReponseHeures;

    public Encadrant(String id, String nom, int capacite, int delaiDeReponseHeures) {
        this.id = id;
        this.nom = nom;
        this.capacite = capacite;
        this.delaiDeReponseHeures = delaiDeReponseHeures;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getCapacite() {
        return capacite;
    }

    public int getDelaiDeReponseHeures() {
        return delaiDeReponseHeures;
    }

    /** Nouvelle date = envoi + délai de réponse (la date reçue n'est pas modifiée). */
    public Date echeanceDepuis(Date envoi) {
        return new Date(envoi.getTime() + delaiDeReponseHeures * 3_600_000L);
    }
}
