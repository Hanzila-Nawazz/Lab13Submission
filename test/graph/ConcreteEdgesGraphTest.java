/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;
import org.junit.Test;

/** Shared Graph tests plus tests specific to the edge-list implementation. */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {
    @Override public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    // Strategy: toString for empty and populated graphs; Edge constructor
    // valid positive/zero weight, invalid endpoints/negative weight; observers.

    @Test public void testGraphToString() {
        Graph<String> graph = emptyInstance();
        assertEquals("Vertices: []; Edges: []", graph.toString());
        graph.add("Isolated");
        graph.set("A", "B", 4);
        assertTrue(graph.toString().contains("Isolated"));
        assertTrue(graph.toString().contains("A -> B (4)"));
    }

    @Test public void testEdgeObservers() {
        Edge edge = new Edge("A", "B", 4);
        assertEquals("A", edge.getSource());
        assertEquals("B", edge.getTarget());
        assertEquals(4, edge.getWeight());
        assertEquals("A -> B (4)", edge.toString());
        assertEquals(0, new Edge("A", "A", 0).getWeight());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeEdgeWeight() { new Edge("A", "B", -1); }

    @Test(expected = IllegalArgumentException.class)
    public void testNullSource() { new Edge(null, "B", 1); }

    @Test(expected = IllegalArgumentException.class)
    public void testNullTarget() { new Edge("A", null, 1); }
}
