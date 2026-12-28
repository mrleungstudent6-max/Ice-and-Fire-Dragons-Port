package paulevs.edenring.client;

import net.minecraft.client.renderer.Sheets;
import paulevs.edenring.client.SubmitNodeCollector;
import paulevs.edenring.lib.Vector3f;
import net.minecraft.world.phys.shapes.VoxelShape;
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
import net.minecraftforge.client.event.ColorHandlerEvent;
import paulevs.edenring.gui.GuideBookScreen;
import paulevs.edenring.items.BalloonMushroomBlockItem;
import paulevs.edenring.items.GuideBookItem;
import paulevs.edenring.registries.EdenBlocks;


public class EdenRingClient {
	public static EdenClientConfig CLIENT_CONFIG;

	/** Before the game loads its resources: the config is asked for by the renderers */
	public static void init() {
		CLIENT_CONFIG = new EdenClientConfig();
		GuideBookItem.screenOpener = () -> Minecraft.getInstance().setScreen(new GuideBookScreen());
	}

	/** The same colour for every tint index, as in the original */
	public static void blockColors(ColorHandlerEvent.Block event) {
		event.getBlockColors().register(EdenTints.GRASS,
			EdenBlocks.EDEN_GRASS_BLOCK, EdenBlocks.PARIGNUM, EdenBlocks.GOLDEN_GRASS, EdenBlocks.COPPER_GRASS, EdenBlocks.IRON_GRASS, EdenBlocks.GOLD_GRASS,
			EdenBlocks.TALL_COPPER_GRASS, EdenBlocks.TALL_IRON_GRASS, EdenBlocks.TALL_GOLD_GRASS, EdenBlocks.LONLIX, EdenBlocks.VIOLUM,
			EdenBlocks.LIMPHIUM_SAPLING, EdenBlocks.LIMPHIUM, EdenBlocks.ALAESPES, EdenBlocks.EDEN_VINE);
		event.getBlockColors().register(EdenTints.MOSS, EdenBlocks.EDEN_MOSS);
		event.getBlockColors().register(EdenTints.VOLVOX, EdenBlocks.VOLVOX_BLOCK);
	}

	public static void itemColors(ColorHandlerEvent.Item event) {
		// the items: one colour, only on the layers that are grass
		int grass = 0xFF7CBD6B;
		event.getItemColors().register((stack, layer) -> layer == 1 ? grass : -1,
			EdenBlocks.ALAESPES, EdenBlocks.COPPER_GRASS, EdenBlocks.EDEN_VINE, EdenBlocks.GOLD_GRASS, EdenBlocks.GOLDEN_GRASS, EdenBlocks.IRON_GRASS,
			EdenBlocks.LIMPHIUM_SAPLING, EdenBlocks.LONLIX, EdenBlocks.TALL_COPPER_GRASS, EdenBlocks.TALL_GOLD_GRASS, EdenBlocks.TALL_IRON_GRASS, EdenBlocks.VIOLUM);
		event.getItemColors().register((stack, layer) -> grass, EdenBlocks.EDEN_GRASS_BLOCK, EdenBlocks.EDEN_MOSS);
		event.getItemColors().register((stack, layer) -> layer == 0 ? grass : -1, EdenBlocks.PARIGNUM);
	}

	/** Shows where a balloon mushroom, which can be placed in the air, would go */
	public static void submitBalloonOutline(LevelView context) {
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
