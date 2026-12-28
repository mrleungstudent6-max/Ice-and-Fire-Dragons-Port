package paulevs.edenring.blocks.entities.renderers;

import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import paulevs.edenring.wood.EdenChestBlockEntity;

/** The chest of the game with the textures of the wood it is made of */
public class EdenChestRenderer extends ChestRenderer<EdenChestBlockEntity> {
	private final MultiblockChestResources<ChestModel> models;
	private final SpriteGetter sprites;

	public EdenChestRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
		models = LAYERS.map(layer -> new ChestModel(context.bakeLayer(layer)));
		sprites = context.sprites();
	}

	private static final class State extends ChestRenderState {
		private MultiblockChestResources<SpriteId> textures;
	}

	@Override
	public ChestRenderState createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(EdenChestBlockEntity chest, ChestRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(chest, state, partialTicks, cameraPosition, breakProgress);
		Identifier id = BuiltInRegistries.BLOCK.getKey(chest.getBlockState().getBlock());
		((State) state).textures = new MultiblockChestResources<>("", "_left", "_right").map(suffix -> Sheets.CHEST_MAPPER.apply(id.withSuffix(suffix)));
	}

	@Override
	public void submit(ChestRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.mulPose(modelTransformation(state.facing));
		float open = 1.0F - state.open;
		open = 1.0F - open * open * open;
		SpriteId sprite = ((State) state).textures.select(state.type);
		ChestModel model = models.select(state.type);
		collector.submitModel(model, open, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, sprite, sprites, 0);
		if (state.breakProgress != null) {
			collector.order(1).submitCrumblingOverlay(model, open, poseStack, sprite.renderType(model.renderType()), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
		}
		poseStack.popPose();
	}

	/** The open lid and the other half are outside this block: NeoForge draws only what is in the view, one block by default (its method, not one of the game) */
	public AABB getRenderBoundingBox(EdenChestBlockEntity entity) {
		BlockPos pos = entity.getBlockPos();
		return new AABB(pos.getX() - 1, pos.getY(), pos.getZ() - 1, pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
	}
}
