package com.github.alexthe666.iceandfire.selftest;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.config.ConfigHolder;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import com.github.alexthe666.iceandfire.entity.EntityStoneStatue;
import com.github.alexthe666.iceandfire.entity.IafDragonDestructionManager;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.entity.ai.DragonAITargetNonTamed;
import com.github.alexthe666.iceandfire.entity.ai.MyrmexAIForage;
import com.github.alexthe666.iceandfire.entity.ai.VillagerAIFearUntamed;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforgeInput;
import com.github.alexthe666.iceandfire.entity.util.FarRest;
import com.github.alexthe666.iceandfire.entity.util.IafAttackRules;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The performance mode and the options of "Original Behaviour": what the defaults do and what each setting changes. */
final class OptionsTest {
    private OptionsTest() {
    }

    private static void check(String name, boolean result, Object detail) {
        SelfTest.check(name, result, detail);
    }

    static void run(ServerLevel level, TestPlayer player, BlockPos base) {
        try {
            config();
            inspect(level, base.offset(0, 20, 0));
            // more than 64 blocks away: a player near keeps the creatures awake
            player.setPos(base.getX() + 100, base.getY(), base.getZ());
            rest(level, base.offset(0, 20, 0));
            player.setPos(base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
            boolean near = restTicks(level, base, () -> dragon(level), m -> { }, true) == 0;
            check("a player near keeps wild dragons awake", near, near);
            breath(level, base.offset(0, 20, 0));
            forage(level, base.offset(0, 20, 0));
            fear(level, base);
            // high enough that the platform does not hide the mobs below
            search(level, player, base.offset(0, 55, 0));
            chainCheck(level, player, base);
            protection(level, player, base);
        } finally {
            IafConfig.bakeServer(null);
        }
    }

    private static String settings() {
        return IafConfig.dragonBreathBlockInterval + " " + IafConfig.animalFearCheckInterval + " " + IafConfig.myrmexForagePause + " " + IafConfig.limitWildDragonSearchHeight + " "
            + letter(IafConfig.chainsBindPlayers) + letter(IafConfig.chainsBindOthersPets) + letter(IafConfig.gorgonHeadRespectsProtection) + letter(IafConfig.gorgonHeadBlockedByBlocks)
            + letter(IafConfig.cockatriceScepterRespectsProtection) + letter(IafConfig.fixDragonChainCheck) + letter(IafConfig.dragonForgeIgnoresWildDragons) + letter(IafConfig.farCreaturesRest);
    }

    private static char letter(boolean value) {
        return value ? 't' : 'f';
    }

    private static void config() {
        var c = ConfigHolder.SERVER;
        IafConfig.bakeServer(null);
        String off = settings();
        c.performanceMode.set(true);
        IafConfig.bakeServer(null);
        String on = settings();
        c.dragonBreathBlockInterval.set(10);
        IafConfig.bakeServer(null);
        String lighter = settings();
        c.dragonBreathBlockInterval.set(1);
        c.performanceMode.set(false);
        IafConfig.bakeServer(null);
        String again = settings();
        check("defaults are the original behaviour", off.equals("1 1 0 false ttffffff"), off);
        check("performance mode", on.equals("5 20 100 true ttffffft") && lighter.equals("10 20 100 true ttffffft") && again.equals(off),
            "on " + on + ", on with breath interval 10 " + lighter + ", off again " + again);
    }

    private static EntityDragonBase dragon(ServerLevel level) {
        EntityDragonBase dragon = IafEntityRegistry.FIRE_DRAGON.get().create(level);
        dragon.setAgeInDays(80);
        return dragon;
    }

    private static BlockPos at(double x, double y, double z) {
        return new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
    }

    private static void put(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 2);
    }

    private static void inspect(ServerLevel level, BlockPos pos) {
        EntityDragonBase dragon = IafEntityRegistry.ICE_DRAGON.get().create(level);
        dragon.setAgeInDays(100);
        dragon.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        AABB box = dragon.getBoundingBox();
        boolean clear = dragon.onlyAirAround();
        List<BlockPos> spots = List.of(at(box.minX, box.minY, box.minZ), at(box.maxX, box.maxY, box.maxZ), at(box.maxX, box.minY, box.minZ), at(box.getCenter().x, box.getCenter().y, box.getCenter().z));
        int found = 0;
        for (BlockPos spot : spots) {
            put(level, spot, Blocks.COBWEB);
            found += dragon.onlyAirAround() ? 0 : 1;
            put(level, spot, Blocks.AIR);
        }
        BlockPos outside = at(box.maxX + 1.01, box.maxY, box.maxZ);
        put(level, outside, Blocks.COBWEB);
        boolean ignored = dragon.onlyAirAround();
        put(level, outside, Blocks.AIR);
        dragon.discard();
        check("a dragon finds every block in its body, air alone is skipped", clear && found == spots.size() && ignored, "air " + clear + ", webs found " + found + " of " + spots.size() + ", web outside ignored " + ignored);
    }

