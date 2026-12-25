package com.github.alexthe666.iceandfire.selftest;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafDragonDestructionManager;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The work of a server tick (IAF_BENCH=1 tools/stresstest.sh): O the original settings without the shortcut for dragons in
 * the air (EntityDragonBase.onlyAirAround), N the same settings with it (the default), P the performance mode. All run in one server, in turns on the same mobs, so a slow moment of the machine does not count for one only.
 */
public class ModeBench {
    static final boolean ENABLED = Boolean.getBoolean("iceandfire.stress") && System.getenv("IAF_BENCH") != null;
    private static final String TURNS = "ONPPNOONPPNO";
    private static final int SETTLE = 100;
    private static final int TURN = 170;
    /** The first ticks after a switch are not counted: pauses of the other mode run out, the wall is built again */
    private static final int SKIP = 20;
    private static final BlockPos CENTER = new BlockPos(8, 200, 8);
    private static final String[] SCENES = {"idle", "breath", "farm", "myrmex", "dragons", "roost", "idle again"};

    private static int scene = -1;
    private static int t;
    private static long tickStart;
    private static final List<EntityDragonBase> DRAGONS = new ArrayList<>();
    private static final List<IafDragonDestructionManager.BreathState> BREATHS = new ArrayList<>();
    private static final List<Double> ORIGINAL = new ArrayList<>();
    private static final java.util.Map<Character, List<Double>> TICKS = new java.util.TreeMap<>();
    private static final java.util.Map<Character, Integer> BROKEN = new java.util.TreeMap<>();
    private static final StringBuilder EACH = new StringBuilder();
    private static double turnSum;

