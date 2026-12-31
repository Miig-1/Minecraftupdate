package io.github.miig1.flecheiro.mixin;

import io.github.miig1.flecheiro.Iceologer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class FrioMixin {
    @Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
    private void flecheiro$resistenciaAoFrio(CallbackInfoReturnable<Boolean> cir) {
        if (((LivingEntity) (Object) this).hasEffect(Iceologer.RESISTENCIA_FRIO)) cir.setReturnValue(false);
    }
}
