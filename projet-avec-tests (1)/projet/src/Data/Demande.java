package Data;

import Enums.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class Demande {
    private String id;
    private String matricule;
    /** Activité visée par la demande. */
    private String activiteId;
    /** Si c'est une relance : identifiant de la demande expirée qu'elle relance. */
    private String relanceDe;
    private Date creeLe;
    private Date echeance;
    private StatutDemande statut;
    private String motifDeRefus;
    private boolean estRelance;

    public Demande(String id, Date creeLe) {
        this.id = id;
        this.creeLe = creeLe;
    }

    public Demande(String id, Date creeLe, Date echeance, StatutDemande statut, String motifDeRefus, boolean estRelance) {
        this.id = id;
        this.creeLe = creeLe;
        this.echeance = echeance;
        this.statut = statut;
        this.motifDeRefus = motifDeRefus;
        this.estRelance = estRelance;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    /** Matricule de l'étudiant qui a fait la demande (peut être null pour les anciennes demandes). */
    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getActiviteId() {
        return activiteId;
    }

    public void setActiviteId(String activiteId) {
        this.activiteId = activiteId;
    }

    public String getRelanceDe() {
        return relanceDe;
    }

    public void setRelanceDe(String relanceDe) {
        this.relanceDe = relanceDe;
    }

    public Date getCreeLe() {
        return creeLe;
    }

    public void setCreeLe(Date creeLe) {
        this.creeLe = creeLe;
    }

    public Date getEcheance() {
        return echeance;
    }

    public void setEcheance(Date echeance) {
        this.echeance = echeance;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }

    public String getMotifDeRefus() {
        return motifDeRefus;
    }

    public void setMotifDeRefus(String motifDeRefus) {
        this.motifDeRefus = motifDeRefus;
    }

    public boolean isEstRelance() {
        return estRelance;
    }

    public void setEstRelance(boolean estRelance) {
        this.estRelance = estRelance;
    }

    /** Vrai si l'échéance est atteinte ou dépassée. */
    public boolean estExpiree(Date maintenant) {
        return echeance != null && !maintenant.before(echeance);
    }

    // ---- Dates : format ISO-8601 UTC, avec tolérance pour l'ancien format "j/m/aaaa" ----

    public static String formatDate(Date d) {
        if (d == null) {
            return null;
        }
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(d);
    }

    public static Date parseDate(String texte) {
        if (texte == null || texte.trim().isEmpty() || texte.equals("null")) {
            return null;
        }
        String[] formats = {"yyyy-MM-dd'T'HH:mm:ss'Z'", "yyyy-MM-dd", "d/M/yyyy"};
        for (String format : formats) {
            try {
                SimpleDateFormat f = new SimpleDateFormat(format);
                f.setTimeZone(TimeZone.getTimeZone("UTC"));
                f.setLenient(false);
                return f.parse(texte.trim());
            } catch (ParseException e) {
                // on essaie le format suivant
            }
        }
        throw new IllegalArgumentException("Date illisible : " + texte);
    }

    private static String champ(String nom, String valeur) {
        return "\t\"" + nom + "\" : " + (valeur == null ? "null" : "\"" + echapper(valeur) + "\"");
    }

    private static String echapper(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    public String toJsonString() {
        return "{\n"
                + champ("id", id) + ",\n"
                + champ("matricule", matricule) + ",\n"
                + champ("activiteId", activiteId) + ",\n"
                + champ("relanceDe", relanceDe) + ",\n"
                + champ("creeLe", formatDate(creeLe)) + ",\n"
                + champ("echeance", formatDate(echeance)) + ",\n"
                + champ("statut", statut == null ? null : statut.toString()) + ",\n"
                + champ("motifDeRefus", motifDeRefus) + ",\n"
                + "\t\"estRelance\" : " + estRelance + "\n}";
    }
}
