package App;

import Data.*;
import Enums.*;
import Services.*;

import java.text.Normalizer;
import java.util.Scanner;

/**
 * Application en ligne de commande. Sans argument : menu interactif. Avec arguments : une commande
 * (voir {@link #AIDE}). Le dossier des données est la variable d'environnement DATA_DIR
 * (par défaut src/JSONStorage).
 */
public class Main {
    static final String AIDE =
            "Commandes :\n"
          + "  historique <matricule>                      Historique des demandes d'un étudiant\n"
          + "  echeances [SESSION]                         Échéances (de toutes les sessions ou d'une seule)\n"
          + "  cours chercher <texte>                      Chercher un cours par code ou titre\n"
          + "  cours detail <codeCours>                    Détail d'un cours\n"
          + "  valider <matricule> <codeCours> <SESSION>   Valider le choix d'un cours (rien n'est modifié)\n"
          + "  ajouter <matricule> <codeCours> <SESSION>   Valider puis ajouter le cours au plan de la session\n"
          + "  aide                                        Cette aide\n"
          + "Sessions : AUTOMNE, HIVER, ETE. Sans argument, un menu interactif est lancé.";

    private final DepotDonnes depot;

    Main(DepotDonnes depot) {
        this.depot = depot;
    }

    public static void main(String[] args) {
        String dossier = System.getenv("DATA_DIR");
        Main app = new Main(new DepotDonnes(dossier == null || dossier.isEmpty() ? "src/JSONStorage" : dossier));
        int code;
        try {
            code = args.length == 0 ? app.menu(new Scanner(System.in)) : app.executer(args);
        } catch (RuntimeException | java.io.IOException e) {
            System.err.println("Erreur : " + e.getMessage());
            code = 2;
        }
        System.exit(code);
    }

    // ------------------------------------------------------------------ menu interactif

