package com.github.alexthe666.iceandfire.entity.props;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** Stores the {@link EntityData} of living entities as a data attachment (these used to be Forge capabilities) */
public class EntityDataProvider {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, IceAndFire.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<EntityData>> ENTITY_DATA = ATTACHMENTS.register("entity_data",
            () -> AttachmentType.builder(EntityData::new).serialize(new Serializer()).build());

    public static Optional<EntityData> getCapability(final Entity entity) {
        return entity instanceof LivingEntity ? Optional.of(entity.getData(ENTITY_DATA.get())) : Optional.empty();
    }

    private static class Serializer implements IAttachmentSerializer<CompoundTag, EntityData> {
        @Override
        public @NotNull EntityData read(@NotNull final IAttachmentHolder holder, @NotNull final CompoundTag tag, @NotNull final HolderLookup.Provider provider) {
            EntityData data = new EntityData();
            data.deserialize(tag);
            return data;
        }

        @Override
        public CompoundTag write(@NotNull final EntityData data, @NotNull final HolderLookup.Provider provider) {
            return data.serialize();
        }
    }
}
