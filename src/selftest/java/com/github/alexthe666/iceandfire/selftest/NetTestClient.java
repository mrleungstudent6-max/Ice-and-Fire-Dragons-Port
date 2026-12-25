package com.github.alexthe666.iceandfire.selftest;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.*;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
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

import static com.github.alexthe666.iceandfire.selftest.NetTest.*;

/** The client half of {@link NetTest} */
final class NetTestClient {
    private static boolean connecting;

    static void client(Minecraft mc) {
        // not with --server: this version joins before its models are there, and crashes in the first block update
        if (!connecting && mc.level == null && mc.getOverlay() == null && mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen) {
            connecting = true;
            String address = "127.0.0.1:" + System.getProperty("iceandfire.nettest.port");
            net.minecraft.client.gui.screens.ConnectScreen.startConnecting(mc.screen, mc, net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(address), new net.minecraft.client.multiplayer.ServerData("nettest", address, false));
        }
        if (NetTestFlight.ACTIVE) {
            if (mc.player == null || mc.level == null) {
                NetTestFlight.Client.offline(mc);
            } else {
                mc.options.pauseOnLostFocus = false;
                NetTestFlight.Client.tick(mc);
            }
            return;
        }
        if (mc.player == null || mc.level == null) {
            return;
        }
        mc.options.pauseOnLostFocus = false;
        // the server's ticks, see NetTest
        while (tick < mc.player.experienceLevel && mc.level != null) {
            tick++;
            try {
                clientTick(mc);
            } catch (Throwable t) {
                check("client tick " + tick, false, t);
                IceAndFire.LOGGER.error("[nettest] exception", t);
            }
        }
    }

