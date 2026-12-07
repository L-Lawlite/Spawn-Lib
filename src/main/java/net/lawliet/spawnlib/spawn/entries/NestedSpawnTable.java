package net.lawliet.spawnlib.spawn.entries;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lawliet.spawnlib.spawn.SpawnContext;
import net.lawliet.spawnlib.spawn.SpawnTable;
import net.lawliet.spawnlib.spawn.functions.SpawnEntityFunction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.function.Consumer;

public class NestedSpawnTable extends SpawnPoolSingletonContainer {
    public static final MapCodec<NestedSpawnTable> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.either(SpawnTable.KEY_CODEC, SpawnTable.DIRECT_CODEC).fieldOf("value").forGetter(e -> e.contents)
    )
                    .and(singletonFields(i))
                    .apply(i, NestedSpawnTable::new)
    );

    public static final ProblemReporter.PathElement INLINE_SPAWN_TABLE_PATH_ELEMENT = () -> "->{inline}";
    private final Either<ResourceKey<SpawnTable>, SpawnTable> contents;


    protected NestedSpawnTable(Either<ResourceKey<SpawnTable>, SpawnTable> contents, int weight, int quality, List<LootItemCondition> conditions, List<SpawnEntityFunction> functions) {
        super(weight, quality, conditions, functions);
        this.contents = contents;
    }

    @Override
    public MapCodec<NestedSpawnTable> codec() {
        return MAP_CODEC;
    }

    @Override
    protected void createEntity(Consumer<Entity> output, SpawnContext context) {
        this.contents.map(
                name -> context.getResolver().get(name).map(Holder::value).orElse(SpawnTable.EMPTY),
                spawnTable -> spawnTable
        ).getRandomEntityRaw(context, output);
    }

    @Override
    public void validate(ValidationContext context) {
        super.validate(context);
        this.contents.ifLeft(id -> Validatable.validateReference(context, id))
                .ifRight(spawnTable -> spawnTable.validate(context.forChild(INLINE_SPAWN_TABLE_PATH_ELEMENT)));
    }

    public static SpawnPoolSingletonContainer.Builder<?> spawnTableReference(ResourceKey<SpawnTable> name) {
        return simpleBuilder((weight, quality, conditions, functions) -> new NestedSpawnTable(Either.left(name), weight, quality, conditions, functions));
    }

    public static SpawnPoolSingletonContainer.Builder<?> inlineSpawnTable(SpawnTable table) {
        return simpleBuilder((weight, quality, conditions, functions) -> new NestedSpawnTable(Either.right(table), weight, quality, conditions, functions));
    }
}
