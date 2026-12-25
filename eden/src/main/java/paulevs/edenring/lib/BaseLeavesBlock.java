package paulevs.edenring.lib;

import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;

public class BaseLeavesBlock extends LeavesBlock {
	public BaseLeavesBlock(Properties properties) {
		super(AmbientLeavesBlockSoundPlayer.noAmbientSound(), properties);
	}
}
