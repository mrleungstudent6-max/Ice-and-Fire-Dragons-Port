package com.github.alexthe666.iceandfire.selftest;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.*;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityJar;
import com.github.alexthe666.iceandfire.event.ServerEvents;
import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.event.entity.ProjectileImpactEvent;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.github.alexthe666.iceandfire.misc.IafDamageRegistry;
import com.github.alexthe666.iceandfire.recipe.IafRecipeRegistry;
import com.github.alexthe666.iceandfire.world.DragonPosWorldData;
import com.github.alexthe666.iceandfire.world.MyrmexWorldData;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Method;
import java.util.*;

/** Checks of the port on a real server (tools/selftest.sh); the hooks are triggered by the game's own actions. */
public final class SelfTest implements ModInitializer {
    private static final boolean ENABLED = Boolean.getBoolean("iceandfire.selftest");
    private static final BlockPos BASE = new BlockPos(8, 250, 8);
    private static final ChunkPos FAR = new ChunkPos(300, 300);
    private static final ChunkPos HIVE = new ChunkPos(330, 300);
    private static final int GEN = 12;
    private static final int GEN_X = Integer.getInteger("iceandfire.selftest.x", 400);
    private static final List<Entity> SPAWNED = new ArrayList<>();
    /** "game" or "world": the two halves run at the same time on two servers (tools/selftest.sh); all in one by default */
    private static final String PART = System.getProperty("iceandfire.selftest.part", "all");
    private static int tick = -1;
    private static int genIndex = -1;
    private static int waited;
    private static int ok;
    private static int fail;
    private static ServerLevel level;
    private static TestPlayer player;
    private static UUID farDragon;
    private static UUID farDragon2;
    private static ItemStack crystal2;
    private static UUID farStatue;
    private static UUID farCow;
    private static ItemStack crystal;
    private static TestHive hive;

    @FunctionalInterface
    interface Step {
        void run() throws Throwable;
    }

    static void check(String name, boolean result, Object detail) {
        if (result) {
            ok++;
        } else {
            fail++;
        }
        IceAndFire.LOGGER.info("[selftest] {} {}: {}", result ? "OK  " : "FAIL", name, detail);
    }

