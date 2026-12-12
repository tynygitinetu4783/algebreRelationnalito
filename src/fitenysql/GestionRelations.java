package fitenysql;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Conserve les relations disponibles pendant l'execution. */
public class GestionRelations {
    private final Map<String, Relation> relations = new LinkedHashMap<>();

    public void ajouter(Relation relation) {
        relations.put(relation.getNom(), relation);
    }

    public Relation obtenir(String nom) {
        Relation relation = relations.get(nom);
        if (relation == null) {
            throw new IllegalArgumentException("Tsy misy relation antsoina hoe: " + nom);
        }
        return relation;
    }

    public Set<String> noms() {
        return relations.keySet();
    }
}
