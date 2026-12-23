import Data.*;
import Enums.*;
import Erreurs.ErreurDeSaisie;
import Services.*;
import Regle.RegleCharge;
import Regle.RegleTempsPlein;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Date;

/** Test de fumée sans framework : java -cp out SmokeTest (depuis la racine du projet). */
public class SmokeTest {
    static int echecs = 0;

    static void verifie(String nom, boolean ok) {
        System.out.println((ok ? "  OK   " : "  ÉCHEC ") + nom);
        if (!ok) {
            echecs++;
        }
    }

    static EtatContrainte etat(ResultatContrainte[] rs, String code) {
        for (ResultatContrainte r : rs) {
            if (r.getCode().equals(code)) {
                return r.getEtat();
            }
        }
        return null;
    }

    static Cours cours(String id, int credits, String[] pre, Creneau... c) {
        return new Cours(id, credits, new Session[]{Session.AUTOMNE}, pre, c, true);
    }

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("depot");
        DepotDonnes depot = new DepotDonnes(tmp.toString());

        System.out.println("Créneaux");
        Creneau a = new Creneau(1, 480, 600), b = new Creneau(1, 540, 660), c = new Creneau(1, 600, 720), d = new Creneau(2, 480, 600);
        verifie("chevauchement partiel détecté", a.chevauche(b));
        verifie("bout à bout n'est pas un chevauchement", !a.chevauche(c));
        verifie("autre jour : pas de chevauchement", !a.chevauche(d));

        System.out.println("PlanDeSession");
        PlanDeSession plan = new PlanDeSession(Session.AUTOMNE, 12, -1, StatutPlan.BROUILLON);
        for (int i = 0; i < 9; i++) {
            plan.ajouterCours(cours("C" + i, 3, null, new Creneau(i % 5, 480, 600)));
        }
        verifie("9 cours ajoutés sans erreur (le tableau grandit)", plan.getSizeCours() == 9 && plan.getCours().length == 9);
        verifie("total de crédits = 27", plan.totalDeCredits() == 27);
        plan.enleveCours(plan.getCours()[0]);
        verifie("retrait d'un cours", plan.getSizeCours() == 8);
        PlanDeSession copie = new PlanDeSession(plan);
        copie.ajouterCours(cours("X", 3, null));
        verifie("la copie est indépendante", plan.getSizeCours() == 8 && copie.getSizeCours() == 9);

        System.out.println("Données de test (programme, étudiant)");
        depot.enregisterProgramme(new Programme("INFO", "Informatique", 12, 18, 15, 1,
                "Fondements;2;IFT1015,IFT1025,IFT2015|Maths;1;MAT1978,MAT1400", false));
        Etudiant etu = new Etudiant("E1", StatutEtudiant.REGULIER, new String[]{"IFT1015", "IFT1025"}, new String[0], "INFO");

        System.out.println("Règles");
        ServiceValidation sv = new ServiceValidation(depot);
        PlanDeSession p = new PlanDeSession(Session.AUTOMNE, 12, -1, StatutPlan.BROUILLON);
        p.setEtudiant(etu);
        p.ajouterCours(cours("IFT2015", 3, new String[]{"IFT1025"}, new Creneau(1, 480, 600)));
        p.ajouterCours(cours("MAT1978", 3, new String[]{"MAT0000"}, new Creneau(1, 540, 660)));
        ResultatContrainte[] rs = sv.valider(p);
        verifie("chevauchement ROUGE", etat(rs, "CHEVAUCHEMENT") == EtatContrainte.ROUGE);
        verifie("préalable manquant ROUGE", etat(rs, "PREALABLES") == EtatContrainte.ROUGE);
        verifie("règle CREDITS vérifie le maximum, pas le minimum : VERT", etat(rs, "CREDITS") == EtatContrainte.VERT);
        verifie("blocs complétés par les cours suivis + plan : VERT", etat(rs, "BLOCS") == EtatContrainte.VERT);
        verifie("cours reconnus suffisants : VERT", etat(rs, "COURS_RECONNUS") == EtatContrainte.VERT);
        verifie("valider() renvoie 5 contraintes", rs.length == 5);