    private static void step(String name, Step step) {
        try {
            step.run();
        } catch (Throwable t) {
            check(name, false, t);
            IceAndFire.LOGGER.error("[selftest] exception", t);
        } finally {
            if (player != null && !name.equals("hive")) { // the hive is placed while the spawned entities tick
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    player.setItemSlot(slot, ItemStack.EMPTY);
                }
                player.stopRiding();
                player.stopUsingItem();
                player.setHealth(20);
                player.setPos(BASE.getX() + 0.5, BASE.getY(), BASE.getZ() + 0.5);
                level.getEntities((Entity) null, new AABB(BASE).inflate(60), e -> e != player).forEach(Entity::discard);
            }
        }
    }

    @Override
    public void onInitialize() {
        if (ENABLED) {
            ServerLifecycleEvents.SERVER_STARTED.register(server -> tick = 0);
            ServerTickEvents.END_SERVER_TICK.register(SelfTest::onTick);
        }
        if (NetTest.SERVER) {
            NetTest.server();
        }
        if (net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT) {
            net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
                DevScene.onTick();
                if (NetTest.CLIENT) {
                    NetTestClient.client(client);
                }
            });
        }
    }

    private static void onTick(MinecraftServer server) {
        if (tick < 0) {
            return;
        }
        level = server.overworld();
        if (genIndex >= 0) {
            generate();
            return;
        }
        tick++;
        if (PART.equals("world") && tick < 715) {
            tick = 715;
            return;
        }
        if (PART.equals("game") && tick >= 715 && tick < 740) {
            tick = 740;
        }
        // the chunks and the reloaded entities come at their own pace
        if ((tick == 40 && !level.isPositionEntityTicking(BASE) || tick == 330 && !level.isPositionEntityTicking(FAR.getMiddleBlockPosition(0))
            || tick == 460 && level.hasChunk(FAR.x, FAR.z)) && waited++ < 1200) {
            tick--;
            return;
        }
        switch (tick) {
            case 5 -> {
                force(new ChunkPos(BASE), 2, true);
                TestHive.forceArea(level, HIVE, true); // the hive lives on beside the other checks
                step("registries", () -> registries(server));
                step("worldgen data", SelfTest::biomes);
            }
            case 40 -> {
                platform();
                player = new TestPlayer(level, "iaf_selftest");
                player.setGameMode(GameType.SURVIVAL);
                level.addNewPlayer(player);
                player.setPos(BASE.getX() + 0.5, BASE.getY(), BASE.getZ() + 0.5);
                step("attack hooks", SelfTest::attacks);
                step("damage hooks", SelfTest::damage);
                step("death hooks", SelfTest::deaths);
                step("projectile hooks", SelfTest::projectiles);
                step("target hooks", SelfTest::targets);
                step("interaction hooks", SelfTest::interactions);
                step("item hooks", SelfTest::items);
                step("block hooks", SelfTest::blocks);
                step("lightning", SelfTest::lightning);
                step("entity data", SelfTest::entityData);
                step("riding", SelfTest::riding);
                step("dragon forge", SelfTest::forge);
                step("crafting", SelfTest::crafting);
                step("options", () -> OptionsTest.run(level, player, BASE));
                level.removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
                step("spawn", SelfTest::spawnAll);
            }
            case 240 -> {
                step("spawned", SelfTest::spawnedAll);
                force(FAR, 1, true);
            }
            case 330 -> step("far", SelfTest::farPlace);
            case 340 -> {
                step("parts", SelfTest::parts);
                force(FAR, 1, false);
            }
            case 460 -> step("unloaded", SelfTest::farUnloaded);
            case 560 -> {
                step("summoned", SelfTest::summoned);
                force(FAR, 1, true);
            }
            case 660 -> {
                step("reloaded", SelfTest::farReloaded);
                force(FAR, 1, false);
            }
            case 110 -> step("hive", () -> {
                hive = TestHive.place(level, HIVE);
                int added = hive.populate(level);
                check("hive placed", hive.hive != null && added == 9, added + " myrmexes");
            });
            case 710 -> step("hive life", () -> {
                if (hive == null) {
                    return;
                }
                check("myrmex queen lives in her hive for 30 s", hive.queenAtHome(level), hive.state(level));
                CompoundTag saved = MyrmexWorldData.get(level).save(new CompoundTag());
                MyrmexWorldData copy = new MyrmexWorldData(saved);
                check("hives saved", copy.getHivelist().size() == hive.hivesBefore && copy.getHivelist().stream().anyMatch(h -> h.getCenter().equals(hive.hive.getCenter()) && h.getRooms(com.github.alexthe666.iceandfire.world.gen.WorldGenMyrmexHive.RoomType.QUEEN).equals(hive.hive.getRooms(com.github.alexthe666.iceandfire.world.gen.WorldGenMyrmexHive.RoomType.QUEEN))), copy.getHivelist().size());
                TestHive.forceArea(level, HIVE, false);
            });
            case 720 -> step("structures", SelfTest::structures);
            case 730 -> genIndex = 0;
            case 740 -> {
                IceAndFire.LOGGER.info("[selftest] DONE ok={} fail={}", ok, fail);
                tick = -1;
                server.halt(false);
            }
            default -> {
            }
        }
    }

    private static void force(ChunkPos pos, int radius, boolean load) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                level.setChunkForced(pos.x + x, pos.z + z, load);
            }
        }
    }

    private static void platform() {
        for (BlockPos pos : BlockPos.betweenClosed(BASE.offset(-30, -1, -30), BASE.offset(30, -1, 30))) {
            level.setBlock(pos, Blocks.BARRIER.defaultBlockState(), 2);
        }
    }

    /** Above a grass block */
    private static BlockPos onGrass() {
        BlockPos at = BASE.offset(5, 5, 5);
        level.setBlock(at.below(), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        return at;
    }

    private static <T extends Entity> T add(EntityType<T> type, double x, double z) {
        T entity = type.create(level);
        entity.moveTo(BASE.getX() + 0.5 + x, BASE.getY(), BASE.getZ() + 0.5 + z, 0, 0);
        if (entity instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setPersistenceRequired();
        }
        level.addFreshEntity(entity);
        return entity;
    }

    private static List<ItemStack> drops() {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(BASE).inflate(30)).stream().map(ItemEntity::getItem).toList();
    }

    private static int dropped(Item item) {
        return drops().stream().filter(s -> s.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static long own(net.minecraft.core.Registry<?> registry) {
        return registry.keySet().stream().filter(id -> id.getNamespace().equals(IceAndFire.MODID)).count();
    }

    private static void registries(MinecraftServer server) {
        IceAndFire.LOGGER.info("[selftest] counts: items {}, blocks {}, entity types {}, block entities {}, sounds {}, menus {}, features {}, professions {}, potions {}",
            own(BuiltInRegistries.ITEM), own(BuiltInRegistries.BLOCK), own(BuiltInRegistries.ENTITY_TYPE), own(BuiltInRegistries.BLOCK_ENTITY_TYPE), own(BuiltInRegistries.SOUND_EVENT),
            own(BuiltInRegistries.MENU), own(BuiltInRegistries.FEATURE), own(BuiltInRegistries.VILLAGER_PROFESSION), own(BuiltInRegistries.POTION));
        // every file of the mod's data must have loaded: counted from the files themselves
        var files = server.getResourceManager();
        long recipeFiles = files.listResources("recipes", id -> id.getNamespace().equals(IceAndFire.MODID) && id.getPath().endsWith(".json")).size();
        long recipes = server.getRecipeManager().getRecipes().stream().filter(r -> r.getId().getNamespace().equals(IceAndFire.MODID)).count();
        check("every recipe file loaded", recipes == recipeFiles && recipes > 300, recipes + " of " + recipeFiles);
        List<String> emptyRecipes = new ArrayList<>();
        server.getRecipeManager().getRecipes().stream().filter(r -> r.getId().getNamespace().equals(IceAndFire.MODID)).forEach(r -> {
            if (r.getResultItem().isEmpty() && !r.isSpecial() || r.getIngredients().stream().anyMatch(i -> i != Ingredient.EMPTY && i.getItems().length == 0
                || Arrays.stream(i.getItems()).anyMatch(s -> s.is(Items.BARRIER)))) {
                emptyRecipes.add(r.getId().getPath());
            }
        });
        check("no recipe with an empty ingredient", emptyRecipes.isEmpty(), emptyRecipes);
        check("dragon forge recipes", server.getRecipeManager().getAllRecipesFor(IafRecipeRegistry.DRAGON_FORGE_TYPE.get()).size() >= 3, server.getRecipeManager().getAllRecipesFor(IafRecipeRegistry.DRAGON_FORGE_TYPE.get()).size());
        long lootFiles = files.listResources("loot_tables", id -> id.getNamespace().equals(IceAndFire.MODID) && id.getPath().endsWith(".json")).size();
        long loot = server.getLootTables().getIds().stream().filter(id -> id.getNamespace().equals(IceAndFire.MODID)).count();
        check("every loot table file loaded", loot == lootFiles && loot > 80, loot + " of " + lootFiles);
        long advancementFiles = files.listResources("advancements", id -> id.getNamespace().equals(IceAndFire.MODID) && id.getPath().endsWith(".json")).size();
        long advancements = server.getAdvancements().getAllAdvancements().stream().filter(a -> a.getId().getNamespace().equals(IceAndFire.MODID)).count();
        check("every advancement file loaded", advancements == advancementFiles, advancements + " of " + advancementFiles);

        List<String> emptyTags = new ArrayList<>();
        int tags = 0;
        for (var registry : List.of(BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK, BuiltInRegistries.ENTITY_TYPE)) {
            for (Object pair : registry.getTags().toList()) {
                @SuppressWarnings("unchecked")
                var tag = (com.mojang.datafixers.util.Pair<net.minecraft.tags.TagKey<?>, HolderSet.Named<?>>) pair;
                if (Set.of("iceandfire", "forge").contains(tag.getFirst().location().getNamespace())) {
                    tags++;
                    if (tag.getSecond().size() == 0) {
                        emptyTags.add(tag.getFirst().location().toString());
                    }
                }
            }
        }
        check("mod and forge tags", tags > 300, tags + " tags, empty: " + emptyTags);

        var lectern = net.minecraft.world.entity.ai.village.poi.PoiTypes.forState(IafBlockRegistry.LECTERN.get().defaultBlockState());
        check("lectern is the scribe's job site", lectern.isPresent() && lectern.get().is(net.minecraft.tags.PoiTypeTags.ACQUIRABLE_JOB_SITE)
            && IafVillagerRegistry.SCRIBE.get().acquirableJobSite().test(lectern.get()), lectern);
        var trades = net.minecraft.world.entity.npc.VillagerTrades.TRADES.get(IafVillagerRegistry.SCRIBE.get());
        check("scribe trades of 5 levels", trades != null && trades.size() == 5 && trades.values().stream().allMatch(t -> t.length > 0), trades == null ? null : trades.values().stream().map(t -> t.length).toList());
        var pools = server.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        int houses = 0;
        for (String village : List.of("plains", "desert", "snowy", "savanna", "taiga")) {
            var pool = pools.get(new ResourceLocation("village/" + village + "/houses"));
            var random = net.minecraft.util.RandomSource.create(1);
            houses += pool.getShuffledTemplates(random).stream().anyMatch(e -> e.toString().contains("scriber")) ? 1 : 0;
        }
        check("scribe house in 5 village types", houses == 5, houses);
        List<String> badAttributes = new ArrayList<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals(IceAndFire.MODID) && type.create(level) instanceof LivingEntity && !net.minecraft.world.entity.ai.attributes.DefaultAttributes.hasSupplier(type)) {
                badAttributes.add(type.toString());
            }
        }
        check("attributes of every living entity", badAttributes.isEmpty(), badAttributes);
    }

    private static void biomes() {
        var registry = level.registryAccess().registryOrThrow(Registries.BIOME);
        Map<String, List<String>> features = new TreeMap<>();
        Map<String, List<String>> spawns = new TreeMap<>();
        for (var holder : registry.holders().toList()) {
            String biome = holder.key().location().getPath();
            for (HolderSet<net.minecraft.world.level.levelgen.placement.PlacedFeature> set : holder.value().getGenerationSettings().features()) {
                set.stream().flatMap(f -> f.unwrapKey().stream()).filter(k -> k.location().getNamespace().equals(IceAndFire.MODID)).forEach(k -> features.computeIfAbsent(k.location().getPath(), x -> new ArrayList<>()).add(biome));
            }
            for (MobCategory category : MobCategory.values()) {
                holder.value().getMobSettings().getMobs(category).unwrap().stream().filter(s -> EntityType.getKey(s.type).getNamespace().equals(IceAndFire.MODID))
                    .forEach(s -> spawns.computeIfAbsent(EntityType.getKey(s.type).getPath() + " " + category + " " + s.getWeight().asInt() + " " + s.minCount + "-" + s.maxCount, x -> new ArrayList<>()).add(biome));
            }
        }
        features.forEach((k, v) -> IceAndFire.LOGGER.info("[selftest] feature {} in {}: {}", k, v.size(), v));
        spawns.forEach((k, v) -> IceAndFire.LOGGER.info("[selftest] spawn {} in {}: {}", k, v.size(), v));
        long placed = own(level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE));
        check("placed features in biomes", features.size() == placed, features.size() + " of " + placed + ", none: "
            + level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE).keySet().stream().filter(id -> id.getNamespace().equals(IceAndFire.MODID) && !features.containsKey(id.getPath())).toList());
        check("natural spawns", spawns.size() == 5, spawns.keySet());
    }

    private static void attacks() {
        // AttackEntityEvent: a pickaxe breaks a statue in ten hits; with Silk Touch the statue drops
        for (boolean silk : new boolean[]{false, true}) {
            var statue = EntityStoneStatue.buildStatueEntity(EntityType.ZOMBIE.create(level));
            statue.setPos(BASE.getX() + 1.5, BASE.getY(), BASE.getZ() + 0.5);
            level.addFreshEntity(statue);
            ItemStack pick = new ItemStack(Items.IRON_PICKAXE);
            if (silk) {
                pick.enchant(Enchantments.SILK_TOUCH, 1);
            }
            player.hold(pick);
            int hits = 0;
            while (!statue.isRemoved() && hits < 20) {
                player.hit(statue);
                hits++;
            }
            int drop = dropped(silk ? IafItemRegistry.STONE_STATUE.get() : Items.COBBLESTONE);
            check("statue broken by a pickaxe" + (silk ? " with Silk Touch" : ""), hits == 10 && (drop == 1), hits + " hits, dropped " + drops());
        }
        // pistons, asked as the game does before it pushes: stone can be moved, these blocks not
        var at = BASE.offset(3, 3, 3);
        var moved = new ArrayList<String>();
        for (var block : List.of(Blocks.STONE, IafBlockRegistry.DRAGON_BONE_BLOCK.get(), IafBlockRegistry.DRAGONFORGE_FIRE_BRICK.get(), IafBlockRegistry.DRAGONFORGE_FIRE_INPUT.get(), IafBlockRegistry.DRAGONFORGE_FIRE_CORE_DISABLED.get())) {
            level.setBlock(at, block.defaultBlockState(), 2);
            if (new net.minecraft.world.level.block.piston.PistonStructureResolver(level, at.west(), Direction.EAST, true).resolve()) {
                moved.add(block.getDescriptionId());
            }
            level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
        }
        check("pistons move stone, not dragon bone or the dragonforge", moved.equals(List.of(Blocks.STONE.getDescriptionId())), moved);
        // more heads between two ticks while a new one breathes
        var hydra = add(IafEntityRegistry.HYDRA.get(), -8, 8);
        var food = add(EntityType.COW, 0, 8);
        hydra.tick();
        hydra.setHeadCount(9);
        hydra.setTarget(food);
        hydra.isBreathing[8] = true;
        hydra.tickCount = 7;
        String error = "";
        try {
            hydra.aiStep();
        } catch (RuntimeException e) {
            error = e.toString();
        }
        check("a hydra that got heads between two ticks breathes with them", error.isEmpty(), error);
        hydra.discard();
        food.discard();
        level.getEntitiesOfClass(com.github.alexthe666.iceandfire.entity.EntityHydraBreath.class, new AABB(BASE).inflate(40)).forEach(Entity::discard);
        // the config file taken for empty: the defaults are written, what is played stays
        var emptied = com.electronwill.nightconfig.core.CommentedConfig.inMemory();
        com.github.alexthe666.iceandfire.config.ConfigHolder.SERVER_SPEC.correct(emptied);
        check("content survives a reset of the config", paulevs.edenring.ModParts.CONTENT.equals(emptied.get("content")), String.valueOf((Object) emptied.get("content")));
        if (paulevs.edenring.ModParts.EDEN_RING) {
            check("a small balloon mushroom does not grow on grass", !paulevs.edenring.registries.EdenBlocks.BALLOON_MUSHROOM_SMALL.defaultBlockState().canSurvive(level, onGrass()), "");
        }
        // a hit on a part goes to the dragon
        var dragon = add(IafEntityRegistry.FIRE_DRAGON.get(), 6, 0);
        dragon.setAgeInDays(75);
        for (int i = 0; i < 5; i++) {
            dragon.tick();
        }
        var part = level.getEntitiesOfClass(EntityDragonPart.class, new AABB(BASE).inflate(40)).stream().findFirst().orElse(null);
        dragon.setHealth(dragon.getMaxHealth());
        player.hold(new ItemStack(Items.DIAMOND_SWORD));
        if (part != null) {
            player.hit(part);
        }
        check("hit on a dragon part hurts the dragon", part != null && dragon.getHealth() < dragon.getMaxHealth(), part + ", health " + dragon.getHealth() + "/" + dragon.getMaxHealth());
        // onLeftClickEntity / weapon effects
        var pig = add(EntityType.PIG, 2, 0);
        player.hold(new ItemStack(IafItemRegistry.DRAGONBONE_SWORD_FIRE.get()));
        player.hit(pig);
        check("flamed sword sets on fire", pig.isOnFire(), pig.getRemainingFireTicks());
        var cow = add(EntityType.COW, 2, 2);
        player.hold(new ItemStack(IafItemRegistry.DRAGONBONE_SWORD_ICE.get()));
        player.hit(cow);
        check("iced sword freezes", EntityDataProvider.getCapability(cow).map(d -> d.frozenData.isFrozen).orElse(false), "");
        var foe = add(EntityType.ZOMBIE, 2, -2);
        player.hold(new ItemStack(IafItemRegistry.DRAGONBONE_SWORD_LIGHTNING.get()));
        player.hit(foe);
        check("lightning sword strikes", !level.getEntitiesOfClass(LightningBolt.class, new AABB(BASE).inflate(20)).isEmpty(), "");
        // a cyclops defends its sheep
        var cyclops = add(IafEntityRegistry.CYCLOPS.get(), 8, 8);
        var sheep = add(EntityType.SHEEP, 1, 1);
        player.hit(sheep);
        check("cyclops defends its sheep", cyclops.getTarget() == player, cyclops.getTarget() + ", " + cyclops + " removed " + cyclops.getRemovalReason() + ", blinded " + cyclops.isBlinded() + ", sheep " + ServerEvents.isSheep(sheep) + ", near "
            + level.getEntities(player, player.getBoundingBox().expandTowards(17, 17, 17)));
    }

    private static void damage() {
                DamageSource arrow = DamageSource.arrow(EntityType.ARROW.create(level), null);
        DamageSource breath = IafDamageRegistry.causeDragonFireDamage(add(IafEntityRegistry.FIRE_DRAGON.get(), 10, 10));
        var zombie = add(EntityType.PIG, 2, 0);
        zombie.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
        float plain = TestPlayer.damage(zombie, arrow, 100);
        // LivingHurtEvent: pieces of troll armour each take their share of projectile damage; armour points aside (bypass)
        zombie.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
        float leather = TestPlayer.damage(zombie, arrow, 100);
        ItemStack troll = new ItemStack(BuiltInRegistries.ITEM.stream().filter(i -> i instanceof com.github.alexthe666.iceandfire.item.ItemTrollArmor a && a.getSlot() == EquipmentSlot.CHEST).findFirst().orElseThrow());
        zombie.setItemSlot(EquipmentSlot.CHEST, troll);
        float worn = TestPlayer.damage(zombie, arrow, 100);
        check("troll armour against projectiles", plain == 100 && worn < 0.75F * plain, "bare " + plain + ", leather " + leather + ", troll " + worn);
        zombie.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        float bare = TestPlayer.damage(zombie, breath, 100);
        ItemStack scale = new ItemStack(BuiltInRegistries.ITEM.stream().filter(i -> i instanceof com.github.alexthe666.iceandfire.item.ItemScaleArmor a && a.getSlot() == EquipmentSlot.CHEST).findFirst().orElseThrow());
        zombie.setItemSlot(EquipmentSlot.CHEST, scale);
        float scaled = TestPlayer.damage(zombie, breath, 100);
        check("dragon scale armour against breath", bare > 0 && scaled <= bare * 0.71F, "bare " + bare + ", scales " + scaled);
        // players have their own damage code
        float playerBare = TestPlayer.damage(player, breath, 10);
        player.setItemSlot(EquipmentSlot.CHEST, scale.copy());
        float playerScaled = TestPlayer.damage(player, breath, 10);
        check("the same for a player", playerBare > 0 && playerScaled <= playerBare * 0.71F, "bare " + playerBare + ", scales " + playerScaled);
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);

        // LivingAttackEvent: a charmed attacker does no harm
        var lover = add(EntityType.ZOMBIE, 3, 3);
        EntityDataProvider.getCapability(lover).ifPresent(d -> d.miscData.setLoveTicks(100));
        float charmed = TestPlayer.damage(zombie, DamageSource.mobAttack(lover), 10);
        float charmedPlayer = TestPlayer.damage(player, DamageSource.mobAttack(lover), 10);
        EntityDataProvider.getCapability(lover).ifPresent(d -> d.miscData.setLoveTicks(0));
        float free = TestPlayer.damage(player, DamageSource.mobAttack(lover), 10);
        check("a charmed mob does no damage", charmed == 0 && charmedPlayer == 0 && free > 0, "mob " + charmed + ", player " + charmedPlayer + ", free " + free);

        // LivingFallEvent: no damage right after a dismount, once
        EntityDataProvider.getCapability(player).ifPresent(d -> d.miscData.setDismounted(true));
        player.setHealth(20);
        player.invulnerableTime = 0;
        player.causeFallDamage(10, 1, DamageSource.FALL);
        float first = player.getHealth();
        player.invulnerableTime = 0;
        player.causeFallDamage(10, 1, DamageSource.FALL);
        check("no fall damage after a dragon dismount", first == 20 && player.getHealth() < 20, first + ", then " + player.getHealth());
    }

    private static void deaths() {
        int bones = 0;
        for (int i = 0; i < 12; i++) {
            var wither = add(EntityType.WITHER_SKELETON, 3, 3);
            wither.hurt(net.minecraft.world.damagesource.DamageSource.GENERIC, 1000);
        }
        bones = dropped(IafItemRegistry.WITHERBONE.get());
        check("wither skeletons drop wither bones", bones > 0 && bones <= 12, bones + " of 12, all " + drops());
        // Forge: a kill of a tamed animal is one of its owner, with experience and the loot of a player's kill
        var tamed = add(IafEntityRegistry.FIRE_DRAGON.get(), 12, 12);
        int[] orbs = new int[2];
        for (int i = 0; i < 2; i++) {
            add(EntityType.ZOMBIE, 3, 3).hurt(net.minecraft.world.damagesource.DamageSource.mobAttack(tamed), 1000);
            orbs[i] = level.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, new AABB(BASE).inflate(30)).size();
            tamed.tame(player);
        }
        check("experience for the kill of a tamed dragon, not of a wild one", orbs[0] == 0 && orbs[1] > 0, orbs[0] + ", " + orbs[1]);
        tamed.discard();
        var chained = add(EntityType.COW, 3, 3);
        EntityDataProvider.getCapability(chained).ifPresent(d -> d.chainData.attachChain(player));
        chained.hurt(net.minecraft.world.damagesource.DamageSource.GENERIC, 1000);
        check("a chained mob drops its chain", dropped(IafItemRegistry.CHAIN.get()) == 1, drops());
        check("no drop lost or doubled", dropped(Items.BEEF) >= 1 && dropped(Items.BEEF) <= 3, dropped(Items.BEEF));
        // MAKE_ITEM_DROPS_FIREIMMUNE: the drops of a flamed weapon survive fire
        level.getEntitiesOfClass(ItemEntity.class, new AABB(BASE).inflate(30)).forEach(Entity::discard);
        var pig = add(EntityType.PIG, 2, 0);
        pig.setHealth(1);
        player.hold(new ItemStack(BuiltInRegistries.ITEM.getTag(com.github.alexthe666.iceandfire.datagen.tags.IafItemTags.MAKE_ITEM_DROPS_FIREIMMUNE).orElseThrow().get(0)));
        player.hit(pig);
        var items = level.getEntitiesOfClass(ItemEntity.class, new AABB(BASE).inflate(30));
        check("drops of a lightning weapon are fire immune", !items.isEmpty() && items.stream().allMatch(Entity::fireImmune), items);
        // a dragon does not vanish: it dies into a body for the skull and the bones
        var dragon = add(IafEntityRegistry.ICE_DRAGON.get(), 6, 0);
        dragon.setAgeInDays(75);
        dragon.hurt(net.minecraft.world.damagesource.DamageSource.playerAttack(player), 100000);
        for (int i = 0; i < 40; i++) {
            dragon.tick();
        }
        check("dead dragon leaves its body", dragon.isModelDead() && !dragon.isRemoved(), "model dead " + dragon.isModelDead());
        player.hold(new ItemStack(Items.GLASS_BOTTLE, 3));
        var result = dragon.interactAt(player, Vec3.ZERO, InteractionHand.MAIN_HAND);
        check("dragon blood in a bottle", player.getInventory().countItem(IafItemRegistry.ICE_DRAGON_BLOOD.get()) + dropped(IafItemRegistry.ICE_DRAGON_BLOOD.get()) == 1, result);
        player.getInventory().clearContent();
    }

    private static void projectiles() {
        // ProjectileImpactEvent: every kind of projectile passes a ghost
        List<String> failed = new ArrayList<>();
        int kinds = 0;
        List<ProjectileImpactEvent> seen = new ArrayList<>();
        MinecraftForge.EVENT_BUS.addListener(ProjectileImpactEvent.class, seen::add);
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            Entity made;
            try {
                made = type.create(level);
            } catch (RuntimeException e) {
                continue;
            }
            if (!(made instanceof Projectile projectile) || made instanceof EntityDragonCharge || type == EntityType.FISHING_BOBBER
                || EntityType.getKey(type).getNamespace().equals(IceAndFire.MODID) && !(made instanceof AbstractArrow)) {
                continue;
            }
            for (boolean mob : new boolean[]{true, false}) {
                LivingEntity target = mob ? add(EntityType.PIG, 0, 4) : null;
                if (!mob) {
                    level.setBlockAndUpdate(BASE.offset(0, 0, 4), Blocks.STONE.defaultBlockState());
                }
                Projectile shot = (Projectile) type.create(level);
                shot.moveTo(BASE.getX() + 0.5, BASE.getY() + 0.4, BASE.getZ() + 2.5, 0, 0);
                shot.setDeltaMovement(0, 0, 1);
                level.addFreshEntity(shot);
                seen.clear();
                for (int i = 0; i < 6 && !shot.isRemoved(); i++) {
                    shot.tick();
                }
                kinds++;
                if (seen.isEmpty()) {
                    failed.add(EntityType.getKey(type) + (mob ? " at a mob" : " at a block"));
                }
                shot.discard();
                if (mob) {
                    target.discard();
                } else {
                    level.removeBlock(BASE.offset(0, 0, 4), false);
                }
            }
        }
        check("every projectile asks before an impact", failed.isEmpty() && kinds > 20, kinds + " shots, without event " + failed);
        var ghost = add(IafEntityRegistry.GHOST.get(), 0, 4);
        ghost.setHealth(ghost.getMaxHealth());
        var arrow = EntityType.ARROW.create(level);
        arrow.moveTo(BASE.getX() + 0.5, BASE.getY() + 0.6, BASE.getZ() + 2.5, 0, 0);
        arrow.shoot(0, 0, 1, 1.5F, 0);
        level.addFreshEntity(arrow);
        for (int i = 0; i < 5; i++) {
            arrow.tick();
        }
        check("arrows pass through a ghost", ghost.getHealth() == ghost.getMaxHealth() && arrow.getZ() > ghost.getZ() + 1, "health " + ghost.getHealth() + ", arrow " + arrow.position());
        // the arrow of a rider does not hit the own dragon
        var dragon = add(IafEntityRegistry.FIRE_DRAGON.get(), 0, 6);
        dragon.setAgeInDays(75);
        dragon.tame(player);
        player.startRiding(dragon, true);
        var own = EntityType.ARROW.create(level);
        own.setOwner(player);
        own.moveTo(BASE.getX() + 0.5, BASE.getY() + 1, BASE.getZ() - 4, 0, 0);
        own.shoot(0, 0, 1, 3F, 0);
        level.addFreshEntity(own);
        dragon.setHealth(dragon.getMaxHealth());
        for (int i = 0; i < 6 && !own.isRemoved(); i++) {
            own.tick();
        }
        check("a rider's arrow spares the own dragon", player.getVehicle() == dragon && dragon.getHealth() == dragon.getMaxHealth(), "riding " + player.getVehicle() + ", health " + dragon.getHealth() + ", arrow " + own.position());
    }

    private static void targets() {
        // LivingChangeTargetEvent: a cockatrice comes for its chicken, an amphithere for its villager
        var cockatrice = add(IafEntityRegistry.COCKATRICE.get(), 5, 5);
        var chicken = add(EntityType.CHICKEN, 0, 5);
        var fox = add(EntityType.FOX, 0, 6);
        fox.setTarget(chicken);
        check("cockatrice defends a chicken from a target", cockatrice.getTarget() == fox, cockatrice.getTarget());
        cockatrice.setTarget(null);
        chicken.hurt(net.minecraft.world.damagesource.DamageSource.playerAttack(player), 1);
        check("cockatrice defends a hurt chicken", cockatrice.getTarget() == player, cockatrice.getTarget());
        var amphithere = add(IafEntityRegistry.AMPHITHERE.get(), 5, -5);
        var villager = add(EntityType.VILLAGER, 0, -5);
        var zombie = add(EntityType.ZOMBIE, 0, -6);
        zombie.setTarget(villager);
        check("amphithere defends a villager", amphithere.getTarget() == zombie, amphithere.getTarget());
        // brains (StartAttacking) go the same way
        amphithere.setTarget(null);
        var piglin = add(EntityType.PIGLIN_BRUTE, 0, -7);
        net.minecraft.world.entity.ai.behavior.StartAttacking.<Mob>create(m -> true, m -> Optional.of(villager)).tryStart(level, piglin, level.getGameTime());
        check("the same for a mob with a brain", amphithere.getTarget() == piglin, amphithere.getTarget() + ", piglin memory " + piglin.getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET));
        // FinalizeSpawn: fear and follow goals
        for (EntityType<? extends Mob> type : List.of(EntityType.SHEEP, EntityType.VILLAGER, EntityType.COW)) {
            var mob = type.create(level);
            int before = mob.goalSelector.getAvailableGoals().size();
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(BASE), MobSpawnType.NATURAL, null, null);
            List<String> goals = mob.goalSelector.getAvailableGoals().stream().map(g -> g.getGoal().getClass().getSimpleName()).filter(n -> n.contains("Untamed") || n.contains("Cyclops")).toList();
            check("goals of a new " + EntityType.getKey(type).getPath(), goals.size() == (type == EntityType.SHEEP ? 2 : 1), goals + ", " + before + " before");
        }
    }

    private static void interactions() {
        var mode = player.gameMode;
        // RightClickBlock / BreakEvent: a wild dragon guards the chests
        var dragon = add(IafEntityRegistry.FIRE_DRAGON.get(), 8, 0);
        dragon.setAgeInDays(75);
        BlockPos chest = BASE.offset(1, 0, 0);
        level.setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(chest), Direction.UP, chest, false);
        mode.useItemOn(player, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit);
        check("dragon angry at an opened chest", dragon.getTarget() == player && player.containerMenu != player.inventoryMenu, dragon.getTarget());
        player.closeContainer();
        dragon.setTarget(null);
        mode.destroyBlock(chest);
        check("dragon angry at a broken chest", dragon.getTarget() == player && level.getBlockState(chest).isAir(), dragon.getTarget());
        dragon.discard();
        // chains: on a mob, to a wall, off again
        var cow = add(EntityType.COW, 2, 0);
        player.hold(new ItemStack(IafItemRegistry.CHAIN.get(), 2));
        player.interactOn(cow, InteractionHand.MAIN_HAND);
        boolean onPlayer = chained(cow, player);
        BlockPos wall = BASE.offset(1, 0, 1);
        level.setBlockAndUpdate(wall, Blocks.COBBLESTONE_WALL.defaultBlockState());
        mode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(wall), Direction.UP, wall, false));
        boolean onWall = !chained(cow, player) && EntityDataProvider.getCapability(cow).map(d -> d.chainData.getChainedTo().stream().anyMatch(e -> e instanceof EntityChainTie)).orElse(false);
        check("chain on a mob, then to a wall", onPlayer && onWall && player.getMainHandItem().getCount() == 1, "player " + onPlayer + ", wall " + onWall + ", left " + player.getMainHandItem());
        level.removeBlock(wall, false);
        var pig = add(EntityType.PIG, 2, 2);
        EntityDataProvider.getCapability(pig).ifPresent(d -> d.chainData.attachChain(player));
        player.hold(ItemStack.EMPTY);
        var result = player.interactOn(pig, InteractionHand.MAIN_HAND);
        check("click takes the chain off", result == InteractionResult.SUCCESS && !chained(pig, player) && dropped(IafItemRegistry.CHAIN.get()) == 1, result + " " + drops());
        // RightClickItem: a rider who looks down uses the item on the own dragon
        var mount = add(IafEntityRegistry.FIRE_DRAGON.get(), 6, 0);
        mount.setAgeInDays(75);
        mount.tame(player);
        mount.setHealth(100);
        player.startRiding(mount, true);
        player.setXRot(89);
        player.hold(new ItemStack(IafItemRegistry.DRAGON_MEAL.get(), 5));
        int hunger = mount.getHunger();
        int age = mount.getAgeInDays();
        mode.useItem(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND);
        check("rider looking down feeds the dragon", player.getMainHandItem().getCount() == 4, "meals " + player.getMainHandItem().getCount() + ", hunger " + hunger + " -> " + mount.getHunger() + ", age " + age + " -> " + mount.getAgeInDays());
        player.setXRot(0);
        player.stopRiding();
        // PlayerLoggedOut is checked with a real client (tools/nettest.sh)
    }

    private static boolean chained(Entity mob, Entity holder) {
        return EntityDataProvider.getCapability(mob).map(d -> d.chainData.isChainedTo(holder)).orElse(false);
    }

    private static void items() throws Throwable {
        // Tick of an item in use: gauntlet and scepter never run out
        for (Item item : List.of(BuiltInRegistries.ITEM.get(new ResourceLocation("iceandfire:cockatrice_scepter")), BuiltInRegistries.ITEM.get(new ResourceLocation("iceandfire:deathworm_gauntlet_yellow")))) {
            player.hold(new ItemStack(item));
            player.startUsingItem(InteractionHand.MAIN_HAND);
            for (int i = 0; i < 60; i++) {
                player.tick();
            }
            check(BuiltInRegistries.ITEM.getKey(item).getPath() + " keeps its use", player.isUsingItem() && player.getUseItem().is(item), "left " + player.getUseItemRemainingTicks());
            player.stopUsingItem();
        }
        // onArmorTick
        player.removeAllEffects();
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(IafItemRegistry.BLINDFOLD.get()));
        player.getInventory().tick();
        check("blindfold blinds", player.hasEffect(MobEffects.BLINDNESS), player.getActiveEffects());
        player.removeAllEffects();
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(BuiltInRegistries.ITEM.stream().filter(i -> i instanceof com.github.alexthe666.iceandfire.item.ItemSeaSerpentArmor a && a.getSlot() == EquipmentSlot.HEAD).findFirst().orElseThrow()));
        player.getInventory().tick();
        check("sea serpent helmet gives water breathing", player.hasEffect(MobEffects.WATER_BREATHING), player.getActiveEffects());
        player.removeAllEffects();
        // max damage from the config
        ItemStack sword = new ItemStack(IafItemRegistry.DRAGONSTEEL_FIRE_SWORD.get());
        check("dragonsteel durability from the config", sword.getMaxDamage() == IafConfig.dragonsteelBaseDurability, sword.getMaxDamage() + " / " + IafConfig.dragonsteelBaseDurability);
        sword.setDamageValue(sword.getMaxDamage() / 2);
        check("durability bar uses it", sword.getBarWidth() >= 6 && sword.getBarWidth() <= 7, sword.getBarWidth());
        // enchanting table
        ItemStack trident = new ItemStack(IafItemRegistry.TIDE_TRIDENT.get());
        var offered = EnchantmentHelper.getAvailableEnchantmentResults(30, trident, false).stream().map(e -> e.enchantment.getDescriptionId()).toList();
        boolean book = EnchantmentHelper.getAvailableEnchantmentResults(30, new ItemStack(Items.BOOK), false).size() > 20;
        check("tide trident enchantments at the table", offered.stream().anyMatch(s -> s.contains("loyalty")) && offered.stream().anyMatch(s -> s.contains("impaling")) && book, offered);
        check("Sharpness fits the mod's swords, not a trident", Enchantments.SHARPNESS.canEnchant(sword) , Enchantments.SHARPNESS.canEnchant(trident));
        // brewing
        ItemStack water = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
        ItemStack scales = new ItemStack(IafItemRegistry.SHINY_SCALES.get());
        ItemStack brewed = PotionBrewing.mix(scales, water);
        check("shiny scales brew water breathing", PotionBrewing.isIngredient(scales) && PotionBrewing.hasMix(water, scales) && PotionUtils.getPotion(brewed) == Potions.WATER_BREATHING
            && PotionUtils.getPotion(PotionBrewing.mix(new ItemStack(Items.NETHER_WART), water)) == Potions.AWKWARD, brewed.getTag());
        // Infinity keeps the mod's arrows
        for (boolean infinity : new boolean[]{true, false}) {
            ItemStack bow = new ItemStack(Items.BOW);
            if (infinity) {
                bow.enchant(Enchantments.INFINITY_ARROWS, 1);
            }
            player.getInventory().clearContent();
            player.hold(bow);
            player.getInventory().setItem(9, new ItemStack(IafItemRegistry.DRAGONBONE_ARROW.get(), 5));
            bow.releaseUsing(level, player, bow.getUseDuration() - 25);
            int left = player.getInventory().countItem(IafItemRegistry.DRAGONBONE_ARROW.get());
            var arrows = level.getEntitiesOfClass(EntityDragonArrow.class, new AABB(BASE).inflate(20));
            check("dragonbone arrow from a bow" + (infinity ? " with Infinity" : ""), left == (infinity ? 5 : 4) && arrows.size() == 1
                && arrows.get(0).pickup == (infinity ? AbstractArrow.Pickup.CREATIVE_ONLY : AbstractArrow.Pickup.ALLOWED), left + " left, shot " + arrows.size());
            arrows.forEach(Entity::discard);
        }
        player.getInventory().clearContent();
        // shields
        var zombie = add(EntityType.ZOMBIE, 3, 3);
        Map<Item, Boolean> shields = new LinkedHashMap<>();
        for (Item item : List.of(IafItemRegistry.AMPHITHERE_MACUAHUITL.get(), IafItemRegistry.DRAGONSTEEL_FIRE_AXE.get(), Items.IRON_AXE, Items.IRON_SWORD, IafItemRegistry.DRAGONSTEEL_FIRE_SWORD.get())) {
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
            shields.put(item, zombie.canDisableShield());
        }
        check("shield breakers", shields.values().stream().toList().equals(List.of(true, true, true, false, false)), shields);
        // repair materials
        List<String> noRepair = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(IceAndFire.MODID)) {
                Ingredient repair = item instanceof ArmorItem armor ? armor.getMaterial().getRepairIngredient() : item instanceof TieredItem tiered ? tiered.getTier().getRepairIngredient() : null;
                if (item instanceof ArmorItem && repair == null || repair != null && repair.isEmpty()) {
                    noRepair.add(BuiltInRegistries.ITEM.getKey(item).getPath());
                }
            }
        }
        IceAndFire.LOGGER.info("[selftest] items without a repair material: {}", noRepair);
        // every item: use it, finish it, stack it through NBT
        List<String> broken = new ArrayList<>();
        int used = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(IceAndFire.MODID)) {
                continue;
            }
            try {
                ItemStack stack = new ItemStack(item);
                stack.inventoryTick(level, player, 0, true);
                player.hold(stack);
                player.gameMode.useItem(player, level, stack, InteractionHand.MAIN_HAND);
                for (int i = 0; i < 3 && player.isUsingItem(); i++) {
                    player.tick();
                }
                player.releaseUsingItem();
                player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(BASE.below()), Direction.UP, BASE.offset(3, -1, 3), false));
                stack.getAttributeModifiers(EquipmentSlot.MAINHAND);
                ItemStack copy = ItemStack.of(stack.save(new CompoundTag()));
                if (!ItemStack.isSameItemSameTags(copy, stack)) {
                    broken.add(id.getPath() + " not saved");
                }
                used++;
            } catch (Throwable t) {
                broken.add(id.getPath() + " " + t);
                IceAndFire.LOGGER.error("[selftest] item {}", id, t);
            }
            player.closeContainer();
            player.getCooldowns().removeCooldown(item);
            level.setBlock(BASE.offset(3, 0, 3), Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(BASE.offset(3, 1, 3), Blocks.AIR.defaultBlockState(), 2);
        }
        platform();
        player.getInventory().clearContent();
        check("every item used", broken.isEmpty() && used > 400, used + ", broken " + broken);
    }

    private static void blocks() {
        List<String> broken = new ArrayList<>();
        int placed = 0;
        for (var block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals(IceAndFire.MODID)) {
                continue;
            }
            BlockPos pos = BASE.offset(4, 0, 4);
            try {
                level.setBlock(pos.below(), Blocks.DIRT.defaultBlockState(), 2);
                level.setBlock(pos, block.defaultBlockState(), 3);
                var state = level.getBlockState(pos);
                if (state.is(block)) {
                    placed++;
                    state.tick(level, pos, level.random);
                    state = level.getBlockState(pos);
                    state.randomTick(level, pos, level.random);
                    if (state.hasBlockEntity()) {
                        var entity = level.getBlockEntity(pos);
                        if (entity == null) {
                            broken.add(id.getPath() + " no block entity");
                        } else {
                            entity.load(entity.saveWithFullMetadata());
                            entity.getUpdatePacket();
                        }
                    }
                    player.hold(new ItemStack(Items.NETHERITE_PICKAXE));
                    state.use(level, player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
                    player.closeContainer();
                    player.gameMode.destroyBlock(pos);
                }
            } catch (Throwable t) {
                broken.add(id.getPath() + " " + t);
                IceAndFire.LOGGER.error("[selftest] block {}", id, t);
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        }
        check("every block placed, ticked, used, broken", broken.isEmpty() && placed > 120, placed + ", broken " + broken);
        // hoppers: dust out of a pixie jar
        BlockPos hopperPos = BASE.offset(6, 0, 6);
        level.setBlock(hopperPos, Blocks.HOPPER.defaultBlockState(), 2);
        level.setBlock(hopperPos.above(), IafBlockRegistry.JAR_PIXIE_0.get().defaultBlockState(), 2);
        var jar = (TileEntityJar) level.getBlockEntity(hopperPos.above());
        var hopper = (HopperBlockEntity) level.getBlockEntity(hopperPos);
        jar.hasPixie = true;
        jar.hasProduced = true;
        HopperBlockEntity.suckInItems(level, hopper);
        check("hopper takes pixie dust out of a jar", hopper.countItem(IafItemRegistry.PIXIE_DUST.get()) == 1 && !jar.hasProduced, hopper.countItem(IafItemRegistry.PIXIE_DUST.get()) + ", produced " + jar.hasProduced);
        hopper.clearContent();
        level.setBlock(hopperPos.above(), Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(hopperPos, Blocks.AIR.defaultBlockState(), 2);
        // ladders of vines and fire next to a dragonforge need Forge's block answers
        check("burnt torch and dread torch light", IafBlockRegistry.DREAD_TORCH.get().defaultBlockState().getLightEmission() > 0 && IafBlockRegistry.BURNT_TORCH.get().defaultBlockState().getLightEmission() == 0, "");
    }

    private static void lightning() {
        var bolt = EntityType.LIGHTNING_BOLT.create(level);
        bolt.moveTo(BASE.getX() + 5, BASE.getY(), BASE.getZ() + 5);
        var spared = add(EntityType.PIG, 5, 5);
        var struck = add(EntityType.PIG, 4, 5);
        var loot = new ItemEntity(level, BASE.getX() + 5, BASE.getY(), BASE.getZ() + 5, new ItemStack(Items.DIAMOND));
        level.addFreshEntity(loot);
        bolt.addTag(spared.getStringUUID());
        bolt.addTag(ServerEvents.BOLT_DONT_DESTROY_LOOT);
        level.addFreshEntity(bolt);
        for (int i = 0; i < 4; i++) {
            bolt.tick();
        }
        boolean pigmen = !level.getEntitiesOfClass(net.minecraft.world.entity.monster.ZombifiedPiglin.class, new AABB(BASE).inflate(20)).isEmpty();
        check("a dragon's lightning spares its owner and loot", spared.isAlive() && !spared.isRemoved() && !loot.isRemoved() && struck.isRemoved() && pigmen, "spared " + spared.isAlive() + ", loot " + !loot.isRemoved() + ", other struck " + struck.isRemoved());
    }

    private static void entityData() {
        saveAndLoad(level);
        var cow = add(EntityType.COW, 3, 0);
        EntityDataProvider.getCapability(cow).ifPresent(d -> d.frozenData.setFrozen(cow, 200));
        cow.tick();
        int left = EntityDataProvider.getCapability(cow).map(d -> d.frozenData.frozenTicks).orElse(-1);
        CompoundTag tag = cow.saveWithoutId(new CompoundTag());
        var copy = EntityType.COW.create(level);
        copy.load(tag);
        int loaded = EntityDataProvider.getCapability(copy).map(d -> d.frozenData.frozenTicks).orElse(-1);
        check("entity data ticks and is saved like on Forge", left == 199 && loaded == left && tag.getCompound("ForgeCaps").contains("iceandfire:entity_data"), left + ", loaded " + loaded + ", " + tag.getCompound("ForgeCaps"));
        // cleared by the death of a player (Clone)
        EntityDataProvider.getCapability(player).ifPresent(d -> d.frozenData.setFrozen(player, 200));
        check("player data", EntityDataProvider.getCapability(player).map(d -> d.frozenData.isFrozen).orElse(false), "");
        EntityDataProvider.getCapability(player).ifPresent(d -> d.frozenData.setFrozen(player, 0));
        for (int i = 0; i < 205; i++) {
            cow.tick();
        }
        check("ice melts", EntityDataProvider.getCapability(cow).map(d -> !d.frozenData.isFrozen).orElse(false), "");
    }

    private static void riding() {
        for (EntityType<? extends TamableAnimal> type : List.of(IafEntityRegistry.HIPPOGRYPH.get(), IafEntityRegistry.HIPPOCAMPUS.get(), IafEntityRegistry.AMPHITHERE.get())) {
            var mount = add(type, 3, 0);
            mount.tame(player);
            boolean on = player.startRiding(mount, true);
            player.tick();
            player.rideTick();
            player.stopRiding();
            check("ride " + EntityType.getKey(type).getPath(), on && player.getVehicle() == null, "");
            mount.discard();
        }
        var dragon = add(IafEntityRegistry.LIGHTNING_DRAGON.get(), 6, 0);
        dragon.setAgeInDays(100);
        dragon.tame(player);
        player.startRiding(dragon, true);
        player.stopRiding();
        boolean marked = EntityDataProvider.getCapability(player).map(d -> d.miscData.hasDismounted).orElse(false);
        IceAndFire.LOGGER.info("[selftest] dismounted flag after a dragon: {}", marked);
        EntityDataProvider.getCapability(player).ifPresent(d -> d.miscData.setDismounted(false));
        // water: who drowns, who does not
        for (BlockPos p : BlockPos.betweenClosed(BASE.offset(9, 0, 9), BASE.offset(15, 5, 15))) {
            boolean wall = p.getX() == BASE.getX() + 9 || p.getX() == BASE.getX() + 15 || p.getZ() == BASE.getZ() + 9 || p.getZ() == BASE.getZ() + 15;
            level.setBlock(p, (wall ? Blocks.GLASS : Blocks.WATER).defaultBlockState(), 2);
        }
        Map<String, Integer> air = new TreeMap<>();
        for (EntityType<? extends Mob> type : List.of(IafEntityRegistry.HIPPOCAMPUS.get(), IafEntityRegistry.SIREN.get(), IafEntityRegistry.SEA_SERPENT.get(), IafEntityRegistry.HIPPOGRYPH.get(), EntityType.PIG)) {
            var mob = add(type, 12, 12);
            for (int i = 0; i < 20; i++) {
                mob.setPos(BASE.getX() + 12.5, BASE.getY() + 1, BASE.getZ() + 12.5);
                mob.baseTick();
            }
            air.put(EntityType.getKey(type).getPath(), mob.getMaxAirSupply() - mob.getAirSupply());
            mob.discard();
        }
        check("water creatures breathe under water", air.get("hippocampus") == 0 && air.get("siren") == 0 && air.get("sea_serpent") == 0 && air.get("pig") > 10, "air used " + air);
        for (BlockPos p : BlockPos.betweenClosed(BASE.offset(9, 0, 9), BASE.offset(15, 5, 15))) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
        check("dragonsteel pickaxe mines like netherite", new ItemStack(IafItemRegistry.DRAGONSTEEL_FIRE_PICKAXE.get()).isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState())
            && !new ItemStack(IafItemRegistry.SILVER_PICKAXE.get()).isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState())
            && new ItemStack(IafItemRegistry.SILVER_PICKAXE.get()).isCorrectToolForDrops(Blocks.IRON_ORE.defaultBlockState()), "");
        dragon.tick();
        check("step height of a dragon", dragon.maxUpStep > 0.6F, dragon.maxUpStep);
    }

    private static void forge() throws Throwable {
        // the dragon forge smelts with the breath of its dragon
        BlockPos pos = BASE.offset(-6, 0, -6);
        level.setBlock(pos, IafBlockRegistry.DRAGONFORGE_FIRE_CORE_DISABLED.get().defaultBlockState(), 2);
        var core = (com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforge) level.getBlockEntity(pos);
        core.setItem(0, new ItemStack(Items.IRON_INGOT));
        core.setItem(1, new ItemStack(IafItemRegistry.FIRE_DRAGON_BLOOD.get()));
        var recipe = core.getCurrentRecipe();
        check("dragon forge recipe", recipe.isPresent() && recipe.get().getResultItem().is(IafItemRegistry.DRAGONSTEEL_FIRE_INGOT.get()), recipe);
        core.smeltItem();
        check("dragon forge smelts", core.getItem(2).is(IafItemRegistry.DRAGONSTEEL_FIRE_INGOT.get()) && core.getItem(0).isEmpty(), core.getItem(2));
        core.clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        // breath on the world: fire dragon burns, ice dragon freezes
        for (int i = 0; i < 2; i++) {
            BlockPos spot = BASE.offset(-10, 0, 10);
            for (BlockPos p : BlockPos.betweenClosed(spot.offset(-3, 0, -3), spot.offset(3, 2, 3))) {
                level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            }
            EntityDragonBase dragon = i == 0 ? add(IafEntityRegistry.FIRE_DRAGON.get(), 0, 0) : add(IafEntityRegistry.ICE_DRAGON.get(), 0, 0);
            dragon.setAgeInDays(125);
            for (int n = 0; n < 20; n++) {
                IafDragonDestructionManager.destroyAreaBreath(level, spot.above(2), dragon);
            }
            Set<String> found = new TreeSet<>();
            for (BlockPos p : BlockPos.betweenClosed(spot.offset(-3, 0, -3), spot.offset(3, 3, 3))) {
                found.add(BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath());
                level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            }
            check((i == 0 ? "fire" : "ice") + " breath changes the ground", found.contains(i == 0 ? "chared_grass" : "frozen_grass"), found);
            dragon.discard();
        }
    }

    private static void crafting() {
        // remainders and NBT recipes work through the game's own crafting
        var manager = level.getServer().getRecipeManager();
        int results = 0;
        List<String> broken = new ArrayList<>();
        for (var recipe : manager.getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING)) {
            if (!recipe.getId().getNamespace().equals(IceAndFire.MODID) || recipe.isSpecial()) {
                continue;
            }
            int width = recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped ? shaped.getWidth() : 3;
            int height = recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped ? shaped.getHeight() : 3;
            var grid = new net.minecraft.world.inventory.CraftingContainer(player.inventoryMenu, width, height);
            for (int i = 0; i < recipe.getIngredients().size(); i++) {
                ItemStack[] options = recipe.getIngredients().get(i).getItems();
                if (options.length > 0) {
                    grid.setItem(i, options[0].copy());
                }
            }
            if (recipe.matches(grid, level) && !recipe.assemble(grid).isEmpty()) {
                results++;
                recipe.getRemainingItems(grid);
            } else {
                broken.add(recipe.getId().getPath());
            }
        }
        check("every crafting recipe crafts", broken.isEmpty() && results > 280, results + ", broken " + broken);
    }

    private static void spawnAll() {
        List<String> failed = new ArrayList<>();
        int i = 0;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!id.getNamespace().equals(IceAndFire.MODID) || id.getPath().contains("multipart") || id.getPath().equals("chain_tie")) {
                continue;
            }
            Entity entity = type.create(level);
            entity.moveTo(BASE.getX() - 24 + i % 8 * 7, BASE.getY(), BASE.getZ() - 24 + i / 8 * 7, 0, 0);
            i++;
            if (entity instanceof Mob mob) {
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(BASE), MobSpawnType.COMMAND, null, null);
                mob.setPersistenceRequired();
            }
            if (level.addFreshEntity(entity)) {
                SPAWNED.add(entity);
            } else {
                failed.add(id.getPath());
            }
        }
        // the step cleans the platform: they are added again after it
        List<Entity> all = new ArrayList<>(SPAWNED);
        SPAWNED.clear();
        level.getServer().tell(new net.minecraft.server.TickTask(0, () -> {
            for (Entity old : all) {
                Entity entity = old.getType().create(level);
                entity.load(old.saveWithoutId(new CompoundTag()));
                entity.setUUID(UUID.randomUUID());
                if (level.addFreshEntity(entity)) {
                    SPAWNED.add(entity);
                }
            }
        }));
        check("spawn every entity", failed.isEmpty() && all.size() > 45, all.size() + ", failed " + failed);
    }

    private static void spawnedAll() {
        long alive = SPAWNED.stream().filter(Entity::isAlive).count();
        check("entities ticked 200 ticks", SPAWNED.size() > 45 && alive > 10, alive + " alive of " + SPAWNED.size());
        List<String> broken = new ArrayList<>();
        int died = 0;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!id.getNamespace().equals(IceAndFire.MODID)) {
                continue;
            }
            Entity entity = type.create(level);
            try {
                CompoundTag tag = entity.saveWithoutId(new CompoundTag());
                type.create(level).load(tag);
                if (entity instanceof LivingEntity living) {
                    living.moveTo(BASE.getX(), BASE.getY(), BASE.getZ(), 0, 0);
                    level.addFreshEntity(living);
                    living.die(net.minecraft.world.damagesource.DamageSource.GENERIC);
                    died++;
                }
            } catch (Throwable t) {
                broken.add(id.getPath() + " " + t);
                IceAndFire.LOGGER.error("[selftest] entity {}", id, t);
            }
        }
        check("every entity saved, loaded; every creature can die", broken.isEmpty(), died + " died, broken " + broken);
    }

    /** A bound dragon, a statue and a frozen cow in a chunk that is unloaded and loaded again */
    private static void farPlace() {
        BlockPos pos = FAR.getMiddleBlockPosition(0);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) + 1;
        EntityDragonBase dragon = IafEntityRegistry.FIRE_DRAGON.get().create(level);
        dragon.moveTo(pos.getX() + 0.5, y, pos.getZ() + 0.5, 0, 0);
        dragon.setAgeInDays(75);
        dragon.tame(player);
        dragon.setNoAi(true);
        dragon.setNoGravity(true);
        level.addFreshEntity(dragon);
        farDragon = dragon.getUUID();
        player.back();
        level.addNewPlayer(player);
        player.setPos(pos.getX(), y, pos.getZ());
        crystal = new ItemStack(IafItemRegistry.SUMMONING_CRYSTAL_FIRE.get());
        player.hold(crystal);
        player.setShiftKeyDown(true);
        dragon.mobInteract(player, InteractionHand.MAIN_HAND);
        crystal = player.getMainHandItem().copy();
        player.setShiftKeyDown(false);
        check("crystal bound to a dragon", com.github.alexthe666.iceandfire.item.ItemSummoningCrystal.hasDragon(crystal) && dragon.isBoundToCrystal(), crystal.getTag());
        // a second one of the same kind, for two summons at the same time
        EntityDragonBase other = IafEntityRegistry.FIRE_DRAGON.get().create(level);
        other.moveTo(pos.getX() + 0.5, y + 12, pos.getZ() + 0.5, 0, 0);
        other.setAgeInDays(20);
        other.tame(player);
        other.setNoAi(true);
        other.setNoGravity(true);
        level.addFreshEntity(other);
        farDragon2 = other.getUUID();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(IafItemRegistry.SUMMONING_CRYSTAL_FIRE.get()));
        player.setShiftKeyDown(true);
        other.mobInteract(player, InteractionHand.MAIN_HAND);
        crystal2 = player.getMainHandItem().copy();
        player.setShiftKeyDown(false);
        var statue = EntityStoneStatue.buildStatueEntity(EntityType.VILLAGER.create(level));
        statue.moveTo(pos.getX() + 3.5, y, pos.getZ() + 3.5, 0, 0);
        level.addFreshEntity(statue);
        farStatue = statue.getUUID();
        var cow = EntityType.COW.create(level);
        cow.moveTo(pos.getX() - 3.5, y, pos.getZ() + 3.5, 0, 0);
        cow.setPersistenceRequired();
        level.addFreshEntity(cow);
        EntityDataProvider.getCapability(cow).ifPresent(d -> d.frozenData.setFrozen(cow, 5000));
        farCow = cow.getUUID();
        player.setPos(BASE.getX() + 0.5, BASE.getY(), BASE.getZ() + 0.5);
    }

    private static List<EntityDragonPart> parts(Entity dragon) {
        return level.getEntitiesOfClass(EntityDragonPart.class, dragon.getBoundingBox().inflate(48), part -> part.getParent() == dragon);
    }

    private static void parts() {
        Entity dragon = level.getEntity(farDragon);
        int count = dragon == null ? -1 : parts(dragon).size();
        check("dragon parts added", count == 10, count);
    }

    private static void farUnloaded() {
        check("dragon chunk unloaded", level.getEntity(farDragon) == null && level.getEntity(farStatue) == null, FAR);
        check("crystal remembers the dragon", DragonPosWorldData.get(level).getDragonPos(farDragon) != null, DragonPosWorldData.get(level).getDragonPos(farDragon));
        // the summon loads the dragon's chunk and brings it here (chunkLoadSummonCrystal)
        player.setItemInHand(InteractionHand.MAIN_HAND, crystal);
        crystal.getItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(BASE), Direction.UP, BASE.offset(8, -1, 8), false)));
        crystal = player.getMainHandItem();
        player.setItemInHand(InteractionHand.MAIN_HAND, crystal2);
        crystal2.getItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(BASE), Direction.UP, BASE.offset(-8, 5, -8), false)));
        check("both summons wait", com.github.alexthe666.iceandfire.item.ItemSummoningCrystal.DELAYED_SUMMONS.size() == 2, com.github.alexthe666.iceandfire.item.ItemSummoningCrystal.DELAYED_SUMMONS.size());
        IceAndFire.LOGGER.info("[selftest] summon asked, chunkLoadSummonCrystal {}", IafConfig.chunkLoadSummonCrystal);
    }

    private static void summoned() {
        Entity dragon = level.getEntity(farDragon);
        check("crystal summons a dragon from an unloaded chunk", dragon != null && dragon.distanceToSqr(player) < 400, dragon == null ? "not here" : dragon.position());
        check("used crystal is empty", !com.github.alexthe666.iceandfire.item.ItemSummoningCrystal.hasDragon(crystal), crystal.getTag());
        Entity other = level.getEntity(farDragon2);
        check("two summons at the same time: each dragon at its own place", dragon != null && other != null && dragon.blockPosition().equals(BASE.offset(8, 0, 8)) && other.blockPosition().equals(BASE.offset(-8, 6, -8))
            && !com.github.alexthe666.iceandfire.item.ItemSummoningCrystal.hasDragon(crystal2), (dragon == null ? null : dragon.position()) + ", " + (other == null ? null : other.position()));
        if (other != null) {
            other.discard();
        }
        check("the chunk is released", !level.hasChunk(FAR.x, FAR.z), FAR);
        if (dragon != null) {
            check("summoned dragon has its parts", parts(dragon).size() == 10, parts(dragon).size());
            check("the summon is over", com.github.alexthe666.iceandfire.item.ItemSummoningCrystal.DELAYED_SUMMONS.isEmpty() && !((EntityDragonBase) dragon).isBoundToCrystal(), "");
            // bound again and killed: the crystal has nothing to look for
            BlockPos to = player.blockPosition().offset(8, 3, 8);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(IafItemRegistry.SUMMONING_CRYSTAL_FIRE.get()));
            player.setShiftKeyDown(true);
            ((EntityDragonBase) dragon).mobInteract(player, InteractionHand.MAIN_HAND);
            player.setShiftKeyDown(false);
            player.getMainHandItem().getItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(to), Direction.UP, to.below(), false)));
            check("crystal summons a loaded dragon", dragon.blockPosition().equals(to), dragon.position());
            check("its crystal is empty", !com.github.alexthe666.iceandfire.item.ItemSummoningCrystal.hasDragon(player.getMainHandItem()), player.getMainHandItem().getTag());
            ((EntityDragonBase) dragon).setCrystalBound(true);
            dragon.discard();
            check("no position kept for a dragon that is gone", DragonPosWorldData.get(level).getDragonPos(farDragon) == null, DragonPosWorldData.get(level).getDragonPos(farDragon));
        }
    }

    private static void farReloaded() {
        check("statue after a chunk reload", level.getEntity(farStatue) instanceof EntityStoneStatue s && s.getTrappedEntityTypeString().equals("minecraft:villager"), level.getEntity(farStatue));
        Entity cow = level.getEntity(farCow);
        check("ice data after a chunk reload", cow != null && EntityDataProvider.getCapability(cow).map(d -> d.frozenData.frozenTicks > 1000).orElse(false), cow);
    }

    private static void structures() {
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (String name : List.of("gorgon_temple", "graveyard", "mausoleum")) {
            var holder = registry.getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, new ResourceLocation(IceAndFire.MODID, name)));
            var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder), new BlockPos(0, 64, 0), 100, false);
            if (found == null) {
                check("structure " + name, false, "none within 100 regions");
                continue;
            }
            ChunkPos at = new ChunkPos(found.getFirst());
            level.getChunk(at.x, at.z);
            var start = level.structureManager().getStartForStructure(net.minecraft.core.SectionPos.of(at, 0), holder.value(), level.getChunk(at.x, at.z));
            check("structure " + name, start != null && start.isValid(), at.getMiddleBlockPosition(64) + ", " + (start == null ? 0 : start.getPieces().size()) + " pieces");
        }
    }

    private static final Map<String, Integer> GENERATED = new TreeMap<>();

    private static void generate() {
        int side = GEN * 2;
        long start = System.nanoTime();
        try {
            while (genIndex < side * side && System.nanoTime() - start < 2_000_000_000L) {
                var chunk = level.getChunk(GEN_X + genIndex % side, GEN_X + genIndex / side);
                genIndex++;
                for (var section : chunk.getSections()) {
                    if (section.maybeHas(s -> BuiltInRegistries.BLOCK.getKey(s.getBlock()).getNamespace().equals(IceAndFire.MODID))) {
                        section.getStates().count((s, n) -> {
                            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(s.getBlock());
                            if (id.getNamespace().equals(IceAndFire.MODID)) {
                                GENERATED.merge(id.getPath(), n, Integer::sum);
                            }
                        });
                    }
                }
            }
        } catch (Throwable t) {
            check("world generation", false, t);
            IceAndFire.LOGGER.error("[selftest] exception", t);
            genIndex = side * side;
        }
        if (genIndex >= side * side) {
            genIndex = -1;
            check("world generation " + side * side + " chunks", GENERATED.getOrDefault("silver_ore", 0) + GENERATED.getOrDefault("deepslate_silver_ore", 0) > 0, GENERATED);
        }
    }

    /** A summoned swarmer still knows its summoner after its chunk is loaded again */
    private static void saveAndLoad(ServerLevel level) {
        var swarmer = com.github.alexthe666.iceandfire.entity.IafEntityRegistry.MYRMEX_SWARMER.get();
        var summoned = new com.github.alexthe666.iceandfire.entity.EntityMyrmexSwarmer(swarmer, level);
        var summonedCopy = new com.github.alexthe666.iceandfire.entity.EntityMyrmexSwarmer(swarmer, level);
        java.util.UUID summoner = java.util.UUID.randomUUID();
        summoned.setSummonerID(summoner);
        summonedCopy.load(summoned.saveWithoutId(new CompoundTag()));
        check("a summoned myrmex swarmer keeps its summoner through NBT", summoner.equals(summonedCopy.getSummonerUUID()), summonedCopy.getSummonerUUID());
    }
}
