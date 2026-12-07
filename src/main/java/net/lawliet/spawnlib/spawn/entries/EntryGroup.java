package net.lawliet.spawnlib.spawn.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public class EntryGroup extends CompositeEntryBase {
    public static final MapCodec<EntryGroup> MAP_CODEC = createCodec(EntryGroup::new);

    protected EntryGroup(List<SpawnPoolEntryContainer> children, List<LootItemCondition> conditions) {
        super(children, conditions);
    }

    @Override
    public MapCodec<? extends CompositeEntryBase> codec() {
        return MAP_CODEC;
    }

    @Override
    protected ComposableEntryContainer compose(List<? extends ComposableEntryContainer> entries) {
        return switch (entries.size()) {
            case 0 -> ALWAYS_TRUE;
            case 1 -> entries.getFirst();
            case 2 -> {
                ComposableEntryContainer first = entries.getFirst();
                ComposableEntryContainer second = entries.getLast();
                yield (context, output) -> {
                    first.expand(context, output);
                    second.expand(context, output);
                    return true;
                };
            }
            default -> (context, output) -> {
                for (ComposableEntryContainer entry: entries) {
                    entry.expand(context, output);
                }
                return true;
            };
        };
    }

    public static EntryGroup.Builder list(SpawnPoolEntryContainer.Builder<?>... entries) {
        return new EntryGroup.Builder(entries);
    }

    public static class Builder extends SpawnPoolEntryContainer.Builder<EntryGroup.Builder> {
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
        public Builder append(SpawnPoolEntryContainer.Builder<?> other) {
            this.entries.add(other.build());
            return this;
        }

        @Override
        public SpawnPoolEntryContainer build() {
            return new EntryGroup(this.entries.build(), this.getConditions());
        }
    }
}
