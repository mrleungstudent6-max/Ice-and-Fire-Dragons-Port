package com.github.alexthe666.iceandfire.world.structure;

import com.github.alexthe666.iceandfire.citadel.config.biome.SpawnBiomeData;
import com.github.alexthe666.iceandfire.config.BiomeConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.JigsawConfiguration;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** A jigsaw structure on the surface that a config option and a biome config can switch off. */
public abstract class IafStructure extends StructureFeature<JigsawConfiguration> {
    private static final int BIOME_CHECK_RADIUS = 16;

    protected IafStructure(BooleanSupplier enabled, Supplier<Pair<String, SpawnBiomeData>> validBiomes) {
        super(JigsawConfiguration.CODEC, context -> createPieces(context, enabled, validBiomes));
    }

    private static Optional<PieceGenerator<JigsawConfiguration>> createPieces(PieceGeneratorSupplier.Context<JigsawConfiguration> context, BooleanSupplier enabled, Supplier<Pair<String, SpawnBiomeData>> validBiomes) {
        if (!enabled.getAsBoolean())
            return Optional.empty();
        BlockPos blockpos = context.chunkPos().getMiddleBlockPosition(1);
        if (!isBiomeValid(context, validBiomes.get(), blockpos))
            return Optional.empty();
        return JigsawPlacement.addPieces(context, PoolElementStructurePiece::new, blockpos, false, true);
    }

    private static boolean isBiomeValid(PieceGeneratorSupplier.Context<JigsawConfiguration> context, Pair<String, SpawnBiomeData> validBiomes, BlockPos blockPos) {
        for (Holder<Biome> biome : context.chunkGenerator().getBiomeSource().getBiomesWithin(blockPos.getX(), blockPos.getY(), blockPos.getZ(), BIOME_CHECK_RADIUS, context.chunkGenerator().climateSampler())) {
            if (BiomeConfig.test(validBiomes, biome))
                return true;
        }
        return false;
    }

    @Override
    public GenerationStep.Decoration step() {
        return GenerationStep.Decoration.SURFACE_STRUCTURES;
    }
}
