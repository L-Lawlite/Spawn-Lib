package net.lawliet.spawnlib.spawn.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lawliet.spawnlib.registries.SpawnEntityFunctions;
import net.lawliet.spawnlib.spawn.SpawnContext;
import net.lawliet.spawnlib.spawn.functions.FunctionUserBuilder;
import net.lawliet.spawnlib.spawn.functions.SpawnEntityFunction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public abstract class SpawnPoolSingletonContainer extends SpawnPoolEntryContainer {
    public static final int DEFAULT_WEIGHT = 1;
    public static final int DEFAULT_QUALITY = 0;
    protected final int weight;
    protected final int quality;
    protected final List<SpawnEntityFunction> functions;
    private final BiFunction<Entity, SpawnContext, Entity> compositeFunction;
    private final SpawnPoolEntry entry = new SpawnPoolSingletonContainer.EntryBase() {
        {
            Objects.requireNonNull(SpawnPoolSingletonContainer.this);
        }

        @Override
        public void createEntity(Consumer<Entity> output, SpawnContext context) {
            SpawnPoolSingletonContainer.this.createEntity(
                    SpawnEntityFunction.decorate(SpawnPoolSingletonContainer.this.compositeFunction, output, context), context
            );
        }
    };

    protected SpawnPoolSingletonContainer(int weight, int quality, List<LootItemCondition> conditions, List<SpawnEntityFunction> functions) {
        super(conditions);
        this.weight = weight;
        this.quality = quality;
        this.functions = functions;
        this.compositeFunction = SpawnEntityFunctions.compose(functions);
    }

    @Override
    public abstract MapCodec<? extends SpawnPoolSingletonContainer> codec();

    protected static <T extends SpawnPoolSingletonContainer> Products.P4<RecordCodecBuilder.Mu<T>, Integer, Integer, List<LootItemCondition>, List<SpawnEntityFunction>> singletonFields(RecordCodecBuilder.Instance<T> i) {
        return i.group(
                Codec.INT.optionalFieldOf("weight", 1).forGetter(e -> e.weight),
                Codec.INT.optionalFieldOf("quality", 0).forGetter(e -> e.quality)
        )
                .and(commonFields(i).t1())
                .and(SpawnEntityFunctions.ROOT_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(e -> e.functions));
    }

    @Override
    public void validate(ValidationContext context) {
        super.validate(context);
        Validatable.validate(context, "functions", this.functions);
    }

    protected abstract void createEntity(Consumer<Entity> output, SpawnContext context);

    @Override
    public boolean expand(SpawnContext context, Consumer<SpawnPoolEntry> output) {
        if (this.canRun(context)) {
            output.accept(this.entry);
            return true;
        }
        return false;
    }

    public static SpawnPoolSingletonContainer.Builder<?> simpleBuilder(SpawnPoolSingletonContainer.EntryConstructor constructor) {
        return new SpawnPoolSingletonContainer.DummyBuilder(constructor);
    }

    public abstract static class Builder<T extends SpawnPoolSingletonContainer.Builder<T>> extends SpawnPoolEntryContainer.Builder<T> implements FunctionUserBuilder<T> {
        protected int weight = DEFAULT_WEIGHT;
        protected int quality = DEFAULT_QUALITY;
        private final ImmutableList.Builder<SpawnEntityFunction> functions = ImmutableList.builder();

        public T apply(SpawnEntityFunction.Builder function) {
            this.functions.add(function.build());
            return this.getThis();
        }

        protected List<SpawnEntityFunction> getFunctions() {
            return this.functions.build();
        }

        public T setWeight(int weight) {
            this.weight = weight;
            return this.getThis();
        }

        public T setQuality(int quality) {
            this.quality = quality;
            return this.getThis();
        }

    }

    private static class DummyBuilder extends SpawnPoolSingletonContainer.Builder<SpawnPoolSingletonContainer.DummyBuilder> {
        private final SpawnPoolSingletonContainer.EntryConstructor constructor;

        public DummyBuilder(SpawnPoolSingletonContainer.EntryConstructor constructor) {
            this.constructor = constructor;
        }

        @Override
        protected DummyBuilder getThis() {
            return this;
        }

        @Override
        public SpawnPoolEntryContainer build() {
            return this.constructor.build(this.weight, this.quality, this.getConditions(), this.getFunctions());
        }
    }

    protected abstract class EntryBase implements SpawnPoolEntry {
        protected EntryBase() {
            Objects.requireNonNull(SpawnPoolSingletonContainer.this);
            super();
        }

        @Override
        public int getWeight(float luck) {
            return Math.max(Mth.floor(SpawnPoolSingletonContainer.this.weight + SpawnPoolSingletonContainer.this.quality * luck), 0);
        }
    }

    @FunctionalInterface
    protected interface EntryConstructor {
        SpawnPoolSingletonContainer build(int weight, int quality, List<LootItemCondition> conditions, List<SpawnEntityFunction> functions);
    }
}
