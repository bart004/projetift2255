package Services;

import Data.*;
import Enums.TypeActivite;
import Erreurs.ErreurDeSaisie;

import java.util.ArrayList;
import java.util.List;

/**
 * Valide des données saisies. Chaque méthode renvoie la liste des erreurs trouvées
 * (tableau vide si tout est valide).
 */
public class ValidateurDeDonnes {
    public ErreurDeSaisie[] validerProgramme(Programme programme) {
        List<ErreurDeSaisie> erreurs = new ArrayList<>();
        if (programme == null) {
            erreurs.add(new ErreurDeSaisie("Programme manquant"));
            return erreurs.toArray(new ErreurDeSaisie[0]);
        }
        if (vide(programme.getCode())) {
            erreurs.add(new ErreurDeSaisie("Le code du programme est obligatoire"));
        }
        if (vide(programme.getNom())) {
            erreurs.add(new ErreurDeSaisie("Le nom du programme est obligatoire"));
        }
        if (programme.getCreditsMinParSession() < 0) {
            erreurs.add(new ErreurDeSaisie("Le minimum de crédits par session ne peut pas être négatif"));
        }
        if (programme.getCreditsMaxRegulier() < programme.getCreditsMinParSession()) {
            erreurs.add(new ErreurDeSaisie("Le maximum de crédits (régulier) est inférieur au minimum"));
        }
        if (programme.getCreditsMaxEchange() < programme.getCreditsMinParSession()) {
            erreurs.add(new ErreurDeSaisie("Le maximum de crédits (échange) est inférieur au minimum"));
        }
        if (programme.getCoursReconnuMin() < 0) {
            erreurs.add(new ErreurDeSaisie("Le minimum de cours reconnus ne peut pas être négatif"));
        }
        return erreurs.toArray(new ErreurDeSaisie[0]);
    }

    public ErreurDeSaisie[] validerActivite(Activite activite) {
        List<ErreurDeSaisie> erreurs = new ArrayList<>();
        if (activite == null) {
            erreurs.add(new ErreurDeSaisie("Activité manquante"));
            return erreurs.toArray(new ErreurDeSaisie[0]);
        }
        if (vide(activite.getId())) {
            erreurs.add(new ErreurDeSaisie("L'identifiant de l'activité est obligatoire"));
        }
        if (vide(activite.getTitre())) {
            erreurs.add(new ErreurDeSaisie("Le titre de l'activité est obligatoire"));
        }
        if (activite.getType() == null) {
            erreurs.add(new ErreurDeSaisie("Le type de l'activité est obligatoire"));
        }
        if (activite.getStatut() == null) {
            erreurs.add(new ErreurDeSaisie("Le statut de l'activité est obligatoire"));
        }
        if (activite.getType() == TypeActivite.COURS && activite.versCours() == null) {
            erreurs.add(new ErreurDeSaisie("La source du cours est invalide (format : credits;SESSIONS;PREALABLES;CRENEAUX;reconnuDIRO)"));
        }
        return erreurs.toArray(new ErreurDeSaisie[0]);
    }

    private static boolean vide(String s) {
        return s == null || s.trim().isEmpty();
    }
}
