package net.lawliet.spawnlib.spawn;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lawliet.spawnlib.registries.SpawnPoolEntries;
import net.lawliet.spawnlib.spawn.entries.SpawnPoolEntryContainer;
import net.lawliet.spawnlib.spawn.functions.FunctionUserBuilder;
import net.lawliet.spawnlib.spawn.functions.SpawnEntityFunction;
import net.lawliet.spawnlib.registries.SpawnEntityFunctions;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class SpawnPool implements Validatable {
    public static final Codec<SpawnPool> CODEC = RecordCodecBuilder.create(i -> i.group(
            SpawnPoolEntries.CODEC.listOf().fieldOf("entries").forGetter(p -> p.entries),
            LootItemCondition.DIRECT_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(p -> p.conditions),
            SpawnEntityFunctions.ROOT_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(p -> p.functions),
            NumberProviders.CODEC.fieldOf("rolls").forGetter(p -> p.rolls),
            NumberProviders.CODEC.fieldOf("bonus_rolls").orElse(ConstantValue.exactly(0f)).forGetter(p -> p.bonusRolls),
            Codec.STRING.optionalFieldOf("name").forGetter(p -> Optional.ofNullable(p.name).filter(name -> !name.startsWith("custom#"))
    )).apply(i, SpawnPool::new));
    private final List<SpawnPoolEntryContainer> entries;
    private final List<LootItemCondition> conditions;
    private final Predicate<SpawnContext> compositeCondition;
    private final List<SpawnEntityFunction> functions;
    private final BiFunction<Entity, SpawnContext, Entity> compositeFunction;
    private NumberProvider rolls;
    private NumberProvider bonusRolls;
    private boolean isFrozen = false;
    private @Nullable String name;

    private SpawnPool(List<SpawnPoolEntryContainer> entries, List<LootItemCondition> conditions, List<SpawnEntityFunction> functions, NumberProvider rolls, NumberProvider bonusRolls, Optional<String> name) {
        this.entries = entries;
        this.conditions = conditions;
        this.compositeCondition = Util.allOf(conditions);
        this.functions = functions;
        this.compositeFunction = SpawnEntityFunctions.compose(functions);
        this.rolls = rolls;
        this.bonusRolls = bonusRolls;
        this.name = name.orElse(null);
    }

    @Override
    public void validate(ValidationContext context) {
        Validatable.validate(context, "conditions", this.conditions);
        Validatable.validate(context, "functions", this.functions);
        Validatable.validate(context, "entries", this.entries);
        Validatable.validate(context, "rolls", this.rolls);
        Validatable.validate(context, "bonusRolls", this.bonusRolls);
    }

    public void freeze() {
        this.isFrozen = true;
    }

    public boolean isFrozen() {
        return this.isFrozen;
    }

    private void checkFrozen() {
        if (this.isFrozen()) {
            throw new RuntimeException("Attempted to modify SpawnPool after being frozen!");
        }
    }

    public @Nullable String getName() {
        return this.name;
    }

    void setName(String name) {
        if (this.name != null) {
            throw new UnsupportedOperationException("Cannot change the name of a pool when it has a name set!");
        } else {
            this.name = name;
        }
    }

    public NumberProvider getRolls() {
        return this.rolls;
    }

    public NumberProvider getBonusRolls() {
        return this.bonusRolls;
    }

    public void setRolls(NumberProvider v) {
        this.checkFrozen();
        this.rolls = v;
    }

    public void setBonusRolls(NumberProvider v) {
        this.checkFrozen();
        this.bonusRolls = v;
    }

    public void addRandomEntities(Consumer<Entity> consumer, SpawnContext context) {
        if (this.compositeCondition.test(context)) {
            Consumer<Entity> consumer1 = SpawnEntityFunction.decorate(this.compositeFunction, consumer, context);
            int limit = this.rolls.getInt(context) + Mth.floor(this.bonusRolls.getFloat(context) * context.getLuck());

            for (int i = 0; i < limit; ++i) {
                this.addRandomEntities(consumer1.andThen(context.getLevel()::addFreshEntity), context);
            }
        }
    }

    public static Builder spawnPool() {
        return new Builder();
    }

    public static class Builder implements FunctionUserBuilder<Builder>, ConditionUserBuilder<Builder> {
        private final ImmutableList.Builder<SpawnPoolEntryContainer> entries = ImmutableList.builder();
        private final ImmutableList.Builder<LootItemCondition> conditions = ImmutableList.builder();
        private final ImmutableList.Builder<SpawnEntityFunction> functions = ImmutableList.builder();
        private NumberProvider rolls = ConstantValue.exactly(1f);
        private NumberProvider bonusRolls = ConstantValue.exactly(0f);
        private @Nullable String name;

        public Builder() {}

        public Builder setRolls(NumberProvider rolls) {
            this.rolls = rolls;
            return this;
        }

        public Builder setBonusRolls(NumberProvider bonusRolls) {
            this.bonusRolls = bonusRolls;
            return this;
        }

        public Builder add(SpawnPoolEntryContainer.Builder<?> entry) {
            this.entries.add(entry.build());
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        @Override
        public Builder when(LootItemCondition.Builder condition) {
            this.conditions.add(condition.build());
            return this;
        }

        @Override
        public Builder apply(SpawnEntityFunction.Builder function) {
            this.functions.add(function.build());
            return this;
        }

        @Override
        public Builder unwrap() {
            return this;
        }

        public SpawnPool build() {
            return new SpawnPool(this.entries.build(), this.conditions.build(), this.functions.build(), this.rolls, this.bonusRolls, Optional.ofNullable(this.name));
        }
    }
}
