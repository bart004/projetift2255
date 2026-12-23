package Data;

import Enums.*;

import java.util.ArrayList;
import java.util.List;

public class Activite {
    private String id;
    private String titre;
    private TypeActivite type;
    private StatutActivite statut;
    /**
     * Pour une activité de type COURS, la source décrit le cours :
     * {@code credits;SESSIONS;PREALABLES;CRENEAUX;reconnuDIRO}
     * ex. {@code 3;AUTOMNE,HIVER;IFT1015,IFT1025;1:480-600,3:480-600;true}
     * (les créneaux sont "jour:débutMinute-finMinute").
     */
    private String source;

    /** Identifiant de l'encadrant qui répond aux demandes (peut être null). */
    private String encadrantId;
    /** Nombre de places; 0 = illimité. */
    private int capacite;

    public Activite(String id, String titre, TypeActivite type, StatutActivite statut, String source) {
        this.id = id;
        this.titre = titre;
        this.type = type;
        this.statut = statut;
        this.source = source;
    }

    public Activite(String id, String titre, TypeActivite type, StatutActivite statut, String source,
                    String encadrantId, int capacite) {
        this(id, titre, type, statut, source);
        this.encadrantId = encadrantId;
        this.capacite = capacite;
    }

    public String getEncadrantId() {
        return encadrantId;
    }

    public void setEncadrantId(String encadrantId) {
        this.encadrantId = encadrantId;
    }

    public int getCapacite() {
        return capacite;
    }

    public void setCapacite(int capacite) {
        this.capacite = capacite;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public TypeActivite getType() {
        return type;
    }

    public void setType(TypeActivite type) {
        this.type = type;
    }

    public StatutActivite getStatut() {
        return statut;
    }

    public void setStatut(StatutActivite statut) {
        this.statut = statut;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public boolean estOuverte() {
        return statut == StatutActivite.OUVERT;
    }

    /** Traduit la source en {@link Cours}. Renvoie null si l'activité n'est pas un cours ou si la source est invalide. */
    public Cours versCours() {
        if (type != TypeActivite.COURS || source == null || source.trim().isEmpty()) {
            return null;
        }
        try {
            String[] p = source.split(";", -1);
            int credits = Integer.parseInt(p[0].trim());
            List<Session> sessions = new ArrayList<>();
            for (String s : liste(p, 1)) {
                sessions.add(Session.valueOf(s));
            }
            List<Creneau> creneaux = new ArrayList<>();
            for (String c : liste(p, 3)) {
                creneaux.add(Creneau.depuisTexte(c));
            }
            boolean reconnu = p.length > 4 && Boolean.parseBoolean(p[4].trim());
            return new Cours(id, credits,
                    sessions.toArray(new Session[0]),
                    liste(p, 2).toArray(new String[0]),
                    creneaux.toArray(new Creneau[0]),
                    reconnu);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static List<String> liste(String[] parties, int index) {
        List<String> res = new ArrayList<>();
        if (index < parties.length) {
            for (String s : parties[index].split(",")) {
                if (!s.trim().isEmpty()) {
                    res.add(s.trim());
                }
            }
        }
        return res;
    }
}
