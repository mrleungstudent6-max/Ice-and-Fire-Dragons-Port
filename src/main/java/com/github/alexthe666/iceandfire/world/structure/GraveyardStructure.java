package com.github.alexthe666.iceandfire.world.structure;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.config.BiomeConfig;

public class GraveyardStructure extends IafStructure {
    public GraveyardStructure() {
        super(() -> IafConfig.generateGraveyards, () -> BiomeConfig.graveyardBiomes);
    }
}
