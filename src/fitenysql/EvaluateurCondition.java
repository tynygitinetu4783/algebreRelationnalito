package fitenysql;

import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Evalue les conditions utilisees par izay et sivano. */
public class EvaluateurCondition {

    public boolean evaluer(String expression, Relation relation, Map<String, Object> ligne) {
        String e = expression.trim();

        Matcher logique = Pattern.compile("(?i)^(.+?)\\s+(ary|na)\\s+(.+)$").matcher(e);
        if (logique.matches()) {
            boolean gauche = evaluer(logique.group(1), relation, ligne);
            boolean droite = evaluer(logique.group(3), relation, ligne);
            return logique.group(2).equalsIgnoreCase("ary")
                    ? gauche && droite
                    : gauche || droite;
        }

        Matcher negation = Pattern.compile("(?i)^tsy\\s+(.+)$").matcher(e);
        if (negation.matches()) {
            return !evaluer(negation.group(1), relation, ligne);
        }

        Matcher comparaison = Pattern.compile(
                "^([\\w]+)\\s*(>=|<=|!=|<>|=|>|<)\\s*(.+)$"
        ).matcher(e);

        if (!comparaison.matches()) {
            throw new IllegalArgumentException("Condition tsy fantatra: " + expression);
        }

        String attribut = comparaison.group(1);
        String operateur = comparaison.group(2);
        Object gauche = ligne.get(attribut);
        relation.verifierAttribut(attribut);
        Object droite = parserValeur(comparaison.group(3).trim());

        int resultat;
        if (gauche instanceof Number && droite instanceof Number) {
            resultat = Double.compare(
                    ((Number) gauche).doubleValue(),
                    ((Number) droite).doubleValue()
            );
        } else {
            resultat = String.valueOf(gauche).compareTo(String.valueOf(droite));
        }

        return switch (operateur) {
            case "=" -> Objects.equals(String.valueOf(gauche), String.valueOf(droite));
            case "!=", "<>" -> !Objects.equals(String.valueOf(gauche), String.valueOf(droite));
            case ">" -> resultat > 0;
            case "<" -> resultat < 0;
            case ">=" -> resultat >= 0;
            case "<=" -> resultat <= 0;
            default -> false;
        };
    }

    private Object parserValeur(String texte) {
        if ((texte.startsWith("'") && texte.endsWith("'"))
                || (texte.startsWith("\"") && texte.endsWith("\""))) {
            return texte.substring(1, texte.length() - 1);
        }

        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException ignored) {
        }

        try {
            return Double.parseDouble(texte);
        } catch (NumberFormatException ignored) {
        }

        return texte;
    }
}
