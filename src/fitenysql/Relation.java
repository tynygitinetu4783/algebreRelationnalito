package fitenysql;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Represente une relation: un nom, des attributs et des lignes. */
public class Relation {
    private final String nom;
    private final List<String> attributs;
    private final List<Map<String, Object>> lignes;

    public Relation(String nom, List<String> attributs, List<Map<String, Object>> lignes) {
        this.nom = nom;
        this.attributs = new ArrayList<>(attributs);
        this.lignes = new ArrayList<>();

        for (Map<String, Object> ligne : lignes) {
            this.lignes.add(new LinkedHashMap<>(ligne));
        }
    }

    public String getNom() {
        return nom;
    }

    public List<String> getAttributs() {
        return new ArrayList<>(attributs);
    }

    public List<Map<String, Object>> getLignes() {
        return new ArrayList<>(lignes);
    }

    public void verifierAttribut(String attribut) {
        if (!attributs.contains(attribut)) {
            throw new IllegalArgumentException(
                    "Tsy misy attribut: " + attribut + " ao amin'ny " + nom
            );
        }
    }

    public void verifierCompatibilite(Relation autre) {
        if (!attributs.equals(autre.attributs)) {
            throw new IllegalArgumentException(
                    "Tsy maintsy mitovy ny attributs sy ny filaharany."
            );
        }
    }

    public Relation copie(String nouveauNom) {
        return new Relation(nouveauNom, attributs, lignes);
    }
}
