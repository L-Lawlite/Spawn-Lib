package net.lawliet.spawnlib.registries;

import com.mojang.serialization.MapCodec;
import net.lawliet.spawnlib.SpawnLib;
import net.lawliet.spawnlib.spawn.SpawnTable;
import net.lawliet.spawnlib.spawn.entries.SpawnPoolEntryContainer;
import net.lawliet.spawnlib.spawn.functions.SpawnEntityFunction;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

public class SpawnTableRegistries {
    public static final Registry<MapCodec<? extends SpawnEntityFunction>> SPAWN_FUNCTION_TYPE = new RegistryBuilder<>(Keys.FUNCTION_TYPES).create();
    public static final Registry<MapCodec<? extends SpawnPoolEntryContainer>> SPAWN_POOL_ENTRY_TYPE = new RegistryBuilder<>(Keys.POOL_ENTRY_TYPES).create();


    public static void register(NewRegistryEvent event) {
        event.register(SPAWN_FUNCTION_TYPE);
    }

    public static final class Keys {
        public static final ResourceKey<Registry<SpawnTable>> SPAWN_TABLES = createRegistry("spawn_tables");
        public static final ResourceKey<Registry<MapCodec<? extends SpawnEntityFunction>>> FUNCTION_TYPES = createRegistry("spawn_table/function_types");
        public static final ResourceKey<Registry<MapCodec<? extends SpawnPoolEntryContainer>>> POOL_ENTRY_TYPES = createRegistry("spawn_table/pool_entry_types");

        private static <T> ResourceKey<Registry<T>> createRegistry(String id) {
            return ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(SpawnLib.MODID, id));
        }
    }
}
