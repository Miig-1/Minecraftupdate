package io.github.miig1.flecheiro.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Mob.class)
public interface ObjetivosAccessor {
    @Accessor("goalSelector")
    GoalSelector flecheiro$objetivos();
}
