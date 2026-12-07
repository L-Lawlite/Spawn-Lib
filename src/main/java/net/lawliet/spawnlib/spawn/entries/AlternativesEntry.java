package net.lawliet.spawnlib.spawn.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public class AlternativesEntry extends CompositeEntryBase {
    public static final MapCodec<AlternativesEntry> MAP_CODEC = createCodec(AlternativesEntry::new);
    public static final ProblemReporter.Problem UNREACHABLE_PROBLEM = () -> "Unreachable entry!";

    AlternativesEntry(List<SpawnPoolEntryContainer> children, List<LootItemCondition> conditions) {
        super(children, conditions);
    }

    @Override
    public MapCodec<AlternativesEntry> codec() {
        return MAP_CODEC;
    }

    @Override
    protected ComposableEntryContainer compose(List<? extends ComposableEntryContainer> entries) {
        return switch (entries.size()) {
            case 0 -> ComposableEntryContainer.ALWAYS_FALSE;
            case 1 -> entries.getFirst();
            case 2 -> entries.getFirst().or(entries.getLast());
            default -> (context, output) -> {
                for (ComposableEntryContainer entry: entries) {
                    if (entry.expand(context, output)) {
                        return true;
                    }
                }

                return false;
            };
        };
    }

    @Override
    public void validate(ValidationContext context) {
        super.validate(context);

        for (int i = 0; i < this.children.size() - 1; i++) {
            if (this.children.get(i).conditions.isEmpty()) {
                context.reportProblem(UNREACHABLE_PROBLEM);
            }
        }
    }

    public static AlternativesEntry.Builder alternatives(SpawnPoolEntryContainer.Builder<?>... entries) {
        return new AlternativesEntry.Builder(entries);
    }

    public static class Builder extends SpawnPoolEntryContainer.Builder<AlternativesEntry.Builder> {
        private final ImmutableList.Builder<SpawnPoolEntryContainer> entries = ImmutableList.builder();

        public Builder(SpawnPoolEntryContainer.Builder<?>... entries) {
            for (SpawnPoolEntryContainer.Builder<?> entry: entries) {
                this.entries.add(entry.build());
            }
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public Builder otherwise(SpawnPoolEntryContainer.Builder<?> other) {
            this.entries.add(other.build());
            return this;
        }

        @Override
        public SpawnPoolEntryContainer build() {
            return new AlternativesEntry(this.entries.build(), this.getConditions());
        }
    }
}