        PlanDeSession sain = new PlanDeSession(Session.AUTOMNE, 12, -1, StatutPlan.BROUILLON);
        sain.setEtudiant(etu);
        for (int i = 0; i < 4; i++) {
            sain.ajouterCours(cours("OK" + i, 3, new String[0], new Creneau(i, 480, 600)));
        }
        rs = sv.valider(sain);
        boolean aucunRouge = true;
        for (ResultatContrainte r : rs) {
            aucunRouge &= r.getEtat() != EtatContrainte.ROUGE;
        }
        verifie("plan sain (12 crédits) : aucun ROUGE", aucunRouge);
        rs = sv.validerChoix(sain, cours("TROP", 3, new String[0], new Creneau(4, 480, 600)));
        verifie("validerChoix voit le cours ajouté (15 crédits OK)", etat(rs, "CREDITS") == EtatContrainte.VERT);
        verifie("validerChoix ne modifie pas le plan", sain.getSizeCours() == 4);
        rs = sv.validerChoix(sain, cours("T1", 9, new String[0], new Creneau(4, 480, 600)));
        verifie("dépassement du maximum : ROUGE", etat(rs, "CREDITS") == EtatContrainte.ROUGE);

        System.out.println("Limite de crédits échange (B3)");
        Programme programmeEchange = new Programme("ECH", "Échange", 12, 18, 15, 1, "", false);
        Etudiant etudiantEchange = new Etudiant("EE", StatutEtudiant.ECHANGE, new String[0], new String[0], "ECH");
        PlanDeSession cibleEchange = new PlanDeSession(Session.AUTOMNE, 16, -1, StatutPlan.BROUILLON);
        cibleEchange.setEtudiant(etudiantEchange);
        DepotDonnes depotEchange = new DepotDonnes(Files.createTempDirectory("echange").toString());
        depotEchange.enregisterProgramme(programmeEchange);
        ResultatContrainte limiteEchange = new Regle.RegleCredits(depotEchange).evaluer(cibleEchange);
        verifie("cible 16 refusée pour un étudiant d'échange (maximum 15)",
                programmeEchange.limiteDeCredits(StatutEtudiant.ECHANGE) == 15
                        && limiteEchange.getEtat() == EtatContrainte.ROUGE
                        && limiteEchange.getRaison().contains("maximum de 15"));

        System.out.println("Limites de charge et temps plein (B3)");
        PlanDeSession charge45 = new PlanDeSession(Session.AUTOMNE, 15, 44, StatutPlan.BROUILLON);
        for (int i = 0; i < 5; i++) {
            charge45.ajouterCours(cours("CH" + i, 3, new String[0]));
        }
        ResultatContrainte chargeResultat = new RegleCharge().evaluer(charge45);
        verifie("45 h dépasse le plafond de 44 h", chargeResultat.getEtat() == EtatContrainte.ORANGE
                && chargeResultat.getRaison().contains("45 h > plafond 44 h"));
        verifie("plafond 30 h incompatible avec 12 crédits",
                RegleTempsPlein.messagePlafondIncompatible(30, 12).equals(
                        "Avec 30 h par semaine : 3 cours maximum (27 h), sous le seuil de 12 crédits du temps plein"));
        verifie("plafond 36 h permet le temps plein",
                RegleTempsPlein.messagePlafondIncompatible(36, 12) == null);
        PlanDeSession tempsPartiel = new PlanDeSession(Session.AUTOMNE, 12, -1, StatutPlan.BROUILLON);
        tempsPartiel.setEtudiant(etu);
        tempsPartiel.ajouterCours(cours("TP1", 3, new String[0]));
        tempsPartiel.ajouterCours(cours("TP2", 3, new String[0]));
        tempsPartiel.ajouterCours(cours("TP3", 3, new String[0]));
        ResultatContrainte tp = new RegleTempsPlein(depot).evaluer(tempsPartiel);
        verifie("9 crédits déclenchent l'avertissement temps partiel",
                tp.getEtat() == EtatContrainte.ORANGE && tp.getRaison().contains("Temps partiel : 9 crédits sur 12")
                        && tp.getRaison().contains("prêts et bourses") && tp.getRaison().contains("permis d'études"));

        System.out.println("Persistance");
        depot.enregisterPlan(sain);
        PlanDeSession[] plans = depot.chargerPlans();
        verifie("plan relu avec ses 4 cours", plans.length == 1 && plans[0].getSizeCours() == 4);
        depot.enregisterPlan(sain);
        verifie("réenregistrer remplace (pas de doublon)", depot.chargerPlans().length == 1);
        Programme pr = depot.chargerProgramme("INFO");
        verifie("programme relu", pr != null && pr.getCreditsMaxRegulier() == 18);

