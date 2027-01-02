package io.github.miig1.flecheiro.mixin;

import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A colmeia do jogo so servia de casa para abelhas (0 vagas); agora aceita um apicultor. */
@Mixin(PoiType.class)
public class ColmeiaVagaMixin {
    @Inject(method = "maxTickets", at = @At("HEAD"), cancellable = true)
    private void flecheiro$vagaDaColmeia(CallbackInfoReturnable<Integer> cir) {
        if (((PoiType) (Object) this).matchingStates().contains(Blocks.BEEHIVE.defaultBlockState())) cir.setReturnValue(1);
    }
}
