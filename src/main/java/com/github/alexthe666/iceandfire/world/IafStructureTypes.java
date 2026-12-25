package com.github.alexthe666.iceandfire.world;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.forge.registries.DeferredRegister;
import com.github.alexthe666.iceandfire.forge.registries.RegistryObject;
import com.github.alexthe666.iceandfire.world.structure.GorgonTempleStructure;
import com.github.alexthe666.iceandfire.world.structure.GraveyardStructure;
import com.github.alexthe666.iceandfire.world.structure.MausoleumStructure;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.feature.StructureFeature;

public class IafStructureTypes {
    public static final DeferredRegister<StructureFeature<?>> STRUCTURE_TYPES = DeferredRegister.create(Registry.STRUCTURE_FEATURE_REGISTRY, IceAndFire.MODID);

    public static final RegistryObject<GraveyardStructure> GRAVEYARD = STRUCTURE_TYPES.register("graveyard", GraveyardStructure::new);
    public static final RegistryObject<MausoleumStructure> MAUSOLEUM = STRUCTURE_TYPES.register("mausoleum", MausoleumStructure::new);
    public static final RegistryObject<GorgonTempleStructure> GORGON_TEMPLE = STRUCTURE_TYPES.register("gorgon_temple", GorgonTempleStructure::new);
}
