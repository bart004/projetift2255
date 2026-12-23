package Services;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Petit lecteur/écrivain JSON sans dépendance externe.
 * Types produits : Map (LinkedHashMap), List (ArrayList), String, Long, Double, Boolean, null.
 */
public final class JsonMini {
    private final String s;
    private int i = 0;

    private JsonMini(String s) {
        this.s = s;
    }

    public static Object parse(String texte) {
        JsonMini p = new JsonMini(texte);
        p.espaces();
        Object v = p.valeur();
        p.espaces();
        if (p.i != p.s.length()) {
            throw p.erreur("contenu inattendu après la valeur");
        }
        return v;
    }

    private IllegalArgumentException erreur(String msg) {
        return new IllegalArgumentException("JSON invalide (position " + i + ") : " + msg);
    }

    private void espaces() {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
            i++;
        }
    }

    private Object valeur() {
        if (i >= s.length()) {
            throw erreur("fin inattendue");
        }
        char c = s.charAt(i);
        if (c == '{') {
            return objet();
        }
        if (c == '[') {
            return tableau();
        }
        if (c == '"') {
            return chaine();
        }
        if (s.startsWith("true", i)) {
            i += 4;
            return Boolean.TRUE;
        }
        if (s.startsWith("false", i)) {
            i += 5;
            return Boolean.FALSE;
        }
        if (s.startsWith("null", i)) {
            i += 4;
            return null;
        }
        return nombre();
    }

    private Map<String, Object> objet() {
        Map<String, Object> m = new LinkedHashMap<>();
        i++; // {
        espaces();
        if (i < s.length() && s.charAt(i) == '}') {
            i++;
            return m;
        }
        while (true) {
            espaces();
            if (i >= s.length() || s.charAt(i) != '"') {
                throw erreur("clé attendue");
            }
            String cle = chaine();
            espaces();
            if (i >= s.length() || s.charAt(i) != ':') {
                throw erreur("':' attendu");
            }
            i++;
            espaces();
            m.put(cle, valeur());
            espaces();
            if (i >= s.length()) {
                throw erreur("fin inattendue dans un objet");
            }
            char c = s.charAt(i++);
            if (c == '}') {
                return m;
            }
            if (c != ',') {
                throw erreur("',' ou '}' attendu");
            }
        }
    }

    private List<Object> tableau() {
        List<Object> l = new ArrayList<>();
        i++; // [
        espaces();
        if (i < s.length() && s.charAt(i) == ']') {
            i++;
            return l;
        }
        while (true) {
            espaces();
            l.add(valeur());
            espaces();
            if (i >= s.length()) {
                throw erreur("fin inattendue dans un tableau");
            }
            char c = s.charAt(i++);
            if (c == ']') {
                return l;
            }
            if (c != ',') {
                throw erreur("',' ou ']' attendu");
            }
        }
    }

    private String chaine() {
        StringBuilder sb = new StringBuilder();
        i++; // "
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                if (i >= s.length()) {
                    break;
                }
                char e = s.charAt(i++);
                switch (e) {
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'u':
                        if (i + 4 > s.length()) {
                            throw erreur("séquence \\u incomplète");
                        }
                        sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                        break;
                    default: sb.append(e);
                }
            } else {
                sb.append(c);
            }
        }
        throw erreur("chaîne non terminée");
    }

    private Object nombre() {
        int debut = i;
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
            i++;
        }
        String t = s.substring(debut, i);
        if (t.isEmpty()) {
            throw erreur("valeur inattendue");
        }
        try {
            if (t.contains(".") || t.contains("e") || t.contains("E")) {
                return Double.valueOf(t);
            }
            return Long.valueOf(t);
        } catch (NumberFormatException e) {
            throw erreur("nombre invalide : " + t);
        }
    }

    // ---------------- écriture ----------------

    public static String ecrire(Object o) {
        StringBuilder sb = new StringBuilder();
        ecrire(o, sb, 0);
        return sb.toString();
    }

    private static void indent(StringBuilder sb, int n) {
        for (int k = 0; k < n; k++) {
            sb.append("  ");
        }
    }

    private static void ecrire(Object o, StringBuilder sb, int niveau) {
        if (o == null) {
            sb.append("null");
        } else if (o instanceof String) {
            ecrireChaine((String) o, sb);
        } else if (o instanceof Boolean || o instanceof Number) {
            sb.append(o.toString());
        } else if (o instanceof Map) {
            Map<?, ?> m = (Map<?, ?>) o;
            if (m.isEmpty()) {
                sb.append("{}");
                return;
            }
            sb.append("{\n");
            int n = 0;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                indent(sb, niveau + 1);
                ecrireChaine(String.valueOf(e.getKey()), sb);
                sb.append(" : ");
                ecrire(e.getValue(), sb, niveau + 1);
                sb.append(++n < m.size() ? ",\n" : "\n");
            }
            indent(sb, niveau);
            sb.append("}");
        } else if (o instanceof List) {
            List<?> l = (List<?>) o;
            if (l.isEmpty()) {
                sb.append("[]");
                return;
            }
            sb.append("[\n");
            for (int k = 0; k < l.size(); k++) {
                indent(sb, niveau + 1);
                ecrire(l.get(k), sb, niveau + 1);
                sb.append(k < l.size() - 1 ? ",\n" : "\n");
            }
            indent(sb, niveau);
            sb.append("]");
        } else {
            ecrireChaine(o.toString(), sb);
        }
    }

    private static void ecrireChaine(String t, StringBuilder sb) {
        sb.append('"');
        for (int k = 0; k < t.length(); k++) {
            char c = t.charAt(k);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }
}
