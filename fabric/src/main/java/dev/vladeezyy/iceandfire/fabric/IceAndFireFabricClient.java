package dev.vladeezyy.iceandfire.fabric;

import java.util.List;
import java.util.ArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.Minecraft;
import com.github.alexthe666.iceandfire.client.model.armor.ArmorModelBase;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import dev.vladeezyy.iceandfire.platform.ClientRecipes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.github.alexthe666.iceandfire.CommonProxy;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.client.IafClientSetup;
import com.github.alexthe666.iceandfire.client.IafItemRenderers;
import com.github.alexthe666.iceandfire.client.render.IafBufferSource;
import com.github.alexthe666.iceandfire.client.gui.IafGuiRegistry;
import com.github.alexthe666.iceandfire.config.ConfigHolder;
import com.github.alexthe666.iceandfire.item.IafArmorTextureItem;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import dev.vladeezyy.iceandfire.bus.ClientEventIndex;
import dev.vladeezyy.iceandfire.bus.IafBus;
import dev.vladeezyy.iceandfire.bus.RenderLevelStageEvent;
import dev.vladeezyy.iceandfire.platform.PacketContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.model.Model;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;

import java.util.function.BiConsumer;

/** The client side of Ice and Fire on Fabric */
public final class IceAndFireFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricConfig.load(ConfigHolder.CLIENT_SPEC, "client");
        if (!paulevs.edenring.ModParts.ICE_AND_FIRE) {
            return; // content = "eden_ring"
        }
        CommonProxy.onConfigLoaded(true);
        FabricPlatform.clientSender = ClientPlayNetworking::send;
        registerClientPackets();
        ClientEventIndex.register();

        IafBus.post(new dev.vladeezyy.iceandfire.bus.FMLClientSetupEvent());
        IceAndFire.PROXY.clientInit();
        IafGuiRegistry.register(new IafGuiRegistry.ScreenSink() {
            @Override
            public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> constructor) {
                MenuScreens.register(type, constructor);
            }
        });
        registerItemRenderers();
        registerArmorRenderers();
        // the pathfinding debug lines (NeoForge: RenderLevelStageEvent after the opaque blocks)
        WorldRenderEvents.BEFORE_ENTITIES.register(context -> IafBus.post(new RenderLevelStageEvent(
            RenderLevelStageEvent.Stage.AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS, new PoseStack(), Minecraft.getInstance().getDeltaTracker())));
        // the dragon forge recipes for the forge screen and JEI
        ClientPlayNetworking.registerGlobalReceiver(DragonForgeRecipesPayload.TYPE, (payload, context) -> ClientRecipes.setDragonForge(payload.recipes()));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerClientPackets() {
        for (var entry : FabricNetwork.CLIENT_HANDLERS.entrySet()) {
            BiConsumer<CustomPacketPayload, PacketContext> handler = (BiConsumer<CustomPacketPayload, PacketContext>) entry.getValue();
            ClientPlayNetworking.registerGlobalReceiver((CustomPacketPayload.Type) entry.getKey(), (payload, context) -> handler.accept((CustomPacketPayload) payload, new PacketContext() {
                @Override
                public Player player() {
                    return context.player();
                }

                @Override
                public void enqueueWork(Runnable work) {
                    context.client().execute(work);
                }

                @Override
                public PacketFlow flow() {
                    return PacketFlow.CLIENTBOUND;
                }
            }));
        }
    }

    /** The items drawn in code (builtin/entity models), from IafItemRenderers as on NeoForge */
    private static void registerItemRenderers() {
        for (var entry : IafItemRegistry.ITEMS.getEntries()) {
            var renderer = IafItemRenderers.itemRenderer(entry.get());
            if (renderer != null) {
                BuiltinItemRendererRegistry.INSTANCE.register(entry.get(), (stack, mode, poseStack, target, light, overlay) -> {
                    IafBufferSource buffers = new IafBufferSource();
                    renderer.get().renderByItem(stack, mode, poseStack, buffers, light, overlay);
                    buffers.submit(target);
                });
            }
        }
    }

    /** The mod's armor: its own models and textures (IafItemRenderers, as NeoForge's item client extensions), posed from the wearer */
    private static void registerArmorRenderers() {
        List<Item> armor = new ArrayList<>();
        for (var entry : IafItemRegistry.ITEMS.getEntries()) {
            if (entry.get() instanceof IafArmorTextureItem) {
                armor.add(entry.get());
            }
        }
        ArmorRenderer.register((poseStack, buffers, stack, state, slot, light, contextModel) -> {
            Model model = IafItemRenderers.armorModel(stack, contextModel);
            if (model instanceof ArmorModelBase armorModel) {
                // the wearer's pose (players, armor stands and mobs), then the parts of the slot (HumanoidArmorLayer)
                contextModel.copyPropertiesTo(armorModel);
                armorModel.showSlot(slot);
            }
            ResourceLocation texture = IafItemRenderers.armorTexture(stack, MissingTextureAtlasSprite.getLocation());
            model.renderToBuffer(poseStack, ItemRenderer.getArmorFoilBuffer(buffers, RenderType.armorCutoutNoCull(texture), stack.hasFoil()), light, OverlayTexture.NO_OVERLAY);
        }, armor.toArray(Item[]::new));
    }
}
