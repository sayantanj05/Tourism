package com.tourism.evaluation;

import com.tourism.itinerary.planning.TravelGraph;
import com.tourism.itinerary.planning.TravelGraphBuilder;
import com.tourism.entity.Destination;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

import java.util.*;

public class RobustnessEvaluationService {
    private final GeometryFactory gf = new GeometryFactory();

    public RobustnessEvaluationResult evaluate(RobustnessScenario sc) {
        long start = System.currentTimeMillis();
        RobustnessEvaluationResult r = new RobustnessEvaluationResult();
        r.scenario = sc.name;
        r.candidateCount = sc.candidateIds.size();
        r.eligibleCount = sc.candidateIds.size();
        r.recommendationGenerated = !sc.candidateIds.isEmpty();
        // build destinations with coords (null if missing)
        List<Destination> dests = new ArrayList<>();
        int excluded = 0;
        int validCount = 0;
        for (UUID id : sc.candidateIds) {
            Destination d = new Destination();
            d.setId(id);
            Double[] c = sc.coords.get(id);
            if (c == null || c.length < 2 || c[0] == null || c[1] == null || !Double.isFinite(c[0]) || !Double.isFinite(c[1]) || c[0] < -180 || c[0] > 180 || c[1] < -90 || c[1] > 90) {
                d.setGeoLocation(null);
                if (c != null) { excluded++; r.warnings.add("INVALID_OR_MISSING_COORDINATES: " + id); }
            } else {
                Point p = gf.createPoint(new Coordinate(c[0], c[1]));
                d.setGeoLocation(p);
                validCount++;
            }
            d.setName("dest-" + id);
            dests.add(d);
        }
        TravelGraphBuilder.BuildResult br = new TravelGraphBuilder().build(dests);
        r.warnings.addAll(br.warnings);
        r.routeFeasible = validCount > 0;
        // distance sum not computed; set null
        r.geographicDistanceKm = null;
        r.totalVisitDuration = 0;
        r.selectedCount = 0;
        r.candidateRetentionRate = r.candidateCount == 0 ? 0.0 : (double) (r.candidateCount - excluded) / r.candidateCount;
        r.topKOverlap = 0.0;
        r.runtimeMs = System.currentTimeMillis() - start;
        r.openingHoursStatus = "UNKNOWN";
        r.warnings.add("OPENING_HOURS_UNAVAILABLE");
        return r;
    }
}
