package Data;

import Enums.*;

public class Programme {
    private String code;
    private String nom;
    private int creditsMinParSession;
    private int creditsMaxRegulier;
    private int creditsMaxEchange;
    private int coursReconnuMin;
    private String source;
    private boolean aValider;

    public Programme(String code, String nom, int creditsMinParSession, int creditsMaxRegulier, int creditsMaxEchange, int coursReconnuMin, String source, boolean aValider) {
        this.code = code;
        this.nom = nom;
        this.creditsMinParSession = creditsMinParSession;
        this.creditsMaxRegulier = creditsMaxRegulier;
        this.creditsMaxEchange = creditsMaxEchange;
        this.coursReconnuMin = coursReconnuMin;
        this.source = source;
        this.aValider = aValider;
    }
    public int limiteDeCredits(StatutEtudiant statut){
       if(statut == StatutEtudiant.ECHANGE)
           return creditsMaxEchange;
       else
           return creditsMaxRegulier;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getCreditsMinParSession() {
        return creditsMinParSession;
    }

    public void setCreditsMinParSession(int creditsMinParSession) {
        this.creditsMinParSession = creditsMinParSession;
    }

    public int getCreditsMaxEchange() {
        return creditsMaxEchange;
    }

    public void setCreditsMaxEchange(int creditsMaxEchange) {
        this.creditsMaxEchange = creditsMaxEchange;
    }

    public int getCreditsMaxRegulier() {
        return creditsMaxRegulier;
    }

    public void setCreditsMaxRegulier(int creditsMaxRegulier) {
        this.creditsMaxRegulier = creditsMaxRegulier;
    }

    public int getCoursReconnuMin() {
        return coursReconnuMin;
    }

    public void setCoursReconnuMin(int coursReconnuMin) {
        this.coursReconnuMin = coursReconnuMin;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public boolean isaValider() {
        return aValider;
    }

    public void setaValider(boolean aValider) {
        this.aValider = aValider;
    }
}
