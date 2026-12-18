/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;
import java.util.*;
import org.junit.Test;

/** Shared Graph tests plus tests specific to the vertex-list implementation. */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {
    @Override public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    // Strategy: toString for empty/populated graph; Vertex creation and
    // observation; add/update/remove target; absent target; map rep exposure.

    @Test public void testGraphToString() {
        Graph<String> graph = emptyInstance();
        assertEquals("Vertices: []; Edges: []", graph.toString());
        graph.add("Isolated");
        graph.set("A", "B", 4);
        assertTrue(graph.toString().contains("Isolated"));
        assertTrue(graph.toString().contains("A -> B (4)"));
    }

    @Test public void testVertexCreationAndMutation() {
        Vertex vertex = new Vertex("A");
        assertEquals("A", vertex.getLabel());
        assertTrue(vertex.targets().isEmpty());
        assertEquals(0, vertex.setTarget("B", 2));
        assertEquals(2, vertex.setTarget("B", 5));
        assertEquals(Collections.singletonMap("B", 5), vertex.targets());
        assertTrue(vertex.toString().contains("A"));
        assertTrue(vertex.toString().contains("B=5"));
        assertEquals(5, vertex.setTarget("B", 0));
        assertEquals(0, vertex.setTarget("B", 0));
        assertTrue(vertex.targets().isEmpty());
    }

    @Test public void testVertexMapDefensiveCopy() {
        Vertex vertex = new Vertex("A");
        vertex.setTarget("B", 7);
        vertex.targets().clear();
        assertEquals(Collections.singletonMap("B", 7), vertex.targets());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeTargetWeight() {
        new Vertex("A").setTarget("B", -1);
    }
}
