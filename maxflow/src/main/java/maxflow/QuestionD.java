package maxflow;

/**
 * Partie D : appel à un producteur auxiliaire.
 * 1. Compare le flot maximum des 4 configurations (aucun, PC1, PC2, PC1 et PC2).
 * 2. Affiche le détail (flot, graphe d'écart, coupe minimum) du réseau avec PC1.
 */
public class QuestionD {

    public static void main(String[] args) throws Exception {
        String[][] configurations = {
            { "Initial (PC1 = 0, PC2 = 0)", "data/reseau_initial.dgs" },
            { "PC1 seul (PC1 = 5)",         "data/reseau_PC1.dgs" },
            { "PC2 seul (PC2 = 5)",         "data/reseau_PC2.dgs" },
            { "PC1 et PC2 (5 et 5)",        "data/reseau_PC1_PC2.dgs" }
        };

        System.out.println("Comparaison des producteurs auxiliaires");
        for (String[] config : configurations) {
            System.out.printf("%-28s : %.0f MW%n", config[0], QuestionC.flotMaximum(config[1]));
        }

        System.out.println("\nDetail du reseau avec PC1");
        QuestionC.analyser("data/reseau_PC1.dgs");
    }
}
