package Services;

import Data.*;
import Enums.*;
import Erreurs.*;

import java.util.ArrayList;
import java.util.List;

public class ServiceReferentiel {
    private final DepotDonnes depot;

    public ServiceReferentiel() {
        this(new DepotDonnes());
    }

    public ServiceReferentiel(DepotDonnes depot) {
        this.depot = depot;
    }

    public Programme trouverProgramme(String code) {
        return depot.chargerProgramme(code);
    }

    /** Activités de type COURS dont l'identifiant ou le titre contient le texte (sans tenir compte de la casse). */
    public Activite[] chercherCours(String texte) {
        String t = texte == null ? "" : texte.trim().toLowerCase();
        List<Activite> res = new ArrayList<>();
        for (Activite a : listerActivites(TypeActivite.COURS)) {
            if ((a.getId() != null && a.getId().toLowerCase().contains(t))
                    || (a.getTitre() != null && a.getTitre().toLowerCase().contains(t))) {
                res.add(a);
            }
        }
        return res.toArray(new Activite[0]);
    }

    /** L'activité de type COURS ayant exactement cet identifiant (sans tenir compte de la casse), ou null. */
    public Activite trouverCours(String id) {
        for (Activite a : listerActivites(TypeActivite.COURS)) {
            if (a.getId() != null && a.getId().equalsIgnoreCase(id)) {
                return a;
            }
        }
        return null;
    }

    public Activite[] listerActivites(TypeActivite type) {
        List<Activite> res = new ArrayList<>();
        for (Activite activite : depot.chargerActivies()) {
            if (activite.getType() == type) {
                res.add(activite);
            }
        }
        return res.toArray(new Activite[0]);
    }

    /** Enregistre le programme s'il est valide; sinon renvoie les erreurs (et n'enregistre rien). */
    public ErreurDeSaisie[] definirProgramme(Programme programme) {
        ErreurDeSaisie[] erreurs = new ValidateurDeDonnes().validerProgramme(programme);
        if (erreurs.length == 0) {
            depot.enregisterProgramme(programme);
        }
        return erreurs;
    }

    /** Publie l'activité si elle est valide; sinon renvoie les erreurs (et ne publie rien). */
    public ErreurDeSaisie[] publierActivite(Activite activite) {
        ErreurDeSaisie[] erreurs = new ValidateurDeDonnes().validerActivite(activite);
        if (erreurs.length == 0) {
            depot.enregisterActivite(activite);
        }
        return erreurs;
    }
}
