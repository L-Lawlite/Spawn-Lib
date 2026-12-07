package net.lawliet.spawnlib.spawn.functions;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContextUser;

import java.util.function.BiFunction;
import java.util.function.Consumer;

public interface SpawnEntityFunction extends LootContextUser, BiFunction<Entity, LootContext, Entity> {
    MapCodec<? extends SpawnEntityFunction> codec();

    static Consumer<Entity> decorate(BiFunction<Entity, LootContext, Entity> function, Consumer<Entity> entitySpawn, LootContext context) {
        return entity -> entitySpawn.accept(function.apply(entity, context));
    }

    interface Builder {
        SpawnEntityFunction build();
    }
}
