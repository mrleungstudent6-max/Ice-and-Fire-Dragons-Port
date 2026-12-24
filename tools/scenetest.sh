#!/bin/bash
# usage: scenetest.sh [hydra|late] — client scene; without argument the creature scene
cd "$(dirname "$0")/.."; F=$PWD; export SCENE_ONLY=$1 LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe
[ -z "$1" ] && unset SCENE_ONLY; R=run-scene; [ -n "$1" ] && R=run-scene2; mkdir -p $R; rm -rf $R/saves/iaf_scene* $R/screenshots
printf 'onboardAccessibility:false\nrenderDistance:6\nsimulationDistance:5\nsoundCategory_master:0.0\npauseOnLostFocus:false\nskipMultiplayerWarning:true\n' > $R/options.txt
timeout 1500 xvfb-run -a -s '-screen 0 1280x720x24' ./gradlew runScene --console=plain > build-scene-$R.log 2>&1 < /dev/null
[ -n "$1" ] && L=run-scene2 || L=run-scene; grep -h 'CHECK FAIL\|DONE\|BUILD' build-scene-$L.log | cut -c1-220
