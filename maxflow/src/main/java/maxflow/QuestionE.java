package maxflow;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Partie E : on part de data/reseau_PC1.dgs. Pour chaque ligne de la coupe minimum de la partie D,
 * on crée un fichier DGS où seule cette ligne passe à 5 MW, puis on recalcule le flot maximum.
 * Les fichiers sont écrits dans dgs/. On affiche ensuite le détail pour la ligne J1 -> J3.
 */
public class QuestionE {

    static final String FICHIER_DE_DEPART = "data/reseau_PC1.dgs";
    static final int DEMANDE_TOTALE = 21;

    // Lignes de la coupe minimum trouvée en partie D
    static final String[][] LIGNES = {
        { "J1", "J3" }, { "J2", "C3" }, { "PC1", "C1" }, { "PC1", "J3" },
        { "PC2", "J3" }, { "J4", "C3" }, { "J4", "C4" }
    };

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("dgs"));

        System.out.println("=== Amelioration d'une ligne a 5 MW (avec PC1 = 5 MW) ===");
        System.out.printf("%-10s %10s   %s%n", "Ligne", "Flot max", "Tous les clients servis ?");
        for (String[] ligne : LIGNES) {
            String fichier = "dgs/reseau_E_" + ligne[0] + "_" + ligne[1] + ".dgs";
            ecrireDGS(fichier, ligne[0], ligne[1]);              // 1. fichier DGS modifie
            double flot = QuestionC.flotMaximum(fichier);         // 2. optimisation
            String servis = flot >= DEMANDE_TOTALE ? "Oui"
                          : "Non (il manque " + (int) (DEMANDE_TOTALE - flot) + " MW)";
            System.out.printf("%-10s %7.0f MW   %s%n", ligne[0] + "->" + ligne[1], flot, servis);
        }

        System.out.println("\n=== Detail apres amelioration de J1 -> J3 ===");
        QuestionC.analyser("dgs/reseau_E_J1_J3.dgs");
    }

    // Copie le fichier de départ en remplaçant uniquement la capacité de la ligne (de -> vers) par 5
    static void ecrireDGS(String fichier, String de, String vers) throws Exception {
        List<String> lignes = new ArrayList<>();
        for (String l : Files.readAllLines(Path.of(FICHIER_DE_DEPART))) {
            String[] mots = l.trim().split("\\s+");
            // une ligne d'arc ressemble a : ae e11 J1 > J3 cap:2
            if (mots.length == 6 && mots[0].equals("ae") && mots[2].equals(de) && mots[4].equals(vers)) {
                l = "ae " + mots[1] + " " + de + " > " + vers + " cap:5";
            }
            lignes.add(l);
        }
        Files.write(Path.of(fichier), lignes);
    }
}
