package net.lawliet.spawnlib.spawn.entries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lawliet.spawnlib.spawn.SpawnContext;
import net.lawliet.spawnlib.spawn.SpawnTable;
import net.lawliet.spawnlib.spawn.functions.SpawnEntityFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class EntityTypeTagEntry extends SpawnPoolSingletonContainer {
    public static final MapCodec<EntityTypeTagEntry> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(TagKey.codec(Registries.ENTITY_TYPE).fieldOf("name").forGetter(e -> e.tag),
                    Codec.BOOL.fieldOf("expand").forGetter(e -> e.expand)
            )
                    .and(singletonFields(i))
                    .apply(i, EntityTypeTagEntry::new)
    );

    private final TagKey<EntityType<?>> tag;
    private final boolean expand;

    protected EntityTypeTagEntry(TagKey<EntityType<?>> tag, boolean expand, int weight, int quality, List<LootItemCondition> conditions, List<SpawnEntityFunction> functions) {
        super(weight, quality, conditions, functions);
        this.tag = tag;
        this.expand = expand;
    }

    @Override
    public MapCodec<? extends SpawnPoolSingletonContainer> codec() {
        return MAP_CODEC;
    }

    @Override
    protected void createEntity(Consumer<Entity> output, SpawnContext context) {
        BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(this.tag).forEach(entityType -> {
            Entity entity = entityType.value().create(context.getLevel(), EntitySpawnReason.SPAWNER);
            if (entity == null)  SpawnTable.LOGGER.error("entity could not be spawned!");
            output.accept(entity);
        });
    }

    private boolean expandTag(SpawnContext context, Consumer<SpawnPoolEntry> output) {
        if (!this.canRun(context)) {
            return false;
        }
        for (final Holder<EntityType<?>> entityType: BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(this.tag)) {
            output.accept(new SpawnPoolSingletonContainer.EntryBase() {
                {
                    Objects.requireNonNull(EntityTypeTagEntry.this);
                }

                @Override
                public void createEntity(Consumer<Entity> output, SpawnContext context) {
                    Entity entity = entityType.value().create(context.getLevel(), EntitySpawnReason.SPAWNER);
                    if (entity == null)  SpawnTable.LOGGER.error("entity could not be spawned from tag!");
                    output.accept(entity);
                }
            });
        }

        return true;
    }

    @Override
    public boolean expand(SpawnContext context, Consumer<SpawnPoolEntry> output) {
        return this.expand ? this.expandTag(context, output) : super.expand(context, output);
    }

    public static SpawnPoolSingletonContainer.Builder<?> tagContents(TagKey<EntityType<?>> tag) {
        return simpleBuilder((weight, quality, conditions, functions) -> new EntityTypeTagEntry(tag, false, weight, quality, conditions, functions));
    }

    public static SpawnPoolSingletonContainer.Builder<?> expandTag(TagKey<EntityType<?>> tag) {
        return simpleBuilder((weight, quality, conditions, functions) -> new EntityTypeTagEntry(tag, true, weight, quality, conditions, functions));
    }
}
