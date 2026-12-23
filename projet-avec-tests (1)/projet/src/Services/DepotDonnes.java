package Services;

import Data.*;
import Enums.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lecture/écriture des données dans des fichiers JSON (un tableau par fichier) dans {@code dossier} :
 * programmes.json, activites.json, demandes.json, plans.json, alertes.json, etudiants.json, echeances.json.
 * Un fichier absent ou vide équivaut à une liste vide.
 */
public class DepotDonnes {
    private final String dossier;

    public DepotDonnes() {
        this("src/JSONStorage");
    }

    public DepotDonnes(String dossier) {
        this.dossier = dossier;
    }

    // ------------------------------------------------------------------ lecture

    /** Renvoie le programme de ce code; si code est null, le premier programme du fichier; sinon null. */
    public Programme chargerProgramme(String code) {
        for (Object o : lire("programmes.json")) {
            Map<String, Object> m = obj(o);
            if (code == null || code.equals(str(m, "code"))) {
                return versProgramme(m);
            }
        }
        return null;
    }

    public Activite[] chargerActivies() {
        List<Activite> res = new ArrayList<>();
        for (Object o : lire("activites.json")) {
            Map<String, Object> m = obj(o);
            res.add(new Activite(str(m, "id"), str(m, "titre"),
                    enumVal(TypeActivite.class, str(m, "type"), TypeActivite.COURS),
                    enumVal(StatutActivite.class, str(m, "statut"), StatutActivite.OUVERT),
                    str(m, "source")));
        }
        return res.toArray(new Activite[0]);
    }

    public Demande[] chargerDemandes() throws FileNotFoundException {
        List<Demande> res = new ArrayList<>();
        for (Object o : lire("demandes.json")) {
            res.add(versDemande(obj(o)));
        }
        return res.toArray(new Demande[0]);
    }

    public Alerte[] chargerAlertes() {
        List<Alerte> res = new ArrayList<>();
        for (Object o : lire("alertes.json")) {
            Map<String, Object> m = obj(o);
            res.add(new Alerte(str(m, "destinataire"), str(m, "message"),
                    Demande.parseDate(str(m, "creeLe")), bool(m, "lue")));
        }
        return res.toArray(new Alerte[0]);
    }

    public Etudiant[] chargerEtudiants() {
        List<Etudiant> res = new ArrayList<>();
        for (Object o : lire("etudiants.json")) {
            res.add(versEtudiant(obj(o)));
        }
        return res.toArray(new Etudiant[0]);
    }

    public Etudiant chargerEtudiant(String matricule) {
        for (Etudiant e : chargerEtudiants()) {
            if (e.getMatricule() != null && e.getMatricule().equals(matricule)) {
                return e;
            }
        }
        return null;
    }

    public Echeance[] chargerEcheances() {
        List<Echeance> res = new ArrayList<>();
        for (Object o : lire("echeances.json")) {
            Map<String, Object> m = obj(o);
            res.add(new Echeance(enumVal(TypeEcheance.class, str(m, "type"), TypeEcheance.AJOUT),
                    Demande.parseDate(str(m, "date")),
                    enumVal(Session.class, str(m, "session"), Session.AUTOMNE)));
        }
        return res.toArray(new Echeance[0]);
    }

    public PlanDeSession[] chargerPlans() {
        List<PlanDeSession> res = new ArrayList<>();
        for (Object o : lire("plans.json")) {
            Map<String, Object> m = obj(o);
            PlanDeSession plan = new PlanDeSession(
                    enumVal(Session.class, str(m, "session"), Session.AUTOMNE),
                    entier(m, "cibleDeCredits", 0),
                    entier(m, "plafondDeChargeHeures", -1),
                    enumVal(StatutPlan.class, str(m, "statut"), StatutPlan.BROUILLON));
            String matricule = str(m, "matricule");
            Etudiant e = chargerEtudiant(matricule);
            if (e == null) {
                e = new Etudiant(matricule, StatutEtudiant.REGULIER, new String[0], new String[0]);
            }
            plan.setEtudiant(e);
            for (Object c : liste(m, "cours")) {
                plan.ajouterCours(versCours(obj(c)));
            }
            res.add(plan);
        }
        return res.toArray(new PlanDeSession[0]);
    }

    // ------------------------------------------------------------------ écriture

    public void enregisterDemande(Demande demande) throws FileNotFoundException {
        upsert("demandes.json", demandeVersMap(demande), "id", demande.getId());
    }

