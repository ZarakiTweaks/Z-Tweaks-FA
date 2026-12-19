#!/system/bin/sh
pm compile -a -f -m everything
pm bg-dexopt-job
