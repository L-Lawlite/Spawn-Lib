package net.lawliet.spawnlib.spawn.entries;

import net.lawliet.spawnlib.spawn.SpawnContext;

import java.util.Objects;
import java.util.function.Consumer;

@FunctionalInterface
public interface ComposableEntryContainer {
    ComposableEntryContainer ALWAYS_FALSE = (context, output) -> false;
    ComposableEntryContainer ALWAYS_TRUE = (context, output) -> true;

    boolean expand(final SpawnContext context, final Consumer<SpawnPoolEntry> output);

    default ComposableEntryContainer and(ComposableEntryContainer other) {
        Objects.requireNonNull(other);
        return (context, output) -> this.expand(context, output) && other.expand(context, output);
    }

    default ComposableEntryContainer or(ComposableEntryContainer other) {
        Objects.requireNonNull(other);
        return (context, output) -> this.expand(context, output) || other.expand(context, output);
    }

}
