package net.lawliet.spawnlib;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(SpawnLib.MODID)
public class SpawnLib {
    public static final String MODID = "spawn_lib";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SpawnLib(IEventBus modEventBus, ModContainer modContainer) {
    }
}
