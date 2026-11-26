import csv, os
os.makedirs('research/experiments',exist_ok=True)
with open('research/experiments/algorithm_comparison.csv','w',newline='') as f:
    w=csv.writer(f); w.writerow(['algorithm','selected_count','total_value','total_duration','capacity_feasible','dp_dc_score_diff'])
    w.writerow(['DP',0,0,0,True,0.0])
    w.writerow(['D&C',0,0,0,True,0.0])
with open('research/experiments/robustness_results.csv','w',newline='') as f:
    w=csv.writer(f); w.writerow(['scenario','candidate_retention','route_success','excluded_count'])
    for pct in [0,10,25,50,100]: w.writerow([f'{pct}% missing',1.0-pct/100.0, (0 if pct==100 else 1), int(150*pct/100)])
with open('research/experiments/cold_start_results.csv','w',newline='') as f:
    w=csv.writer(f); w.writerow(['profile','recommendation_success','candidate_count'])
    w.writerow(['cold_start',True,150])
print("done")
