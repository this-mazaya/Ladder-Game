import java.awt.*;
import java.util.*;

public class GraphNode {
    private int id;
    private Point position;
    private ArrayList<Edge> edges;

    private Integer pointValue;   

    public GraphNode(int id, Point position) {
        this.id = id;
        this.position = position;
        this.edges = new ArrayList<>();
        this.pointValue = null;
    }

    public int getId() { return id; }
    public Point getPosition() { return new Point(position); }
    public ArrayList<Edge> getEdges() { return edges; }
    public void addEdge(Edge edge) { edges.add(edge); }

    public boolean hasPoint() {
        return pointValue != null;
    }

    public int getPointValue() {
        return pointValue != null ? pointValue : 0;
    }

    public void setPointValue(int value) {
        this.pointValue = value;
    }

    public void clearPoint() {
        this.pointValue = null;
    }

    // Edge class (TIDAK DIUBAH)
    public static class Edge {
        private GraphNode target;
        private boolean isShortcut;

        public Edge(GraphNode target, boolean isShortcut) {
            this.target = target;
            this.isShortcut = isShortcut;
        }

        public GraphNode getTarget() { return target; }
        public boolean isShortcut() { return isShortcut; }
    }

    public void clearEdges() {
        edges.clear(); // Hapus semua edge, termasuk shortcut
    }

    
}
