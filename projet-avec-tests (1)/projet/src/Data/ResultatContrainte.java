package Data;

import Enums.*;

public class ResultatContrainte {
    private String code;
    private EtatContrainte etat;
    private String texte;
    private String raison;

    public ResultatContrainte(String code) {
        this.code = code;
    }

    public ResultatContrainte(String code, EtatContrainte etat, String texte, String raison) {
        this.code = code;
        this.etat = etat;
        this.texte = texte;
        this.raison = raison;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public EtatContrainte getEtat() {
        return etat;
    }

    public void setEtat(EtatContrainte etat) {
        this.etat = etat;
    }

    public String getTexte() {
        return texte;
    }

    public void setTexte(String texte) {
        this.texte = texte;
    }

    public String getRaison() {
        return raison;
    }

    public void setRaison(String raison) {
        this.raison = raison;
    }
}
