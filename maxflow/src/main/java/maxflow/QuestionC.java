package maxflow;

import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.graph.implementations.MultiGraph;

/**
 * Partie C : flot maximum du réseau initial, graphe d'écart et coupe minimum.
 * Les méthodes analyser() et flotMaximum() sont réutilisées par QuestionD et QuestionE.
 */
public class QuestionC {
    private static final String STYLE = """
        node { size: 32px; fill-color: lightblue; stroke-mode: plain;
               text-size: 16px; }
        edge { size: 2px; arrow-size: 12px, 6px; text-size: 15px;
               text-background-mode: rounded-box; text-background-color: white; }
        """;

    public static void main(String[] args) throws Exception {
        analyser("data/reseau_initial.dgs");
    }

    // Lit un fichier DGS et calcule le flot maximum de S vers T avec l'algorithme fourni
    static MaxFlow calculer(Graph g) {
        MaxFlow mf = new MaxFlow();
        mf.setCapacityAttribute("cap");
        mf.init(g);
        mf.setSource(g.getNode("S"));
        mf.setSink(g.getNode("T"));
        mf.compute();
        return mf;
    }

    // Renvoie seulement la valeur du flot maximum (sans affichage)
    static double flotMaximum(String fichier) throws Exception {
        Graph g = new SingleGraph(fichier);
        g.read(fichier);
        return calculer(g).getFlow();
    }

    // Calcul complet : flot, graphe d'écart, coupe minimum, clients, et affichage des deux graphes
    static void analyser(String fichier) throws Exception {
        System.setProperty("org.graphstream.ui", "swing");
        Graph g = new SingleGraph("Flot maximum");
        g.read(fichier);
        g.setAttribute("ui.stylesheet", STYLE);
        for (Node n : g) n.setAttribute("ui.label", n.getId());

        // Calcul avec l'algorithme fourni dans le TP.
        MaxFlow mf = calculer(g);
        System.out.println("Fichier : " + fichier);
        System.out.println("Flot maximum : " + mf.getFlow() + " MW");

        // Graphe d'ecart : capacites residuelles strictement positives.
        Graph r = new MultiGraph("Graphe d'ecart");
        r.setAttribute("ui.stylesheet", STYLE);
        for (Node n : g) {
            r.addNode(n.getId()).setAttribute("ui.label", n.getId());
        }
        for (Edge e : g.edges().toList()) {
            double f = mf.getFlow(e);
            double c = mf.getCapacity(e);
            String u = e.getSourceNode().getId();
            String v = e.getTargetNode().getId();
            e.setAttribute("ui.label", (int) f + "/" + (int) c);
            if (f == c && c > 0) e.setAttribute("ui.style", "fill-color: red;"); // arc sature
            System.out.printf("%s -> %s : %.0f/%.0f%n", u, v, f, c);
            if (c - f > 0) {
                Edge a = r.addEdge(e.getId() + "_direct", u, v, true);
                a.setAttribute("cap", c - f);
                a.setAttribute("ui.label", String.valueOf((int) (c - f)));
            }
            if (f > 0) {
                Edge a = r.addEdge(e.getId() + "_inverse", v, u, true);
                a.setAttribute("cap", f);
                a.setAttribute("ui.label", String.valueOf((int) f));
                a.setAttribute("ui.style", "fill-color: #2563eb;");
            }
        }

        // BFS dans le graphe d'ecart pour trouver les sommets accessibles.
        Set<String> X = new LinkedHashSet<>();
        Queue<Node> file = new LinkedList<>();
        X.add("S");
        file.add(r.getNode("S"));
        while (!file.isEmpty()) {
            Node n = file.remove();
            for (Edge e : n.leavingEdges().toList()) {
                Node v = e.getTargetNode();
                if (X.add(v.getId())) file.add(v);
            }
        }
        Set<String> Y = new LinkedHashSet<>();
        for (Node n : g) {
            if (!X.contains(n.getId())) Y.add(n.getId());
            String color = X.contains(n.getId()) ? "#b7e4c7" : "#ffe0b2";
            n.setAttribute("ui.style", "fill-color: " + color + ";");
            r.getNode(n.getId()).setAttribute("ui.style", "fill-color: " + color + ";");
        }
        System.out.println("\nX = " + X);
        System.out.println("Y = " + Y);
        double coupe = 0;
        System.out.println("Arcs de la coupe minimum :");
        for (Edge e : g.edges().toList()) {
            String u = e.getSourceNode().getId();
            String v = e.getTargetNode().getId();
            if (X.contains(u) && Y.contains(v)) {
                coupe += mf.getCapacity(e);
                System.out.printf("%s -> %s : %.0f MW%n", u, v, mf.getCapacity(e));
                e.setAttribute("ui.style", "fill-color: red; size: 4px;");
            }
        }
        System.out.println("Capacite de la coupe : " + coupe + " MW");
        System.out.println("\nConsommation satisfaite :");
        for (Edge e : g.getNode("T").enteringEdges().toList()) {
            System.out.printf("%s : %.0f/%.0f MW%n", e.getSourceNode().getId(),
                              mf.getFlow(e), mf.getCapacity(e));
        }
        g.display();
        r.display();
    }
}
