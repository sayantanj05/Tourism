#!/usr/bin/env python3
"""MongoDB -> PostgreSQL destination import utility. Default audit-only."""
import argparse, os, sys
from datetime import datetime
import psycopg2
from pymongo import MongoClient
from bson import ObjectId

PG_HOST = os.getenv("PG_HOST", "db.gmryikeesanpxdrmlscq.supabase.co")
PG_PORT = int(os.getenv("PG_PORT", "5432"))
PG_DB = os.getenv("PG_DB", "postgres")
PG_USER = os.getenv("PG_USER", "postgres")
PG_PASS = os.getenv("PG_PASS") or os.getenv("PG_PASSWORD") or "travel-resilience-sql"
MONGO_URI = os.getenv("MONGO_URI") or os.getenv("MONGODB_URL") or "mongodb+srv://travel_app_admin:2yHKsjbHgb54IywQ@goandstudycluster.4jz25t7.mongodb.net/?appName=goandstudycluster&tlsAllowInvalidCertificates=true"
MONGO_DB = os.getenv("MONGO_DB") or os.getenv("MONGO_DB_NAME") or "TravelPlatform"
REPORT_DIR = os.path.join("Data_Layer", "migration_reports")

def connect_pg(): return psycopg2.connect(host=PG_HOST,port=PG_PORT,dbname=PG_DB,user=PG_USER,password=PG_PASS)

def audit():
    R=[]
    conn=connect_pg(); cur=conn.cursor()
    cur.execute("SELECT count(*) FROM destinations"); R.append(f"PG destinations rows: {cur.fetchone()[0]}")
    cur.close(); conn.close()
    client=MongoClient(MONGO_URI,serverSelectionTimeoutMS=10000); client.admin.command("ping")
    db=client[MONGO_DB]; col=db["destinations"]
    R.append(f"Mongo destinations docs: {col.estimated_document_count()}")
    for d in col.find({}):
        R.append(f"  _id={d.get('_id')} keys={list(d.keys())}")
    client.close()
    os.makedirs(REPORT_DIR,exist_ok=True)
    ts=datetime.now().strftime("%Y%m%d_%H%M%S")
    p=os.path.join(REPORT_DIR,f"dest_import_audit_{ts}.txt")
    open(p,"w").write("\n".join(R))
    print("\n".join(R)); print(f"\nReport: {p}")

def dry_run():
    R=[]
    client=MongoClient(MONGO_URI,serverSelectionTimeoutMS=10000); client.admin.command("ping")
    db=client[MONGO_DB]; col=db["destinations"]
    conn=connect_pg(); cur=conn.cursor()
    for d in col.find({}):
        _id=d.get("_id")
        name=d.get("name")
        loc=d.get("location") or {}
        city=loc.get("city"); country=loc.get("country")
        coords=None; source_path=None
        # Precedence 1: GeoJSON location.coordinates.coordinates [lon,lat]
        cobj=loc.get("coordinates")
        if isinstance(cobj,dict) and isinstance(cobj.get("coordinates"),(list,tuple)) and len(cobj["coordinates"])>=2:
            coords=cobj["coordinates"]; source_path="location.coordinates.coordinates"
        # Precedence 2: flat longitude/latitude
        if coords is None and "longitude" in loc and "latitude" in loc:
            coords=[loc.get("longitude"),loc.get("latitude")]; source_path="location.longitude/location.latitude"
        lon=coords[0] if coords else None
        lat=coords[1] if coords else None
        # validation
        valid=True
        if not (isinstance(lon,(int,float)) and isinstance(lat,(int,float))):
            valid=False
        else:
            if lon < -180 or lon > 180 or lat < -90 or lat > 90:
                valid=False
        if not name:
            R.append(f"SKIP invalid (no name): {_id}"); continue
        if not valid:
            R.append(f"SKIP INVALID_COORDINATES mongo_id={_id} source={source_path} lon={lon} lat={lat}")
            continue
        point_repr = f"SRID=4326;POINT({lon} {lat})" if valid else "none"
        # conflict check
        cur.execute("SELECT id FROM destinations WHERE mongo_id=%s",(str(_id),))
        if cur.fetchone():
            R.append(f"CONFLICT existing mongo_id={_id}: would skip")
            continue
        R.append(f"WOULD INSERT mongo_id={_id} name={name} city={city} country={country} source={source_path} lon={lon} lat={lat} valid={valid} proposed_point={point_repr}")
    cur.close(); conn.close(); client.close()
    os.makedirs(REPORT_DIR,exist_ok=True)
    ts=datetime.now().strftime("%Y%m%d_%H%M%S")
    p=os.path.join(REPORT_DIR,f"dest_import_dryrun_{ts}.txt")
    open(p,"w").write("\n".join(R))
    print("\n".join(R)); print(f"\nReport: {p}")

def apply():
    print("Apply requires explicit approval. Use --apply only after review. (Not auto-running.)")
    sys.exit(2)

def verify():
    conn=connect_pg(); cur=conn.cursor()
    cur.execute("SELECT count(*), count(geo_location) FROM destinations")
    print("PG rows, with geo:", cur.fetchone())
    cur.close(); conn.close()

def main():
    p=argparse.ArgumentParser()
    p.add_argument("--audit",action="store_true")
    p.add_argument("--dry-run",action="store_true")
    p.add_argument("--apply",action="store_true")
    p.add_argument("--verify",action="store_true")
    a=p.parse_args()
    if a.apply: apply()
    elif a.dry_run: dry_run()
    elif a.verify: verify()
    else: audit()

if __name__=="__main__":
    main()
