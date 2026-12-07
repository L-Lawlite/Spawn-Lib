package net.lawliet.spawnlib.spawn.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public class SequentialEntry extends CompositeEntryBase{
    public static final MapCodec<SequentialEntry> MAP_CODEC = createCodec(SequentialEntry::new);

    protected SequentialEntry(List<SpawnPoolEntryContainer> children, List<LootItemCondition> conditions) {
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
            case 2 -> entries.getFirst().and(entries.getLast());
            default -> (context, output) -> {
                for (ComposableEntryContainer entry: entries) {
                    if (!entry.expand(context, output)) {
                        return false;
                    }
                }
                return true;
            };
        };
    }

    public static SequentialEntry.Builder sequential(SpawnPoolEntryContainer.Builder<?>... entries) {
        return new SequentialEntry.Builder(entries);
    }

    public static class Builder extends SpawnPoolEntryContainer.Builder<SequentialEntry.Builder> {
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
        public Builder then(SpawnPoolEntryContainer.Builder<?> other) {
            this.entries.add(other.build());
            return this;
        }

        @Override
        public SpawnPoolEntryContainer build() {
            return new SequentialEntry(this.entries.build(), this.getConditions());
        }
    }
}
