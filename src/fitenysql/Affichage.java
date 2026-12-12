package fitenysql;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Affiche une relation sous forme de tableau dans le terminal. */
public class Affichage {
    public static void afficher(Relation relation) {
        System.out.println("\nRelation: " + relation.getNom());
        System.out.println("Attributs: " + relation.getAttributs());

        if (relation.getLignes().isEmpty()) {
            System.out.println("(tsy misy valiny)");
            return;
        }

        System.out.println(String.join(" | ", relation.getAttributs()));
        for (Map<String, Object> ligne : relation.getLignes()) {
            List<String> valeurs = new ArrayList<>();
            for (String attribut : relation.getAttributs()) {
                valeurs.add(String.valueOf(ligne.get(attribut)));
            }
            System.out.println(String.join(" | ", valeurs));
        }
        System.out.println("(" + relation.getLignes().size() + " ligne(s))\n");
    }
}
