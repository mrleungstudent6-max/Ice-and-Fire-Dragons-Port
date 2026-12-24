package com.github.alexthe666.iceandfire.selftest;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.*;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * A dedicated server and a real client (tools/nettest.sh). Both count the ticks since the join: the server sets the stage,
 * the client uses its keys and clicks, and each side checks what arrived there.
 */
public final class NetTest {
    static final boolean SERVER = "server".equals(System.getProperty("iceandfire.nettest"));
    static final boolean CLIENT = "client".equals(System.getProperty("iceandfire.nettest"));
    static final BlockPos BASE = new BlockPos(8, 200, 8);
    static int tick;
    static int ok;
    static int fail;
    private static ServerPlayer player;
    private static EntityDragonBase dragon;
    private static EntityDragonBase wild;
    private static EntityDragonBase hatchling;
    private static double startY;

    static void check(String name, boolean result, Object detail) {
        if (result) {
            ok++;
        } else {
            fail++;
        }
        IceAndFire.LOGGER.info("[nettest] {} {}: {}", result ? "OK  " : "FAIL", name, detail);
    }

    static void server() {
        if (NetTestFlight.ACTIVE) {
            ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> NetTestFlight.onLogin(handler.player));
            ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> NetTestFlight.onLogout(handler.player));
            ServerTickEvents.END_SERVER_TICK.register(NetTestFlight::serverTick);
            return;
        }
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (player == null) {
                player = handler.player;
                tick = 0;
            }
        });
        // the player has to be gone before the check: 5 ticks later
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (player != null) {
                if (tick > 510 && server.getPlayerCount() == 0 && ++gone == 5) {
                    check("a hatchling leaves a player who logs out", rode && !hatchling.isPassenger() && !hatchling.isRemoved(), hatchling + " on " + hatchling.getVehicle());
                    IceAndFire.LOGGER.info("[nettest] DONE ok={} fail={}", ok, fail);
                    server.halt(false);
                }
                tick++;
                ServerPlayer now = server.getPlayerList().getPlayer(player.getUUID());
                if (now != null) {
                    now.setExperienceLevels(tick); // the client's clock
                }
                try {
                    serverTick(server);
                } catch (Throwable t) {
                    check("server tick " + tick, false, t);
                    IceAndFire.LOGGER.error("[nettest] exception", t);
                }
            }
        });
    }

    private static <T extends Entity> T add(EntityType<T> type, double x, double z) {
        T entity = type.create(player.getLevel());
        entity.moveTo(BASE.getX() + 0.5 + x, BASE.getY(), BASE.getZ() + 0.5 + z, 0, 0);
        if (entity instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setPersistenceRequired();
        }
        player.getLevel().addFreshEntity(entity);
        return entity;
    }

    private static void stand(double x, double z, float yaw) {
        player.teleportTo(player.getLevel(), BASE.getX() + 0.5 + x, BASE.getY(), BASE.getZ() + 0.5 + z, yaw, 0);
    }

    private static void serverTick(MinecraftServer server) {
        ServerLevel level = player.getLevel();
        switch (tick) {
            case 20 -> {
                server.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
                level.setDayTime(6000);
                for (BlockPos pos : BlockPos.betweenClosed(BASE.offset(-24, -1, -24), BASE.offset(24, -1, 24))) {
                    level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
                }
                player.setGameMode(GameType.SURVIVAL);
                for (int x = -3; x <= 3; x++) {
                    for (int z = -3; z <= 3; z++) {
                        level.setChunkForced(x, z, true); // or the mobs below are saved and loaded again as other objects
                    }
                }
                stand(0, 0, 0);
            }
            case 40 -> {
                // the data of an entity already there when the client starts to track it (StartTracking)
                var cow = add(EntityType.COW, 5, 5);
                EntityDataProvider.getCapability(cow).ifPresent(d -> d.frozenData.setFrozen(cow, 2000));
                wild = add(IafEntityRegistry.ICE_DRAGON.get(), 0, 9);
                wild.setAgeInDays(75);
                level.setBlock(BASE.offset(3, 0, 0), IafBlockRegistry.LECTERN.get().defaultBlockState(), 3);
                level.setBlock(BASE.offset(-3, 0, 0), IafBlockRegistry.DRAGONFORGE_FIRE_CORE.get().defaultBlockState(), 3);
                level.setBlock(BASE.offset(-3, 0, 2), IafBlockRegistry.PODIUM_OAK.get().defaultBlockState(), 3);
                ((net.minecraft.world.Container) level.getBlockEntity(BASE.offset(-3, 0, 2))).setItem(0, new ItemStack(IafItemRegistry.DRAGONEGG_RED.get()));
                player.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
                player.getInventory().setItem(1, new ItemStack(IafItemRegistry.GHOST_SWORD.get()));
                player.getInventory().setItem(2, ItemStack.EMPTY);
            }
            case 50 -> {
                wild.setHealth(wild.getMaxHealth());
                lowest = wild.getHealth();
            }
            case 90 -> {
                check("client's hit on a dragon part arrives", lowest < wild.getMaxHealth(), lowest + "/" + wild.getMaxHealth() + " by " + wild.getLastHurtByMob());
                wild.discard();
                stand(0, 0, 180);
            }
            case 112 -> IceAndFire.LOGGER.info("[nettest] in the hand on the server: {}", player.getMainHandItem());
            case 125 -> check("left click with the ghost sword throws its ghost", !level.getEntitiesOfClass(EntityGhostSword.class, new AABB(BASE).inflate(60)).isEmpty() || ghosts > 0, ghosts);
            case 130 -> check("lectern menu open on the server", player.containerMenu instanceof com.github.alexthe666.iceandfire.inventory.ContainerLectern, player.containerMenu.getClass().getSimpleName());
            case 150 -> check("dragon forge menu open on the server", player.containerMenu instanceof com.github.alexthe666.iceandfire.inventory.ContainerDragonForge, player.containerMenu.getClass().getSimpleName());
            case 160 -> {
                dragon = add(IafEntityRegistry.FIRE_DRAGON.get(), 0, 5);
                dragon.setAgeInDays(100);
                dragon.tame(player);
                dragon.setNoAi(false);
            }
            case 200 -> {
                check("client's click mounts the dragon", player.getVehicle() == dragon, player.getVehicle());
                startY = player.getY();
            }
            case 255 -> check("the client's keys fly the dragon", dragon.getY() > startY, startY + " -> " + dragon.getY());
            case 285 -> check("the client's key makes it breathe", dragon.isBreathingFire(), dragon.isBreathingFire());
            case 330 -> {
                check("the client gets off", !player.isPassenger(), player.getVehicle());
                boolean flag = EntityDataProvider.getCapability(player).map(d -> d.miscData.hasDismounted).orElse(false);
                IceAndFire.LOGGER.info("[nettest] dismount flag on the server: {}, health {}", flag, player.getHealth());
                dragon.discard();
                player.setHealth(20);
                stand(0, 0, 0);
            }
            case 340 -> {
                // an animation of the server, an entity event and a pathfinding thread of a live mob
                var cyclops = add(IafEntityRegistry.CYCLOPS.get(), 0, 12);
                cyclops.setAnimation(EntityCyclops.ANIMATION_ROAR);
                com.github.alexthe666.iceandfire.citadel.animation.AnimationHandler.INSTANCE.sendAnimationMessage(cyclops, EntityCyclops.ANIMATION_ROAR);
            }
            case 380 -> {
                player.getInventory().setItem(3, new ItemStack(Items.TOTEM_OF_UNDYING));
                EntityDataProvider.getCapability(player).ifPresent(d -> d.miscData.setLoveTicks(77));
                player.hurt(DamageSource.OUT_OF_WORLD, 1000);
            }
            case 440 -> {
                ServerPlayer now = server.getPlayerList().getPlayer(player.getUUID());
                check("respawned, a new player", now != null && now != player && now.isAlive(), now);
                player = now;
                EntityDataProvider.getCapability(player).ifPresent(d -> check("fresh data after a death", d.miscData.loveTicks == 0, d.miscData.loveTicks));
            }
            // the world spawn may be under water, where a rider floats off its mount
            case 455 -> {
                IceAndFire.LOGGER.info("[nettest] respawned under water: {}", player.isUnderWater());
                stand(0, 0, 0);
            }
            case 470 -> {
                player.getInventory().clearContent(); // the drops of the death lie here, and only an empty hand lifts it
                hatchling = IafEntityRegistry.ICE_DRAGON.get().create(player.getLevel());
                hatchling.moveTo(player.getX() + 1, player.getY(), player.getZ()); // there from the start: the client only seats it when near
                hatchling.setNoAi(true);
                hatchling.setPersistenceRequired();
                hatchling.tame(player);
                hatchling.setAgeInDays(5);
                player.getLevel().addFreshEntity(hatchling);
            }
            case 510 -> {
                IceAndFire.LOGGER.info("[nettest] hand {}, hatchling under water {}", player.getMainHandItem(), hatchling.isUnderWater());
                rode = hatchling.getVehicle() == player;
                check("a click puts the hatchling on the player", rode, hatchling.getVehicle());
            }
            default -> {
            }
        }
        if (tick > 50 && tick < 90) {
            lowest = Math.min(lowest, wild.getHealth());
        }
        if (tick > 90 && tick < 130) {
            ghosts += level.getEntitiesOfClass(EntityGhostSword.class, new AABB(BASE).inflate(60)).size();
        }
    }

    private static int gone;
    private static int ghosts;
    private static boolean rode;
    private static float lowest;
}
