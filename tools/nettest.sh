#!/bin/bash
cd "$(dirname "$0")/.."; F=$PWD; export LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe
mkdir -p run-netserver run-netclient; rm -rf run-netserver/world; echo eula=true > run-netserver/eula.txt
# which mods the merged jar plays: IAF_CONTENT=both
[ -n "$IAF_CONTENT" ] && for d in run-netserver run-netclient; do mkdir -p $d/config; echo "content = \"$IAF_CONTENT\"" > $d/config/iceandfire-common.toml; done
printf 'online-mode=false\nserver-port=%s\nview-distance=6\nsimulation-distance=5\nlevel-seed=1234\nspawn-protection=0\nmax-tick-time=-1\nallow-flight=true\n' "${IAF_NETPORT:-25570}" > run-netserver/server.properties
printf 'onboardAccessibility:false\nrenderDistance:5\nsoundCategory_master:0.0\npauseOnLostFocus:false\nskipMultiplayerWarning:true\njoinedFirstServer:true\ntutorialStep:none\n' > run-netclient/options.txt
timeout 400 ./gradlew runNetserver $JEI --console=plain > build-net-s.log 2>&1 < /dev/null &
for i in $(seq 1 60); do grep -q 'Done (\|BUILD' build-net-s.log && break; sleep 2; done
timeout 300 xvfb-run -a -s '-screen 0 854x480x24' ./gradlew runNetclient $JEI --console=plain > build-net-c.log 2>&1 < /dev/null
wait
for x in s c; do echo "== $x"; grep '\[nettest\]\|BUILD' build-net-$x.log | sed 's/^.*\[nettest\] //' | cut -c1-220; grep 'ERROR\|Caused' build-net-$x.log | grep -v 'data fixer\|yggd\|UnknownHost\|SoundSys' | cut -c1-250 | head; done
