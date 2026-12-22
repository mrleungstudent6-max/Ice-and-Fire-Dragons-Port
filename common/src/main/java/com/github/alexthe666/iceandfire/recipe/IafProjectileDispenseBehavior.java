package com.github.alexthe666.iceandfire.recipe;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.EntityAmphithereArrow;
import com.github.alexthe666.iceandfire.entity.EntityCockatriceEgg;
import com.github.alexthe666.iceandfire.entity.EntityDeathWormEgg;
import com.github.alexthe666.iceandfire.entity.EntityDragonArrow;
import com.github.alexthe666.iceandfire.entity.EntityHippogryphEgg;
import com.github.alexthe666.iceandfire.entity.EntityHydraArrow;
import com.github.alexthe666.iceandfire.entity.EntitySeaSerpentArrow;
import com.github.alexthe666.iceandfire.entity.EntityStymphalianArrow;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.vladeezyy.iceandfire.platform.Registrar;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;

/**
 * Dispenser behavior of 1.20.1 (AbstractProjectileDispenseBehavior) for the projectiles of Ice and Fire: vanilla only
 * shoots items implementing ProjectileItem. 26.4: dispenser behaviors are data (data/iceandfire/dispense_behavior),
 * named by the item's dispense_behavior component; this is their type, iceandfire:projectile.
 */
public record IafProjectileDispenseBehavior(Shot projectile) implements DispenseBehavior {
    private static final float UNCERTAINTY = 6.0F;
    private static final float POWER = 1.1F;

    public static final MapCodec<IafProjectileDispenseBehavior> MAP_CODEC = Shot.CODEC.fieldOf("projectile")
        .xmap(IafProjectileDispenseBehavior::new, IafProjectileDispenseBehavior::projectile);
    public static final Registrar<MapCodec<? extends DispenseBehavior>> TYPES = Registrar.create(Registries.DISPENSE_BEHAVIOR_TYPE, IceAndFire.MODID);

    static {
        TYPES.register("projectile", () -> MAP_CODEC);
    }

    /** The behavior file of an item (Item.Properties#dispensed) */
    public static ResourceKey<List<DispenseBehavior>> key(String name) {
        return ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(IceAndFire.MODID, name));
    }

    @Override
    public DispenseBehavior.@NotNull DispenseResult execute(BlockSource source, ItemStack stack) {
        Level level = source.level();
        Position position = DispenserBlock.getDispensePosition(source);
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        Projectile projectile = this.projectile.create(level, position, stack);
        projectile.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), POWER, UNCERTAINTY);
        level.addFreshEntity(projectile);
        stack.shrink(1);
        return DispenseBehavior.DispenseResult.success(stack);
    }

    @Override
    public void playSuccessSound(BlockSource source) {
        source.level().levelEvent(1002, source.pos(), 0);
    }

    @Override
    public @NotNull MapCodec<IafProjectileDispenseBehavior> codec() {
        return MAP_CODEC;
    }

    /** The projectile an item becomes */
    public enum Shot implements StringRepresentable {
        STYMPHALIAN_ARROW, AMPHITHERE_ARROW, SEA_SERPENT_ARROW, DRAGONBONE_ARROW, HYDRA_ARROW,
        HIPPOGRYPH_EGG, ROTTEN_EGG, DEATHWORM_EGG, DEATHWORM_EGG_GIANT;

        public static final Codec<Shot> CODEC = StringRepresentable.fromEnum(Shot::values);

        @Override
        public @NotNull String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        Projectile create(Level level, Position at, ItemStack stack) {
            return switch (this) {
                case STYMPHALIAN_ARROW -> pickup(new EntityStymphalianArrow(IafEntityRegistry.STYMPHALIAN_ARROW.get(), level, at.x(), at.y(), at.z()));
                case AMPHITHERE_ARROW -> pickup(new EntityAmphithereArrow(IafEntityRegistry.AMPHITHERE_ARROW.get(), level, at.x(), at.y(), at.z()));
                case SEA_SERPENT_ARROW -> pickup(new EntitySeaSerpentArrow(IafEntityRegistry.SEA_SERPENT_ARROW.get(), level, at.x(), at.y(), at.z()));
                case DRAGONBONE_ARROW -> pickup(new EntityDragonArrow(IafEntityRegistry.DRAGON_ARROW.get(), at.x(), at.y(), at.z(), level));
                case HYDRA_ARROW -> pickup(new EntityHydraArrow(IafEntityRegistry.HYDRA_ARROW.get(), level, at.x(), at.y(), at.z()));
                case HIPPOGRYPH_EGG -> new EntityHippogryphEgg(IafEntityRegistry.HIPPOGRYPH_EGG.get(), level, at.x(), at.y(), at.z(), stack);
                case ROTTEN_EGG -> new EntityCockatriceEgg(IafEntityRegistry.COCKATRICE_EGG.get(), at.x(), at.y(), at.z(), level);
                case DEATHWORM_EGG -> new EntityDeathWormEgg(IafEntityRegistry.DEATH_WORM_EGG.get(), at.x(), at.y(), at.z(), level, false);
                case DEATHWORM_EGG_GIANT -> new EntityDeathWormEgg(IafEntityRegistry.DEATH_WORM_EGG.get(), at.x(), at.y(), at.z(), level, true);
            };
        }

        private static AbstractArrow pickup(AbstractArrow arrow) {
            arrow.pickup = AbstractArrow.Pickup.ALLOWED;
            return arrow;
        }
    }
}
