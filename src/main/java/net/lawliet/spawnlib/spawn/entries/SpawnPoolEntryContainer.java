package net.lawliet.spawnlib.spawn.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import com.mojang.datafixers.Products.P1;

import java.util.List;
import java.util.function.Predicate;

public abstract class SpawnPoolEntryContainer implements ComposableEntryContainer, Validatable {
    protected final List<LootItemCondition> conditions;
    private final Predicate<LootContext> compositeCondition;

    protected SpawnPoolEntryContainer(List<LootItemCondition> conditions) {
        this.conditions = conditions;
        this.compositeCondition = Util.allOf(conditions);
    }

    protected static <T extends SpawnPoolEntryContainer> P1<Mu<T>, List<LootItemCondition>> commonFields(RecordCodecBuilder.Instance<T> i) {
        return i.group(LootItemCondition.DIRECT_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(e -> e.conditions));
    }

    @Override
    public void validate(ValidationContext context) {
        Validatable.validate(context, "conditions", this.conditions);
    }

    protected final boolean canRun(LootContext context) {
        return this.compositeCondition.test(context);
    }

    public abstract MapCodec<? extends SpawnPoolEntryContainer> codec();

    public abstract static class Builder<T extends SpawnPoolEntryContainer.Builder<T>> implements ConditionUserBuilder<T> {
        private final ImmutableList.Builder<LootItemCondition> conditions = ImmutableList.builder();

        protected abstract T getThis();

        public T when(LootItemCondition.Builder condition) {
            this.conditions.add(condition.build());
            return this.getThis();
        }

        public final T unwrap() {
            return this.getThis();
        }

        protected List<LootItemCondition> getConditions() {
            return this.conditions.build();
        }

        public AlternativesEntry.Builder otherwise(SpawnPoolEntryContainer.Builder<?> other) {
            return new AlternativesEntry.Builder(this, other);
        }

        public EntryGroup.Builder append(SpawnPoolEntryContainer.Builder<?> other) {
            return new EntryGroup.Builder(this, other);
        }

        public SequentialEntry.Builder then(SpawnPoolEntryContainer.Builder<?> other) {
            return new SequentialEntry.Builder(this, other);
        }

        public abstract SpawnPoolEntryContainer build();
    }
}
