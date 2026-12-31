package io.github.miig1.flecheiro.mixin;

import io.github.miig1.flecheiro.Flecheiro;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Monster.class)
public class MonsterMixin {
    @Inject(method = "getProjectile", at = @At("HEAD"), cancellable = true)
    private void flecheiro$aljava(ItemStack arma, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack aljava = ((Monster) (Object) this).getAttached(Flecheiro.ALJAVA);
        if (aljava != null) cir.setReturnValue(aljava.copy());
    }
}
