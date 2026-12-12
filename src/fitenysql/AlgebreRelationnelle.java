package fitenysql;

import java.util.*;

/** Contient les operations de l'algebre relationnelle. */
public class AlgebreRelationnelle {
    private static final EvaluateurCondition evaluateur = new EvaluateurCondition();

    public static Relation selection(Relation relation, String condition) {
        List<Map<String, Object>> resultat = new ArrayList<>();
        for (Map<String, Object> ligne : relation.getLignes()) {
            if (evaluateur.evaluer(condition, relation, ligne)) {
                resultat.add(ligne);
            }
        }
        return new Relation(relation.getNom() + "_sivana", relation.getAttributs(), resultat);
    }

    public static Relation projection(Relation relation, List<String> colonnes) {
        for (String colonne : colonnes) relation.verifierAttribut(colonne);

        List<Map<String, Object>> resultat = new ArrayList<>();
        Set<Map<String, Object>> uniques = new LinkedHashSet<>();

        for (Map<String, Object> ligne : relation.getLignes()) {
            Map<String, Object> nouvelle = new LinkedHashMap<>();
            for (String colonne : colonnes) nouvelle.put(colonne, ligne.get(colonne));
            if (uniques.add(nouvelle)) resultat.add(nouvelle);
        }
        return new Relation(relation.getNom() + "_projection", colonnes, resultat);
    }

    public static Set<Object> domaine(Relation relation, String attribut) {
        relation.verifierAttribut(attribut);
        Set<Object> valeurs = new LinkedHashSet<>();
        for (Map<String, Object> ligne : relation.getLignes()) valeurs.add(ligne.get(attribut));
        return valeurs;
    }

    public static Relation union(Relation a, Relation b) {
        a.verifierCompatibilite(b);
        List<Map<String, Object>> resultat = new ArrayList<>(a.getLignes());
        for (Map<String, Object> ligne : b.getLignes()) {
            if (!resultat.contains(ligne)) resultat.add(ligne);
        }
        return new Relation(a.getNom() + "_union_" + b.getNom(), a.getAttributs(), resultat);
    }

    public static Relation intersection(Relation a, Relation b) {
        a.verifierCompatibilite(b);
        List<Map<String, Object>> resultat = new ArrayList<>();
        for (Map<String, Object> ligne : a.getLignes()) {
            if (b.getLignes().contains(ligne) && !resultat.contains(ligne)) resultat.add(ligne);
        }
        return new Relation(a.getNom() + "_intersection_" + b.getNom(), a.getAttributs(), resultat);
    }

    public static Relation difference(Relation a, Relation b) {
        a.verifierCompatibilite(b);
        List<Map<String, Object>> resultat = new ArrayList<>();
        for (Map<String, Object> ligne : a.getLignes()) {
            if (!b.getLignes().contains(ligne)) resultat.add(ligne);
        }
        return new Relation(a.getNom() + "_difference_" + b.getNom(), a.getAttributs(), resultat);
    }

    public static Relation produit(Relation a, Relation b) {
        List<String> colonnes = new ArrayList<>(a.getAttributs());
        for (String colonne : b.getAttributs()) {
            if (colonnes.contains(colonne)) {
                throw new IllegalArgumentException("Attribut mitovy anarana: " + colonne);
            }
            colonnes.add(colonne);
        }

        List<Map<String, Object>> resultat = new ArrayList<>();
        for (Map<String, Object> ligneA : a.getLignes()) {
            for (Map<String, Object> ligneB : b.getLignes()) {
                Map<String, Object> nouvelle = new LinkedHashMap<>(ligneA);
                nouvelle.putAll(ligneB);
                resultat.add(nouvelle);
            }
        }
        return new Relation(a.getNom() + "_produit_" + b.getNom(), colonnes, resultat);
    }

    public static Relation jointure(Relation a, Relation b, String attributA, String attributB) {
        a.verifierAttribut(attributA);
        b.verifierAttribut(attributB);

        List<String> colonnes = new ArrayList<>(a.getAttributs());
        for (String colonne : b.getAttributs()) {
            if (!colonnes.contains(colonne)) colonnes.add(colonne);
        }

        List<Map<String, Object>> resultat = new ArrayList<>();
        for (Map<String, Object> ligneA : a.getLignes()) {
            for (Map<String, Object> ligneB : b.getLignes()) {
                if (Objects.equals(ligneA.get(attributA), ligneB.get(attributB))) {
                    Map<String, Object> nouvelle = new LinkedHashMap<>(ligneA);
                    for (String colonne : b.getAttributs()) {
                        if (!nouvelle.containsKey(colonne)) nouvelle.put(colonne, ligneB.get(colonne));
                    }
                    resultat.add(nouvelle);
                }
            }
        }
        return new Relation(a.getNom() + "_joint_" + b.getNom(), colonnes, resultat);
    }

    public static Relation division(Relation r, Relation s) {
        List<String> communs = new ArrayList<>();
        for (String colonne : s.getAttributs()) {
            if (r.getAttributs().contains(colonne)) communs.add(colonne);
        }
        if (communs.isEmpty()) {
            throw new IllegalArgumentException("Tsy misy attribut iraisana amin'ny relations.");
        }

        List<String> resultatColonnes = new ArrayList<>();
        for (String colonne : r.getAttributs()) {
            if (!communs.contains(colonne)) resultatColonnes.add(colonne);
        }

        List<Map<String, Object>> resultat = new ArrayList<>();
        Set<Map<String, Object>> candidats = new LinkedHashSet<>();

        for (Map<String, Object> ligne : r.getLignes()) {
            Map<String, Object> candidat = new LinkedHashMap<>();
            for (String colonne : resultatColonnes) candidat.put(colonne, ligne.get(colonne));
            candidats.add(candidat);
        }

        for (Map<String, Object> candidat : candidats) {
            boolean candidatValide = true;

            for (Map<String, Object> besoin : s.getLignes()) {
                boolean associationTrouvee = false;

                for (Map<String, Object> ligne : r.getLignes()) {
                    boolean memeCandidat = true;
                    boolean memeBesoin = true;

                    for (String colonne : resultatColonnes) {
                        if (!Objects.equals(ligne.get(colonne), candidat.get(colonne))) {
                            memeCandidat = false;
                        }
                    }
                    for (String colonne : communs) {
                        if (!Objects.equals(ligne.get(colonne), besoin.get(colonne))) {
                            memeBesoin = false;
                        }
                    }

                    if (memeCandidat && memeBesoin) {
                        associationTrouvee = true;
                        break;
                    }
                }

                if (!associationTrouvee) {
                    candidatValide = false;
                    break;
                }
            }

            if (candidatValide) resultat.add(candidat);
        }

        return new Relation(r.getNom() + "_division_" + s.getNom(), resultatColonnes, resultat);
    }
}
