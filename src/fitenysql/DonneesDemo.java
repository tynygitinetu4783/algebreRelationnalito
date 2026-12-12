package fitenysql;

import java.util.*;

/** Cree les relations de demonstration au lancement. */
public class DonneesDemo {

    public static void charger(GestionRelations gestion) {
        Relation patient = new Relation(
                "patient",
                List.of("id", "nom", "age", "genre"),
                List.of(
                        ligne("id", 1, "nom", "Ali", "age", 22, "genre", "M"),
                        ligne("id", 2, "nom", "Sara", "age", 17, "genre", "F"),
                        ligne("id", 3, "nom", "Jean", "age", 30, "genre", "M"),
                        ligne("id", 4, "nom", "Mira", "age", 25, "genre", "F")
                )
        );

        Relation cours = new Relation(
                "cours",
                List.of("cours"),
                List.of(ligne("cours", "SQL"), ligne("cours", "Java"))
        );

        Relation inscription = new Relation(
                "inscription",
                List.of("id_patient", "cours"),
                List.of(
                        ligne("id_patient", 1, "cours", "SQL"),
                        ligne("id_patient", 1, "cours", "Java"),
                        ligne("id_patient", 2, "cours", "SQL"),
                        ligne("id_patient", 2, "cours", "Java"),
                        ligne("id_patient", 3, "cours", "SQL")
                )
        );

        gestion.ajouter(patient);
        gestion.ajouter(cours);
        gestion.ajouter(inscription);
        gestion.ajouter(AlgebreRelationnelle.selection(patient, "genre = 'M'").copie("patient_m"));
        gestion.ajouter(AlgebreRelationnelle.selection(patient, "genre = 'F'").copie("patient_f"));
    }

    private static Map<String, Object> ligne(Object... valeurs) {
        Map<String, Object> resultat = new LinkedHashMap<>();
        for (int i = 0; i < valeurs.length; i += 2) {
            resultat.put((String) valeurs[i], valeurs[i + 1]);
        }
        return resultat;
    }
}
