package net.lawliet.spawnlib.spawn;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class SpawnContext extends LootContext {
    private final Map<Identifier, Builder.DynamicEntity> dynamicSpawns;

    SpawnContext(LootParams params, RandomSource randomSource, HolderGetter.Provider provider, Map<Identifier, Builder.DynamicEntity> map) {
        super(params, randomSource, provider);
        this.dynamicSpawns = ImmutableMap.copyOf(map);
    }

    public void addDynamicSpawn(Identifier identifier, Consumer<Entity> consumer) {
        Builder.DynamicEntity spawn = this.dynamicSpawns.get(identifier);
        if (spawn != null) spawn.add(consumer);
    }

    public static class Builder {
        private final LootParams params;
        @Nullable
        private RandomSource random;
        private Map<Identifier, DynamicEntity> dynamicSpawns = new HashMap<>();

        public Builder(LootParams params) {
            this.params = params;
        }

        public Builder(SpawnContext context) {
            this.params = context.params;
            this.random = context.getRandom();
        }

        public SpawnContext.Builder withOptionalRandomSeed(long seed) {
            if (seed != 0L) {
                this.random = RandomSource.create(seed);
            }
            return this;
        }

        public SpawnContext.Builder withDynamicEntity(Identifier name, DynamicEntity dynamic) {
            this.dynamicSpawns.put(name, dynamic);
            return this;
        }

        public ServerLevel getLevel() {
            return this.params.getLevel();
        }

        public SpawnContext create(@Nullable Identifier identifier) {
            ServerLevel serverlevel = this.getLevel();
            MinecraftServer minecraftserver = serverlevel.getServer();
            RandomSource randomsource;
            if (this.random != null) {
                randomsource = this.random;
            } else if (identifier != null) {
                    randomsource = minecraftserver.getRandomSequence(identifier);
            } else {
                randomsource = serverlevel.getRandom();
            }

            return new SpawnContext(this.params, randomsource, minecraftserver.reloadableRegistries().lookup(), this.dynamicSpawns);
        }

        public interface DynamicEntity {
            void add(Consumer<Entity> output);
        }
    }
}
