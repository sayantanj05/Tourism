package com.tourism.itinerary.planning;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class GreedyItineraryPlannerTest {
    @Test
    void choosesLowestIncremental() {
        UUID s=UUID.randomUUID(), a=UUID.randomUUID(), b=UUID.randomUUID();
        TravelGraph g=new TravelGraph();
        g.addEdge(new TravelEdge(s,a,5,1));
        g.addEdge(new TravelEdge(s,b,10,2));
        var cands=List.of(new GreedyItineraryPlanner.Candidate(a,1.0,30), new GreedyItineraryPlanner.Candidate(b,2.0,30));
        var res=new GreedyItineraryPlanner().plan(s,cands,g,2,1000,false);
        assertEquals(List.of(a), res.orderedIds.subList(0,1));
    }
    @Test
    void noRepeat() {
        UUID s=UUID.randomUUID(), a=UUID.randomUUID();
        TravelGraph g=new TravelGraph();
        g.addEdge(new TravelEdge(s,a,5,1));
        var cands=List.of(new GreedyItineraryPlanner.Candidate(a,1.0,30));
        var res=new GreedyItineraryPlanner().plan(s,cands,g,5,1000,false);
        assertEquals(1, res.orderedIds.size());
    }
    @Test
    void maxCount() {
        UUID s=UUID.randomUUID(), a=UUID.randomUUID(), b=UUID.randomUUID();
        TravelGraph g=new TravelGraph();
        g.addEdge(new TravelEdge(s,a,5,1)); g.addEdge(new TravelEdge(a,b,5,1));
        var cands=List.of(new GreedyItineraryPlanner.Candidate(a,1.0,30), new GreedyItineraryPlanner.Candidate(b,1.0,30));
        var res=new GreedyItineraryPlanner().plan(s,cands,g,1,1000,false);
        assertEquals(1, res.orderedIds.size());
    }
    @Test
    void missingDurationWarning() {
        UUID s=UUID.randomUUID(), a=UUID.randomUUID();
        TravelGraph g=new TravelGraph();
        g.addEdge(new TravelEdge(s,a,5,1));
        var cands=List.of(new GreedyItineraryPlanner.Candidate(a,1.0,-1));
        var res=new GreedyItineraryPlanner().plan(s,cands,g,1,1000,false);
        assertNotNull(res.warning);
    }
}
