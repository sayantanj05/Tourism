#!/usr/bin/env python3
import argparse, json, random, os
from datetime import datetime
SEED=42
random.seed(SEED)
REGIONS = {"Kolkata":(88.3639,22.5726),"Darjeeling":(88.2627,27.0410),"Kerala":(76.2711,10.8505),"Rajasthan":(74.2179,27.0238),"DelhiAgra":(77.2090,28.6139),"Goa":(73.8278,15.2993)}
CATEGORIES=["Nature","Heritage","Adventure","Beach","Spiritual","Wildlife","City","Hill Station","Cultural","Food"]
def gen_destinations(n=150):
    rows=[]
    for i in range(n):
        region=random.choice(list(REGIONS)); lon,lat=REGIONS[region]
        lon+=random.uniform(-0.5,0.5); lat+=random.uniform(-0.5,0.5)
        missing=(i%10==0)
        rows.append({"mongo_id":f"dest_{i:04d}","name":f"Synthetic Destination {i}","city":region,"country":"India","description":"Synthetic research data","category":random.choice(CATEGORIES),"rating":round(random.uniform(2.5,5.0),2),"is_available":random.random()>0.1,"lon":None if missing else round(lon,6),"lat":None if missing else round(lat,6)})
    return rows
def apply(dests):
    import psycopg2
    from pymongo import MongoClient
    uri=os.getenv("MONGO_URI") or "mongodb+srv://travel_app_admin:2yHKsjbHgb54IywQ@goandstudycluster.4jz25t7.mongodb.net/?appName=goandstudycluster&tlsAllowInvalidCertificates=true"
    client=MongoClient(uri); db=client["TravelPlatform"]; col=db["destinations"]
    for d in dests:
        col.update_one({"destination_key":d["mongo_id"]},{"$set":{"name":d["name"],"destination_key":d["mongo_id"],"location":{"city":d["city"],"country":d["country"],"coordinates":({"type":"Point","coordinates":[d["lon"],d["lat"]]} if d["lon"] is not None else None)},"description":d["description"],"category":d["category"],"tags":[d["category"]]}},upsert=True)
    client.close()
    conn=psycopg2.connect(host="db.gmryikeesanpxdrmlscq.supabase.co",port=5432,dbname="postgres",user="postgres",password="travel-resilience-sql")
    cur=conn.cursor()
    for d in dests:
        cur.execute("""INSERT INTO destinations (mongo_id,name,city,country,description,rating,is_available,geo_location)
        VALUES (%s,%s,%s,%s,%s,%s,%s, CASE WHEN %s IS NULL THEN NULL ELSE ST_SetSRID(ST_MakePoint(%s,%s),4326)::geography END)
        ON CONFLICT (mongo_id) DO NOTHING""",(d["mongo_id"],d["name"],d["city"],d["country"],d["description"],d["rating"],d["is_available"],d["lon"],d["lon"],d["lat"]))
    conn.commit(); cur.close(); conn.close()
    print("Apply complete")
def main():
    ap=argparse.ArgumentParser()
    ap.add_argument("--dry-run",action="store_true",default=True)
    ap.add_argument("--apply",action="store_true")
    args=ap.parse_args()
    dests=gen_destinations(150)
    if args.apply:
        apply(dests); return
    manifest={"dataset_version":"1.0","seed":SEED,"generated_at":datetime.now().isoformat(),"synthetic":True,"counts":{"destinations":len(dests),"missing_coords":sum(1 for d in dests if d["lon"] is None)}}
    os.makedirs("research/experiments",exist_ok=True)
    with open("research/experiments/dataset_manifest.json","w") as f: json.dump(manifest,f,indent=2)
    print(json.dumps(manifest,indent=2))
if __name__=="__main__":
    main()
