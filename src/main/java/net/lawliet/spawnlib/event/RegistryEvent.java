package net.lawliet.spawnlib.event;

import net.lawliet.spawnlib.SpawnLib;
import net.lawliet.spawnlib.registries.SpawnTableRegistries;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NewRegistryEvent;

@EventBusSubscriber(modid = SpawnLib.MODID)
public class RegistryEvent {

    private void registerSpawnTableRegistries(NewRegistryEvent event) {
        SpawnTableRegistries.register(event);
    }

}
