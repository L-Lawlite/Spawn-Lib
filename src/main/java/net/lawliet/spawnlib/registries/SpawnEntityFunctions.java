package net.lawliet.spawnlib.registries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.lawliet.spawnlib.SpawnLib;
import net.lawliet.spawnlib.spawn.SpawnContext;
import net.lawliet.spawnlib.spawn.functions.SequenceFunction;
import net.lawliet.spawnlib.spawn.functions.SpawnEntityFunction;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiFunction;

public class SpawnEntityFunctions {
    public static final BiFunction<Entity, SpawnContext, Entity> IDENTITY = (entity, _) -> entity;
    public static final Codec<SpawnEntityFunction> TYPED_CODEC = SpawnTableRegistries.SPAWN_FUNCTION_TYPE
            .byNameCodec()
            .dispatch("function", SpawnEntityFunction::codec, c -> c);
    public static final Codec<SpawnEntityFunction> ROOT_CODEC = Codec.lazyInitialized(() -> Codec.withAlternative(TYPED_CODEC, SequenceFunction.INLINE_CODEC));
//    public static final Codec<Holder<SpawnEntityFunction>> CODEC = RegistryFileCodec.create()

    // Functions DF
    public static final DeferredRegister<MapCodec<? extends SpawnEntityFunction>> SPAWN_FUNCTIONS = DeferredRegister.create(SpawnTableRegistries.SPAWN_FUNCTION_TYPE, SpawnLib.MODID);

    //Define rest of the methods here


    public static BiFunction<Entity, SpawnContext, Entity> compose(List<? extends BiFunction<Entity, SpawnContext, Entity>> functions) {
        List<BiFunction<Entity, SpawnContext, Entity>> terms = List.copyOf(functions);

        return switch (terms.size()) {
            case 0 -> IDENTITY;
            case 1 -> terms.getFirst();
            case 2 -> {
                BiFunction<Entity, SpawnContext, Entity> first = terms.getFirst();
                BiFunction<Entity, SpawnContext, Entity> second = terms.getLast();
                yield (entity, context) -> second.apply(first.apply(entity, context), context);
            }
            default -> (entity, context) -> {
                for (BiFunction<Entity, SpawnContext, Entity> function: terms) {
                    entity = function.apply(entity, context);
                }

                return entity;
            };
        };
    }

    public static void register(IEventBus bus) {
        SPAWN_FUNCTIONS.register(bus);
    }
}
