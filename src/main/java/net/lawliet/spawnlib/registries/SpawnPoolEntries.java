package net.lawliet.spawnlib.registries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.lawliet.spawnlib.SpawnLib;
import net.lawliet.spawnlib.spawn.entries.SpawnPoolEntryContainer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SpawnPoolEntries {
    public static final Codec<SpawnPoolEntryContainer> CODEC = SpawnTableRegistries.SPAWN_POOL_ENTRY_TYPE
            .byNameCodec()
            .dispatch(SpawnPoolEntryContainer::codec, c -> c);

    // Spawn entry df
    public static final DeferredRegister<MapCodec<? extends SpawnPoolEntryContainer>> SPAWN_POOL_ENTRIES = DeferredRegister.create(SpawnTableRegistries.SPAWN_POOL_ENTRY_TYPE, SpawnLib.MODID);

    // Register df here


    public static void register(IEventBus bus) {
        SPAWN_POOL_ENTRIES.register(bus);
    }


}
