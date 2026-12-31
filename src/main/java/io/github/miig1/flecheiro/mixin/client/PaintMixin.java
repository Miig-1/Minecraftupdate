package io.github.miig1.flecheiro.mixin.client;

import io.github.miig1.flecheiro.Flecheiro;
import io.github.miig1.flecheiro.Tinta;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class PaintMixin {
    @Unique
    private static final RenderStateDataKey<Integer> FLECHEIRO_COR = RenderStateDataKey.create();

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void flecheiro$ler(LivingEntity e, LivingEntityRenderState estado, float parcial, CallbackInfo ci) {
        Tinta t = e.getAttached(Flecheiro.TINTA);
        boolean ativa = t != null && e.level().getGameTime() - t.inicio() < Tinta.DURACAO;
        ((FabricRenderState) estado).setData(FLECHEIRO_COR, ativa ? t.cor() : null);
    }

    @Inject(method = "getModelTint", at = @At("RETURN"), cancellable = true)
    private void flecheiro$pintar(LivingEntityRenderState estado, CallbackInfoReturnable<Integer> cir) {
        Integer cor = ((FabricRenderState) estado).getData(FLECHEIRO_COR);
        if (cor != null) cir.setReturnValue(0xFF000000 | cor);
    }
}
