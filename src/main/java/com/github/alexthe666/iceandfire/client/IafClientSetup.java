package com.github.alexthe666.iceandfire.client;

import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;

import com.github.alexthe666.iceandfire.citadel.client.model.TabulaModel;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.client.gui.IafGuiRegistry;
import com.github.alexthe666.iceandfire.client.model.*;
import com.github.alexthe666.iceandfire.client.model.animator.FireDragonTabulaModelAnimator;
import com.github.alexthe666.iceandfire.client.model.animator.IceDragonTabulaModelAnimator;
import com.github.alexthe666.iceandfire.client.model.animator.LightningTabulaDragonAnimator;
import com.github.alexthe666.iceandfire.client.model.animator.SeaSerpentTabulaModelAnimator;
import com.github.alexthe666.iceandfire.client.model.util.*;
import com.github.alexthe666.iceandfire.client.render.entity.*;
import com.github.alexthe666.iceandfire.client.render.tile.*;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.entity.tile.IafTileEntityRegistry;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.github.alexthe666.iceandfire.item.ItemDragonBow;
import com.github.alexthe666.iceandfire.item.ItemDragonHorn;
import com.github.alexthe666.iceandfire.item.ItemSummoningCrystal;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import com.github.alexthe666.iceandfire.forge.api.distmarker.Dist;

import java.io.IOException;

public class IafClientSetup {

    public static TabulaModel FIRE_DRAGON_BASE_MODEL;
    public static TabulaModel ICE_DRAGON_BASE_MODEL;
    public static TabulaModel SEA_SERPENT_BASE_MODEL;
    public static TabulaModel LIGHTNING_DRAGON_BASE_MODEL;
    private static ShaderInstance rendertypeDreadPortalShader;
    public static final ResourceLocation GHOST_CHEST_LOCATION = new ResourceLocation(IceAndFire.MODID, "models/ghost/ghost_chest");
    public static final ResourceLocation GHOST_CHEST_LEFT_LOCATION = new ResourceLocation(IceAndFire.MODID, "models/ghost/ghost_chest_left");
    public static final ResourceLocation GHOST_CHEST_RIGHT_LOCATION = new ResourceLocation(IceAndFire.MODID, "models/ghost/ghost_chest_right");


