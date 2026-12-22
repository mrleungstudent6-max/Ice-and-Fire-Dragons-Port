# A world made by the original mod on (Neo)Forge 1.20.1 opened by this port: `worldcmp.py forge` (server with the original jars
# installed in build/fw, Java 17/21 on the PATH), `worldcmp.py fabric`, then nbtcmp.py lists every field that differs
import subprocess,sys,time,re,os,json
F=os.path.dirname(os.path.dirname(os.path.abspath(__file__))); S=F+'/build'; mode=sys.argv[1]
ents='fire_dragon ice_dragon lightning_dragon hippogryph gorgon pixie cyclops siren hippocampus deathworm cockatrice stymphalian_bird troll myrmex_worker myrmex_soldier myrmex_sentinel myrmex_royal myrmex_queen amphithere sea_serpent myrmex_swarmer dread_thrall dread_ghoul dread_beast dread_scuttler dread_lich dread_knight dread_horse hydra ghost dragon_egg hippogryph_egg deathworm_egg cockatrice_egg myrmex_egg dragon_skull mob_skull stone_statue'.split()
extra={'fire_dragon':'AgeTicks:1800000,Variant:1,Gender:1b,CustomName:\'"Smaug"\',Command:1,Tame:1b,Owner:[I;1,2,3,4],Items:[{Slot:0b,id:"iceandfire:dragon_bone",Count:3b},{Slot:1b,id:"iceandfire:dragonarmor_iron_0",Count:1b}],ForgeCaps:{"iceandfire:entity_data":{frozenData:{frozenTicks:90000,isFrozen:1b}}},',
 'hippogryph':'Variant:3,Chested:1b,Saddled:1b,Armor:2,Tame:1b,Owner:[I;1,2,3,4],','hydra':'HeadCount:5,','stone_statue':'TrappedEntityType:"minecraft:pig",','amphithere':'Variant:2,','sea_serpent':'Variant:4,Scale:2f,','dragon_skull':'Type:1,Stage:4,DragonAge:90,'}
blocks=sorted(x[:-5] for x in os.listdir(F+'/src/main/resources/assets/iceandfire/blockstates') if x!='tinkers_fluid.json')
items=sorted(x[:-5] for x in os.listdir(F+'/src/main/resources/assets/iceandfire/models/item'))
be={'pixie_jar_1':'{HasPixie:1b,PixieType:1,HasProduced:1b,PixieOwnerUUID:[I;1,2,3,4],Items:[{Slot:0b,id:"iceandfire:pixie_dust",Count:1b}]}','lectern':'{Items:[{Slot:0b,id:"iceandfire:bestiary",Count:1b,tag:{Pages:[I;0,1,4]}}]}','podium_oak':'{Items:[{Slot:0b,id:"iceandfire:dragonegg_red",Count:1b}]}','dragonforge_fire_core':'{CookTime:40s,Items:[{Slot:0b,id:"minecraft:iron_ingot",Count:9b}]}','pixie_house_birch':'{HasPixie:1b,PixieType:2,TamedPixie:1b,PixieOwnerUUID:[I;1,2,3,4]}','egginice':'{Color:4b,Age:77}'}
def pos(i): return (i%12)*16+8,(i//12)*16+8
def bpos(i): return (i%30)*3+4,-58,(i//30)*3+80
env=dict(os.environ)
if mode=='forge':
    os.system(f'rm -rf {S}/fw/world'); p=subprocess.Popen(['sh','run.sh','nogui'],cwd=S+'/fw',stdin=subprocess.PIPE,stdout=open(S+'/wc-forge.log','w'),stderr=subprocess.STDOUT,env=env); log=S+'/wc-forge.log'
else:
    os.system(f'rm -rf {F}/run-prodserver/world; cp -r {S}/fw/world {F}/run-prodserver/; cp {S}/fw/server.properties {F}/run-prodserver/')
    p=subprocess.Popen(['./gradlew','prodServer','--no-daemon','--console=plain'],cwd=F,stdin=subprocess.PIPE,stdout=open(S+'/wc-fabric.log','w'),stderr=subprocess.STDOUT,env=env); log=S+'/wc-fabric.log'
for _ in range(120):
    time.sleep(2)
    if 'Done (' in open(log).read() or p.poll() is not None: break
def c(x): p.stdin.write((x+'\n').encode()); p.stdin.flush()
if mode=='forge':
    for r in ('doMobSpawning false','randomTickSpeed 0','doDaylightCycle false','doWeatherCycle false','mobGriefing false'): c('gamerule '+r)
    c('time set 18000'); c('forceload add 0 0 191 79'); c('forceload add 0 80 191 159'); time.sleep(6)
    for i,e in enumerate(ents):
        x,z=pos(i); c(f'summon iceandfire:{e} {x} -60 {z} {{{extra.get(e,"")}NoAI:1b,PersistenceRequired:1b,Invulnerable:1b,Tags:["t_{e}"]}}')
    for i,b in enumerate(blocks):
        x,y,z=bpos(i); c(f'setblock {x} {y-1} {z} minecraft:grass_block'); c(f'setblock {x} {y} {z} iceandfire:{b}{be.get(b,"")}')
    for i in range(0,len(items),27):
        n=','.join('{Slot:%db,id:"iceandfire:%s",Count:1b}'%(j,x) for j,x in enumerate(items[i:i+27])); c(f'setblock {i//27*2+4} -58 120 minecraft:barrel{{Items:[{n}]}}')
    time.sleep(5)
else: time.sleep(8)
for e in ents: c(f'data get entity @e[tag=t_{e},limit=1]')
for i,b in enumerate(blocks):
    x,y,z=bpos(i); c(f'execute if block {x} {y} {z} iceandfire:{b} run say B {b}'); c(f'data get block {x} {y} {z}')
for i in range(0,len(items),27): c(f'data get block {i//27*2+4} -58 120')
time.sleep(4); c('save-all flush'); time.sleep(3); c('stop'); p.stdin.close(); p.wait()
print(mode,'done',len(ents),len(blocks),len(items))
