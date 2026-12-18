/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.*;

/** Mutable weighted directed graph represented by an edge list. */
public class ConcreteEdgesGraph implements Graph<String> {
    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // AF: vertices are the graph's labels; each Edge is a directed weighted arc.
    // RI: no null labels or edges; endpoints belong to vertices;
    //     each ordered endpoint pair occurs at most once, with positive weight.
    // Safety: fields are private; labels and edges are immutable; returned
    //         sets and maps are defensive snapshots.

    /** Creates an empty graph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /** Checks the representation invariant. */
    private void checkRep() {
        assert vertices != null && edges != null;
        assert !vertices.contains(null);
        Map<String, Set<String>> seen = new HashMap<>();
        for (Edge edge : edges) {
            assert edge != null;
            assert vertices.contains(edge.getSource());
            assert vertices.contains(edge.getTarget());
            assert edge.getWeight() > 0;
            assert seen.computeIfAbsent(edge.getSource(), k -> new HashSet<>())
                    .add(edge.getTarget());
        }
    }

    @Override public boolean add(String vertex) {
        Objects.requireNonNull(vertex);
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override public int set(String source, String target, int weight) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(target);
        if (weight < 0) throw new IllegalArgumentException("Negative weight");

        int previous = 0;
        for (Iterator<Edge> it = edges.iterator(); it.hasNext();) {
            Edge edge = it.next();
            if (edge.getSource().equals(source) && edge.getTarget().equals(target)) {
                previous = edge.getWeight();
                it.remove();
                break;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }

    @Override public boolean remove(String vertex) {
        boolean removed = vertices.remove(vertex);
        if (removed) {
            edges.removeIf(e -> e.getSource().equals(vertex)
                    || e.getTarget().equals(vertex));
        }
        checkRep();
        return removed;
    }

    @Override public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getTarget().equals(target))
                result.put(edge.getSource(), edge.getWeight());
        }
        return result;
    }

    @Override public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getSource().equals(source))
                result.put(edge.getTarget(), edge.getWeight());
        }
        return result;
    }

    /** Returns all vertex labels and edges as "source -> target (weight)". */
    @Override public String toString() {
        return "Vertices: " + vertices + "; Edges: " + edges;
    }
}

/** Immutable directed edge with two labels and a nonnegative weight. */
class Edge {
    private final String source;
    private final String target;
    private final int weight;

    // AF: the ordered arc source -> target has the specified weight.
    // RI: endpoints are non-null and weight is nonnegative.
    // Safety: private final fields contain only immutable values.

    /** Creates an edge; rejects null endpoints and negative weights. */
    Edge(String source, String target, int weight) {
        if (source == null || target == null || weight < 0)
            throw new IllegalArgumentException("Invalid edge");
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    /** Checks the representation invariant. */
    private void checkRep() {
        assert source != null && target != null && weight >= 0;
    }

    /** Returns the source label. */
    String getSource() { return source; }

    /** Returns the target label. */
    String getTarget() { return target; }

    /** Returns the edge weight. */
    int getWeight() { return weight; }

    /** Returns the edge in the form source -> target (weight). */
    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
