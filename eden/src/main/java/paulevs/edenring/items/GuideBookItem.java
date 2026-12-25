package paulevs.edenring.items;

import net.minecraft.world.item.ItemStack;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class GuideBookItem extends Item {
	/** Set by the client */
	public static Runnable screenOpener = () -> {};

	public GuideBookItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
		if (level.isClientSide()) screenOpener.run();
		player.awardStat(Stats.ITEM_USED.get(this));
		return InteractionResultHolder.success(player.getItemInHand(interactionHand));
	}
}
