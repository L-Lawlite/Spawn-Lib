package net.lawliet.spawnlib.spawn;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lawliet.spawnlib.registries.SpawnTableRegistries;
import net.lawliet.spawnlib.spawn.functions.FunctionUserBuilder;
import net.lawliet.spawnlib.registries.SpawnEntityFunctions;
import net.lawliet.spawnlib.spawn.functions.SpawnEntityFunction;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.WithConditions;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public class SpawnTable implements Validatable {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<ResourceKey<SpawnTable>> KEY_CODEC = ResourceKey.codec(SpawnTableRegistries.Keys.SPAWN_TABLES);
    public static final ContextKeySet DEFAULT_PARAM_SET = LootContextParamSets.ALL_PARAMS;
    public static final long RANDOMIZE_SEED = 0L;
    public static final Codec<SpawnTable> DIRECT_CODEC = Codec.lazyInitialized(() -> RecordCodecBuilder.create(i -> i.group(
            LootContextParamSets.CODEC.lenientOptionalFieldOf("type", DEFAULT_PARAM_SET).forGetter(t ->  t.paramSet),
            Identifier.CODEC.optionalFieldOf("random_sequence").forGetter(t -> t.randomSequence),
            SpawnTable.spawnPoolsCodec(SpawnPool::setName).optionalFieldOf("pools", List.of()).forGetter(t -> t.pools),
            ConditionalOps.decodeListWithElementConditions(SpawnEntityFunctions.ROOT_CODEC).optionalFieldOf("functions", List.of()).forGetter(t -> t.functions)
    ).apply(i, SpawnTable::new)));
    public static final Codec<Optional<WithConditions<SpawnTable>>> CONDITIONAL_DIRECT_CODEC = ConditionalOps.createConditionalCodecWithConditions(DIRECT_CODEC);
    public static final Codec<Holder<SpawnTable>> CODEC = RegistryFileCodec.create(SpawnTableRegistries.Keys.SPAWN_TABLES, DIRECT_CODEC);
    public static final SpawnTable EMPTY = new SpawnTable(LootContextParamSets.EMPTY, Optional.empty(), List.of(), List.of());

    private final ContextKeySet paramSet;
    private final Optional<Identifier> randomSequence;
    private final List<SpawnPool> pools;
    private final List<SpawnEntityFunction> functions;
    private final BiFunction<Entity, SpawnContext, Entity> compositeFunction;
    private boolean isFrozen = false;
    private Identifier spawnTableId;

    private SpawnTable(ContextKeySet paramSet, Optional<Identifier> randomSequence, List<SpawnPool> pools, List<SpawnEntityFunction> functions) {
        this.paramSet = paramSet;
        this.randomSequence = randomSequence;
//        this.pools = Lists.newArrayList(pools);
        this.pools = new ArrayList<>(pools);
        this.functions = functions;
        this.compositeFunction = SpawnEntityFunctions.compose(functions);
    }

    private static Codec<List<SpawnPool>> spawnPoolsCodec(BiConsumer<SpawnPool, String> nameSetter) {
        var decoder = ConditionalOps.createConditionalCodec(SpawnPool.CODEC).listOf()
                .map(pools -> {
                    if (pools.size() == 1) {
                        if (pools.getFirst().isPresent() && pools.getFirst().get().getName() == null) {
                            nameSetter.accept(pools.getFirst().get(), "main");
                        }
                    }
                    else {
                        for (int i = 0; i < pools.size(); ++i) {
                            if (pools.get(i).isPresent() && pools.get(i).get().getName() == null) {
                                nameSetter.accept(pools.get(i).get(), "pool" + i);
                            }
                        }
                    }

                    return pools.stream().filter(Optional::isPresent).map(Optional::get).toList();
                });
        return Codec.of(SpawnPool.CODEC.listOf(), decoder);
    }



    @Override
    public void validate(ValidationContext context) {
        Validatable.validate(context, "pools", this.pools);
        Validatable.validate(context, "functions", this.functions);
    }

    public ContextKeySet getParamSet() {
        return paramSet;
    }

    public static Builder spawnTable() {
        return new Builder();
    }

    public void freeze() {
        this.isFrozen = true;
        this.pools.forEach(SpawnPool::freeze);
    }

    public boolean isFrozen() {
        return this.isFrozen;
    }

    private void checkFrozen() {
        if (this.isFrozen()) {
            throw new RuntimeException("Attempted to modify SpawnTable after being finalized!");
        }
    }

    public void setSpawnTableId(Identifier id) {
        if (this.spawnTableId != null) {
            String newId = String.valueOf(this.spawnTableId);
            throw new IllegalStateException("Attempted to rename spawn table from '" + newId + "' to '" + id + "': this is not supported");
        } else {
            this.spawnTableId = Objects.requireNonNull(id);
        }
    }

    public @Nullable SpawnPool getPool(String name) {
        return this.pools.stream().filter(e -> name.equals(e.getName())).findFirst().orElse(null);
    }

    public @Nullable SpawnPool removePool(String name) {
        this.checkFrozen();

        for (SpawnPool pool: this.pools) {
            if (name.equals(pool.getName())) {
                this.pools.remove(pool);
                return pool;
            }
        }
        return null;
    }

    public void addPool(SpawnPool pool) {
        this.checkFrozen();
        if (this.pools.stream().anyMatch(e -> e == pool || e.getName() != null && e.getName().equals(pool.getName()))) {
            throw new RuntimeException("Attempted to add a duplicate pool to spawn table: " + pool.getName());
        } else {
            this.pools.add(pool);
        }
    }

    public void getRandomEntityRaw(SpawnContext context, Consumer<Entity> output) {
        Consumer<Entity> consumer = SpawnEntityFunction.decorate(this.compositeFunction, output, context);

        for(SpawnPool pool: this.pools) {
            pool.addRandomEntities(consumer, context);
        }
    }

    public static class Builder implements FunctionUserBuilder<Builder> {
        private final ImmutableList.Builder<SpawnPool> pools = ImmutableList.builder();
        private final ImmutableList.Builder<SpawnEntityFunction> functions = ImmutableList.builder();
        private ContextKeySet paramSet = SpawnTable.DEFAULT_PARAM_SET;
        private Optional<Identifier> randomSequence;
        private final List<ICondition> conditions;

        public Builder() {
            this.randomSequence = Optional.empty();
            this.conditions = new ArrayList<>();
        }

        public Builder withPool(SpawnPool.Builder pool) {
            this.pools.add(pool.build());
            return this;
        }

        public Builder setRandomSequence(Identifier key) {
            this.randomSequence = Optional.of(key);
            return this;
        }

        public Builder setParamSet(ContextKeySet paramSet) {
            this.paramSet = paramSet;
            return this;
        }

        public Builder withCondition(ICondition condition) {
            this.conditions.add(condition);
            return this;
        }

        public Builder withConditions(List<ICondition> conditions) {
            this.conditions.addAll(conditions);
            return this;
        }

        public List<ICondition> buildConditions() {
            return List.copyOf(this.conditions);
        }

        @Override
        public Builder apply(SpawnEntityFunction.Builder builder) {
            this.functions.add(builder.build());
            return this;
        }

        @Override
        public Builder unwrap() {
            return this;
        }

        public SpawnTable build() {
            return new SpawnTable(this.paramSet, this.randomSequence, this.pools.build(), this.functions.build());
        }
    }
}
