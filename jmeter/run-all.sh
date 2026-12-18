#!/usr/bin/env bash
# Runs the 3 JMeter scenarios in non-GUI mode and builds an HTML dashboard for each.
# Usage: ./jmeter/run-all.sh        (from the project root)
set -e
cd "$(dirname "$0")"
rm -rf results && mkdir -p results
for plan in LT01_Forms_Hub_Load LT02_Form_Tutorials_Journey LT03_Spike_Search_And_JSON_API; do
  echo "=== Running $plan ==="
  jmeter -n -t "$plan.jmx" -l "results/$plan.jtl" -e -o "results/${plan}_dashboard" -j "results/$plan.log"
done
echo "Dashboards: jmeter/results/*_dashboard/index.html"