    int menu(Scanner in) throws java.io.IOException {
        while (true) {
            System.out.println("\n=== Planification de session ===");
            System.out.println("1. Consulter l'historique des demandes");
            System.out.println("2. Consulter les échéances");
            System.out.println("3. Valider un choix de cours");
            System.out.println("4. Chercher un cours et voir son détail");
            System.out.println("5. Ajouter un cours à une session");
            System.out.println("0. Quitter");
            String choix = lire(in, "Choix : ");
            if (choix == null || choix.equals("0")) {
                return 0;
            }
            try {
                switch (choix) {
                    case "1": executer("historique", lire(in, "Matricule : ")); break;
                    case "2": executer(lire(in, "Session (vide = toutes) : ").isEmpty()
                            ? new String[]{"echeances"} : new String[]{"echeances", derniere}); break;
                    case "3": executer("valider", lire(in, "Matricule : "), lire(in, "Code du cours : "), lire(in, "Session : ")); break;
                    case "4": {
                        executer("cours", "chercher", lire(in, "Texte à chercher : "));
                        String id = lire(in, "Code du cours pour le détail (vide = retour) : ");
                        if (!id.isEmpty()) {
                            executer("cours", "detail", id);
                        }
                        break;
                    }
                    case "5": executer("ajouter", lire(in, "Matricule : "), lire(in, "Code du cours : "), lire(in, "Session : ")); break;
                    default: System.out.println("Choix invalide.");
                }
            } catch (RuntimeException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private String derniere = "";

    private String lire(Scanner in, String invite) {
        System.out.print(invite);
        System.out.flush();
        if (!in.hasNextLine()) {
            return null;
        }
        derniere = in.nextLine().trim();
        return derniere;
    }

    // ------------------------------------------------------------------ commandes

    /** Renvoie 0 si tout va bien, 1 si un cours est refusé ou introuvable, 2 si la commande est invalide. */
    int executer(String... args) throws java.io.IOException {
        String cmd = args[0].toLowerCase();
        switch (cmd) {
            case "aide": case "help": case "-h": case "--help":
                System.out.println(AIDE);
                return 0;
            case "historique":
                exiger(args, 2, "historique <matricule>");
                return historique(args[1]);
            case "echeances":
                return echeances(args.length > 1 ? session(args[1]) : null);
            case "cours":
                if (args.length >= 3 && args[1].equalsIgnoreCase("chercher")) {
                    return chercher(String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length)));
                }
                if (args.length == 3 && args[1].equalsIgnoreCase("detail")) {
                    return detail(args[2]);
                }
                throw new IllegalArgumentException("Usage : cours chercher <texte> | cours detail <codeCours>");
            case "valider":
                exiger(args, 4, "valider <matricule> <codeCours> <SESSION>");
                return choisir(args[1], args[2], session(args[3]), false);
            case "ajouter":
                exiger(args, 4, "ajouter <matricule> <codeCours> <SESSION>");
                return choisir(args[1], args[2], session(args[3]), true);
            default:
                System.err.println("Commande inconnue : " + args[0] + "\n" + AIDE);
                return 2;
        }
    }

    private int historique(String matricule) throws java.io.IOException {
        Etudiant etudiant = etudiant(matricule);
        Demande[] demandes = new ServiceDemandes(depot).historique(etudiant);
        System.out.println("Historique des demandes de " + matricule + " (" + demandes.length + ")");
        for (Demande d : demandes) {
            System.out.println("  " + d.getId() + "  " + d.getStatut() + "  créée " + jour(d.getCreeLe())
                    + "  échéance " + jour(d.getEcheance())
                    + (d.getMotifDeRefus() != null && d.getStatut() == StatutDemande.REFUSEE ? "  motif : " + d.getMotifDeRefus() : ""));
        }
        return 0;
    }

    private int echeances(Session session) {
        ServiceEcheances service = new ServiceEcheances(depot);
        for (Session s : session == null ? Session.values() : new Session[]{session}) {
            Echeance[] liste = service.echeancesDeSession(s);
            if (liste.length == 0 && session == null) {
                continue;
            }
            System.out.println("Échéances " + s + " (" + liste.length + ")");
            for (Echeance e : liste) {
                System.out.println("  " + jour(e.getDate()) + "  " + e.getType());
            }
        }
        return 0;
    }

    private int chercher(String texte) {
        Activite[] trouves = new ServiceReferentiel(depot).chercherCours(texte);
        System.out.println(trouves.length + " cours trouvé(s) pour « " + texte + " »");
        for (Activite a : trouves) {
            System.out.println("  " + a.getId() + "  " + a.getTitre() + "  [" + a.getStatut() + "]");
        }
        return trouves.length == 0 ? 1 : 0;
    }

    private int detail(String id) {
        Activite a = new ServiceReferentiel(depot).trouverCours(id);
        if (a == null) {
            System.out.println("Cours introuvable : " + id);
            return 1;
        }
        Cours c = a.versCours();
        System.out.println(a.getId() + " — " + a.getTitre());
        System.out.println("  Statut      : " + a.getStatut());
        if (c == null) {
            System.out.println("  (source du cours invalide)");
            return 1;
        }
        System.out.println("  Crédits     : " + c.getCredits());
        System.out.println("  Sessions    : " + joindre(c.getSessionOffertes()));
        System.out.println("  Préalables  : " + (c.getPrealables().length == 0 ? "aucun" : String.join(", ", c.getPrealables())));
        System.out.println("  Reconnu DIRO: " + (c.isReconnuDIRO() ? "oui" : "non"));
        StringBuilder h = new StringBuilder();
        for (Creneau k : c.getCreneaus()) {
            h.append(h.length() > 0 ? ", " : "").append(creneau(k));
        }
        System.out.println("  Horaire     : " + (h.length() == 0 ? "aucun" : h) + "  (" + c.chargeHebdomadaire() + " h/semaine)");
        return 0;
    }

    private int choisir(String matricule, String idCours, Session session, boolean ajouter) {
        Etudiant etudiant = etudiant(matricule);
        Activite activite = new ServiceReferentiel(depot).trouverCours(idCours);
        if (activite == null) {
            System.out.println("Cours introuvable : " + idCours);
            return 1;
        }
        Cours cours = activite.versCours();
        if (cours == null) {
            System.out.println("Le cours " + idCours + " a une description invalide.");
            return 1;
        }
        ServicePlanification sp = new ServicePlanification(depot);
        PlanDeSession plan = sp.planPour(etudiant, session);
        ResultatContrainte[] res = ajouter ? sp.ajouterCours(plan, cours) : sp.validerCours(plan, cours);

        boolean refuse = false;
        System.out.println((ajouter ? "Ajout de " : "Validation de ") + idCours + " au plan de " + matricule + " (" + session + ")");
        for (ResultatContrainte r : res) {
            refuse |= r.getEtat() == EtatContrainte.ROUGE;
            System.out.println("  [" + r.getEtat() + "] " + r.getCode() + " : " + r.getRaison());
        }
        if (refuse) {
            System.out.println("=> REFUSÉ" + (ajouter ? " : le cours n'a pas été ajouté." : "."));
            return 1;
        }
        if (ajouter) {
            sp.enregistrer(plan);
            System.out.println("=> AJOUTÉ. Le plan compte maintenant " + plan.getSizeCours() + " cours, "
                    + plan.totalDeCredits() + " crédits.");
        } else {
            System.out.println("=> VALIDE (les avertissements ORANGE ne bloquent pas).");
        }
        return 0;
    }

    // ------------------------------------------------------------------ utilitaires

    private Etudiant etudiant(String matricule) {
        Etudiant e = depot.chargerEtudiant(matricule);
        if (e == null) {
            throw new IllegalArgumentException("Étudiant introuvable : " + matricule);
        }
        return e;
    }

    private static Session session(String texte) {
        String t = Normalizer.normalize(texte.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toUpperCase();
        try {
            return Session.valueOf(t);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Session inconnue : " + texte + " (AUTOMNE, HIVER ou ETE)");
        }
    }

    private static void exiger(String[] args, int n, String usage) {
        if (args.length != n) {
            throw new IllegalArgumentException("Usage : " + usage);
        }
    }

    private static String jour(java.util.Date d) {
        return d == null ? "-" : Demande.formatDate(d).substring(0, 10);
    }

    private static final String[] JOURS = {"", "lun", "mar", "mer", "jeu", "ven", "sam", "dim"};

    /** Jour 1 = lundi ... 7 = dimanche. */
    private static String creneau(Creneau k) {
        String j = k.getJour() >= 1 && k.getJour() <= 7 ? JOURS[k.getJour()] : "jour " + k.getJour();
        return j + " " + heure(k.getDebutMinute()) + "-" + heure(k.getFinMinute());
    }

    private static String heure(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    private static String joindre(Object[] valeurs) {
        StringBuilder sb = new StringBuilder();
        for (Object v : valeurs) {
            sb.append(sb.length() > 0 ? ", " : "").append(v);
        }
        return sb.length() == 0 ? "aucune" : sb.toString();
    }
}
