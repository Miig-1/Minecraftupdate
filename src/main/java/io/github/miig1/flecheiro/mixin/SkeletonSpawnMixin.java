package io.github.miig1.flecheiro.mixin;

import io.github.miig1.flecheiro.Mundo;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractSkeleton.class)
public class SkeletonSpawnMixin {
    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void flecheiro$equipar(ServerLevelAccessor level, DifficultyInstance dif, EntitySpawnReason motivo,
                                   SpawnGroupData dados, CallbackInfoReturnable<SpawnGroupData> cir) {
        Mundo.equipar((AbstractSkeleton) (Object) this);
    }
}
