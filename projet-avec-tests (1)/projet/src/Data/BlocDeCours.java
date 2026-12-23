package Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BlocDeCours {
    private String nom;
    private int coursMin;
    private String[] cours;

    public BlocDeCours(int coursMin, String nom) {
        this(coursMin, nom, new String[0]);
    }

    public BlocDeCours(int coursMin, String nom, String[] cours) {
        this.coursMin = coursMin;
        this.nom = nom;
        this.cours = cours == null ? new String[0] : cours;
    }

    public String getNom() {
        return nom;
    }

    public int getCoursMin() {
        return coursMin;
    }

    public String[] getCours() {
        return cours;
    }

    /**
     * Si l'étudiant a suivi au moins {@code coursMin} cours du bloc, rien ne manque (tableau vide).
     * Sinon, renvoie les cours du bloc qu'il n'a pas encore suivis.
     */
    public String[] coursManquants(String[] suivis) {
        Set<String> faits = new HashSet<>(Arrays.asList(suivis == null ? new String[0] : suivis));
        List<String> manquants = new ArrayList<>();
        int nbFaits = 0;
        for (String c : cours) {
            if (faits.contains(c)) {
                nbFaits++;
            } else {
                manquants.add(c);
            }
        }
        if (nbFaits >= coursMin) {
            return new String[0];
        }
        return manquants.toArray(new String[0]);
    }

    /**
     * Source d'un programme : un ou plusieurs blocs séparés par '|', chacun écrit
     * {@code nom;coursMin;ID1,ID2,...}, ex. {@code Fondements;2;IFT1015,IFT1025,IFT2015}.
     */
    public static List<BlocDeCours> depuisSource(String source) {
        List<BlocDeCours> blocs = new ArrayList<>();
        if (source == null || source.trim().isEmpty()) {
            return blocs;
        }
        for (String morceau : source.split("\\|")) {
            String[] p = morceau.split(";", -1);
            if (p.length < 3) {
                continue;
            }
            List<String> ids = new ArrayList<>();
            for (String id : p[2].split(",")) {
                if (!id.trim().isEmpty()) {
                    ids.add(id.trim());
                }
            }
            try {
                blocs.add(new BlocDeCours(Integer.parseInt(p[1].trim()), p[0].trim(), ids.toArray(new String[0])));
            } catch (NumberFormatException e) {
                // bloc mal formé : ignoré
            }
        }
        return blocs;
    }
}
