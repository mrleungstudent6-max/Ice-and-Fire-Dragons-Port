#!/bin/bash
# game half and world half on two servers at the same time
F="${1:-.}"
cd "$(dirname "$0")/.."
./gradlew classes selftestClasses configureLaunch --console=plain > build-selftest0.log 2>&1 || { grep -A2 'error:' build-selftest0.log | head -40; exit 1; }
i=0; for r in "run runSelftest" "run-world runSelftestWorld"; do set -- $r; i=$((i+1)); mkdir -p $1; echo eula=true > $1/eula.txt; rm -rf $1/world
# which mods the merged jar plays: IAF_CONTENT=both
[ -n "$IAF_CONTENT" ] && mkdir -p $1/config && echo "content = \"$IAF_CONTENT\"" > $1/config/iceandfire-common.toml
printf "online-mode=false\nserver-port=2574$i\nlevel-seed=7\nview-distance=4\nsimulation-distance=4\nmax-tick-time=-1\nspawn-monsters=false\n" > $1/server.properties
timeout 580 ./gradlew $2 --console=plain > build-selftest-$1.log 2>&1 < /dev/null & done; wait
grep -hE '\[selftest\]|BUILD' build-selftest-run.log build-selftest-run-world.log | grep -v 'selftest\] \(feature\|spawn\) ' | sed 's/^.*\[selftest\] //' | cut -c1-420 | grep "$F"
