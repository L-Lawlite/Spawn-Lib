package net.lawliet.spawnlib.spawn.entries;

import net.minecraft.world.level.storage.loot.LootContext;

import javax.swing.text.html.parser.Entity;
import java.util.function.Consumer;

public interface SpawnPoolEntry {
    int getWeight(final float luck);

    void createEntity(Consumer<Entity> output, LootContext context);
}
