package fitenysql;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Analyse les commandes FitenySQL et appelle les operations correspondantes. */
public class Interpreteur {
    private final GestionRelations gestion;

    public Interpreteur(GestionRelations gestion) {
        this.gestion = gestion;
    }

    public void executer(String commande) {
        String c = commande.trim();

        if (c.equalsIgnoreCase("fanampiana") || c.equalsIgnoreCase("help")) {
            aide();
        } else if (c.equalsIgnoreCase("relations")) {
            gestion.noms().forEach(System.out::println);
        } else if (c.equalsIgnoreCase("ohatra")) {
            exemples();
        } else if (c.startsWith("raisina ")) {
            commandeRaisina(c);
        } else if (c.startsWith("sivano ")) {
            Matcher m = Pattern.compile("(?i)sivano (.+) anaty (\\w+)").matcher(c);
            exiger(m, "sivano condition anaty relation");
            Affichage.afficher(AlgebreRelationnelle.selection(
                    gestion.obtenir(m.group(2)), m.group(1)));
        } else if (c.startsWith("fidio_toetra ")) {
            Matcher m = Pattern.compile("(?i)fidio_toetra (.+) anaty (\\w+)").matcher(c);
            exiger(m, "fidio_toetra attributs anaty relation");
            Affichage.afficher(AlgebreRelationnelle.projection(
                    gestion.obtenir(m.group(2)), liste(m.group(1))));
        } else if (c.startsWith("sehatra ")) {
            Matcher m = Pattern.compile("(?i)sehatra (\\w+) anaty (\\w+)").matcher(c);
            exiger(m, "sehatra attribut anaty relation");
            System.out.println(AlgebreRelationnelle.domaine(
                    gestion.obtenir(m.group(2)), m.group(1)));
        } else if (c.startsWith("toetra anaty ")) {
            String nom = c.substring("toetra anaty ".length()).trim();
            System.out.println(gestion.obtenir(nom).getAttributs());
        } else if (c.startsWith("atambaro ")) {
            commandeBinaire(c, "atambaro", "union");
        } else if (c.startsWith("iraisana ")) {
            commandeBinaire(c, "iraisana", "intersection");
        } else if (c.startsWith("esorina ")) {
            commandeBinaire(c, "esorina", "difference");
        } else if (c.startsWith("ampitomboina ")) {
            commandeBinaire(c, "ampitomboina", "produit");
        } else if (c.startsWith("ampiaraho ")) {
            commandeJointure(c);
        } else if (c.startsWith("zaraina ")) {
            commandeDivision(c);
        } else if (c.startsWith("ovao_anarana ")) {
            commandeRenommage(c);
        } else {
            throw new IllegalArgumentException("Baiko tsy fantatra. Soraty: fanampiana");
        }
    }

    private void commandeRaisina(String c) {
        Matcher m = Pattern.compile("(?i)raisina (.+?) anaty (\\w+)(?: izay (.+))?").matcher(c);
        exiger(m, "raisina * anaty patient [izay condition]");

        String colonnes = m.group(1).trim();
        Relation resultat = gestion.obtenir(m.group(2));

        if (m.group(3) != null && !m.group(3).isBlank()) {
            resultat = AlgebreRelationnelle.selection(resultat, m.group(3));
        }
        if (!colonnes.equals("*")) {
            resultat = AlgebreRelationnelle.projection(resultat, liste(colonnes));
        }
        Affichage.afficher(resultat);
    }

    private void commandeBinaire(String c, String mot, String operation) {
        Matcher m = Pattern.compile("(?i)" + mot + " (\\w+) ary (\\w+)").matcher(c);
        exiger(m, mot + " relation1 ary relation2");

        Relation a = gestion.obtenir(m.group(1));
        Relation b = gestion.obtenir(m.group(2));
        Relation resultat;

        switch (operation) {
            case "union" -> resultat = AlgebreRelationnelle.union(a, b);
            case "intersection" -> resultat = AlgebreRelationnelle.intersection(a, b);
            case "difference" -> resultat = AlgebreRelationnelle.difference(a, b);
            default -> resultat = AlgebreRelationnelle.produit(a, b);
        }
        Affichage.afficher(resultat);
    }

    private void commandeJointure(String c) {
        Matcher m = Pattern.compile(
                "(?i)ampiaraho (\\w+) amin'ny (\\w+) amin'ny (\\w+)=(\\w+)"
        ).matcher(c);
        exiger(m, "ampiaraho relation1 amin'ny relation2 amin'ny attribut1=attribut2");

        Affichage.afficher(AlgebreRelationnelle.jointure(
                gestion.obtenir(m.group(1)),
                gestion.obtenir(m.group(2)),
                m.group(3),
                m.group(4)
        ));
    }

    private void commandeDivision(String c) {
        Matcher m = Pattern.compile("(?i)zaraina (\\w+) amin'ny (\\w+)").matcher(c);
        exiger(m, "zaraina relation1 amin'ny relation2");
        Affichage.afficher(AlgebreRelationnelle.division(
                gestion.obtenir(m.group(1)), gestion.obtenir(m.group(2))));
    }

    private void commandeRenommage(String c) {
        Matcher m = Pattern.compile("(?i)ovao_anarana (\\w+) atao (\\w+)").matcher(c);
        exiger(m, "ovao_anarana relation atao anarana_vaovao");

        Relation copie = gestion.obtenir(m.group(1)).copie(m.group(2));
        gestion.ajouter(copie);
        System.out.println("Relation vaovao: " + m.group(2));
        Affichage.afficher(copie);
    }

    private List<String> liste(String texte) {
        List<String> resultat = new ArrayList<>();
        for (String element : texte.split(",")) resultat.add(element.trim());
        return resultat;
    }

    private void exiger(Matcher matcher, String syntaxe) {
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Ampiasao: " + syntaxe);
        }
    }

    private void aide() {
        System.out.println("""
                BAİKO FitenySQL
                ----------------
                raisina * anaty patient izay age > 18
                sivano age > 18 anaty patient
                fidio_toetra nom,age anaty patient
                toetra anaty patient
                sehatra age anaty patient
                atambaro patient_m ary patient_f
                iraisana patient ary patient_m
                esorina patient ary patient_m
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

    private void exemples() {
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
}