    /** Ticks out of 790 in which a creature on the ground rests; what: one thing that must keep it awake */
    private static int restTicks(ServerLevel level, BlockPos pos, Supplier<? extends Mob> create, Consumer<Mob> what, boolean on) {
        IafConfig.farCreaturesRest = on;
        Mob mob = create.get();
        mob.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        int rests = 0;
        for (int i = 0; i < 790; i++) {
            mob.tickCount = 100 + i;
            mob.setOnGround(true);
            mob.setDeltaMovement(0, -0.0784, 0);
            what.accept(mob);
            rests += FarRest.rests(mob) ? 1 : 0;
        }
        mob.discard();
        IafConfig.farCreaturesRest = false;
        return rests;
    }

    private static void rest(ServerLevel level, BlockPos pos) {
        Supplier<EntityDragonBase> dragon = () -> dragon(level);
        int off = restTicks(level, pos, dragon, m -> { }, false);
        int on = restTicks(level, pos, dragon, m -> { }, true);
        int worker = restTicks(level, pos, () -> IafEntityRegistry.MYRMEX_WORKER.get().create(level), m -> { }, true);
        Cow other = EntityType.COW.create(level);
        other.setPos(pos.getX() + 3, pos.getY(), pos.getZ());
        int target = restTicks(level, pos, dragon, m -> m.setTarget(other), true);
        int hurt = restTicks(level, pos, dragon, m -> m.hurtTime = 1, true);
        int moves = restTicks(level, pos, dragon, m -> m.setDeltaMovement(0.1, 0, 0), true);
        int air = restTicks(level, pos, dragon, m -> m.setOnGround(false), true);
        int fire = restTicks(level, pos, () -> IafEntityRegistry.ICE_DRAGON.get().create(level), m -> m.setRemainingFireTicks(20), true);
        // real ticks: the dragon grows by every tick, a tame one is awake
        EntityDragonBase wild = dragon.get(), tame = dragon.get();
        tame.setTame(true);
        int[] rests = new int[2], grown = new int[2];
        IafConfig.farCreaturesRest = true;
        for (int k = 0; k < 2; k++) {
            EntityDragonBase d = k == 0 ? wild : tame;
            int age = d.getAgeInTicks();
            d.setNoAi(true);
            d.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            for (int i = 0; i < 158; i++) {
                d.tickCount = 100 + i;
                d.setOnGround(true);
                d.tick();
                rests[k] += d.isResting() ? 1 : 0;
            }
            grown[k] = d.getAgeInTicks() - age;
            d.discard();
        }
        IafConfig.farCreaturesRest = false;
        check("far creatures rest in performance mode only", off == 0 && on == 590 && worker == 590 && target + hurt + moves + air + fire == 0 && rests[0] >= 40 && rests[1] == 0 && grown[0] == 158 && grown[1] == 158,
            "off " + off + ", on " + on + ", worker " + worker + " of 790; with target " + target + ", hurt " + hurt + ", moving " + moves + ", in air " + air + ", on fire " + fire
                + "; real ticks: wild " + rests[0] + ", tame " + rests[1] + " of 158, grown " + grown[0] + " / " + grown[1]);
    }

    private static void wall(ServerLevel level, BlockPos wall, boolean dirt) {
        for (BlockPos pos : BlockPos.betweenClosed(wall.offset(-5, -5, -5), wall.offset(5, 6, 5))) {
            boolean inside = Math.abs(pos.getX() - wall.getX()) <= 4 && Math.abs(pos.getY() - wall.getY()) <= 4 && Math.abs(pos.getZ() - wall.getZ()) <= 4;
            level.setBlock(pos, (dirt && inside ? Blocks.DIRT : Blocks.AIR).defaultBlockState(), 2);
        }
    }

