package net.lawliet.spawnlib.spawn.functions;

import java.util.Arrays;
import java.util.function.Function;

public interface FunctionUserBuilder<T extends FunctionUserBuilder<T>> {
    T apply(SpawnEntityFunction.Builder builder);

    default <E> T apply(Iterable<E> collection, Function<E, SpawnEntityFunction.Builder> functionProvider) {
        T result = this.unwrap();

        for (E value: collection) {
            result = result.apply(functionProvider.apply(value));
        }

        return result;
    }

    default <E> T apply(E[] collection, Function<E, SpawnEntityFunction.Builder> functionProvider) {
        return this.apply(Arrays.asList(collection), functionProvider);
    }

    T unwrap();
}
