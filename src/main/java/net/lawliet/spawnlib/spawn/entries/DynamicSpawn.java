package net.lawliet.spawnlib.spawn.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lawliet.spawnlib.spawn.SpawnContext;
import net.lawliet.spawnlib.spawn.functions.SpawnEntityFunction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.function.Consumer;

public class DynamicSpawn extends SpawnPoolSingletonContainer {
    public static final MapCodec<DynamicSpawn> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(Identifier.CODEC.fieldOf("value").forGetter(e -> e.value))
                    .and(singletonFields(i))
                    .apply(i, DynamicSpawn::new)
    );

    private final Identifier value;

    protected DynamicSpawn(Identifier value, int weight, int quality, List<LootItemCondition> conditions, List<SpawnEntityFunction> functions) {
        super(weight, quality, conditions, functions);
        this.value = value;
    }

    @Override
    public MapCodec<? extends SpawnPoolSingletonContainer> codec() {
        return MAP_CODEC;
    }

    @Override
    protected void createEntity(Consumer<Entity> output, SpawnContext context) {
        context.addDynamicSpawn(this.value, output);
    }

    public static SpawnPoolSingletonContainer.Builder<?> dynamicEntry(Identifier value) {
        return simpleBuilder((weight, quality, conditions, functions) -> new DynamicSpawn(value, weight, quality, conditions, functions));
    }
}
