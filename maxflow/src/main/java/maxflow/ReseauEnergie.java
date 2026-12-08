package maxflow;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;

public class ReseauEnergie {
    public static void main(String[] args) throws Exception {
        System.setProperty("org.graphstream.ui", "swing");

        Graph g = new SingleGraph("Reseau SCOWI");
        g.read("data/reseau_initial.dgs");

        for (Node n : g) {
            n.setAttribute("ui.label", n.getId());
        }
        for (Edge e : g.edges().toList()) {
            e.setAttribute("ui.label", String.valueOf((int) e.getNumber("cap")));
        }

        g.setAttribute("ui.stylesheet", """
            node {
                size: 32px;
                fill-color: lightblue;
                stroke-mode: plain;
                text-size: 16px;
            }
            edge {
                size: 2px;
                arrow-size: 12px, 6px;
                text-size: 15px;
                text-background-mode: rounded-box;
                text-background-color: white;
            }
            """);

        g.getNode("S").setAttribute("ui.style", "fill-color: #b7e4c7;");
        g.getNode("T").setAttribute("ui.style", "fill-color: #b7e4c7;");

        System.out.println("Nombre de sommets : " + g.getNodeCount());
        System.out.println("Nombre d'arcs : " + g.getEdgeCount());
        g.display();
    }
}
