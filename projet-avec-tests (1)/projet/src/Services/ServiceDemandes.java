package Services;

import Data.*;
import Enums.*;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Cette classe s'occupe des demandes. Elle les crée, les envoie, les reçoit, et change leur statut.
 */
public class ServiceDemandes {
    private final int plafondEnAttente = 3;
    private final int fenetreDeRelanceHeures = 24;
    private final DepotDonnes depot;

    public ServiceDemandes() {
        this(new DepotDonnes());
    }

    public ServiceDemandes(DepotDonnes depot) {
        this.depot = depot;
    }

    public Demande envoyer(Etudiant etudiant, Activite activite, Date maintenant) throws FileNotFoundException {
        Demande demande = new Demande("D-" + UUID.randomUUID().toString().substring(0, 8), maintenant);
        demande.setMatricule(etudiant.getMatricule());
        demande.setStatut(StatutDemande.EN_ATTENTE);

        int enAttente = 0;
        for (Demande d : depot.chargerDemandes()) {
            if (etudiant.getMatricule() != null && etudiant.getMatricule().equals(d.getMatricule())
                    && d.getStatut() == StatutDemande.EN_ATTENTE && !d.estExpiree(maintenant)) {
                enAttente++;
            }
        }

        if (enAttente >= plafondEnAttente) {
            demande.setStatut(StatutDemande.REFUSEE);
            demande.setMotifDeRefus("Trop de demandes en attente (maximum " + plafondEnAttente + ")");
        } else {
            StringBuilder motif = new StringBuilder();
            for (ResultatContrainte r : new ServiceValidation(depot).validerDemande(etudiant, activite)) {
                if (r.getEtat() == EtatContrainte.ROUGE) {
                    if (motif.length() > 0) {
                        motif.append("; ");
                    }
                    motif.append(r.getRaison());
                }
            }
            if (motif.length() > 0) {
                demande.setStatut(StatutDemande.REFUSEE);
                demande.setMotifDeRefus("Demande non valide : " + motif);
            }
        }

        if (demande.getStatut() == StatutDemande.EN_ATTENTE) {
            demande.setEcheance(new Date(maintenant.getTime() + fenetreDeRelanceHeures * 3_600_000L));
        } else {
            demande.setEcheance(maintenant);
        }
        depot.enregisterDemande(demande);
        return demande;
    }

    public Demande accepter(Demande demande, Date maintenant) throws FileNotFoundException {
        demande.setStatut(StatutDemande.ACCEPTEE);
        demande.setEcheance(maintenant);
        depot.enregisterDemande(demande);
        return demande;
    }

    public Demande refuser(Demande demande, String motif, Date maintenant) throws FileNotFoundException {
        demande.setStatut(StatutDemande.REFUSEE);
        demande.setMotifDeRefus(motif);
        demande.setEcheance(maintenant);
        depot.enregisterDemande(demande);
        return demande;
    }

    /** Passe à EXPIREE les demandes EN_ATTENTE dont l'échéance est atteinte, et renvoie celles-là. */
    public Demande[] expiree(Date maintenant) throws FileNotFoundException {
        List<Demande> expirees = new ArrayList<>();
        for (Demande d : depot.chargerDemandes()) {
            if (d.getStatut() == StatutDemande.EN_ATTENTE && d.estExpiree(maintenant)) {
                d.setStatut(StatutDemande.EXPIREE);
                depot.enregisterDemande(d);
                expirees.add(d);
            }
        }
        return expirees.toArray(new Demande[0]);
    }

    /** Les demandes de cet étudiant. */
    public Demande[] historique(Etudiant etudiant) throws FileNotFoundException {
        List<Demande> res = new ArrayList<>();
        for (Demande d : depot.chargerDemandes()) {
            if (etudiant.getMatricule() != null && etudiant.getMatricule().equals(d.getMatricule())) {
                res.add(d);
            }
        }
        return res.toArray(new Demande[0]);
    }
}
