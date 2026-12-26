package paulevs.edenring.wood;

import net.minecraft.world.level.material.Material;
import net.minecraft.world.entity.LivingEntity;
import paulevs.edenring.EdenRing;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MaterialColor;
import paulevs.edenring.lib.P;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenItems;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Everything made of one wood: what BCLib's WoodenComplexMaterial made in the original, on the vanilla block classes.
 * The names are BCLib's ("gate" is the fence gate, "plate" the pressure plate, "bark" the wood).
 */
public class WoodSet {
	private static final Map<Block, Block> STRIPPED = new HashMap<>();

	public final String name;
	public final WoodType type;
	private final Map<String, Block> blocks = new LinkedHashMap<>();

	/** @param metal the brain tree: iron properties for all blocks that copy the planks */
	public WoodSet(String name, MaterialColor woodColor, MaterialColor planksColor, boolean metal) {
		this.name = name;
		// no colon: the game makes the texture minecraft:entity/signs/<name> and the name of the model layer of it
		this.type = WoodType.register(new WoodType(EdenRing.MOD_ID + "_" + name) {});

		Supplier<Properties> bark = metal ? () -> iron(planksColor) : () -> P.copy(Blocks.OAK_LOG).explosionResistance(3.0F).color(woodColor);
		Supplier<Properties> base = metal ? () -> iron(planksColor) : () -> P.copy(Blocks.OAK_PLANKS).color(planksColor);

		add("stripped_log", () -> new RotatedPillarBlock(base.get()));
		add("stripped_bark", () -> new RotatedPillarBlock(base.get()));
		add("log", () -> new RotatedPillarBlock(bark.get()));
		add("bark", () -> new RotatedPillarBlock(bark.get()));
		Block planks = add("planks", () -> new Block(base.get()));
		add("stairs", () -> new StairBlock(planks.defaultBlockState(), P.copy(planks)));
		add("slab", () -> new SlabBlock(P.copy(planks)));
		add("fence", () -> new FenceBlock(P.copy(planks).noOcclusion()));
		add("gate", () -> new FenceGateBlock(P.copy(planks).noOcclusion(), SoundEvents.FENCE_GATE_CLOSE, SoundEvents.FENCE_GATE_OPEN));
		add("button", () -> new ButtonBlock(P.copy(planks).noOcclusion().noCollission().strength(0.5F), 30, true, SoundEvents.WOODEN_BUTTON_CLICK_OFF, SoundEvents.WOODEN_BUTTON_CLICK_ON));
		add("plate", () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, P.copy(planks).noCollission().noOcclusion().strength(0.5F), SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF, SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON));
		add("trapdoor", () -> new TrapDoorBlock(P.wood(planksColor).strength(3.0F).noOcclusion().isValidSpawn((state, level, pos, entity) -> false), SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundEvents.WOODEN_TRAPDOOR_OPEN));
		add("door", () -> new DoorBlock(P.copy(planks).strength(3.0F, 3.0F).noOcclusion(), SoundEvents.WOODEN_DOOR_CLOSE, SoundEvents.WOODEN_DOOR_OPEN));
		add("ladder", () -> new LadderBlock(P.copy(planks).noOcclusion()));

		Block sign = blockOnly("sign", () -> new StandingSignBlock(sign(planksColor), type));
		Block wallSign = blockOnly("wall_sign", () -> new WallSignBlock(sign(planksColor).dropsLike(sign), type) {
			@Override
			public String getDescriptionId() {
				return sign.getDescriptionId();
			}
		});
		EdenItems.registerBlockItem(name + "_sign", () -> new StandingAndWallBlockItem(sign, wallSign, P.item(), Direction.DOWN), sign, wallSign);
		add("chest", () -> new EdenChestBlock(planks));
		add("barrel", () -> new BarrelBlock(P.copy(planks).noOcclusion()));
		add("crafting_table", () -> new CraftingTableBlock(P.copy(planks)));
		add("bookshelf", () -> new Block(P.copy(planks)));
		add("composter", () -> new ComposterBlock(P.copy(planks)));
		Block hanging = blockOnly("hanging_sign", () -> new CeilingHangingSignBlock(sign(planksColor), type));
		Block wallHanging = blockOnly("wall_hanging_sign", () -> new WallHangingSignBlock(sign(planksColor).dropsLike(hanging), type) {
			@Override
			public String getDescriptionId() {
				return hanging.getDescriptionId();
			}
		});
		EdenItems.registerBlockItem(name + "_hanging_sign", () -> new HangingSignItem(hanging, wallHanging, P.item().stacksTo(16)), hanging, wallHanging);
		add("taburet", () -> new BaseTaburet(planks));
		add("bar_stool", () -> new BaseBarStool(planks));
		add("chair", () -> new BaseChair(planks));
	}

	private static Properties iron(MaterialColor color) {
		return P.copy(Blocks.IRON_BLOCK).sound(SoundType.NETHERITE_BLOCK).color(color);
	}

	private static Properties sign(MaterialColor color) {
		return P.of(Material.WOOD).color(color).noCollission().strength(1.0F);
	}

	private Block blockOnly(String suffix, Supplier<Block> factory) {
		Block block = EdenBlocks.registerBlockOnly(name + "_" + suffix, factory);
		blocks.put(suffix, block);
		return block;
	}

	private Block add(String suffix, Supplier<Block> factory) {
		Block block = EdenBlocks.register(name + "_" + suffix, factory);
		blocks.put(suffix, block);
		return block;
	}

	public Block getBlock(String suffix) {
		return blocks.get(suffix);
	}

	public Map<String, Block> getBlocks() {
		return blocks;
	}

	/** Axe and fire: called once after all blocks exist */
	public void init() {
		STRIPPED.put(blocks.get("log"), blocks.get("stripped_log"));
		STRIPPED.put(blocks.get("bark"), blocks.get("stripped_bark"));
		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		blocks.forEach((suffix, block) -> fire.add(block, 5, suffix.endsWith("log") || suffix.endsWith("bark") ? 5 : 20));
	}

	/** An axe on a log or wood */
	public static InteractionResult strip(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.isSpectator() || !(stack.getItem() instanceof AxeItem)) return InteractionResult.PASS;
		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		Block stripped = STRIPPED.get(state.getBlock());
		if (stripped == null) return InteractionResult.PASS;
		// as in vanilla: a shield in the other hand is used instead, unless the player sneaks
		if (hand == InteractionHand.MAIN_HAND && player.getOffhandItem().is(Items.SHIELD) && !player.isSecondaryUseActive()) return InteractionResult.PASS;
		level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
		if (!level.isClientSide()) {
			if (player instanceof ServerPlayer serverPlayer) CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
			BlockState result = stripped.withPropertiesOf(state);
			level.setBlock(pos, result, Block.UPDATE_ALL_IMMEDIATE);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, result));
			stack.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
		}
		return InteractionResult.SUCCESS;
	}
}
