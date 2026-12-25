package paulevs.edenring.mixin.common;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulevs.edenring.EdenRing;
import paulevs.edenring.world.generator.CaveGenerator;
import paulevs.edenring.world.generator.EdenBiomeSource;
import paulevs.edenring.world.generator.MultiThreadGenerator;

import java.util.List;
import java.util.concurrent.Executor;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
	/** The dimensions of data packs have a seed of their own in this version: it becomes the one of the world */
	@ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
	private static ChunkGenerator eden_seedOfWorld(ChunkGenerator generator, MinecraftServer server) {
		return generator.getBiomeSource() instanceof EdenBiomeSource ? generator.withSeed(server.getWorldData().worldGenSettings().seed()) : generator;
	}

	/** The seed for the terrain: before the constructor makes anything that may ask for a height or biome (after super()) */
	@Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;forceSynchronousWrites()Z"))
	private void eden_onServerInit(
			MinecraftServer server,
			Executor executor,
			LevelStorageSource.LevelStorageAccess levelStorage,
			ServerLevelData levelData,
			ResourceKey<Level> dimension,
			Holder<DimensionType> dimensionType,
			ChunkProgressListener progress,
			ChunkGenerator generator,
			boolean isDebug,
			long biomeZoomSeed,
			List<CustomSpawner> customSpawners,
			boolean tickTime,
			CallbackInfo info
	) {
		// the original gets the seed of the biome borders, not the one of the world: same terrain for the same world
		long seed = biomeZoomSeed;
		if (dimension.equals(EdenRing.EDEN_RING_KEY)) {
			CaveGenerator.init(seed);
			MultiThreadGenerator.init(seed);
		}
		if (generator.getBiomeSource() instanceof EdenBiomeSource source) {
			source.setSeed(seed);
		}
	}
}
