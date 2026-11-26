package com.tourism.itinerary.planning;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class DijkstraShortestPathTest {
    @Test
    void shortestPathConnected() {
        TravelGraph g = new TravelGraph();
        UUID a=UUID.randomUUID(), b=UUID.randomUUID(), c=UUID.randomUUID();
        g.addEdge(new TravelEdge(a,b,10,1));
        g.addEdge(new TravelEdge(b,c,10,1));
        g.addEdge(new TravelEdge(a,c,100,10));
        var r = new DijkstraShortestPath().shortestPath(g,a,c,false);
        assertEquals(List.of(a,b,c), r.path);
        assertEquals(20.0, r.totalCost);
    }
    @Test
    void disconnected() {
        TravelGraph g = new TravelGraph();
        UUID a=UUID.randomUUID(), b=UUID.randomUUID();
        g.addVertex(a); g.addVertex(b);
        var r = new DijkstraShortestPath().shortestPath(g,a,b,false);
        assertTrue(r.path.isEmpty());
    }
    @Test
    void sourceEqualsTarget() {
        TravelGraph g = new TravelGraph();
        UUID a=UUID.randomUUID();
        g.addVertex(a);
        var r = new DijkstraShortestPath().shortestPath(g,a,a,false);
        assertEquals(List.of(a), r.path);
        assertEquals(0.0, r.totalCost);
    }
    @Test
    void negativeWeightThrows() {
        assertThrows(IllegalArgumentException.class, () -> new TravelEdge(UUID.randomUUID(),UUID.randomUUID(),-1,1));
    }
}
