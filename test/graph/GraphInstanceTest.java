/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;
import java.util.*;
import org.junit.Test;

/** Shared tests of the Graph<String> interface. */
public abstract class GraphInstanceTest {
    // Testing strategy:
    // add: absent / existing (equal label); empty / nonempty graph.
    // set: new / existing edge; positive / zero weight; endpoints absent /
    //      present; reverse direction; self-loop; absent zero-weight edge.
    // remove: absent / isolated / incident vertex, including a self-loop.
    // vertices: empty / nonempty; equal labels; defensive collection.
    // sources/targets: absent / isolated / one / multiple edges;
    //                  correct direction, weights and defensive maps.

    /** Returns an empty graph of the implementation under test. */
    public abstract Graph<String> emptyInstance();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false;
    }

    @Test public void testInitialVerticesEmpty() {
        assertEquals(Collections.emptySet(), emptyInstance().vertices());
    }

    @Test public void testAddAndDuplicate() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("A"));
        assertFalse(graph.add(new String("A")));
        assertTrue(graph.add("B"));
        assertEquals(new HashSet<>(Arrays.asList("A", "B")), graph.vertices());
    }

    @Test public void testSetCreatesEndpointsAndUpdatesWeight() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "B", 4));
        assertEquals(new HashSet<>(Arrays.asList("A", "B")), graph.vertices());
        assertEquals(4, graph.set("A", "B", 7));
        assertEquals(Collections.singletonMap("B", 7), graph.targets("A"));
        assertEquals(Collections.singletonMap("A", 7), graph.sources("B"));
    }

    @Test public void testDeleteEdgeKeepsVertices() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 4);
        assertEquals(4, graph.set("A", "B", 0));
        assertEquals(0, graph.set("A", "B", 0));
        assertTrue(graph.targets("A").isEmpty());
        assertTrue(graph.sources("B").isEmpty());
        assertEquals(new HashSet<>(Arrays.asList("A", "B")), graph.vertices());
    }

    @Test public void testZeroWeightAbsentEndpoints() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("X", "Y", 0));
        assertTrue(graph.vertices().isEmpty());
        graph.add("X");
        assertEquals(0, graph.set("X", "Y", 0));
        assertEquals(Collections.singleton("X"), graph.vertices());
    }

    @Test public void testDirectionAndMultipleEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 2);
        graph.set("A", "C", 3);
        graph.set("C", "B", 5);
        graph.set("B", "A", 7);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("B", 2);
        expected.put("C", 3);
        assertEquals(expected, graph.targets("A"));
        expected.clear();
        expected.put("A", 2);
        expected.put("C", 5);
        assertEquals(expected, graph.sources("B"));
        assertEquals(Collections.singletonMap("A", 7), graph.targets("B"));
    }

    @Test public void testSelfLoop() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "A", 3));
        assertEquals(Collections.singletonMap("A", 3), graph.sources("A"));
        assertEquals(Collections.singletonMap("A", 3), graph.targets("A"));
        assertEquals(3, graph.set("A", "A", 5));
        assertEquals(5, graph.set("A", "A", 0));
        assertEquals(Collections.singleton("A"), graph.vertices());
    }

    @Test public void testRemoveAbsentAndIsolated() {
        Graph<String> graph = emptyInstance();
        assertFalse(graph.remove("A"));
        graph.add("A");
        graph.add("B");
        assertTrue(graph.remove("A"));
        assertFalse(graph.remove("A"));
        assertEquals(Collections.singleton("B"), graph.vertices());
    }

    @Test public void testRemoveIncidentEdgesOnly() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 2);
        graph.set("B", "A", 3);
        graph.set("B", "B", 4);
        graph.set("B", "C", 5);
        graph.set("A", "C", 6);
        assertTrue(graph.remove("B"));
        assertEquals(new HashSet<>(Arrays.asList("A", "C")), graph.vertices());
        assertEquals(Collections.singletonMap("C", 6), graph.targets("A"));
        assertEquals(Collections.singletonMap("A", 6), graph.sources("C"));
        assertTrue(graph.sources("B").isEmpty());
        assertTrue(graph.targets("B").isEmpty());
    }

    @Test public void testQueriesForAbsentAndIsolatedLabels() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertTrue(graph.sources("A").isEmpty());
        assertTrue(graph.targets("A").isEmpty());
        assertTrue(graph.sources("Z").isEmpty());
        assertTrue(graph.targets("Z").isEmpty());
    }

    @Test public void testQueryCollectionsDoNotExposeRep() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 4);
        try { graph.vertices().clear(); }
        catch (UnsupportedOperationException expected) { }
        try { graph.sources("B").clear(); }
        catch (UnsupportedOperationException expected) { }
        try { graph.targets("A").put("C", 9); }
        catch (UnsupportedOperationException expected) { }
        assertEquals(new HashSet<>(Arrays.asList("A", "B")), graph.vertices());
        assertEquals(Collections.singletonMap("A", 4), graph.sources("B"));
        assertEquals(Collections.singletonMap("B", 4), graph.targets("A"));
    }
}