    private static int changed(ServerLevel level, BlockPos wall) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(wall.offset(-4, -4, -4), wall.offset(4, 4, 4))) {
            count += level.getBlockState(pos).is(Blocks.DIRT) ? 0 : 1;
        }
        return count;
    }

    /** One hit a tick on a block of dirt, the game time moved on by hand: which ticks change blocks, and how many */
    private static void breath(ServerLevel level, BlockPos pos) {
        ServerLevelData data = (ServerLevelData) level.getLevelData();
        long start = level.getGameTime();
        int[] total = new int[2];
        int[] flames = new int[2];
        String[] ticks = new String[2];
        try {
            for (int k = 0; k < 2; k++) {
                IafConfig.dragonBreathBlockInterval = k == 0 ? 1 : 5;
                EntityDragonBase dragon = dragon(level);
                dragon.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() - 12.5);
                StringBuilder each = new StringBuilder();
                for (int t = 0; t < 13; t++) {
                    data.setGameTime(start + t);
                    wall(level, pos, true);
                    IafDragonDestructionManager.destroyAreaBreath(level, pos, dragon);
                    each.append(changed(level, pos) > 0 ? 'x' : '.');
                }
                ticks[k] = each.toString();
                // the work of 30 ticks on one wall: as much is broken in the end
                data.setGameTime(start + 100);
                wall(level, pos, true);
                for (int t = 0; t <= 30; t++) {
                    data.setGameTime(start + 100 + t);
                    IafDragonDestructionManager.destroyAreaBreath(level, pos, dragon);
                }
                total[k] = changed(level, pos);
                wall(level, pos, false);
                // a forge input is heated on every tick
                int count = k;
                put(level, pos.above(), IafBlockRegistry.DRAGONFORGE_FIRE_INPUT.get());
                TileEntityDragonforgeInput input = new TileEntityDragonforgeInput(pos.above(), level.getBlockState(pos.above())) {
                    @Override
                    public void onHitWithFlame() {
                        flames[count]++;
                    }
                };
                level.setBlockEntity(input);
                for (int t = 0; t < 7; t++) {
                    data.setGameTime(start + 200 + t);
                    IafDragonDestructionManager.destroyAreaBreath(level, pos, dragon);
                }
                level.removeBlock(pos.above(), false);
                dragon.discard();
            }
        } finally {
            IafConfig.dragonBreathBlockInterval = 1;
            data.setGameTime(start);
            wall(level, pos, false);
        }
        check("dragon breath changes blocks every tick, by config every 5 ticks", ticks[0].equals("xxxxxxxxxxxxx") && ticks[1].equals("x....x....x.."), ticks[0] + " / " + ticks[1]);
        check("the breath breaks as much with the interval", total[0] > 40 && Math.abs(total[0] - total[1]) <= total[0] / 5, total[0] + " blocks / " + total[1]);
        check("the breath heats a forge on every tick", flames[0] == 7 && flames[1] == 7, flames[0] + " / " + flames[1] + " of 7");
    }

    private static boolean seesFood(EntityMyrmexWorker worker, MyrmexAIForage goal) {
        worker.getNavigation().stop();
        worker.setWaitTicks(0);
        worker.keepSearching = true;
        goal.canUse();
        return !worker.keepSearching;
    }

    private static void forage(ServerLevel level, BlockPos pos) {
        ServerLevelData data = (ServerLevelData) level.getLevelData();
        long start = level.getGameTime();
        boolean ignoreDaytime = IafConfig.myrmexHiveIgnoreDaytime;
        IafConfig.myrmexHiveIgnoreDaytime = true;
        BlockPos food = pos.offset(3, 0, 0);
        try {
            for (int pause : new int[]{0, 100}) {
                IafConfig.myrmexForagePause = pause;
                EntityMyrmexWorker worker = IafEntityRegistry.MYRMEX_WORKER.get().create(level);
                worker.setGrowthStage(2);
                worker.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                level.addFreshEntity(worker);
                MyrmexAIForage goal = new MyrmexAIForage(worker, Integer.MAX_VALUE);
                data.setGameTime(start);
                boolean empty = !seesFood(worker, goal);
                put(level, food, Blocks.OAK_LEAVES);
                data.setGameTime(start + 1);
                boolean next = seesFood(worker, goal);
                if (pause == 0) {
                    check("myrmex worker sees new food on the next tick", empty && next, "empty search " + empty + ", next tick " + next);
                } else {
                    data.setGameTime(start + 99);
                    boolean during = seesFood(worker, goal);
                    worker.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 6.5);
                    boolean moved = seesFood(worker, goal);
                    put(level, food, Blocks.AIR);
                    boolean emptyAgain = !seesFood(worker, goal);
                    put(level, food, Blocks.OAK_LEAVES);
                    data.setGameTime(start + 300);
                    boolean after = seesFood(worker, goal);
                    check("myrmex worker pauses after an empty search (config)", empty && !next && !during && moved && emptyAgain && after,
                        "empty search " + empty + ", next tick " + next + ", tick 99 " + during + ", walked away " + moved + ", empty again " + emptyAgain + ", after 201 ticks " + after);
                }
                put(level, food, Blocks.AIR);
                worker.discard();
            }
        } finally {
            IafConfig.myrmexForagePause = 0;
            IafConfig.myrmexHiveIgnoreDaytime = ignoreDaytime;
            put(level, food, Blocks.AIR);
            data.setGameTime(start);
        }
    }

    private static <T extends Entity> T spawn(ServerLevel level, EntityType<T> type, double x, double y, double z) {
        T entity = type.create(level);
        entity.setPos(x, y, z);
        level.addFreshEntity(entity);
        return entity;
    }

    private static void fear(ServerLevel level, BlockPos base) {
        Cow cow = spawn(level, EntityType.COW, base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
        Entity feared = spawn(level, EntityType.PIG, base.getX() + 3.5, base.getY(), base.getZ() + 0.5);
        int[] asked = {0};
        VillagerAIFearUntamed goal = new VillagerAIFearUntamed(cow, LivingEntity.class, 30, 1.0D, 0.5D, e -> {
            asked[0]++;
            return e == feared;
        });
        goal.canUse();
        int once = asked[0];
        goal.canUse();
        check("animals look for feared mobs without a delay", once > 0 && asked[0] == 2 * once, "searched " + once + ", with the second " + asked[0]);
        asked[0] = 0;
        IafConfig.animalFearCheckInterval = 20;
        goal.canUse();
        int first = asked[0];
        goal.canUse();
        IafConfig.animalFearCheckInterval = 1;
        check("animals look for feared mobs once a second (config)", first > 0 && asked[0] == first, "searched " + first + ", with the second " + asked[0]);
        cow.discard();
        feared.discard();
    }

    private static final class Search extends DragonAITargetNonTamed<LivingEntity> {
        private Search(EntityDragonBase dragon, Entity a, Entity b, Entity c) {
            super(dragon, LivingEntity.class, false, e -> e == a || e == b || e == c);
        }

        private LivingEntity search() {
            this.target = null;
            this.findTarget();
            return this.target;
        }
    }

    private static void search(ServerLevel level, TestPlayer player, BlockPos base) {
        EntityDragonBase dragon = IafEntityRegistry.FIRE_DRAGON.get().create(level);
        dragon.setPos(base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
        level.addFreshEntity(dragon);
        Entity below = spawn(level, EntityType.PIG, base.getX() + 2.5, base.getY() - 50, base.getZ() + 0.5);
        Entity near = EntityType.PIG.create(level);
        LivingEntity whole = new Search(dragon, below, near, null).search();
        IafConfig.limitWildDragonSearchHeight = true;
        LivingEntity deep = new Search(dragon, below, near, null).search();
        near.setPos(base.getX() + 4.5, base.getY() - 6, base.getZ() + 0.5);
        level.addFreshEntity(near);
        LivingEntity close = new Search(dragon, below, near, null).search();
        player.setPos(base.getX() + 0.5, base.getY() + 50, base.getZ() + 0.5);
        LivingEntity high = new Search(dragon, below, player, null).search();
        LivingEntity nearer = new Search(dragon, below, near, player).search();
        // asleep in performance mode: a player next to it is found, a mob farther away is not looked for
        IafConfig.farCreaturesRest = true;
        dragon.setInSittingPose(true);
        boolean sleeps = dragon.isSleeping();
        player.setPos(base.getX() + 3.5, base.getY(), base.getZ() + 0.5);
        LivingEntity wakes = new Search(dragon, player, null, null).search();
        IafConfig.farCreaturesRest = false;
        IafConfig.limitWildDragonSearchHeight = false;
        player.setPos(base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
        check("wild dragon searches its whole range, by config 32 blocks up and down for mobs only", whole == below && deep == null && close == near && high == player && nearer == near && wakes == player,
            "below " + name(whole) + ", by config " + name(deep) + ", near " + name(close) + ", player high above " + name(high) + ", mob nearer than the player " + name(nearer) + ", player at a dragon asleep (" + sleeps + ") " + name(wakes));
        dragon.discard();
        below.discard();
        near.discard();
    }

    private static String name(LivingEntity entity) {
        return entity == null ? "none" : entity.getName().getString();
    }

    private static void chainCheck(ServerLevel level, TestPlayer player, BlockPos base) {
        EntityDragonBase dragon = IafEntityRegistry.FIRE_DRAGON.get().create(level);
        dragon.setPos(base.getX() + 0.5, base.getY(), base.getZ() - 5.5);
        level.addFreshEntity(dragon);
        BlockPos forge = base.offset(2, 1, -6);
        level.setBlockAndUpdate(forge, IafBlockRegistry.DRAGONFORGE_FIRE_INPUT.get().defaultBlockState());
        StringBuilder lands = new StringBuilder(), skips = new StringBuilder(), lured = new StringBuilder();
        try {
            var lure = TileEntityDragonforgeInput.class.getDeclaredMethod("lureDragons");
            lure.setAccessible(true);
            for (int k = 0; k < 4; k++) {
                IafConfig.fixDragonChainCheck = IafConfig.dragonForgeIgnoresWildDragons = k >= 2;
                if (k % 2 == 1) {
                    EntityDataProvider.getCapability(dragon).ifPresent(data -> data.chainData.attachChain(player));
                }
                dragon.flyTicks = 200;
                dragon.flyProgress = 20;
                lands.append(dragon.doesWantToLand() ? 'y' : 'n');
                skips.append(dragon.skipsStuckHandling() ? 'y' : 'n');
                dragon.flyTicks = 0;
                dragon.flyProgress = 0;
                dragon.burningTarget = null;
                lure.invoke(level.getBlockEntity(forge));
                lured.append(dragon.burningTarget != null ? 'y' : 'n');
                EntityDataProvider.getCapability(dragon).ifPresent(data -> data.chainData.clearChains());
            }
        } catch (ReflectiveOperationException e) {
            lured.append(e);
        } finally {
            IafConfig.fixDragonChainCheck = IafConfig.dragonForgeIgnoresWildDragons = false;
            level.removeBlock(forge, false);
            dragon.discard();
        }
        check("chain check and dragon forge, by default and by config", lands.toString().equals("ynny") && skips.toString().equals("ynyy") && lured.toString().equals("ynny"),
            "free, chained (default), free, chained (config): lands early " + lands + ", not freed when stuck " + skips + ", lured by the forge " + lured);
    }

    private static boolean chained(LivingEntity who, Entity to) {
        boolean[] result = new boolean[1];
        EntityDataProvider.getCapability(who).ifPresent(data -> {
            result[0] = data.chainData.isChainedTo(to);
            data.chainData.clearChains();
        });
        return result[0];
    }

    /** The mob in front of the player becomes stone by the gorgon head */
    private static boolean stone(ServerLevel level, TestPlayer player, BlockPos base, LivingEntity mob) {
        ItemStack head = new ItemStack(IafItemRegistry.GORGON_HEAD.get());
        head.setTag(new CompoundTag());
        look(player, base, base.getY());
        head.getItem().releaseUsing(head, level, player, 0);
        List<EntityStoneStatue> statues = level.getEntitiesOfClass(EntityStoneStatue.class, new AABB(base).inflate(12));
        statues.forEach(Entity::discard);
        return mob.isRemoved() && !statues.isEmpty();
    }

    private static void look(TestPlayer player, BlockPos base, double y) {
        player.setPos(base.getX() + 0.5, y, base.getZ() + 0.5);
        player.setYRot(-90);
        player.setYHeadRot(-90);
        player.setXRot(0);
    }

    private static Wolf pet(ServerLevel level, BlockPos base, UUID owner) {
        Wolf wolf = spawn(level, EntityType.WOLF, base.getX() + 6.5, base.getY() + 1, base.getZ() + 0.5);
        wolf.setTame(true);
        wolf.setOwnerUUID(owner);
        return wolf;
    }

    private static void protection(ServerLevel level, TestPlayer player, BlockPos base) {
        Item chain = IafItemRegistry.CHAIN.get();
        Wolf foreign = pet(level, base, UUID.randomUUID()), own = pet(level, base, player.getUUID());
        TestPlayer other = new TestPlayer(level, "iaf_other");
        StringBuilder bound = new StringBuilder();
        for (int k = 0; k < 2; k++) {
            IafConfig.chainsBindPlayers = IafConfig.chainsBindOthersPets = k == 0;
            for (LivingEntity target : List.of(other, foreign, own)) {
                InteractionResult result = chain.interactLivingEntity(new ItemStack(chain), player, target, InteractionHand.MAIN_HAND);
                bound.append(chained(target, player) && result != InteractionResult.PASS ? 'y' : 'n');
            }
        }
        IafConfig.chainsBindPlayers = IafConfig.chainsBindOthersPets = true;
        check("chains on players and others' pets, by config not", bound.toString().equals("yyynny"), "player, other's pet, own pet (default), then by config: " + bound);
        own.discard();
        foreign.discard();

        // walls
        BlockPos wall = base.offset(3, 1, 0);
        StringBuilder walls = new StringBuilder();
        for (int k = 0; k < 3; k++) {
            IafConfig.gorgonHeadBlockedByBlocks = k > 0;
            if (k < 2) {
                put(level, wall, Blocks.STONE);
                put(level, wall.above(), Blocks.STONE);
            }
            LivingEntity pig = spawn(level, EntityType.PIG, base.getX() + 6.5, base.getY() + 1, base.getZ() + 0.5);
            walls.append(stone(level, player, base, pig) ? 'y' : 'n');
            pig.discard();
            put(level, wall, Blocks.AIR);
            put(level, wall.above(), Blocks.AIR);
        }
        IafConfig.gorgonHeadBlockedByBlocks = false;
        check("gorgon head through walls, by config not", walls.toString().equals("yny"), "wall (default), wall (config), no wall (config): " + walls);

        // pets
        StringBuilder stones = new StringBuilder();
        for (int k = 0; k < 3; k++) {
            IafConfig.gorgonHeadRespectsProtection = k > 0;
            Wolf wolf = pet(level, base, k == 2 ? player.getUUID() : UUID.randomUUID());
            stones.append(stone(level, player, base, wolf) ? 'y' : 'n');
            wolf.discard();
        }
        IafConfig.gorgonHeadRespectsProtection = false;
        check("gorgon head on others' pets, by config not", stones.toString().equals("yny"), "other's pet (default), other's pet (config), own pet (config): " + stones);

        StringBuilder beams = new StringBuilder();
        for (int k = 0; k < 4; k++) {
            IafConfig.cockatriceScepterRespectsProtection = k > 0 && k < 3;
            LivingEntity target = k == 1 ? pet(level, base, UUID.randomUUID()) : spawn(level, EntityType.COW, base.getX() + 6.5, base.getY() + 1, base.getZ() + 0.5);
            Item scepter = IafItemRegistry.ITEM_COCKATRICE_SCEPTER.get();
            look(player, base, target.getEyeY() - player.getEyeHeight());
            player.tickCount = 20;
            scepter.onUseTick(level, player, new ItemStack(scepter), 1);
            beams.append(target.hasEffect(MobEffects.WITHER) ? 'y' : 'n');
            var source = target.getLastDamageSource();
            beams.append(source == null ? '-' : source.getEntity() == player ? 'p' : 'w');
            EntityDataProvider.getCapability(player).ifPresent(data -> data.miscData.getTargetedByScepter().clear());
            target.discard();
        }
        IafConfig.cockatriceScepterRespectsProtection = false;
        check("cockatrice scepter by default and by config", beams.toString().equals("ywn-ypyw"), "cow (default), other's pet (config), cow (config), cow (default): " + beams);
        boolean refused = refusal(level, player);
        check("a claim mod can refuse the attack", refused, refused);
        look(player, base, base.getY());
    }

    private static boolean refusal(ServerLevel level, TestPlayer player) {
        Cow cow = EntityType.COW.create(level);
        boolean before = IafAttackRules.mayHarm(player, cow);
        REFUSE[0] = true;
        boolean after = IafAttackRules.mayHarm(player, cow);
        REFUSE[0] = false;
        return before && !after;
    }

    private static final boolean[] REFUSE = new boolean[1];

    static {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.AttackEntityEvent event) -> {
            if (REFUSE[0]) {
                event.setCanceled(true);
            }
        });
    }
}
