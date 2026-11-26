import os
import json
from datetime import datetime

# Supabase/Postgres connection details
PG_HOST = "db.gmryikeesanpxdrmlscq.supabase.co"
PG_PORT = "5432"
PG_DB = "postgres"
PG_USER = "postgres"
PG_PASS = "travel-resilience-sql"

# MongoDB Atlas details
MONGO_URI = "mongodb+srv://travel_app_admin:2yHKsjbHgb54IywQ@goandstudycluster.4jz25t7.mongodb.net/?appName=goandstudycluster&tlsAllowInvalidCertificates=true"
MONGO_DB = "TravelPlatform"

output_file = os.path.join(os.path.dirname(os.path.abspath(__file__)), "database_schema.txt")

def get_postgres_schema():
    try:
        import psycopg2
        conn = psycopg2.connect(host=PG_HOST, port=PG_PORT, dbname=PG_DB, user=PG_USER, password=PG_PASS)
        cur = conn.cursor()
        schema_lines = []
        schema_lines.append("=" * 80)
        schema_lines.append("SUPABASE POSTGRESQL SCHEMA")
        schema_lines.append("=" * 80)
        schema_lines.append(f"Generated: {datetime.now().isoformat()}\n")
        
        cur.execute("""
            SELECT table_name FROM information_schema.tables 
            WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
            ORDER BY table_name
        """)
        tables = cur.fetchall()
        for (table_name,) in tables:
            schema_lines.append(f"\n### TABLE: {table_name}")
            schema_lines.append("-" * 60)
            cur.execute("""
                SELECT column_name, data_type, is_nullable, column_default
                FROM information_schema.columns
                WHERE table_schema = 'public' AND table_name = %s
                ORDER BY ordinal_position
            """, (table_name,))
            for col in cur.fetchall():
                schema_lines.append(f"  {col[0]} | {col[1]} | NULL:{col[2]} | DEFAULT:{col[3]}")
            cur.execute("""
                SELECT conname, pg_get_constraintdef(c.oid)
                FROM pg_constraint c
                JOIN pg_namespace n ON n.oid = c.connamespace
                WHERE n.nspname = 'public' AND c.conrelid = %s::regclass
            """, (table_name,))
            for con in cur.fetchall():
                schema_lines.append(f"  CONSTRAINT: {con[0]} - {con[1]}")
        cur.close()
        conn.close()
        return "\n".join(schema_lines)
    except Exception as e:
        return f"ERROR FETCHING POSTGRES SCHEMA: {str(e)}\n"

def get_mongodb_schema():
    try:
        from pymongo import MongoClient
        client = MongoClient(MONGO_URI)
        db = client[MONGO_DB]
        schema_lines = []
        schema_lines.append("\n\n" + "=" * 80)
        schema_lines.append("MONGODB ATLAS SCHEMA")
        schema_lines.append("=" * 80)
        schema_lines.append(f"Generated: {datetime.now().isoformat()}\n")
        schema_lines.append(f"Database: {MONGO_DB}\n")
        for collection_name in db.list_collection_names():
            schema_lines.append(f"\n### COLLECTION: {collection_name}")
            schema_lines.append("-" * 60)
            try:
                sample = db[collection_name].find_one()
                if sample:
                    schema_lines.append(json.dumps(sample, indent=2, default=str))
                else:
                    schema_lines.append("  (Empty collection)")
            except Exception as ex:
                schema_lines.append(f"  ERROR: {ex}")
        client.close()
        return "\n".join(schema_lines)
    except Exception as e:
        return f"ERROR FETCHING MONGODB SCHEMA: {str(e)}\n"

def main():
    with open(output_file, 'w', encoding='utf-8') as f:
        f.write(get_postgres_schema())
        f.write(get_mongodb_schema())
    print(f"Schema written to {output_file}")

if __name__ == "__main__":
    main()
