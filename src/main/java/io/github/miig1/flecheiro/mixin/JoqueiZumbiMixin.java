package io.github.miig1.flecheiro.mixin;

import io.github.miig1.flecheiro.UrsoEntity;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Frostbite e Stray podem nascer montados no urso polar. */
@Mixin({Zombie.class, AbstractSkeleton.class})
public class JoqueiZumbiMixin {
    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void flecheiro$joquei(ServerLevelAccessor level, DifficultyInstance dif, EntitySpawnReason motivo,
            SpawnGroupData dados, CallbackInfoReturnable<SpawnGroupData> cir) {
        UrsoEntity.tentarJoquei((Mob) (Object) this, level, dif, motivo);
    }
}
