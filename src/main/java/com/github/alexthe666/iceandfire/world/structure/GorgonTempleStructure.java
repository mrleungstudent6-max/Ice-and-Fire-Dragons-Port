package com.github.alexthe666.iceandfire.world.structure;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.config.BiomeConfig;

public class GorgonTempleStructure extends IafStructure {
    public GorgonTempleStructure() {
        super(() -> IafConfig.generateGorgonTemple, () -> BiomeConfig.gorgonTempleBiomes);
    }
}
