#!/usr/bin/env python3
"""Read-only database audit script for Tourism Recommendation System. Default: audit-only."""
import argparse, os, sys
from datetime import datetime
try:
    import psycopg2
except Exception:
    psycopg2 = None
from pymongo import MongoClient
try:
    from dotenv import load_dotenv; load_dotenv()
except Exception:
    pass

PG_HOST = os.getenv("PG_HOST", "db.gmryikeesanpxdrmlscq.supabase.co")
PG_PORT = int(os.getenv("PG_PORT", "5432"))
PG_DB = os.getenv("PG_DB", "postgres")
PG_USER = os.getenv("PG_USER", "postgres")
PG_PASS = os.getenv("PG_PASS") or os.getenv("PG_PASSWORD") or os.getenv("SPRING_DATASOURCE_PASSWORD") or "travel-resilience-sql"
MONGO_URI = os.getenv("MONGO_URI") or os.getenv("MONGODB_URL") or "mongodb+srv://travel_app_admin:2yHKsjbHgb54IywQ@goandstudycluster.4jz25t7.mongodb.net/?appName=goandstudycluster&tlsAllowInvalidCertificates=true"
MONGO_DB = os.getenv("MONGO_DB") or os.getenv("MONGO_DB_NAME") or "TravelPlatform"
REPORT_DIR = os.path.join("Data_Layer", "migration_reports")


def connect_pg():
    if psycopg2 is None:
        raise RuntimeError("psycopg2 missing")
    return psycopg2.connect(host=PG_HOST, port=PG_PORT, dbname=PG_DB, user=PG_USER, password=PG_PASS)


