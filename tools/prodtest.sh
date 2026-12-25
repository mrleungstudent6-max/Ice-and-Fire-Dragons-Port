#!/bin/bash
# The finished jar + Fabric API (and JEI in the client) in a real, not a dev, 1.18.2 server and client: the client joins the
# server, a dragon is summoned there; screenshots of the main menu and the game in run-prodclient. Needs Xvfb, ImageMagick and xdotool.
cd "$(dirname "$0")/.."
PORT=25580 LOADER=0.19.4
export LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe
mkdir -p run-prodserver run-prodclient; rm -rf run-prodserver/world run-prodclient/*.png
echo eula=true > run-prodserver/eula.txt
printf "online-mode=false\nserver-port=$PORT\nview-distance=6\nspawn-protection=0\nlevel-type=flat\n" > run-prodserver/server.properties
printf 'onboardAccessibility:false\nrenderDistance:5\nsoundCategory_master:0.0\npauseOnLostFocus:false\nskipMultiplayerWarning:true\ntutorialStep:none\n' > run-prodclient/options.txt
./gradlew build -Ploader_version=$LOADER --console=plain -q || exit 1
rm -f build/prodserver.in; mkfifo build/prodserver.in
timeout 400 ./gradlew prodServer -Pwith_jei -Ploader_version=$LOADER --no-daemon --console=plain > build-prodserver.log 2>&1 < build/prodserver.in &
exec 3> build/prodserver.in
for i in $(seq 90); do grep -q 'Done (\|BUILD' build-prodserver.log && break; sleep 2; done
Xvfb :77 -screen 0 1280x720x24 > /dev/null 2>&1 & X=$!
# through the menu as a player does: with --server this version joins before its shaders are loaded, and crashes (also without mods)
python3 - $PORT <<'PY'
import struct, sys
s = lambda t: struct.pack('>H', len(t)) + t.encode()
open('run-prodclient/servers.dat', 'wb').write(b'\x0a' + s('') + b'\x09' + s('servers') + b'\x0a' + struct.pack('>i', 1) + b'\x08' + s('name') + s('test') + b'\x08' + s('ip') + s('127.0.0.1:' + sys.argv[1]) + b'\0\0')
PY
DISPLAY=:77 timeout 300 ./gradlew prodClient -Pwith_jei -Ploader_version=$LOADER --no-daemon --console=plain > build-prodclient.log 2>&1 < /dev/null &
for i in $(seq 45); do grep -q 'atlas/mob_effects' build-prodclient.log && break; sleep 2; done; sleep 6
DISPLAY=:77 xdotool mousemove 638 404 click 1; sleep 3
DISPLAY=:77 xdotool mousemove 640 216 click --repeat 2 --delay 120 1
for i in $(seq 20); do grep -q 'joined the game' build-prodserver.log && break; sleep 2; done
echo 'gamemode creative @a' >&3
echo 'execute at @p run tp @p ~ ~ ~ 0 5' >&3
echo 'execute at @p run summon iceandfire:fire_dragon ~ ~ ~14 {AgeTicks:1800000,NoAI:1b}' >&3
echo 'item replace entity @p weapon.mainhand with iceandfire:dragonsteel_fire_sword' >&3; sleep 15
# the ghost chest (its texture is in the chest atlas) and a banner of the mod
echo 'execute at @p run setblock ~-2 ~ ~5 iceandfire:ghost_chest[facing=north]' >&3
echo 'execute at @p run setblock ~-4 ~ ~5 iceandfire:ghost_chest[facing=north,type=left]' >&3
echo 'execute at @p run setblock ~-5 ~ ~5 iceandfire:ghost_chest[facing=north,type=right]' >&3
echo 'execute at @p run setblock ~2 ~ ~5 minecraft:white_banner[rotation=8]{Patterns:[{Color:14,Pattern:"iceandfire.iceandfire_fire"}]}' >&3; sleep 3
echo 'execute as @e[type=iceandfire:fire_dragon] run say DRAGON_OK' >&3; sleep 2
DISPLAY=:77 import -window root run-prodclient/game.png
echo stop >&3; exec 3>&-; sleep 8
DISPLAY=:77 import -window root run-prodclient/after.png
pkill -f "$PWD/run-prodclient" ; sleep 3
# the main menu
DISPLAY=:77 timeout 60 ./gradlew prodClient -Pwith_jei -Ploader_version=$LOADER --no-daemon --console=plain > build-prodclient-menu.log 2>&1 < /dev/null &
for i in $(seq 25); do grep -q 'minecraft:textures/atlas/mob_effects' build-prodclient-menu.log && break; sleep 2; done; sleep 8
DISPLAY=:77 import -window root run-prodclient/menu.png
pkill -f "$PWD/run-prodclient"; sleep 2; kill $X; wait
for f in build-prod*.log; do echo "== $f"; grep -a 'Done (\|joined\|DRAGON_OK\|Summoned\|\[JEI\].*lugin' $f | cut -c1-200 | head; grep -a 'ERROR\|FATAL\|Exception' $f | grep -v 'data fixer\|yggdrasil\|UnknownHost' | cut -c1-220 | sort | uniq -c | head -15; done
