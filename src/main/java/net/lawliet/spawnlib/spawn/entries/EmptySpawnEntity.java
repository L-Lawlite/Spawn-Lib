package net.lawliet.spawnlib.spawn.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lawliet.spawnlib.spawn.SpawnContext;
import net.lawliet.spawnlib.spawn.functions.SpawnEntityFunction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.function.Consumer;

public class EmptySpawnEntity extends SpawnPoolSingletonContainer {
    public static final MapCodec<EmptySpawnEntity> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> singletonFields(i).apply(i, EmptySpawnEntity::new));

    protected EmptySpawnEntity(int weight, int quality, List<LootItemCondition> conditions, List<SpawnEntityFunction> functions) {
        super(weight, quality, conditions, functions);
    }

    @Override
    public MapCodec<? extends SpawnPoolSingletonContainer> codec() {
        return MAP_CODEC;
    }

    @Override
    protected void createEntity(Consumer<Entity> output, SpawnContext context) {

    }

    public static SpawnPoolSingletonContainer.Builder<?> emptyEntity() {
        return simpleBuilder(EmptySpawnEntity::new);
    }
}
