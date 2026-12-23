package Data;

import Enums.*;

public class Etudiant {
    private String matricule;
    private StatutEtudiant statut;
    private String[] coursSuivis;
    private String[] interets;
    private String codeProgramme;

    public Etudiant(String matricule, StatutEtudiant statut, String[] coursSuivis, String[] interets) {
        this(matricule, statut, coursSuivis, interets, null);
    }

    public Etudiant(String matricule, StatutEtudiant statut, String[] coursSuivis, String[] interets, String codeProgramme) {
        this.matricule = matricule;
        this.statut = statut == null ? StatutEtudiant.REGULIER : statut;
        this.coursSuivis = coursSuivis == null ? new String[0] : coursSuivis;
        this.interets = interets == null ? new String[0] : interets;
        this.codeProgramme = codeProgramme;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public StatutEtudiant getStatut() {
        return statut;
    }

    public void setStatut(StatutEtudiant statut) {
        this.statut = statut;
    }

    public String[] getCoursSuivis() {
        return coursSuivis;
    }

    public void setCoursSuivis(String[] coursSuivis) {
        this.coursSuivis = coursSuivis == null ? new String[0] : coursSuivis;
    }

    public String[] getInterets() {
        return interets;
    }

    public void setInterets(String[] interets) {
        this.interets = interets == null ? new String[0] : interets;
    }

    public String getCodeProgramme() {
        return codeProgramme;
    }

    public void setCodeProgramme(String codeProgramme) {
        this.codeProgramme = codeProgramme;
    }

    public boolean aSuivi(String idCours) {
        for (String cours : coursSuivis) {
            if (cours.equals(idCours)) {
                return true;
            }
        }
        return false;
    }
}