    static void onStarted(MinecraftServer server) {
        ServerLevel level = server.overworld();
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                level.setChunkForced(x, z, true);
            }
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "time set day");
        // five times as fast: only the work of a tick is measured, not the wait for the next one
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "tick rate 100");
        scene = 0;
        t = -200;
    }

    private static void mode(char mode) {
        boolean performance = mode == 'P';
        EntityDragonBase.skipAirChecks = mode != 'O';
        IafConfig.dragonBreathBlockInterval = performance ? 5 : 1;
        IafConfig.animalFearCheckInterval = performance ? 20 : 1;
        IafConfig.myrmexForagePause = performance ? 100 : 0;
        IafConfig.limitWildDragonSearchHeight = performance;
        IafConfig.farCreaturesRest = performance;
    }

    /** IAF_BENCH=survey: 20 of every creature of the mod with 20 cows, one kind after the other: which kinds cost most */
    private static final boolean SURVEY = "survey".equals(System.getenv("IAF_BENCH"));
    private static final List<EntityType<?>> KINDS = new ArrayList<>();
    private static final List<String> COSTS = new ArrayList<>();
    private static int kind = -1;
    private static final int MEASURE = System.getenv("IAF_KINDS") == null ? 200 : 1500;

    private static void survey(MinecraftServer server, ServerLevel level, double ms) {
        t++;
        if (t == 0) {
            clear(level);
            floor(level, CENTER.getY(), 32);
            if (KINDS.isEmpty()) {
                KINDS.add(vanilla("cow"));
                String only = System.getenv("IAF_KINDS");
                for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
                    if (BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals(IceAndFire.MODID) && (only == null || ("," + only + ",").contains("," + BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath() + ",")) && type.create(level, EntitySpawnReason.COMMAND) instanceof Mob) {
                        KINDS.add(type);
                    }
                }
            }
            kind++;
            if (kind == KINDS.size()) {
                COSTS.sort(Collections.reverseOrder());
                COSTS.forEach(cost -> IceAndFire.LOGGER.info("[stress] SURVEY {}", cost));
                scene = -1;
                IceAndFire.LOGGER.info("[stress] DONE ok=1 fail=0");
                server.halt(false);
                return;
            }
            for (int i = 0; i < 20; i++) {
                place(level, vanilla("cow"), CENTER.offset(-24 + (i % 5) * 12, 1, -18 + (i / 5) * 12));
                Entity entity = place(level, KINDS.get(kind), CENTER.offset(-20 + (i % 5) * 10, 1, -14 + (i / 5) * 10));
                if (entity instanceof EntityDragonBase dragon) {
                    dragon.setAgeInDays(100);
                }
            }
        } else if (t > 60) {
            ORIGINAL.add(ms);
            if (t == 60 + MEASURE) {
                long left = level.getEntitiesOfClass(Mob.class, new AABB(CENTER).inflate(150, 250, 150), e -> e.getType() == KINDS.get(kind)).size();
                COSTS.add(String.format("%7.2f ms p95 %7.2f %s, %d left", ORIGINAL.stream().mapToDouble(Double::doubleValue).average().orElse(0),
                    Double.parseDouble(p95(ORIGINAL)), BuiltInRegistries.ENTITY_TYPE.getKey(KINDS.get(kind)).getPath(), left));
                ORIGINAL.clear();
                t = -10;
            }
        }
    }

    static void onTickStart(MinecraftServer server) {
        tickStart = System.nanoTime();
        if (scene == 1 && t > 0) {
            for (int i = 0; i < DRAGONS.size(); i++) {
                EntityDragonBase dragon = DRAGONS.get(i);
                dragon.burnProgress = 40;
                IafDragonDestructionManager.breathServer(dragon, BREATHS.get(i), dragon.getX(), CENTER.getY() + 5.5, CENTER.getZ() + 18.5);
            }
        }
    }

    static void onTick(MinecraftServer server) {
        if (scene < 0) {
            return;
        }
        double ms = (System.nanoTime() - tickStart) / 1.0E6;
        ServerLevel level = server.overworld();
        if (SURVEY) {
            survey(server, level, ms);
            return;
        }
        t++;
        if (t == 0) {
            setup(level);
        }
        int in = t - SETTLE;
        if (in < 0) {
            return;
        }
        int turn = in / TURN;
        int at = in % TURN;
        if (turn < TURNS.length()) {
            char mode = TURNS.charAt(turn);
            if (at == 0) {
                mode(mode);
                turnSum = 0;
            } else if (at >= SKIP) {
                TICKS.computeIfAbsent(mode, m -> new ArrayList<>()).add(ms);
                turnSum += ms;
            }
            if (at == TURN - 1) {
                EACH.append(String.format(" %s%.2f", mode, turnSum / (TURN - SKIP)));
            }
            if (scene == 1 && at % 20 == 0) {
                // the flame always has something to break (built outside of the measured time)
                if (at >= SKIP) {
                    BROKEN.merge(mode, broken(level), Integer::sum);
                }
                wall(level);
            }
            if (scene == 3 && at % 20 == 0) {
                // workers without a hive starve
                level.getEntitiesOfClass(Mob.class, new AABB(CENTER).inflate(90)).forEach(mob -> mob.setHealth(mob.getMaxHealth()));
            }
            if (scene == 4 && at % 20 == 0) {
                for (int i = 0; i < DRAGONS.size(); i++) {
                    home(DRAGONS.get(i), i);
                }
            }
            return;
        }
        long alive = level.getEntitiesOfClass(Mob.class, new AABB(CENTER).inflate(90, 250, 90)).size();
        TICKS.forEach((mode, ticks) -> IceAndFire.LOGGER.info("[stress] BENCH {} {} average {} p95 {} ms per tick{}", SCENES[scene], mode,
            average(ticks), p95(ticks), scene == 1 ? ", blocks broken " + BROKEN.get(mode) : ""));
        IceAndFire.LOGGER.info("[stress] BENCH {} turns{}, mobs at the end {}", SCENES[scene], EACH, alive);
        TICKS.clear();
        EACH.setLength(0);
        mode('N');
        scene++;
        t = -40;
        clear(level);
        if (scene == SCENES.length) {
            scene = -1;
            IceAndFire.LOGGER.info("[stress] DONE ok=1 fail=0");
            server.halt(false);
        }
    }

    private static String average(List<Double> list) {
        return String.format("%.2f", list.stream().mapToDouble(Double::doubleValue).average().orElse(0));
    }

    private static String p95(List<Double> list) {
        List<Double> sorted = new ArrayList<>(list);
        Collections.sort(sorted);
        return String.format("%.2f", sorted.get((int) (sorted.size() * 0.95)));
    }

    private static void clear(ServerLevel level) {
        DRAGONS.clear();
        BREATHS.clear();
        level.getEntities((Entity) null, new AABB(CENTER).inflate(200, 400, 200), e -> true).forEach(Entity::discard);
    }

    /** A stone floor with a glass fence; the scenes stand on it, away from the caves and mobs of the world. */
    private static void floor(ServerLevel level, int y, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                boolean edge = Math.abs(x) == radius || Math.abs(z) == radius;
                level.setBlock(new BlockPos(CENTER.getX() + x, y, CENTER.getZ() + z), Blocks.STONE.defaultBlockState(), 2);
                for (int h = 1; h <= 3; h++) {
                    level.setBlock(new BlockPos(CENTER.getX() + x, y + h, CENTER.getZ() + z), (edge ? Blocks.GLASS : Blocks.AIR).defaultBlockState(), 2);
                }
            }
        }
    }

    private static final BlockState WALL = Blocks.DIRT.defaultBlockState();

    private static void wall(ServerLevel level) {
        level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(CENTER).inflate(90, 250, 90)).forEach(Entity::discard);
        walls(pos -> level.setBlock(pos, WALL, 2));
    }

    private static int broken(ServerLevel level) {
        int[] count = new int[1];
        walls(pos -> {
            if (level.getBlockState(pos) != WALL) {
                count[0]++;
            }
        });
        return count[0];
    }

    private static void walls(java.util.function.Consumer<BlockPos> each) {
        for (int x = -28; x <= 28; x++) {
            for (int y = 1; y <= 14; y++) {
                for (int z = 10; z <= 24; z++) {
                    each.accept(CENTER.offset(x, y, z));
                }
            }
        }
    }

    private static void setup(ServerLevel level) {
        clear(level);
        floor(level, CENTER.getY(), scene == 5 ? 80 : 32);
        if (scene == 5) {
            level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack().withSuppressedOutput(), "time set midnight");
        }
        if (scene == 1) {
            // three adult dragons breathing at a dirt wall without a break
            for (int i = 0; i < 3; i++) {
                EntityDragonBase dragon = dragon(level, IafEntityRegistry.FIRE_DRAGON.get(), CENTER.offset(-18 + i * 18, 1, -10), 125);
                dragon.setNoAi(true);
                DRAGONS.add(dragon);
                BREATHS.add(new IafDragonDestructionManager.BreathState());
            }
        } else if (scene == 2) {
            // a pen with 200 farm animals and an adult dragon next to it
            String[] animals = {"cow", "sheep", "pig", "chicken"};
            for (int i = 0; i < 200; i++) {
                place(level, vanilla(animals[i % 4]), CENTER.offset(-28 + (i % 20) * 3 - 1, 1, -26 + (i / 20) * 4));
            }
            EntityDragonBase dragon = dragon(level, IafEntityRegistry.FIRE_DRAGON.get(), CENTER.offset(0, 1, 26), 100);
            dragon.setNoAi(true);
        } else if (scene == 3) {
            for (int i = 0; i < 40; i++) {
                place(level, IafEntityRegistry.MYRMEX_WORKER.get(), CENTER.offset(-20 + (i % 8) * 6, 1, -15 + (i / 8) * 6));
            }
        } else if (scene == 5) {
            // twelve wild adults asleep in the night, apart from each other, as in a loaded area without a player near
            for (int i = 0; i < 12; i++) {
                EntityType<?> kind = i % 2 == 0 ? IafEntityRegistry.FIRE_DRAGON.get() : IafEntityRegistry.ICE_DRAGON.get();
                EntityDragonBase dragon = dragon(level, kind, CENTER.offset(-60 + (i % 4) * 40, 1, -40 + (i / 4) * 40), 100);
                dragon.setInSittingPose(true);
            }
        } else if (scene == 4) {
            // eight awake wild dragons, 120 cave mobs far below them
            floor(level, CENTER.getY() - 70, 32);
            for (int i = 0; i < 120; i++) {
                Entity mob = place(level, vanilla(i % 2 == 0 ? "zombie" : "skeleton"), CENTER.offset(-28 + (i % 12) * 5, -69, -26 + (i / 12) * 5));
                if (mob instanceof Mob cave) {
                    cave.setNoAi(true);
                }
            }
            for (int i = 0; i < 8; i++) {
                DRAGONS.add(dragon(level, IafEntityRegistry.FIRE_DRAGON.get(), CENTER, 100));
                home(DRAGONS.get(i), i);
            }
        }
    }

    private static void home(EntityDragonBase dragon, int i) {
        dragon.setInSittingPose(false);
        dragon.setHealth(dragon.getMaxHealth());
        dragon.setPos(CENTER.getX() - 24 + (i % 4) * 16, CENTER.getY() + 1, CENTER.getZ() - 12 + (i / 4) * 24);
    }

    private static EntityType<?> vanilla(String name) {
        return BuiltInRegistries.ENTITY_TYPE.getValue(ResourceLocation.withDefaultNamespace(name));
    }

    private static EntityDragonBase dragon(ServerLevel level, EntityType<?> type, BlockPos pos, int days) {
        EntityDragonBase dragon = (EntityDragonBase) place(level, type, pos);
        dragon.setAgeInDays(days);
        return dragon;
    }

    private static Entity place(ServerLevel level, EntityType<?> type, BlockPos pos) {
        Entity entity = type.create(level, EntitySpawnReason.COMMAND);
        entity.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        if (entity instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
        level.addFreshEntity(entity);
        return entity;
    }
}