        System.out.println("ServicePlanification");
        ServicePlanification sp = new ServicePlanification(depot);
        PlanDeSession neuf = sp.creerPlan(etu, Session.AUTOMNE);
        verifie("creerPlan : cible = minimum du programme", neuf.getCibleDeCredits() == 12);
        sp.ajouterCours(neuf, cours("OK0", 3, new String[0], new Creneau(0, 480, 600)));
        verifie("ajouterCours ajoute si valide", neuf.getSizeCours() == 1);
        sp.ajouterCours(neuf, cours("OK0b", 3, new String[0], new Creneau(0, 500, 620)));
        verifie("ajouterCours refuse un chevauchement", neuf.getSizeCours() == 1);
        Cours hiver = new Cours("H1", 3, new Session[]{Session.HIVER}, new String[0], new Creneau[0], false);
        sp.ajouterCours(neuf, hiver);
        verifie("ajouterCours refuse un cours hors session", neuf.getSizeCours() == 1);

        System.out.println("Demandes");
        Activite act = new Activite("IFT3913", "Qualité", TypeActivite.COURS, StatutActivite.OUVERT,
                "3;AUTOMNE;IFT1025;2:700-800;true");
        verifie("Activite.versCours lit la source", act.versCours() != null && act.versCours().getCredits() == 3);
        ServiceDemandes sd = new ServiceDemandes(depot);
        Date t0 = new Date(1_700_000_000_000L);
        Demande dem = sd.envoyer(etu, act, t0);
        verifie("demande envoyée EN_ATTENTE (" + dem.getStatut() + " / " + dem.getMotifDeRefus() + ")",
                dem.getStatut() == StatutDemande.EN_ATTENTE);
        verifie("échéance = +24 h", dem.getEcheance().getTime() - t0.getTime() == 24 * 3_600_000L);
        verifie("demande persistée", sd.historique(etu).length == 1);
        verifie("pas expirée avant l'échéance", sd.expiree(new Date(t0.getTime() + 3_600_000L)).length == 0);
        verifie("expiration à l'instant exact de l'échéance",
                sd.expiree(new Date(t0.getTime() + 24 * 3_600_000L)).length == 1);
        verifie("statut EXPIREE enregistré", sd.historique(etu)[0].getStatut() == StatutDemande.EXPIREE);
        Etudiant sansPrealable = new Etudiant("E2", StatutEtudiant.REGULIER, new String[0], new String[0], "INFO");
        Demande refusee = sd.envoyer(sansPrealable, act, t0);
        verifie("préalable manquant -> REFUSEE", refusee.getStatut() == StatutDemande.REFUSEE);
        for (int i = 0; i < 3; i++) {
            sd.envoyer(etu, act, t0);
        }
        verifie("plafond de 3 demandes en attente", sd.envoyer(etu, act, t0).getStatut() == StatutDemande.REFUSEE);

        System.out.println("Alertes, échéances");
        ServiceAlertes sa = new ServiceAlertes(depot);
        sa.notifier(dem, "Votre demande a expiré");
        verifie("alerte destinée à l'étudiant", sa.alertesPour("E1").length == 1 && sa.alertesPour("E2").length == 0);
        Echeance ech = new Echeance(TypeEcheance.ABANDON, new Date(t0.getTime() + 2 * 24 * 3_600_000L), Session.AUTOMNE);
        sa.rappeler(etu, ech);
        verifie("rappel enregistré", sa.alertesPour("E1").length == 2);

        System.out.println("Référentiel / validation de saisie");
        ServiceReferentiel sr = new ServiceReferentiel(depot);
        ErreurDeSaisie[] erreurs = sr.definirProgramme(new Programme("", "", 12, 6, 6, 0, "", false));
        verifie("programme invalide : erreurs renvoyées", erreurs.length >= 2);
        verifie("programme invalide : rien enregistré", sr.trouverProgramme("") == null);
        verifie("activité valide publiée", sr.publierActivite(act).length == 0 && sr.listerActivites(TypeActivite.COURS).length == 1);

        System.out.println("Fichier demandes.json d'origine");
        Path src = new File("src/JSONStorage/demandes.json").toPath();
        Path dossier2 = Files.createTempDirectory("depot2");
        Files.copy(src, dossier2.resolve("demandes.json"), StandardCopyOption.REPLACE_EXISTING);
        Demande[] orig = new DepotDonnes(dossier2.toString()).chargerDemandes();
        verifie("demandes.json d'origine se charge (date j/m/aaaa, estRelance en texte)",
                orig.length == 1 && orig[0].getStatut() == StatutDemande.EXPIREE && !orig[0].isEstRelance()
                        && orig[0].getCreeLe() != null);
        verifie("toJsonString produit du JSON lisible",
                Services.JsonMini.parse(orig[0].toJsonString()) != null);

        System.out.println(echecs == 0 ? "\nTous les tests passent." : "\n" + echecs + " échec(s).");
        System.exit(echecs == 0 ? 0 : 1);
    }
}
