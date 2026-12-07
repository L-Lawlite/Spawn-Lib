package net.lawliet.spawnlib.spawn.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lawliet.spawnlib.spawn.SpawnContext;
import net.lawliet.spawnlib.spawn.SpawnTable;
import net.lawliet.spawnlib.spawn.functions.SpawnEntityFunction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.function.Consumer;

public class SpawnEntity extends SpawnPoolSingletonContainer {
    public static final MapCodec<SpawnEntity> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entityType").forGetter(e -> e.entityType)
    )
                    .and(singletonFields(i))
                    .apply(i, SpawnEntity::new)
    );

    private final EntityType<?> entityType;


    private SpawnEntity(EntityType<?> entityType, int weight, int quality, List<LootItemCondition> conditions, List<SpawnEntityFunction> functions) {
        super(weight, quality, conditions, functions);
        this.entityType = entityType;
    }

    @Override
    public MapCodec<? extends SpawnPoolSingletonContainer> codec() {
        return MAP_CODEC;
    }

    @Override
    protected void createEntity(Consumer<Entity> output, SpawnContext context) {
        Entity entity = this.entityType.create(context.getLevel(), EntitySpawnReason.SPAWNER);
        if (entity == null) SpawnTable.LOGGER.error("entity could not be spawned!");
        output.accept(entity);
    }

    public static SpawnPoolSingletonContainer.Builder<?> spawnTableEntity(EntityType<?> entityType) {
        return simpleBuilder((weight, quality, conditions, functions) -> new SpawnEntity(entityType, weight, quality, conditions, functions));
    }
}