    private static <T extends Entity> T nearest(Minecraft mc, Class<T> type) {
        T best = null;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (type.isInstance(e) && (best == null || e.distanceToSqr(mc.player) < best.distanceToSqr(mc.player))) {
                best = type.cast(e);
            }
        }
        return best;
    }

    private static void useBlock(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, mc.level, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static void clientTick(Minecraft mc) throws Exception {
        roar(mc);
        switch (tick) {
            case 75 -> {
                var cow = nearest(mc, net.minecraft.world.entity.animal.Cow.class);
                check("frozen data came with the entity", cow != null && EntityDataProvider.getCapability(cow).map(d -> d.frozenData.isFrozen).orElse(false), cow);
                check("podium item on the client", mc.level.getBlockEntity(BASE.offset(-3, 0, 2)) instanceof net.minecraft.world.Container c && c.getItem(0).is(IafItemRegistry.DRAGONEGG_RED.get()), "");
                mc.player.getInventory().selected = 0;
                EntityDragonPart part = nearest(mc, EntityDragonPart.class);
                check("dragon parts on the client", part != null, part);
                if (part != null) {
                    IceAndFire.LOGGER.info("[nettest] parent of the part: {}", part.getParent());
                    mc.gameMode.attack(mc.player, part);
                }
            }
            case 105 -> mc.player.getInventory().selected = 1;
            case 110 -> net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.getKey(mc.options.keyAttack.saveString()));
            case 112 -> IceAndFire.LOGGER.info("[nettest] hand {}, looks at {}, screen {}, strength {}", mc.player.getMainHandItem(), mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult e ? e.getEntity() : mc.hitResult, mc.screen, mc.player.getAttackStrengthScale(0));
            case 118 -> {
                mc.player.getInventory().selected = 2;
                useBlock(mc, BASE.offset(3, 0, 0));
            }
            case 126 -> check("lectern screen", mc.screen instanceof com.github.alexthe666.iceandfire.client.gui.GuiLectern, mc.screen);
            case 133 -> mc.player.closeContainer();
            case 138 -> useBlock(mc, BASE.offset(-3, 0, 0));
            case 146 -> check("dragon forge screen", mc.screen instanceof com.github.alexthe666.iceandfire.client.gui.GuiDragonForge, mc.screen);
            case 155 -> {
                mc.player.closeContainer();
                jei();
            }
            case 185 -> {
                EntityFireDragon own = nearest(mc, EntityFireDragon.class);
                check("tamed dragon on the client", own != null && own.isOwnedBy(mc.player), own);
                if (own != null) {
                    mc.gameMode.interact(mc.player, own, InteractionHand.MAIN_HAND);
                }
            }
            case 200 -> mc.options.keyJump.setDown(true);
            case 250 -> mc.options.keyJump.setDown(false);
            case 262 -> com.github.alexthe666.iceandfire.client.IafKeybindRegistry.dragon_fireAttack.setDown(true);
            case 295 -> {
                com.github.alexthe666.iceandfire.client.IafKeybindRegistry.dragon_fireAttack.setDown(false);
                mc.options.keyShift.setDown(true);
            }
            case 320 -> mc.options.keyShift.setDown(false);
            // the client's and the server's ticks are some apart: any tick with the roar counts (see roar())
            case 410 -> check("animation of the server on the client", roarTick >= 0, roarTick);
            case 420 -> {
                check("the client died", mc.player.isDeadOrDying(), mc.player.getHealth());
                mc.player.respawn();
            }
            case 495 -> {
                EntityIceDragon own = nearest(mc, EntityIceDragon.class);
                if (own != null) {
                    mc.gameMode.interact(mc.player, own, InteractionHand.MAIN_HAND);
                }
            }
            case 520 -> {
                EntityIceDragon own = nearest(mc, EntityIceDragon.class);
                check("hatchling on the player", own != null && own.getVehicle() == mc.player, own);
                IceAndFire.LOGGER.info("[nettest] CLIENT DONE ok={} fail={}", ok, fail);
                mc.level.disconnect();
                mc.stop();
            }
            default -> {
            }
        }
    }

    /** With JEI in the run (-Pwith_jei): the mod's categories and how many recipes they hold */
    private static void jei() throws Exception {
        if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("jei")) {
            return;
        }
        Object runtime = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
        Object recipes = Class.forName("mezz.jei.api.runtime.IJeiRuntime").getMethod("getRecipeManager").invoke(runtime);
        Class<?> manager = Class.forName("mezz.jei.api.recipe.IRecipeManager");
        Object lookup = manager.getMethod("createRecipeCategoryLookup").invoke(recipes);
        var categories = ((java.util.stream.Stream<?>) Class.forName("mezz.jei.api.recipe.IRecipeCategoriesLookup").getMethod("get").invoke(lookup)).toList();
        java.util.Map<String, Long> found = new java.util.TreeMap<>();
        for (Object category : categories) {
            Object type = Class.forName("mezz.jei.api.recipe.category.IRecipeCategory").getMethod("getRecipeType").invoke(category);
            String id = String.valueOf(type.getClass().getMethod("getUid").invoke(type));
            if (id.endsWith("dragonforge")) {
                Object of = manager.getMethod("createRecipeLookup", type.getClass()).invoke(recipes, type);
                found.put(id, ((java.util.stream.Stream<?>) Class.forName("mezz.jei.api.recipe.IRecipeLookup").getMethod("get").invoke(of)).count());
            }
        }
        check("JEI categories", found.size() == 3 && !found.containsValue(0L), found);
    }

    private static int roarTick = -1;

    /** The first tick (of this class) the roaring cyclops was seen in */
    private static void roar(Minecraft mc) {
        if (tick < 320 || tick > 410) return;
        EntityCyclops cyclops = nearest(mc, EntityCyclops.class);
        if (cyclops != null && tick % 3 == 0) {
            IceAndFire.LOGGER.info("[nettest] client tick {}: cyclops age {} animation {} tick {}", tick, cyclops.tickCount, org.apache.commons.lang3.ArrayUtils.indexOf(cyclops.getAnimations(), cyclops.getAnimation()), cyclops.getAnimationTick());
        }
        if (roarTick >= 0) return;
        if (cyclops != null && cyclops.getAnimation() == EntityCyclops.ANIMATION_ROAR) roarTick = tick;
    }
}
