package io.github.miig1.flecheiro.mixin;

import io.github.miig1.flecheiro.Ilusoes;
import net.minecraft.world.entity.monster.illager.Illusioner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Illusioner.class)
public class IlusionistaMixin {
    @Inject(method = "aiStep", at = @At("TAIL"))
    private void flecheiro$clones(CallbackInfo ci) {
        Ilusoes.tick((Illusioner) (Object) this);
    }
}