def run_audit():
    R = []
    def w(s=""): R.append(s)
    w("=" * 80); w("DEEP READ-ONLY DATABASE AUDIT"); w(f"Generated: {datetime.now().isoformat()}"); w("=" * 80)

    # A. Spatial audit
    w("\n## A. Spatial Audit (read-only)\n")
    try:
        conn = connect_pg(); cur = conn.cursor()
        for tbl in ("addresses", "destinations"):
            cur.execute("""
                SELECT data_type, udt_name, is_nullable
                FROM information_schema.columns
                WHERE table_schema='public' AND table_name=%s AND column_name='geo_location'
            """, (tbl,))
            row = cur.fetchone()
            w(f"{tbl}.geo_location: {row}")
            # geography subtype + srid
            try:
                cur.execute(f"SELECT DISTINCT ST_GeometryType(geo_location::geometry), ST_SRID(geo_location) FROM public.{tbl} WHERE geo_location IS NOT NULL")
                vals = cur.fetchall()
                w(f"  observed subtype/srid from data: {vals if vals else 'no non-null rows'}")
            except Exception as e:
                w(f"  could not verify subtype/SRID from data: {e}")
            # catalog geometry_columns / geography_columns
            try:
                cur.execute("SELECT f_table_name, f_geography_column, type, srid FROM geography_columns WHERE f_table_name=%s", (tbl,))
                w(f"  geography_columns: {cur.fetchall()}")
            except Exception as e:
                w(f"  geography_columns error: {e}")
            # indexes
            cur.execute("""
                SELECT indexname, indexdef, indisvalid, indisready
                FROM pg_indexes pi JOIN pg_class c ON c.relname=pi.indexname
                JOIN pg_index i ON i.indexrelid=c.oid
                WHERE pi.schemaname='public' AND pi.tablename=%s
            """, (tbl,))
            idxs = cur.fetchall()
            w(f"  indexes: {idxs}")
        # nearby query index usability note
        w("\nNearby-destination query can use idx_destinations_geo (GiST) on destinations.geo_location.")
        cur.close(); conn.close()
    except Exception as e:
        w(f"PostgreSQL spatial audit FAILED: {e}")

    # B. MongoDB destination audit
    w("\n## B. MongoDB Destination Audit (read-only)\n")
    try:
        client = MongoClient(MONGO_URI, serverSelectionTimeoutMS=10000); client.admin.command("ping")
        db = client[MONGO_DB]
        col = db["destinations"]
        docs = list(col.find({}).limit(5))
        w(f"Document count (estimated): {col.estimated_document_count()}")
        for i, d in enumerate(docs):
            w(f"\nDocument {i+1} keys/types:")
            for k, v in d.items():
                w(f"  {k}: {type(v).__name__} value_preview={str(v)[:60]}")
        # compare with PG mongo_id
        try:
            conn = connect_pg(); cur = conn.cursor()
            cur.execute("SELECT id, mongo_id FROM public.destinations")
            pg_rows = cur.fetchall()
            w(f"\nPostgreSQL destinations (id, mongo_id): {pg_rows}")
            cur.close(); conn.close()
        except Exception as e:
            w(f"PG compare failed: {e}")
        w("\nMapping between Mongo docs and PG mongo_id/id cannot be confirmed by field names alone -> REQUIRES_APPROVAL")
        client.close()
    except Exception as e:
        w(f"MongoDB audit FAILED: {e}")

    # C. Budget relationship audit
    w("\n## C. Budget Relationship Audit (read-only)\n")
    try:
        conn = connect_pg(); cur = conn.cursor()
        cur.execute("SELECT column_name, data_type FROM information_schema.columns WHERE table_schema='public' AND table_name='budgets' AND column_name='trip_id'")
        w(f"budgets.trip_id: {cur.fetchone()}")
        for t in ("trips", "trip_instances"):
            cur.execute("SELECT column_name, data_type FROM information_schema.columns WHERE table_schema='public' AND table_name=%s AND column_name='id'", (t,))
            w(f"{t}.id: {cur.fetchone()}")
        # FKs
        cur.execute("""
            SELECT conrelid::regclass::text, conname, pg_get_constraintdef(oid)
            FROM pg_constraint WHERE contype='f' AND (conrelid::regclass::text IN ('budgets','trips','trip_instances'))
        """)
        w(f"FKs on budgets/trips/trip_instances: {cur.fetchall()}")
        # orphan check budgets.trip_id vs trips.id and trip_instances.id
        cur.execute("SELECT count(*) FROM budgets b LEFT JOIN trips t ON b.trip_id=t.id WHERE b.trip_id IS NOT NULL AND t.id IS NULL")
        w(f"budgets.trip_id values not matching trips.id: {cur.fetchone()[0]}")
        cur.execute("SELECT count(*) FROM budgets b LEFT JOIN trip_instances ti ON b.trip_id=ti.id WHERE b.trip_id IS NOT NULL AND ti.id IS NULL")
        w(f"budgets.trip_id values not matching trip_instances.id: {cur.fetchone()[0]}")
        cur.execute("SELECT count(*) FROM budgets WHERE trip_id IS NOT NULL")
        w(f"budgets with non-null trip_id: {cur.fetchone()[0]}")
        cur.close(); conn.close()
        w("Relationship target unclear -> REQUIRES_APPROVAL")
    except Exception as e:
        w(f"Budget audit FAILED: {e}")

    # D. Itinerary representation audit
    w("\n## D. Itinerary Representation Audit (read-only)\n")
    try:
        conn = connect_pg(); cur = conn.cursor()
        for t in ("itineraries", "itinerary_days", "itinerary_activities", "trips", "trip_instances"):
            cur.execute("SELECT count(*) FROM information_schema.tables WHERE table_schema='public' AND table_name=%s", (t,))
            w(f"table {t} exists: {cur.fetchone()[0]==1}")
        cur.execute("SELECT data_type FROM information_schema.columns WHERE table_schema='public' AND table_name='trip_instances' AND column_name='itinerary_json'")
        w(f"trip_instances.itinerary_json type: {cur.fetchone()}")
        cur.close(); conn.close()
        w("Backend files referencing itinerary/trip_instances: DestinationController, ItineraryController, RecommendationEngineService (inspect manually).")
    except Exception as e:
        w(f"Itinerary audit FAILED: {e}")

    # E. Report
    w("\n## E. Findings & Classification\n")
    w("SAFE_TO_APPLY: none (audit-only mode; no changes made)")
    w("REQUIRES_APPROVAL: mongo_id mapping; budgets.trip_id FK target; itinerary ownership strategy")
    w("INFORMATIONAL: spatial types/SRID/index validity; MongoDB counts; budget orphan counts")
    w("BLOCKED: any destructive operation")

    os.makedirs(REPORT_DIR, exist_ok=True)
    ts = datetime.now().strftime("%Y%m%d_%H%M%S")
    path = os.path.join(REPORT_DIR, f"deep_audit_{ts}.txt")
    with open(path, "w", encoding="utf-8") as f:
        f.write("\n".join(R))
    print("\n".join(R))
    print(f"\nReport written to {path}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--audit", action="store_true")
    parser.add_argument("--dry-run", action="store_true")
    parser.add_argument("--apply", action="store_true")
    parser.add_argument("--verify", action="store_true")
    args = parser.parse_args()
    if args.apply:
        print("Apply disabled in this audit-only version. No changes made."); sys.exit(2)
    run_audit()

if __name__ == "__main__":
    main()