    /** Un plan est identifié par (matricule, session). */
    public void enregisterPlan(PlanDeSession plan) {
        List<Object> tout = lire("plans.json");
        Map<String, Object> neuf = planVersMap(plan);
        boolean remplace = false;
        for (int k = 0; k < tout.size(); k++) {
            Map<String, Object> m = obj(tout.get(k));
            if (java.util.Objects.equals(str(m, "matricule"), neuf.get("matricule"))
                    && java.util.Objects.equals(str(m, "session"), neuf.get("session"))) {
                tout.set(k, neuf);
                remplace = true;
            }
        }
        if (!remplace) {
            tout.add(neuf);
        }
        ecrire("plans.json", tout);
    }

    public void enregisterProgramme(Programme p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("code", p.getCode());
        m.put("nom", p.getNom());
        m.put("creditsMinParSession", p.getCreditsMinParSession());
        m.put("creditsMaxRegulier", p.getCreditsMaxRegulier());
        m.put("creditsMaxEchange", p.getCreditsMaxEchange());
        m.put("coursReconnuMin", p.getCoursReconnuMin());
        m.put("source", p.getSource());
        m.put("aValider", p.isaValider());
        upsert("programmes.json", m, "code", p.getCode());
    }

    public void enregisterActivite(Activite a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("titre", a.getTitre());
        m.put("type", String.valueOf(a.getType()));
        m.put("statut", String.valueOf(a.getStatut()));
        m.put("source", a.getSource());
        upsert("activites.json", m, "id", a.getId());
    }

    public void enregisterAlerte(Alerte a) {
        List<Object> tout = lire("alertes.json");
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("destinataire", a.getDestinataire());
        m.put("message", a.getMessage());
        m.put("creeLe", Demande.formatDate(a.getCreeLe()));
        m.put("lue", a.isLue());
        tout.add(m);
        ecrire("alertes.json", tout);
    }

    // ------------------------------------------------------------------ conversions

    private Programme versProgramme(Map<String, Object> m) {
        return new Programme(str(m, "code"), str(m, "nom"),
                entier(m, "creditsMinParSession", 0), entier(m, "creditsMaxRegulier", Integer.MAX_VALUE),
                entier(m, "creditsMaxEchange", Integer.MAX_VALUE), entier(m, "coursReconnuMin", 0),
                str(m, "source"), bool(m, "aValider"));
    }

    private Demande versDemande(Map<String, Object> m) {
        Demande d = new Demande(str(m, "id"), Demande.parseDate(str(m, "creeLe")),
                Demande.parseDate(str(m, "echeance")),
                enumVal(StatutDemande.class, str(m, "statut"), StatutDemande.EN_ATTENTE),
                str(m, "motifDeRefus"), bool(m, "estRelance"));
        d.setMatricule(str(m, "matricule"));
        return d;
    }

