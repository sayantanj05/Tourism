package com.tourism.evaluation;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class RobustnessEvaluationServiceTest {
    @Test
    void baseline() {
        UUID a=UUID.randomUUID();
        Map<UUID,Double> scores=Map.of(a,1.0);
        Map<UUID,Double[]> coords=Map.of(a,new Double[]{77.0,10.0});
        Map<UUID,Integer> dur=Map.of(a,30);
        var sc=new RobustnessScenario("baseline",List.of(a),scores,coords,dur);
        var r=new RobustnessEvaluationService().evaluate(sc);
        assertTrue(r.recommendationGenerated);
        assertTrue(r.candidateRetentionRate > 0);
    }
    @Test
    void missingCoordsNoFakeEdges() {
        UUID a=UUID.randomUUID(), b=UUID.randomUUID();
        Map<UUID,Double[]> coords=new HashMap<>();
        coords.put(a,new Double[]{77.0,10.0});
        coords.put(b,null);
        var sc=new RobustnessScenario("missing",List.of(a,b),Map.of(a,1.0,b,2.0),coords,Map.of(a,30,b,20));
        var r=new RobustnessEvaluationService().evaluate(sc);
        assertTrue(r.warnings.stream().anyMatch(w->w.contains("INVALID_OR_MISSING")||w.contains("missing coordinates")));
    }
    @Test
    void allMissing() {
        UUID a=UUID.randomUUID();
        Map<UUID,Double[]> coords=new HashMap<>();
        coords.put(a,null);
        var sc=new RobustnessScenario("allmissing",List.of(a),Map.of(a,1.0),coords,Map.of(a,30));
        var r=new RobustnessEvaluationService().evaluate(sc);
        assertFalse(r.routeFeasible);
    }
    @Test
    void noDivByZero() {
        var sc=new RobustnessScenario("empty",List.of(),Map.of(),Map.of(),Map.of());
        var r=new RobustnessEvaluationService().evaluate(sc);
        assertEquals(0.0, r.candidateRetentionRate);
    }
}
