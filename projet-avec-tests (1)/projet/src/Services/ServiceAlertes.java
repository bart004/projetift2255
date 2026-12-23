package Services;

import Data.*;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ServiceAlertes {
    private final DepotDonnes depot;

    public ServiceAlertes() {
        this(new DepotDonnes());
    }

    public ServiceAlertes(DepotDonnes depot) {
        this.depot = depot;
    }

    /** Crée et enregistre une alerte pour l'étudiant qui a fait la demande. */
    public Alerte notifier(Demande demande, String message) {
        String destinataire = demande.getMatricule() == null ? "inconnu" : demande.getMatricule();
        Alerte alerte = new Alerte(destinataire, message, new Date(), false);
        depot.enregisterAlerte(alerte);
        return alerte;
    }

    /** Crée et enregistre un rappel d'échéance pour l'étudiant. */
    public Alerte rappeler(Etudiant etudiant, Echeance echeance) {
        String date = new SimpleDateFormat("yyyy-MM-dd").format(echeance.getDate());
        String message = "Rappel : échéance " + echeance.getType() + " (" + echeance.getSession() + ") le " + date;
        Alerte alerte = new Alerte(etudiant.getMatricule(), message, new Date(), false);
        depot.enregisterAlerte(alerte);
        return alerte;
    }

    /** Les alertes du destinataire, dans l'ordre où elles ont été enregistrées. */
    public Alerte[] alertesPour(String destinataire) {
        List<Alerte> res = new ArrayList<>();
        for (Alerte alerte : depot.chargerAlertes()) {
            if (alerte.getDestinataire() != null && alerte.getDestinataire().equals(destinataire)) {
                res.add(alerte);
            }
        }
        return res.toArray(new Alerte[0]);
    }
}