    public static void clientInit() {
        EntityRenderers.register(IafEntityRegistry.FIRE_DRAGON.get(), x -> new RenderDragonBase(x, FIRE_DRAGON_BASE_MODEL, 0));
        EntityRenderers.register(IafEntityRegistry.ICE_DRAGON.get(), manager -> new RenderDragonBase(manager, ICE_DRAGON_BASE_MODEL, 1));
        EntityRenderers.register(IafEntityRegistry.LIGHTNING_DRAGON.get(), manager -> new RenderLightningDragon(manager, LIGHTNING_DRAGON_BASE_MODEL, 2));
        EntityRenderers.register(IafEntityRegistry.DRAGON_EGG.get(), RenderDragonEgg::new);
        EntityRenderers.register(IafEntityRegistry.DRAGON_ARROW.get(), RenderDragonArrow::new);
        EntityRenderers.register(IafEntityRegistry.DRAGON_SKULL.get(), manager -> new RenderDragonSkull(manager, FIRE_DRAGON_BASE_MODEL, ICE_DRAGON_BASE_MODEL, LIGHTNING_DRAGON_BASE_MODEL));
        EntityRenderers.register(IafEntityRegistry.FIRE_DRAGON_CHARGE.get(), manager -> new RenderDragonFireCharge(manager, true));
        EntityRenderers.register(IafEntityRegistry.ICE_DRAGON_CHARGE.get(), manager -> new RenderDragonFireCharge(manager, false));
        EntityRenderers.register(IafEntityRegistry.LIGHTNING_DRAGON_CHARGE.get(), RenderDragonLightningCharge::new);
        EntityRenderers.register(IafEntityRegistry.HIPPOGRYPH_EGG.get(), ThrownItemRenderer::new);
        EntityRenderers.register(IafEntityRegistry.HIPPOGRYPH.get(), RenderHippogryph::new);
        EntityRenderers.register(IafEntityRegistry.STONE_STATUE.get(), RenderStoneStatue::new);
        EntityRenderers.register(IafEntityRegistry.GORGON.get(), RenderGorgon::new);
        EntityRenderers.register(IafEntityRegistry.PIXIE.get(), RenderPixie::new);
        EntityRenderers.register(IafEntityRegistry.CYCLOPS.get(), RenderCyclops::new);
        EntityRenderers.register(IafEntityRegistry.SIREN.get(), RenderSiren::new);
        EntityRenderers.register(IafEntityRegistry.HIPPOCAMPUS.get(), RenderHippocampus::new);
        EntityRenderers.register(IafEntityRegistry.DEATH_WORM.get(), RenderDeathWorm::new);
        EntityRenderers.register(IafEntityRegistry.DEATH_WORM_EGG.get(), ThrownItemRenderer::new);
        EntityRenderers.register(IafEntityRegistry.COCKATRICE.get(), RenderCockatrice::new);
        EntityRenderers.register(IafEntityRegistry.COCKATRICE_EGG.get(), ThrownItemRenderer::new);
        EntityRenderers.register(IafEntityRegistry.STYMPHALIAN_BIRD.get(), RenderStymphalianBird::new);
        EntityRenderers.register(IafEntityRegistry.STYMPHALIAN_FEATHER.get(), RenderStymphalianFeather::new);
        EntityRenderers.register(IafEntityRegistry.STYMPHALIAN_ARROW.get(), RenderStymphalianArrow::new);
        EntityRenderers.register(IafEntityRegistry.TROLL.get(), RenderTroll::new);
        EntityRenderers.register(IafEntityRegistry.MYRMEX_WORKER.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexWorker(), 0.5F));
        EntityRenderers.register(IafEntityRegistry.MYRMEX_SOLDIER.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexSoldier(), 0.75F));
        EntityRenderers.register(IafEntityRegistry.MYRMEX_QUEEN.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexQueen(), 1.25F));
        EntityRenderers.register(IafEntityRegistry.MYRMEX_EGG.get(), RenderMyrmexEgg::new);
        EntityRenderers.register(IafEntityRegistry.MYRMEX_SENTINEL.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexSentinel(), 0.85F));
        EntityRenderers.register(IafEntityRegistry.MYRMEX_ROYAL.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexRoyal(), 0.75F));
        EntityRenderers.register(IafEntityRegistry.MYRMEX_SWARMER.get(), manager -> new RenderMyrmexBase(manager, new ModelMyrmexRoyal(), 0.25F));
        EntityRenderers.register(IafEntityRegistry.AMPHITHERE.get(), RenderAmphithere::new);
        EntityRenderers.register(IafEntityRegistry.AMPHITHERE_ARROW.get(), RenderAmphithereArrow::new);
        EntityRenderers.register(IafEntityRegistry.SEA_SERPENT.get(), manager -> new RenderSeaSerpent(manager, SEA_SERPENT_BASE_MODEL));
        EntityRenderers.register(IafEntityRegistry.SEA_SERPENT_BUBBLES.get(), RenderNothing::new);
        EntityRenderers.register(IafEntityRegistry.SEA_SERPENT_ARROW.get(), RenderSeaSerpentArrow::new);
        EntityRenderers.register(IafEntityRegistry.CHAIN_TIE.get(), RenderChainTie::new);
        EntityRenderers.register(IafEntityRegistry.PIXIE_CHARGE.get(), RenderNothing::new);
        EntityRenderers.register(IafEntityRegistry.TIDE_TRIDENT.get(), RenderTideTrident::new);
        EntityRenderers.register(IafEntityRegistry.MOB_SKULL.get(), manager -> new RenderMobSkull(manager, SEA_SERPENT_BASE_MODEL));
        EntityRenderers.register(IafEntityRegistry.DREAD_SCUTTLER.get(), RenderDreadScuttler::new);
        EntityRenderers.register(IafEntityRegistry.DREAD_GHOUL.get(), RenderDreadGhoul::new);
        EntityRenderers.register(IafEntityRegistry.DREAD_BEAST.get(), RenderDreadBeast::new);
        EntityRenderers.register(IafEntityRegistry.DREAD_SCUTTLER.get(), RenderDreadScuttler::new);
        EntityRenderers.register(IafEntityRegistry.DREAD_THRALL.get(), RenderDreadThrall::new);
        EntityRenderers.register(IafEntityRegistry.DREAD_LICH.get(), RenderDreadLich::new);
        EntityRenderers.register(IafEntityRegistry.DREAD_LICH_SKULL.get(), RenderDreadLichSkull::new);
        EntityRenderers.register(IafEntityRegistry.DREAD_KNIGHT.get(), RenderDreadKnight::new);
        EntityRenderers.register(IafEntityRegistry.DREAD_HORSE.get(), RenderDreadHorse::new);
        EntityRenderers.register(IafEntityRegistry.HYDRA.get(), RenderHydra::new);
        EntityRenderers.register(IafEntityRegistry.HYDRA_BREATH.get(), RenderNothing::new);
        EntityRenderers.register(IafEntityRegistry.HYDRA_ARROW.get(), RenderHydraArrow::new);
        EntityRenderers.register(IafEntityRegistry.SLOW_MULTIPART.get(), RenderNothing::new);
        EntityRenderers.register(IafEntityRegistry.DRAGON_MULTIPART.get(), RenderNothing::new);
        EntityRenderers.register(IafEntityRegistry.CYCLOPS_MULTIPART.get(), RenderNothing::new);
        EntityRenderers.register(IafEntityRegistry.HYDRA_MULTIPART.get(), RenderNothing::new);
        EntityRenderers.register(IafEntityRegistry.GHOST.get(), RenderGhost::new);
        EntityRenderers.register(IafEntityRegistry.GHOST_SWORD.get(), RenderGhostSword::new);

        BlockEntityRenderers.register(IafTileEntityRegistry.PODIUM.get(), RenderPodium::new);
        BlockEntityRenderers.register(IafTileEntityRegistry.IAF_LECTERN.get(), RenderLectern::new);
        BlockEntityRenderers.register(IafTileEntityRegistry.EGG_IN_ICE.get(), RenderEggInIce::new);
        BlockEntityRenderers.register(IafTileEntityRegistry.PIXIE_HOUSE.get(), RenderPixieHouse::new);
        BlockEntityRenderers.register(IafTileEntityRegistry.PIXIE_JAR.get(), RenderJar::new);
        BlockEntityRenderers.register(IafTileEntityRegistry.DREAD_PORTAL.get(), RenderDreadPortal::new);
        BlockEntityRenderers.register(IafTileEntityRegistry.DREAD_SPAWNER.get(), RenderDreadSpawner::new);
        BlockEntityRenderers.register(IafTileEntityRegistry.GHOST_CHEST.get(), RenderGhostChest::new);

    }

    /**
     * Fabric API has no event for this yet: GameRendererMixin calls it when the game loads its shaders. The game looks for
     * shaders in its own namespace only, so the files of this one are there, with the name of the mod in front.
     */
    public static void loadShaders(net.minecraft.server.packs.resources.ResourceProvider resources) {
        ShaderInstance old = rendertypeDreadPortalShader;
        rendertypeDreadPortalShader = null;
        if (old != null) {
            old.close();
        }
        try {
            rendertypeDreadPortalShader = new ShaderInstance(resources, "iceandfire_rendertype_dread_portal", DefaultVertexFormat.POSITION_COLOR);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException("could not load the shader of the dread portal", e);
        }
    }

    public static ShaderInstance getRendertypeDreadPortalShader() {
        return rendertypeDreadPortalShader;
    }

    public static void setupClient() {
            IafGuiRegistry.register();
            EnumSeaSerpentAnimations.initializeSerpentModels();
            DragonAnimationsLibrary.register(EnumDragonPoses.values(), EnumDragonModelTypes.values());

            try {
                SEA_SERPENT_BASE_MODEL = new TabulaModel(TabulaModelHandlerHelper.loadTabulaModel("/assets/iceandfire/models/tabula/seaserpent/seaserpent_base"), new SeaSerpentTabulaModelAnimator());
                FIRE_DRAGON_BASE_MODEL = new TabulaModel(TabulaModelHandlerHelper.loadTabulaModel("/assets/iceandfire/models/tabula/firedragon/firedragon_ground"), new FireDragonTabulaModelAnimator());
                ICE_DRAGON_BASE_MODEL = new TabulaModel(TabulaModelHandlerHelper.loadTabulaModel("/assets/iceandfire/models/tabula/icedragon/icedragon_ground"), new IceDragonTabulaModelAnimator());
                LIGHTNING_DRAGON_BASE_MODEL = new TabulaModel(TabulaModelHandlerHelper.loadTabulaModel("/assets/iceandfire/models/tabula/lightningdragon/lightningdragon_ground"), new LightningTabulaDragonAnimator());
            } catch (IOException e) {
                e.printStackTrace();
            }

        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.GOLD_PILE.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.SILVER_PILE.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.LECTERN.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PODIUM_OAK.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PODIUM_BIRCH.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PODIUM_SPRUCE.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PODIUM_JUNGLE.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PODIUM_ACACIA.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PODIUM_DARK_OAK.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.FIRE_LILY.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.FROST_LILY.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.LIGHTNING_LILY.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.DRAGON_ICE_SPIKES.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.MYRMEX_DESERT_RESIN_BLOCK.get(), RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.MYRMEX_DESERT_RESIN_GLASS.get(), RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.MYRMEX_JUNGLE_RESIN_BLOCK.get(), RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.MYRMEX_JUNGLE_RESIN_GLASS.get(), RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.MYRMEX_DESERT_BIOLIGHT.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.MYRMEX_JUNGLE_BIOLIGHT.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.DREAD_STONE_FACE.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.DREAD_TORCH.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.BURNT_TORCH.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.EGG_IN_ICE.get(), RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.JAR_EMPTY.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.JAR_PIXIE_0.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.JAR_PIXIE_1.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.JAR_PIXIE_2.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.JAR_PIXIE_3.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.JAR_PIXIE_4.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PIXIE_HOUSE_MUSHROOM_BROWN.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PIXIE_HOUSE_MUSHROOM_RED.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PIXIE_HOUSE_OAK.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PIXIE_HOUSE_BIRCH.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PIXIE_HOUSE_SPRUCE.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.PIXIE_HOUSE_DARK_OAK.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.DREAD_SPAWNER.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.DREAD_TORCH_WALL.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(IafBlockRegistry.BURNT_TORCH_WALL.get(), RenderType.cutout());
        ItemPropertyFunction pulling = ItemProperties.getProperty(Items.BOW, new ResourceLocation("pulling"));
        ClampedItemPropertyFunction pull = (stack, worldIn, entity, p) -> {
            if (entity == null) {
                return 0.0F;
            } else {
                ItemDragonBow item = ((ItemDragonBow) stack.getItem());
                return entity.getUseItem() != stack ? 0.0F : (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
            }
        };

            ItemProperties.register(IafItemRegistry.DRAGON_BOW.get().asItem(), new ResourceLocation("pulling"), (stack, level, entity, p) -> pulling.call(stack, level, entity, p));
            ItemProperties.register(IafItemRegistry.DRAGON_BOW.get().asItem(), new ResourceLocation("pull"), pull);
            ItemProperties.register(IafItemRegistry.DRAGON_HORN.get(), new ResourceLocation("iceorfire"), (stack, level, entity, p) -> {
                return ItemDragonHorn.getDragonType(stack) * 0.25F;
            });
            ItemProperties.register(IafItemRegistry.SUMMONING_CRYSTAL_FIRE.get(), new ResourceLocation("has_dragon"), (stack, level, entity, p) -> {
                return ItemSummoningCrystal.hasDragon(stack) ? 1.0F : 0.0F;
            });
            ItemProperties.register(IafItemRegistry.SUMMONING_CRYSTAL_ICE.get(), new ResourceLocation("has_dragon"), (stack, level, entity, p) -> {
                return ItemSummoningCrystal.hasDragon(stack) ? 1.0F : 0.0F;
            });
            ItemProperties.register(IafItemRegistry.SUMMONING_CRYSTAL_LIGHTNING.get(), new ResourceLocation("has_dragon"), (stack, level, entity, p) -> {
                return ItemSummoningCrystal.hasDragon(stack) ? 1.0F : 0.0F;
            });
            ItemProperties.register(IafItemRegistry.TIDE_TRIDENT.get(), new ResourceLocation("throwing"), (stack, level, entity, p) -> {
                return entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F;
            });
    }

}
