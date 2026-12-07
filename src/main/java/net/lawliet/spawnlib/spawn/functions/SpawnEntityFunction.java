package net.lawliet.spawnlib.spawn.functions;

import com.mojang.serialization.MapCodec;
import net.lawliet.spawnlib.spawn.SpawnContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContextUser;

import java.util.function.BiFunction;
import java.util.function.Consumer;

public interface SpawnEntityFunction extends LootContextUser, BiFunction<Entity, SpawnContext, Entity> {
    MapCodec<? extends SpawnEntityFunction> codec();

    static Consumer<Entity> decorate(BiFunction<Entity, SpawnContext, Entity> function, Consumer<Entity> entitySpawn, SpawnContext context) {
        return entity -> entitySpawn.accept(function.apply(entity, context));
    }

    interface Builder {
        SpawnEntityFunction build();
    }
}