    private Map<String, Object> demandeVersMap(Demande d) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", d.getId());
        m.put("matricule", d.getMatricule());
        m.put("creeLe", Demande.formatDate(d.getCreeLe()));
        m.put("echeance", Demande.formatDate(d.getEcheance()));
        m.put("statut", d.getStatut() == null ? null : d.getStatut().toString());
        m.put("motifDeRefus", d.getMotifDeRefus());
        m.put("estRelance", d.isEstRelance());
        return m;
    }

    private Etudiant versEtudiant(Map<String, Object> m) {
        return new Etudiant(str(m, "matricule"),
                enumVal(StatutEtudiant.class, str(m, "statut"), StatutEtudiant.REGULIER),
                textes(m, "coursSuivis"), textes(m, "interets"), str(m, "codeProgramme"));
    }

    private Cours versCours(Map<String, Object> m) {
        List<Session> sessions = new ArrayList<>();
        for (String s : textes(m, "sessionOffertes")) {
            sessions.add(Session.valueOf(s));
        }
        List<Creneau> creneaux = new ArrayList<>();
        for (Object o : liste(m, "creneaus")) {
            Map<String, Object> c = obj(o);
            creneaux.add(new Creneau(entier(c, "jour", 0), entier(c, "debutMinute", 0), entier(c, "finMinute", 0)));
        }
        return new Cours(str(m, "id"), entier(m, "credits", 0), sessions.toArray(new Session[0]),
                textes(m, "prealables"), creneaux.toArray(new Creneau[0]), bool(m, "reconnuDIRO"));
    }

    private Map<String, Object> coursVersMap(Cours c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("credits", c.getCredits());
        List<Object> sessions = new ArrayList<>();
        for (Session s : c.getSessionOffertes()) {
            sessions.add(s.toString());
        }
        m.put("sessionOffertes", sessions);
        List<Object> pre = new ArrayList<>();
        for (String p : c.getPrealables()) {
            pre.add(p);
        }
        m.put("prealables", pre);
        List<Object> creneaux = new ArrayList<>();
        for (Creneau k : c.getCreneaus()) {
            Map<String, Object> cm = new LinkedHashMap<>();
            cm.put("jour", k.getJour());
            cm.put("debutMinute", k.getDebutMinute());
            cm.put("finMinute", k.getFinMinute());
            creneaux.add(cm);
        }
        m.put("creneaus", creneaux);
        m.put("reconnuDIRO", c.isReconnuDIRO());
        return m;
    }

    private Map<String, Object> planVersMap(PlanDeSession p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("matricule", p.getEtudiant() == null ? null : p.getEtudiant().getMatricule());
        m.put("session", String.valueOf(p.getSession()));
        m.put("cibleDeCredits", p.getCibleDeCredits());
        m.put("plafondDeChargeHeures", p.getPlafondDeChargeHeures());
        m.put("statut", String.valueOf(p.getStatut()));
        List<Object> cours = new ArrayList<>();
        for (Cours c : p.getCours()) {
            cours.add(coursVersMap(c));
        }
        m.put("cours", cours);
        return m;
    }

    // ------------------------------------------------------------------ fichiers

    private List<Object> lire(String nom) {
        File f = new File(dossier, nom);
        if (!f.exists()) {
            return new ArrayList<>();
        }
        try {
            String texte = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim();
            if (texte.isEmpty()) {
                return new ArrayList<>();
            }
            Object o = JsonMini.parse(texte);
            if (!(o instanceof List)) {
                throw new IllegalStateException(nom + " : un tableau JSON est attendu");
            }
            @SuppressWarnings("unchecked")
            List<Object> l = (List<Object>) o;
            return l;
        } catch (IOException e) {
            throw new UncheckedIOException("Lecture impossible : " + f, e);
        }
    }

    private void ecrire(String nom, List<Object> items) {
        File f = new File(dossier, nom);
        try {
            File parent = f.getAbsoluteFile().getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            Files.write(f.toPath(), JsonMini.ecrire(items).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Écriture impossible : " + f, e);
        }
    }

    private void upsert(String nom, Map<String, Object> neuf, String cle, String valeurCle) {
        List<Object> tout = lire(nom);
        boolean remplace = false;
        for (int k = 0; k < tout.size(); k++) {
            if (java.util.Objects.equals(str(obj(tout.get(k)), cle), valeurCle)) {
                tout.set(k, neuf);
                remplace = true;
            }
        }
        if (!remplace) {
            tout.add(neuf);
        }
        ecrire(nom, tout);
    }

    // ------------------------------------------------------------------ accesseurs JSON

    @SuppressWarnings("unchecked")
    private static Map<String, Object> obj(Object o) {
        if (!(o instanceof Map)) {
            throw new IllegalStateException("Objet JSON attendu");
        }
        return (Map<String, Object>) o;
    }

    private static String str(Map<String, Object> m, String cle) {
        Object v = m.get(cle);
        return v == null ? null : v.toString();
    }

    private static int entier(Map<String, Object> m, String cle, int defaut) {
        Object v = m.get(cle);
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        if (v instanceof String) {
            return Integer.parseInt(((String) v).trim());
        }
        return defaut;
    }

    /** Accepte un vrai booléen JSON ou le texte "true"/"false" (comme dans l'ancien demandes.json). */
    private static boolean bool(Map<String, Object> m, String cle) {
        Object v = m.get(cle);
        if (v instanceof Boolean) {
            return (Boolean) v;
        }
        return v != null && Boolean.parseBoolean(v.toString().trim());
    }

    private static List<Object> liste(Map<String, Object> m, String cle) {
        Object v = m.get(cle);
        if (v instanceof List) {
            @SuppressWarnings("unchecked")
            List<Object> l = (List<Object>) v;
            return l;
        }
        return new ArrayList<>();
    }

    private static String[] textes(Map<String, Object> m, String cle) {
        List<Object> l = liste(m, cle);
        String[] res = new String[l.size()];
        for (int k = 0; k < res.length; k++) {
            res[k] = String.valueOf(l.get(k));
        }
        return res;
    }

    private static <E extends Enum<E>> E enumVal(Class<E> type, String texte, E defaut) {
        if (texte == null || texte.trim().isEmpty()) {
            return defaut;
        }
        return Enum.valueOf(type, texte.trim());
    }
}
