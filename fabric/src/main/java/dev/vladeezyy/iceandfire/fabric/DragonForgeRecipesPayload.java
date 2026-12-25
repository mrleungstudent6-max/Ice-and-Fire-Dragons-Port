package dev.vladeezyy.iceandfire.fabric;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.recipe.DragonForgeRecipe;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The dragon forge recipes for the clients (the forge screen's slot checks and JEI): clients of 1.21.2 and later get no
 * recipes, and Fabric API syncs recipe types from 1.21.9 on only (NeoForge: OnDatapackSyncEvent.sendRecipes).
 */
public record DragonForgeRecipesPayload(List<DragonForgeRecipe> recipes) implements CustomPacketPayload {
    public static final Type<DragonForgeRecipesPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "dragon_forge_recipes"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DragonForgeRecipesPayload> CODEC =
        DragonForgeRecipe.SERIALIZER.streamCodec().apply(ByteBufCodecs.list()).map(DragonForgeRecipesPayload::new, DragonForgeRecipesPayload::recipes);

    @Override
    public @NotNull Type<DragonForgeRecipesPayload> type() {
        return TYPE;
    }

    /** Registers the packet and sends it to every player who joins, and to all after /reload */
    static void register() {
        PayloadTypeRegistry.playS2C().register(TYPE, CODEC);
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
            if (ServerPlayNetworking.canSend(player, TYPE)) {
                ServerPlayNetworking.send(player, new DragonForgeRecipesPayload(player.level().getServer().getRecipeManager().getRecipes().stream()
                    .map(RecipeHolder::value).filter(DragonForgeRecipe.class::isInstance).map(DragonForgeRecipe.class::cast).toList()));
            }
        });
    }
}
