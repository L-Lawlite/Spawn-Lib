package net.lawliet.spawnlib.spawn.entries;

import net.lawliet.spawnlib.spawn.SpawnContext;
import net.minecraft.world.entity.Entity;

import java.util.function.Consumer;

public interface SpawnPoolEntry {
    int getWeight(final float luck);

    void createEntity(Consumer<Entity> output, SpawnContext context);
}
