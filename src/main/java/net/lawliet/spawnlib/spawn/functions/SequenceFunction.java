package net.lawliet.spawnlib.spawn.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lawliet.spawnlib.registries.SpawnEntityFunctions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;

import java.util.List;
import java.util.function.BiFunction;

public class SequenceFunction implements SpawnEntityFunction {
    public static final MapCodec<SequenceFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                    SpawnEntityFunctions.TYPED_CODEC.listOf().fieldOf("functions").forGetter(f -> f.functions)
            ).apply(i, SequenceFunction::new)
    );
    public static final Codec<SequenceFunction> INLINE_CODEC = SpawnEntityFunctions.TYPED_CODEC.listOf().xmap(SequenceFunction::new, f -> f.functions);
    private final List<SpawnEntityFunction> functions;
    private final BiFunction<Entity, LootContext, Entity> compositeFunction;

    private SequenceFunction(List<SpawnEntityFunction> functions) {
        this.functions = functions;
        this.compositeFunction = SpawnEntityFunctions.compose(functions);
    }

    public static SequenceFunction of(List<SpawnEntityFunction> functions) {
        return new SequenceFunction(List.copyOf(functions));
    }

    @Override
    public Entity apply(Entity entity, LootContext context) {
        return this.compositeFunction.apply(entity, context);
    }

    @Override
    public void validate(ValidationContext context) {
        SpawnEntityFunction.super.validate(context);
        Validatable.validate(context, "functions", this.functions);
    }

    @Override
    public MapCodec<? extends SpawnEntityFunction> codec() {
        return MAP_CODEC;
    }

}
