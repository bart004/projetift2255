package Data;

import java.util.Date;

public class Alerte {
    private String destinataire;
    private String message;
    private Date creeLe;
    private boolean lue;

    public Alerte(String destinataire, String message, Date creeLe, boolean lue) {
        this.destinataire = destinataire;
        this.message = message;
        this.creeLe = creeLe;
        this.lue = lue;
    }

    public String getDestinataire() {
        return destinataire;
    }

    public void setDestinataire(String destinataire) {
        this.destinataire = destinataire;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getCreeLe() {
        return creeLe;
    }

    public void setCreeLe(Date creeLe) {
        this.creeLe = creeLe;
    }

    public boolean isLue() {
        return lue;
    }

    public void setLue(boolean lue) {
        this.lue = lue;
    }
}
