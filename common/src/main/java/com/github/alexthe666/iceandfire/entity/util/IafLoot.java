package com.github.alexthe666.iceandfire.entity.util;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** The drops of a mob from a loot table of its choice (stage, variant): vanilla's death loot reads one fixed table */
public final class IafLoot {
    private IafLoot() {
    }

    public static void drop(LivingEntity entity, ServerLevel level, DamageSource source, boolean playerKilled, ResourceKey<LootTable> table) {
        LootParams.Builder params = new LootParams.Builder(level)
            .withParameter(LootContextParams.THIS_ENTITY, entity)
            .withParameter(LootContextParams.ORIGIN, entity.position())
            .withParameter(LootContextParams.DAMAGE_SOURCE, source)
            .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity())
            .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity());
        Player player = entity.getKillCredit() instanceof Player killer ? killer : null;
        if (playerKilled && player != null) {
            params = params.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player).withLuck(player.getLuck());
        }
        level.getServer().reloadableRegistries().getLootTable(table).getRandomItems(params.create(LootContextParamSets.ENTITY), entity.getLootTableSeed(), stack -> entity.spawnAtLocation(level, stack));
    }
}
