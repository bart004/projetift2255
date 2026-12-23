package Data;

public class Creneau {
    private int jour;
    private int debutMinute;
    private int finMinute;

    public Creneau(int jour, int debutMinute, int finMinute) {
        this.jour = jour;
        this.debutMinute = debutMinute;
        this.finMinute = finMinute;
    }

    public int getJour() {
        return jour;
    }

    public int getDebutMinute() {
        return debutMinute;
    }

    public int getFinMinute() {
        return finMinute;
    }

    /**
     * Deux créneaux se chevauchent s'ils sont le même jour et que leurs intervalles
     * [début, fin[ s'intersectent. Un créneau qui commence exactement quand l'autre finit
     * n'est pas un chevauchement.
     */
    public boolean chevauche(Creneau autre) {
        if (autre == null) {
            return false;
        }
        return this.jour == autre.jour
                && this.debutMinute < autre.finMinute
                && autre.debutMinute < this.finMinute;
    }

    private static final String[] NOMS_JOURS = {"jour 0", "lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche"};

    /** Jour 1 = lundi ... 7 = dimanche. */
    public String nomJour() {
        return jour >= 0 && jour < NOMS_JOURS.length ? NOMS_JOURS[jour] : "jour " + jour;
    }

    /** 630 -> "10 h 30"; 720 -> "12 h". */
    public static String formatHeure(int minutes) {
        int h = minutes / 60;
        int m = minutes % 60;
        return m == 0 ? h + " h" : h + " h " + String.format("%02d", m);
    }

    /** "10 h 30-11 h 30". */
    public String intervalle() {
        return formatHeure(debutMinute) + "-" + formatHeure(finMinute);
    }

    /** La plage commune aux deux créneaux, ou null s'ils ne se chevauchent pas. */
    public Creneau intersection(Creneau autre) {
        if (!chevauche(autre)) {
            return null;
        }
        return new Creneau(jour, Math.max(debutMinute, autre.debutMinute), Math.min(finMinute, autre.finMinute));
    }

    public int dureeMinutes() {
        return Math.max(0, finMinute - debutMinute);
    }

    /** Format texte : "jour:début-fin" (en minutes depuis minuit), ex. "1:480-600". */
    @Override
    public String toString() {
        return jour + ":" + debutMinute + "-" + finMinute;
    }

    public static Creneau depuisTexte(String texte) {
        String[] a = texte.trim().split(":");
        String[] b = a[1].split("-");
        return new Creneau(Integer.parseInt(a[0].trim()),
                Integer.parseInt(b[0].trim()),
                Integer.parseInt(b[1].trim()));
    }
}
