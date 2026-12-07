package net.lawliet.spawnlib.registries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.lawliet.spawnlib.SpawnLib;
import net.lawliet.spawnlib.spawn.entries.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class SpawnPoolEntries {
    public static final Codec<SpawnPoolEntryContainer> CODEC = SpawnTableRegistries.SPAWN_POOL_ENTRY_TYPE
            .byNameCodec()
            .dispatch(SpawnPoolEntryContainer::codec, c -> c);

    // Spawn entry df
    public static final DeferredRegister<MapCodec<? extends SpawnPoolEntryContainer>> SPAWN_POOL_ENTRIES = DeferredRegister.create(SpawnTableRegistries.SPAWN_POOL_ENTRY_TYPE, SpawnLib.MODID);

    // Register df here
    Supplier<MapCodec<? extends SpawnPoolEntryContainer>> EMPTY = SPAWN_POOL_ENTRIES.register("empty", () -> EmptySpawnEntity.MAP_CODEC);
    Supplier<MapCodec<? extends SpawnPoolEntryContainer>> ENTITY = SPAWN_POOL_ENTRIES.register("empty", () -> SpawnEntity.MAP_CODEC);
    Supplier<MapCodec<? extends SpawnPoolEntryContainer>> SPAWN_TABLE = SPAWN_POOL_ENTRIES.register("empty", () -> NestedSpawnTable.MAP_CODEC);
    Supplier<MapCodec<? extends SpawnPoolEntryContainer>> DYNAMIC = SPAWN_POOL_ENTRIES.register("dynamic", () -> DynamicSpawn.MAP_CODEC);
    Supplier<MapCodec<? extends SpawnPoolEntryContainer>> TAG = SPAWN_POOL_ENTRIES.register("tag", () -> EntityTypeTagEntry.MAP_CODEC);
    Supplier<MapCodec<? extends SpawnPoolEntryContainer>> ALTERNATIVES = SPAWN_POOL_ENTRIES.register("alternatives", () -> AlternativesEntry.MAP_CODEC);
    Supplier<MapCodec<? extends SpawnPoolEntryContainer>> SEQUENCE = SPAWN_POOL_ENTRIES.register("sequence", () -> SequentialEntry.MAP_CODEC);
    Supplier<MapCodec<? extends SpawnPoolEntryContainer>> GROUP = SPAWN_POOL_ENTRIES.register("group", () -> EntryGroup.MAP_CODEC);



    public static void register(IEventBus bus) {
        SPAWN_POOL_ENTRIES.register(bus);
    }


}
