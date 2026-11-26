# Database Ownership Report (Read-Only)

## Relevant source files inspected
- Backend/src/main/java/com/tourism/entity/Destination.java
- Backend/src/main/java/com/tourism/entity/Itinerary.java
- Backend/src/main/java/com/tourism/entity/ItineraryDay.java
- Backend/src/main/java/com/tourism/entity/ItineraryActivity.java
- Backend/src/main/java/com/tourism/trip/model/* (empty files)
- Backend/src/main/resources/application.properties (Mongo URI)
- Backend trip service/repository (empty)
- Data_Layer seeds/queries

## MongoDB destination ownership
- Collection TravelPlatform.destinations has 2 docs.
- Doc0: full destination with destination_key=munnar, location coordinates, tags, media, embedding (768-dim). Represents canonical destination record + enrichment.
- Doc1: only _id (orphan/partial/placeholder). Not a valid destination record.
- PostgreSQL Destination entity uses mongo_id unique FK-like column, so Mongo is canonical source for destination identity; PG stores spatial/availability overlay. Recommended ownership: MongoDB canonical destination content; PostgreSQL spatial index for geo queries. Assumption: sync/import exists but not found in code (trip services empty). Unresolved: import utility not located.

## Itinerary ownership
- Java entities map to normalized tables itineraries, itinerary_days, itinerary_activities.
- No code references to trip_instances or itinerary_json found in non-empty Java. TripInstance/Budget Java models are empty (0 bytes), so ownership unresolved. Normalized tables appear canonical for itinerary creation/retrieval based on entities. trip_instances.itinerary_json not read/written in located code. oid not interpreted. Unresolved: whether trip_instances is legacy/unused.

## Budget relationship
- Budget Java model empty; no code references. trip_id varchar with no non-null values. Most likely parent unresolved; candidate trips.id or trip_instances.id not supported by code. Do not add FK.

## Unresolved questions
- Where is Mongo->PG destination import?
- Are trip_instances/itinerary_json used anywhere (maybe SQL/other services)?
- Budget parent intended?

## Recommended ownership model
- Destinations: Mongo canonical; PG spatial mirror keyed by mongo_id.
- Itineraries: normalized PG tables canonical; trip_instances legacy/unresolved.
- Budgets: unresolved; keep nullable until code/docs clarify.

## Potential migration steps (not executed)
- Remove orphan Mongo doc only after confirming not referenced.
- Populate mongo_id for PG rows via import script.
- Decide trip_instances deprecation after code search across whole repo.
PY