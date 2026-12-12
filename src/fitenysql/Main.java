package fitenysql;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * FitenySQL - mini interpreteur d'algebre relationnelle en Java.
 * Java 17+, sans base de donnees.
 */
public class Main {
    private static final Map<String, Relation> relations = new LinkedHashMap<>();

    public static void main(String[] args) {
        chargerDonnees();
        afficherBanniere();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("fitenysql> ");
            if (!scanner.hasNextLine()) break;
            String commande = scanner.nextLine().trim();

            if (commande.isEmpty()) continue;
            if (commande.equalsIgnoreCase("mivoaka") || commande.equalsIgnoreCase("exit")) {
                System.out.println("Veloma!");
                break;
            }

            try {
                executer(commande);
            } catch (Exception e) {
                System.out.println("Hadisoana: " + e.getMessage());
            }
        }
    }

    private static void afficherBanniere() {
        System.out.println("======================================");
        System.out.println("          FITENYSQL - JAVA");
        System.out.println("======================================");
        System.out.println("Soraty: fanampiana");
        System.out.println("Mivoaka: mivoaka");
        System.out.println();
    }

    private static void chargerDonnees() {
        Relation patient = new Relation("patient",
                List.of("id", "nom", "age", "genre"),
                List.of(
                        row("id", 1, "nom", "Ali", "age", 22, "genre", "M"),
                        row("id", 2, "nom", "Sara", "age", 17, "genre", "F"),
                        row("id", 3, "nom", "Jean", "age", 30, "genre", "M"),
                        row("id", 4, "nom", "Mira", "age", 25, "genre", "F")
                ));
        Relation cours = new Relation("cours",
                List.of("cours"),
                List.of(row("cours", "SQL"), row("cours", "Java")));
        Relation inscription = new Relation("inscription",
                List.of("id_patient", "cours"),
                List.of(
                        row("id_patient", 1, "cours", "SQL"),
                        row("id_patient", 1, "cours", "Java"),
                        row("id_patient", 2, "cours", "SQL"),
                        row("id_patient", 2, "cours", "Java"),
                        row("id_patient", 3, "cours", "SQL")
                ));
        relations.put(patient.nom, patient);
        relations.put(cours.nom, cours);
        relations.put(inscription.nom, inscription);

        // Deux relations compatibles pour tester union, intersection et difference.
        relations.put("patient_m", patient.selection("genre = 'M'").copie("patient_m"));
        relations.put("patient_f", patient.selection("genre = 'F'").copie("patient_f"));
    }

    private static Map<String, Object> row(Object... values) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i += 2) {
            result.put((String) values[i], values[i + 1]);
        }
        return result;
    }

    private static void executer(String c) {
        if (c.equalsIgnoreCase("fanampiana") || c.equalsIgnoreCase("help")) {
            aide(); return;
        }
        if (c.equalsIgnoreCase("relations")) {
            relations.keySet().forEach(System.out::println); return;
        }
        if (c.equalsIgnoreCase("ohatra")) {
            exemples(); return;
        }
        if (c.startsWith("raisina ")) {
            commandeRaisina(c); return;
        }
        if (c.startsWith("sivano ")) {
            Matcher m = Pattern.compile("(?i)sivano (.+) anaty (\\w+)").matcher(c);
            if (!m.matches()) throw new IllegalArgumentException("Ampiasao: sivano condition anaty relation");
            afficher(get(m.group(2)).selection(m.group(1))); return;
        }
        if (c.startsWith("fidio_toetra ")) {
            Matcher m = Pattern.compile("(?i)fidio_toetra (.+) anaty (\\w+)").matcher(c);
            if (!m.matches()) throw new IllegalArgumentException("Ampiasao: fidio_toetra attributs anaty relation");
            afficher(get(m.group(2)).projection(liste(m.group(1)))); return;
        }
        if (c.startsWith("sehatra ")) {
            Matcher m = Pattern.compile("(?i)sehatra (\\w+) anaty (\\w+)").matcher(c);
            if (!m.matches()) throw new IllegalArgumentException("Ampiasao: sehatra attribut anaty relation");
            System.out.println(get(m.group(2)).domaine(m.group(1))); return;
        }
        if (c.startsWith("toetra anaty ")) {
            String nom = c.substring("toetra anaty ".length()).trim();
            System.out.println(get(nom).attributs); return;
        }
        if (c.startsWith("atambaro ")) { binaire(c, "atambaro", "union"); return; }
        if (c.startsWith("iraisana ")) { binaire(c, "iraisana", "intersection"); return; }
        if (c.startsWith("esorina ")) { binaire(c, "esorina", "difference"); return; }
        if (c.startsWith("ampitomboina ")) { binaire(c, "ampitomboina", "produit"); return; }
        if (c.startsWith("ampiaraho ")) { commandeJointure(c); return; }
        if (c.startsWith("zaraina ")) { commandeDivision(c); return; }
        if (c.startsWith("ovao_anarana ")) { commandeRenommage(c); return; }
        throw new IllegalArgumentException("Baiko tsy fantatra. Soraty: fanampiana");
    }

    private static void commandeRaisina(String c) {
        Matcher m = Pattern.compile("(?i)raisina (.+?) anaty (\\w+)(?: izay (.+))?").matcher(c);
        if (!m.matches()) throw new IllegalArgumentException("Ampiasao: raisina * anaty patient [izay condition]");
        String colonnes = m.group(1).trim();
        Relation r = get(m.group(2));
        if (m.group(3) != null && !m.group(3).isBlank()) r = r.selection(m.group(3));
        if (!colonnes.equals("*")) r = r.projection(liste(colonnes));
        afficher(r);
    }

    private static void binaire(String c, String mot, String operation) {
        Matcher m = Pattern.compile("(?i)" + mot + " (\\w+) ary (\\w+)").matcher(c);
        if (!m.matches()) throw new IllegalArgumentException("Ampiasao: " + mot + " relation1 ary relation2");
        Relation a = get(m.group(1)), b = get(m.group(2));
        Relation resultat = switch (operation) {
            case "union" -> a.union(b);
            case "intersection" -> a.intersection(b);
            case "difference" -> a.difference(b);
            default -> a.produit(b);
        };
        afficher(resultat);
    }

    private static void commandeJointure(String c) {
        Matcher m = Pattern.compile("(?i)ampiaraho (\\w+) amin'ny (\\w+) amin'ny (\\w+)=(\\w+)").matcher(c);
        if (!m.matches()) throw new IllegalArgumentException("Ampiasao: ampiaraho relation1 amin'ny relation2 amin'ny attribut1=attribut2");
        afficher(get(m.group(1)).jointure(get(m.group(2)), m.group(3), m.group(4)));
    }

    private static void commandeDivision(String c) {
        Matcher m = Pattern.compile("(?i)zaraina (\\w+) amin'ny (\\w+)").matcher(c);
        if (!m.matches()) throw new IllegalArgumentException("Ampiasao: zaraina relation1 amin'ny relation2");
        afficher(get(m.group(1)).division(get(m.group(2))));
    }

    private static void commandeRenommage(String c) {
        Matcher m = Pattern.compile("(?i)ovao_anarana (\\w+) atao (\\w+)").matcher(c);
        if (!m.matches()) throw new IllegalArgumentException("Ampiasao: ovao_anarana relation atao anarana_vaovao");
        Relation r = get(m.group(1)).copie(m.group(2));
        relations.put(m.group(2), r);
        System.out.println("Relation vaovao: " + m.group(2));
        afficher(r);
    }

    private static Relation get(String nom) {
        Relation r = relations.get(nom);
        if (r == null) throw new IllegalArgumentException("Tsy misy relation antsoina hoe: " + nom);
        return r;
    }

    private static List<String> liste(String texte) {
        List<String> l = new ArrayList<>();
        for (String s : texte.split(",")) l.add(s.trim());
        return l;
    }

    private static void afficher(Relation r) {
        System.out.println("\nRelation: " + r.nom);
        System.out.println("Attributs: " + r.attributs);
        if (r.lignes.isEmpty()) {
            System.out.println("(tsy misy valiny)");
            return;
        }
        System.out.println(String.join(" | ", r.attributs));
        for (Map<String, Object> ligne : r.lignes) {
            List<String> valeurs = new ArrayList<>();
            for (String a : r.attributs) valeurs.add(String.valueOf(ligne.get(a)));
            System.out.println(String.join(" | ", valeurs));
        }
        System.out.println("(" + r.lignes.size() + " ligne(s))\n");
    }

    private static void aide() {
        System.out.println("""
                BAİKO FitenySQL
                ----------------
                raisina * anaty patient izay age > 18
                sivano age > 18 anaty patient
                fidio_toetra nom,age anaty patient
                toetra anaty patient
                sehatra age anaty patient

                atambaro patient ary patient
                iraisana relation1 ary relation2
                esorina relation1 ary relation2
                ampitomboina patient ary cours
                ampiaraho inscription amin'ny patient amin'ny id_patient=id
                zaraina inscription amin'ny cours
                ovao_anarana patient atao marary

                relations  : lisitry ny relations
                ohatra     : ohatra baiko
                fanampiana : fanampiana
                mivoaka    : miala
                """);
    }

    private static void exemples() {
        System.out.println("""
                raisina * anaty patient
                raisina nom anaty patient izay age > 18
                sivano age >= 18 anaty patient
                fidio_toetra nom,genre anaty patient
                sehatra genre anaty patient
                toetra anaty patient
                zaraina inscription amin'ny cours
                """);
    }

    static class Relation {
        final String nom;
        final List<String> attributs;
        final List<Map<String, Object>> lignes;

        Relation(String nom, List<String> attributs, List<Map<String, Object>> lignes) {
            this.nom = nom;
            this.attributs = new ArrayList<>(attributs);
            this.lignes = new ArrayList<>();
            for (Map<String, Object> l : lignes) this.lignes.add(new LinkedHashMap<>(l));
        }

        Relation selection(String condition) {
            List<Map<String, Object>> result = new ArrayList<>();
            for (Map<String, Object> ligne : lignes) if (tester(condition, ligne)) result.add(ligne);
            return new Relation(nom + "_sivana", attributs, result);
        }

        Relation projection(List<String> colonnes) {
            for (String c : colonnes) verifierAttribut(c);
            List<Map<String, Object>> result = new ArrayList<>();
            Set<String> vus = new LinkedHashSet<>();
            for (Map<String, Object> ligne : lignes) {
                Map<String, Object> nouvelle = new LinkedHashMap<>();
                for (String c : colonnes) nouvelle.put(c, ligne.get(c));
                String cle = nouvelle.toString();
                if (vus.add(cle)) result.add(nouvelle);
            }
            return new Relation(nom + "_projection", colonnes, result);
        }

        Set<Object> domaine(String attribut) {
            verifierAttribut(attribut);
            Set<Object> valeurs = new LinkedHashSet<>();
            for (Map<String, Object> l : lignes) valeurs.add(l.get(attribut));
            return valeurs;
        }

        Relation union(Relation b) {
            verifierCompatibilite(b);
            List<Map<String, Object>> r = new ArrayList<>(lignes);
            for (Map<String, Object> l : b.lignes) if (!r.contains(l)) r.add(l);
            return new Relation(nom + "_union_" + b.nom, attributs, r);
        }

        Relation intersection(Relation b) {
            verifierCompatibilite(b);
            List<Map<String, Object>> r = new ArrayList<>();
            for (Map<String, Object> l : lignes) if (b.lignes.contains(l) && !r.contains(l)) r.add(l);
            return new Relation(nom + "_intersection_" + b.nom, attributs, r);
        }

        Relation difference(Relation b) {
            verifierCompatibilite(b);
            List<Map<String, Object>> r = new ArrayList<>();
            for (Map<String, Object> l : lignes) if (!b.lignes.contains(l)) r.add(l);
            return new Relation(nom + "_difference_" + b.nom, attributs, r);
        }

        Relation produit(Relation b) {
            List<String> cols = new ArrayList<>(attributs);
            for (String c : b.attributs) {
                if (cols.contains(c)) throw new IllegalArgumentException("Anarana attribut miverina: " + c + ". Ovay anarana aloha.");
                cols.add(c);
            }
            List<Map<String, Object>> r = new ArrayList<>();
            for (Map<String, Object> a : lignes) for (Map<String, Object> bb : b.lignes) {
                Map<String, Object> n = new LinkedHashMap<>(a); n.putAll(bb); r.add(n);
            }
            return new Relation(nom + "_produit_" + b.nom, cols, r);
        }

        Relation jointure(Relation b, String a1, String a2) {
            verifierAttribut(a1); b.verifierAttribut(a2);
            List<String> cols = new ArrayList<>(attributs);
            for (String c : b.attributs) if (!cols.contains(c)) cols.add(c);
            List<Map<String, Object>> r = new ArrayList<>();
            for (Map<String, Object> x : lignes) for (Map<String, Object> y : b.lignes) {
                if (Objects.equals(x.get(a1), y.get(a2))) {
                    Map<String, Object> n = new LinkedHashMap<>(x);
                    for (String c : b.attributs) if (!n.containsKey(c)) n.put(c, y.get(c));
                    r.add(n);
                }
            }
            return new Relation(nom + "_joint_" + b.nom, cols, r);
        }

        // R(X,Y) / S(Y): retourne les valeurs de X associees a chaque ligne de S.
        Relation division(Relation s) {
            List<String> communs = new ArrayList<>();
            for (String c : s.attributs) if (attributs.contains(c)) communs.add(c);
            if (communs.isEmpty()) throw new IllegalArgumentException("Tsy misy attribut iraisana amin'ny relations.");
            List<String> resultatCols = new ArrayList<>();
            for (String c : attributs) if (!communs.contains(c)) resultatCols.add(c);
            List<Map<String, Object>> resultat = new ArrayList<>();
            Set<String> candidats = new LinkedHashSet<>();
            for (Map<String, Object> ligne : lignes) {
                Map<String, Object> x = new LinkedHashMap<>();
                for (String c : resultatCols) x.put(c, ligne.get(c));
                candidats.add(x.toString());
            }
            for (String cle : candidats) {
                Map<String, Object> candidat = null;
                for (Map<String, Object> ligne : lignes) {
                    Map<String, Object> x = new LinkedHashMap<>();
                    for (String c : resultatCols) x.put(c, ligne.get(c));
                    if (x.toString().equals(cle)) { candidat = x; break; }
                }
                boolean ok = true;
                for (Map<String, Object> besoin : s.lignes) {
                    boolean trouve = false;
                    for (Map<String, Object> ligne : lignes) {
                        boolean memeX = true, memeY = true;
                        for (String c : resultatCols) if (!Objects.equals(ligne.get(c), candidat.get(c))) memeX = false;
                        for (String c : communs) if (!Objects.equals(ligne.get(c), besoin.get(c))) memeY = false;
                        if (memeX && memeY) { trouve = true; break; }
                    }
                    if (!trouve) { ok = false; break; }
                }
                if (ok && !resultat.contains(candidat)) resultat.add(candidat);
            }
            return new Relation(nom + "_division_" + s.nom, resultatCols, resultat);
        }

        Relation copie(String nouveauNom) { return new Relation(nouveauNom, attributs, lignes); }

        void verifierAttribut(String a) {
            if (!attributs.contains(a)) throw new IllegalArgumentException("Tsy misy attribut: " + a + " ao amin'ny " + nom);
        }

        void verifierCompatibilite(Relation b) {
            if (!attributs.equals(b.attributs))
                throw new IllegalArgumentException("Union/intersection/difference: tsy maintsy mitovy ny attributs sy ny filaharany.");
        }

        private boolean tester(String expression, Map<String, Object> ligne) {
            String e = expression.trim();
            Matcher logique = Pattern.compile("(?i)^(.+?)\\s+(ary|na)\\s+(.+)$").matcher(e);
            if (logique.matches()) {
                boolean gauche = tester(logique.group(1), ligne);
                boolean droite = tester(logique.group(3), ligne);
                return logique.group(2).equalsIgnoreCase("ary") ? gauche && droite : gauche || droite;
            }
            Matcher not = Pattern.compile("(?i)^tsy\\s+(.+)$").matcher(e);
            if (not.matches()) return !tester(not.group(1), ligne);

            Matcher m = Pattern.compile("^([\\w]+)\\s*(>=|<=|!=|<>|=|>|<)\\s*(.+)$").matcher(e);
            if (!m.matches()) throw new IllegalArgumentException("Condition tsy fantatra: " + expression);
            String attribut = m.group(1), operateur = m.group(2), brut = m.group(3).trim();
            verifierAttribut(attribut);
            Object gauche = ligne.get(attribut);
            Object droite = parserValeur(brut);
            int comparaison;
            if (gauche instanceof Number && droite instanceof Number) {
                comparaison = Double.compare(((Number) gauche).doubleValue(), ((Number) droite).doubleValue());
            } else {
                comparaison = String.valueOf(gauche).compareTo(String.valueOf(droite));
            }
            return switch (operateur) {
                case "=" -> Objects.equals(String.valueOf(gauche), String.valueOf(droite));
                case "!=", "<>" -> !Objects.equals(String.valueOf(gauche), String.valueOf(droite));
                case ">" -> comparaison > 0;
                case "<" -> comparaison < 0;
                case ">=" -> comparaison >= 0;
                case "<=" -> comparaison <= 0;
                default -> false;
            };
        }

        private Object parserValeur(String s) {
            if ((s.startsWith("'") && s.endsWith("'")) || (s.startsWith("\"") && s.endsWith("\"")))
                return s.substring(1, s.length() - 1);
            try { return Integer.parseInt(s); } catch (NumberFormatException ignored) {}
            try { return Double.parseDouble(s); } catch (NumberFormatException ignored) {}
            return s;
        }
    }
}
