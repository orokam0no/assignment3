import java.util.*;

class Vertex<V> {
    private V data;
    private Map<Vertex<V>, Double> adjacentVertices = new HashMap<>();

    public Vertex(V data) {
        this.data = data;
    }

    public V getData() {
        return data;
    }

    public Map<Vertex<V>, Double> getAdjacentVertices() {
        return adjacentVertices;
    }

    public void addAdjacentVertex(Vertex<V> destination, double weight) {
        adjacentVertices.put(destination, weight);
    }

    @Override
    public String toString() {
        return data.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Vertex<?>)) return false;
        Vertex<?> vertex = (Vertex<?>) obj;
        return Objects.equals(data, vertex.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }
}

class WeightedGraph<V> {
    private Map<V, Vertex<V>> vertices = new HashMap<>();

    public void addVertex(V data) {
        vertices.putIfAbsent(data, new Vertex<>(data));
    }

    public void addEdge(V source, V destination, double weight) {
        addVertex(source);
        addVertex(destination);

        Vertex<V> sourceVertex = vertices.get(source);
        Vertex<V> destinationVertex = vertices.get(destination);

        sourceVertex.addAdjacentVertex(destinationVertex, weight);
    }

    public Vertex<V> getVertex(V data) {
        return vertices.get(data);
    }

    public Collection<Vertex<V>> getVertices() {
        return vertices.values();
    }
}

abstract class Search<V> {
    protected Vertex<V> source;
    protected Set<Vertex<V>> visited = new HashSet<>();
    protected Map<Vertex<V>, Vertex<V>> edgeTo = new HashMap<>();

    public Search(Vertex<V> source) {
        this.source = source;
    }

    public boolean hasPathTo(Vertex<V> destination) {
        return visited.contains(destination);
    }

    public Iterable<Vertex<V>> pathTo(Vertex<V> destination) {
        if (!hasPathTo(destination)) return null;

        LinkedList<Vertex<V>> path = new LinkedList<>();

        for (Vertex<V> vertex = destination; vertex != null; vertex = edgeTo.get(vertex)) {
            path.addFirst(vertex);

            if (vertex.equals(source)) break;
        }

        return path;
    }
}

class BreadthFirstSearch<V> extends Search<V> {
    public BreadthFirstSearch(Vertex<V> source) {
        super(source);
        bfs(source);
    }

    private void bfs(Vertex<V> start) {
        Queue<Vertex<V>> queue = new LinkedList<>();

        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            Vertex<V> current = queue.poll();

            for (Vertex<V> neighbor : current.getAdjacentVertices().keySet()) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    edgeTo.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
    }
}

class DijkstraSearch<V> extends Search<V> {
    private Map<Vertex<V>, Double> distances = new HashMap<>();

    public DijkstraSearch(Vertex<V> source) {
        super(source);
        dijkstra(source);
    }

    private void dijkstra(Vertex<V> start) {
        PriorityQueue<Vertex<V>> queue = new PriorityQueue<>(
                Comparator.comparingDouble(v -> distances.getOrDefault(v, Double.POSITIVE_INFINITY))
        );

        distances.put(start, 0.0);
        queue.add(start);

        while (!queue.isEmpty()) {
            Vertex<V> current = queue.poll();

            if (visited.contains(current)) continue;
            visited.add(current);

            for (Map.Entry<Vertex<V>, Double> entry : current.getAdjacentVertices().entrySet()) {
                Vertex<V> neighbor = entry.getKey();
                double weight = entry.getValue();

                double newDistance = distances.get(current) + weight;

                if (newDistance < distances.getOrDefault(neighbor, Double.POSITIVE_INFINITY)) {
                    distances.put(neighbor, newDistance);
                    edgeTo.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
    }

    public double getDistanceTo(Vertex<V> destination) {
        return distances.getOrDefault(destination, Double.POSITIVE_INFINITY);
    }
}

public class Main {
    public static void main(String[] args) {
        WeightedGraph<String> graph = new WeightedGraph<>();

        graph.addEdge("A", "B", 4);
        graph.addEdge("A", "C", 2);
        graph.addEdge("B", "C", 5);
        graph.addEdge("B", "D", 10);
        graph.addEdge("C", "E", 3);
        graph.addEdge("E", "D", 4);
        graph.addEdge("D", "F", 11);

        Vertex<String> start = graph.getVertex("A");
        Vertex<String> finish = graph.getVertex("D");

        BreadthFirstSearch<String> bfs = new BreadthFirstSearch<>(start);

        System.out.println("BFS path:");
        printPath(bfs.pathTo(finish));

        DijkstraSearch<String> dijkstra = new DijkstraSearch<>(start);

        System.out.println("Dijkstra path:");
        printPath(dijkstra.pathTo(finish));

        System.out.println("Shortest distance: " + dijkstra.getDistanceTo(finish));
    }

    private static <V> void printPath(Iterable<Vertex<V>> path) {
        if (path == null) {
            System.out.println("No path found");
            return;
        }

        for (Vertex<V> vertex : path) {
            System.out.print(vertex + " ");
        }

        System.out.println();
    }
}