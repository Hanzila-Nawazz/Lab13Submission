/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.*;

/** Mutable weighted directed graph represented by vertices and outgoing maps. */
public class ConcreteVerticesGraph implements Graph<String> {
    private final List<Vertex> vertices = new ArrayList<>();

    // AF: each Vertex supplies one label and its outgoing weighted edges.
    // RI: all vertices are non-null with distinct labels; all outgoing
    //     targets are existing labels and all weights are positive.
    // Safety: the vertex list is private; Vertex objects never escape;
    //         labels are immutable and query results are defensive copies.

    /** Creates an empty graph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /** Checks the representation invariant. */
    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            assert vertex != null;
            assert labels.add(vertex.getLabel());
        }
        for (Vertex vertex : vertices) {
            assert labels.containsAll(vertex.targets().keySet());
        }
    }

    /** Returns the vertex with this label, or null if absent. */
    private Vertex find(String label) {
        for (Vertex vertex : vertices) {
            if (vertex.getLabel().equals(label)) return vertex;
        }
        return null;
    }

    @Override public boolean add(String vertex) {
        Objects.requireNonNull(vertex);
        if (find(vertex) != null) return false;
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override public int set(String source, String target, int weight) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(target);
        if (weight < 0) throw new IllegalArgumentException("Negative weight");

        if (weight > 0) {
            add(source);
            add(target);
        }
        Vertex vertex = find(source);
        int previous = vertex == null ? 0 : vertex.setTarget(target, weight);
        checkRep();
        return previous;
    }

    @Override public boolean remove(String vertex) {
        Vertex removed = find(vertex);
        if (removed == null) return false;
        vertices.remove(removed);
        for (Vertex remaining : vertices) remaining.setTarget(vertex, 0);
        checkRep();
        return true;
    }

    @Override public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) labels.add(vertex.getLabel());
        return Collections.unmodifiableSet(labels);
    }

    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex vertex : vertices) {
            int weight = vertex.targets().getOrDefault(target, 0);
            if (weight > 0) result.put(vertex.getLabel(), weight);
        }
        return result;
    }

    @Override public Map<String, Integer> targets(String source) {
        Vertex vertex = find(source);
        return vertex == null ? new HashMap<>() : vertex.targets();
    }

    /** Returns all vertex labels and edges as "source -> target (weight)". */
    @Override public String toString() {
        List<String> edges = new ArrayList<>();
        for (Vertex vertex : vertices) {
            for (Map.Entry<String, Integer> edge : vertex.targets().entrySet()) {
                edges.add(vertex.getLabel() + " -> " + edge.getKey()
                        + " (" + edge.getValue() + ")");
            }
        }
        return "Vertices: " + vertices() + "; Edges: " + edges;
    }
}

/** Mutable vertex with an immutable label and a map of outgoing edges. */
class Vertex {
    private final String label;
    private final Map<String, Integer> outgoing = new HashMap<>();

    // AF: label identifies this vertex; outgoing maps target labels to weights.
    // RI: label and map are non-null; targets are non-null and weights positive.
    // Safety: fields are private, labels immutable, maps returned as copies.

    /** Creates a vertex with no outgoing edges and a non-null label. */
    Vertex(String label) {
        this.label = Objects.requireNonNull(label);
        checkRep();
    }

    /** Checks the representation invariant. */
    private void checkRep() {
        assert label != null && outgoing != null;
        for (Map.Entry<String, Integer> entry : outgoing.entrySet()) {
            assert entry.getKey() != null;
            assert entry.getValue() != null && entry.getValue() > 0;
        }
    }

    /** Returns the label. */
    String getLabel() { return label; }

    /** Adds, updates or removes a target edge; returns its prior weight. */
    int setTarget(String target, int weight) {
        Objects.requireNonNull(target);
        if (weight < 0) throw new IllegalArgumentException("Negative weight");
        int previous = outgoing.getOrDefault(target, 0);
        if (weight == 0) outgoing.remove(target);
        else outgoing.put(target, weight);
        checkRep();
        return previous;
    }

    /** Returns a defensive copy of the outgoing target-to-weight map. */
    Map<String, Integer> targets() { return new HashMap<>(outgoing); }

    /** Returns the label and outgoing edges. */
    @Override public String toString() { return label + " -> " + outgoing; }
}
