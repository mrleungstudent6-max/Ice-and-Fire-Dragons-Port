package paulevs.edenring.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import paulevs.edenring.ModParts;

import java.util.List;
import java.util.Set;

/** The mixins of a mod that is switched off do not apply: the game runs as if it was not installed */
public final class PartsMixinPlugin implements IMixinConfigPlugin {
	private boolean enabled = true;

	@Override
	public void onLoad(String mixinPackage) {
		enabled = mixinPackage.startsWith("paulevs.edenring") ? ModParts.EDEN_RING : ModParts.ICE_AND_FIRE;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		return enabled || mixinClassName.endsWith(".ForgeConfigWatcherMixin"); // the config is there for both
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
