package fitenysql;

import java.util.Scanner;

/** Gere la boucle de dialogue avec l'utilisateur dans le terminal. */
public class Application {
    private final GestionRelations gestion = new GestionRelations();

    public void demarrer() {
        DonneesDemo.charger(gestion);
        Interpreteur interpreteur = new Interpreteur(gestion);

        System.out.println("======================================");
        System.out.println("          FITENYSQL - JAVA");
        System.out.println("======================================");
        System.out.println("Soraty: fanampiana");
        System.out.println("Mivoaka: mivoaka");
        System.out.println();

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
                interpreteur.executer(commande);
            } catch (IllegalArgumentException e) {
                System.out.println("Hadisoana: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Hadisoana tsy nampoizina: " + e.getMessage());
            }
        }
    }
}
