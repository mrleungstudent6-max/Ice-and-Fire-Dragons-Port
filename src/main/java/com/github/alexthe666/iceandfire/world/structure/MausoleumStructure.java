package com.github.alexthe666.iceandfire.world.structure;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.config.BiomeConfig;

public class MausoleumStructure extends IafStructure {
    public MausoleumStructure() {
        super(() -> IafConfig.generateMausoleums, () -> BiomeConfig.mausoleumBiomes);
    }
}
