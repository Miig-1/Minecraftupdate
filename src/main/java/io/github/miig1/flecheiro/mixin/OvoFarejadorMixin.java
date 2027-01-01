package io.github.miig1.flecheiro.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O ovo de farejador so choca em cima de musgo ou de grama. */
@Mixin(SnifferEggBlock.class)
public class OvoFarejadorMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void flecheiro$chao(BlockState estado, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        BlockState chao = level.getBlockState(pos.below());
        if (chao.is(Blocks.MOSS_BLOCK) || chao.is(Blocks.PALE_MOSS_BLOCK) || chao.is(Blocks.GRASS_BLOCK)) return;
        level.scheduleTick(pos, (Block) (Object) this, 1200);
        ci.cancel();
    }
}
