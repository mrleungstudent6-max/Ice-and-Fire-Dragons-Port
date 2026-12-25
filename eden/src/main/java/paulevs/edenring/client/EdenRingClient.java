package paulevs.edenring.client;

import paulevs.edenring.EdenRing;
import net.minecraft.client.renderer.Sheets;
import net.fabricmc.fabric.api.event.client.ClientSpriteRegistryCallback;
import paulevs.edenring.client.SubmitNodeCollector;
import paulevs.edenring.lib.Vector3f;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import com.mojang.blaze3d.vertex.PoseStack;
import paulevs.edenring.ModParts;
import paulevs.edenring.client.environment.renderers.EdenSprites;
import paulevs.edenring.gui.GuideBookScreen;
import paulevs.edenring.items.BalloonMushroomBlockItem;
import paulevs.edenring.items.GuideBookItem;
import paulevs.edenring.registries.EdenBlockEntitiesRenderers;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenEntitiesRenderers;
import paulevs.edenring.registries.EdenParticleFactories;


public class EdenRingClient implements ClientModInitializer {
	public static EdenClientConfig CLIENT_CONFIG;

	@Override
	public void onInitializeClient() {
		if (!ModParts.EDEN_RING) return;
		CLIENT_CONFIG = new EdenClientConfig();
		EdenBlockEntitiesRenderers.init();
		EdenEntitiesRenderers.init();
		EdenParticleFactories.register();
		EdenSprites.init();
		for (String wood : new String[] {"auritis", "balloon_mushroom", "brain_tree", "pulse_tree"}) {
			for (String side : new String[] {"", "_left", "_right"}) {
				ClientSpriteRegistryCallback.event(Sheets.CHEST_SHEET).register((atlas, sprites) -> sprites.register(EdenRing.makeID("entity/chest/" + wood + "_chest" + side)));
			}
		}
		EdenRenderLayers.init();
		GuideBookItem.screenOpener = () -> Minecraft.getInstance().setScreen(new GuideBookScreen());
		WorldRenderEvents.BEFORE_ENTITIES.register(EdenRingClient::submitBalloonOutline);
		tint(EdenTints.GRASS,
			EdenBlocks.EDEN_GRASS_BLOCK, EdenBlocks.PARIGNUM, EdenBlocks.GOLDEN_GRASS, EdenBlocks.COPPER_GRASS, EdenBlocks.IRON_GRASS, EdenBlocks.GOLD_GRASS,
			EdenBlocks.TALL_COPPER_GRASS, EdenBlocks.TALL_IRON_GRASS, EdenBlocks.TALL_GOLD_GRASS, EdenBlocks.LONLIX, EdenBlocks.VIOLUM,
			EdenBlocks.LIMPHIUM_SAPLING, EdenBlocks.LIMPHIUM, EdenBlocks.ALAESPES, EdenBlocks.EDEN_VINE);
		tint(EdenTints.MOSS, EdenBlocks.EDEN_MOSS);
		tint(EdenTints.VOLVOX, EdenBlocks.VOLVOX_BLOCK);
		// the items: one colour, only on the layers that are grass
		int grass = 0xFF7CBD6B;
		ColorProviderRegistry.ITEM.register((stack, layer) -> layer == 1 ? grass : -1,
			EdenBlocks.ALAESPES, EdenBlocks.COPPER_GRASS, EdenBlocks.EDEN_VINE, EdenBlocks.GOLD_GRASS, EdenBlocks.GOLDEN_GRASS, EdenBlocks.IRON_GRASS,
			EdenBlocks.LIMPHIUM_SAPLING, EdenBlocks.LONLIX, EdenBlocks.TALL_COPPER_GRASS, EdenBlocks.TALL_GOLD_GRASS, EdenBlocks.TALL_IRON_GRASS, EdenBlocks.VIOLUM);
		ColorProviderRegistry.ITEM.register((stack, layer) -> grass, EdenBlocks.EDEN_GRASS_BLOCK, EdenBlocks.EDEN_MOSS);
		ColorProviderRegistry.ITEM.register((stack, layer) -> layer == 0 ? grass : -1, EdenBlocks.PARIGNUM);
	}

	/** The same colour for every tint index, as in the original */
	private static void tint(net.minecraft.client.color.block.BlockColor source, Block... blocks) {
		ColorProviderRegistry.BLOCK.register(source, blocks);
	}

	/** Shows where a balloon mushroom, which can be placed in the air, would go */
	private static void submitBalloonOutline(WorldRenderContext context) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null || minecraft.player == null || !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() == HitResult.Type.ENTITY) return;
		if (!(minecraft.player.getMainHandItem().getItem() instanceof BalloonMushroomBlockItem)) return;
		BlockPos pos = hit.getBlockPos();
		if (!minecraft.level.getBlockState(pos).getMaterial().isReplaceable()) return;
		BlockState state = EdenBlocks.BALLOON_MUSHROOM_BLOCK.defaultBlockState();
		Vec3 camera = context.camera().getPosition();
		PoseStack poseStack = context.matrixStack();
		poseStack.pushPose();
		poseStack.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
		VoxelShape shape = state.getShape(minecraft.level, pos, CollisionContext.of(minecraft.player));
		new SubmitNodeCollector(context.consumers()).submitCustomGeometry(poseStack, RenderType.lines(), (pose, lines) -> shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
			Vector3f normal = new Vector3f((float) (x2 - x1), (float) (y2 - y1), (float) (z2 - z1)).normalize();
			lines.vertex(pose.pose(), (float) x1, (float) y1, (float) z1).color(0x80B3748E).normal(pose.normal(), normal.x, normal.y, normal.z).endVertex();
			lines.vertex(pose.pose(), (float) x2, (float) y2, (float) z2).color(0x80B3748E).normal(pose.normal(), normal.x, normal.y, normal.z).endVertex();
		}));
		poseStack.popPose();
	}
}
