package paulevs.edenring.blocks.entities.renderers;

import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import paulevs.edenring.wood.EdenChestBlockEntity;

/** The chest of the game with the textures of the wood it is made of */
public class EdenChestRenderer extends ChestRenderer<EdenChestBlockEntity> {
	private final MaterialSet materials;
	private final ChestModel single;
	private final ChestModel left;
	private final ChestModel right;

	public EdenChestRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
		materials = context.materials();
		single = new ChestModel(context.bakeLayer(ModelLayers.CHEST));
		left = new ChestModel(context.bakeLayer(ModelLayers.DOUBLE_CHEST_LEFT));
		right = new ChestModel(context.bakeLayer(ModelLayers.DOUBLE_CHEST_RIGHT));
	}

	private static final class State extends ChestRenderState {
		private Identifier wood;
	}

	@Override
	public ChestRenderState createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(EdenChestBlockEntity chest, ChestRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(chest, state, partialTicks, cameraPosition, breakProgress);
		((State) state).wood = BuiltInRegistries.BLOCK.getKey(chest.getBlockState().getBlock());
	}

	@Override
	public void submit(ChestRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.mulPose(Axis.YP.rotationDegrees(-state.angle));
		poseStack.translate(-0.5F, -0.5F, -0.5F);
		float open = 1.0F - state.open;
		open = 1.0F - open * open * open;
		boolean isLeft = state.type == ChestType.LEFT;
		boolean isRight = state.type == ChestType.RIGHT;
		Material material = Sheets.CHEST_MAPPER.apply(((State) state).wood.withSuffix(isLeft ? "_left" : isRight ? "_right" : ""));
		collector.submitModel(isLeft ? left : isRight ? right : single, open, poseStack, material.renderType(RenderTypes::entityCutout), state.lightCoords,
			OverlayTexture.NO_OVERLAY, -1, materials.get(material), 0, state.breakProgress);
		poseStack.popPose();
	}

	/** The open lid and the other half are outside this block: NeoForge draws only what is in the view, one block by default (its method, not one of the game) */
	public AABB getRenderBoundingBox(EdenChestBlockEntity entity) {
		BlockPos pos = entity.getBlockPos();
		return new AABB(pos.getX() - 1, pos.getY(), pos.getZ() - 1, pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
	}
}
