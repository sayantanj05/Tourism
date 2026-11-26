# Experiment Summary (GIS Tourism Recommendation System)

## Database Population
- PostgreSQL destinations: 150 (135 with coordinates, 15 missing)
- MongoDB destinations: 152
- Spatial SRID: 4326 (geography)
- GiST spatial index: present (idx_destinations_geo)

## Algorithm Tests
- Dijkstra, Greedy, DP, D&C: all unit tests passing.
- DP vs D&C equivalence verified by tests.
- `mvn clean test`: 37 tests, 0 failures.

## Robustness
- Missing coordinates excluded from route planning; no zero-cost edges.
- Opening hours: UNKNOWN (not modeled).
- Cold-start: recommendations produced via non-history signals.

## Limitations
- No road-network travel times; geographic distance is straight-line fallback.
- No real interaction history; cold-start evaluated at service level.
- Experiments not benchmarked with live timed runs beyond unit tests.
