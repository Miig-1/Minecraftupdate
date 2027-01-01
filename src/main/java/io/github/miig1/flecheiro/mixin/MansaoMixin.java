package io.github.miig1.flecheiro.mixin;

import io.github.miig1.flecheiro.Iceologer;
import io.github.miig1.flecheiro.IceologerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Na mansao nevada, o lugar do evoker ("Mage") e do Iceologer. */
@Mixin(targets = "net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces$WoodlandMansionPiece")
public class MansaoMixin {
    @Inject(method = "handleDataMarker", at = @At("HEAD"), cancellable = true)
    private void flecheiro$iceologer(String nome, BlockPos pos, ServerLevelAccessor level, RandomSource random,
                                     BoundingBox caixa, CallbackInfo ci) {
        // ilusionistas: as vezes um acompanha um vingador, em qualquer mansao
        if (nome.equals("Warrior") && random.nextInt(5) == 0) {
            var ilusionista = net.minecraft.world.entity.EntityTypes.ILLUSIONER.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (ilusionista != null) {
                ilusionista.setPersistenceRequired();
                ilusionista.snapTo(pos, 0.0F, 0.0F);
                ilusionista.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
                level.addFreshEntityWithPassengers(ilusionista);
            }
        }
        if (!nome.equals("Mage") || io.github.miig1.flecheiro.Mansao.BIOMA.get() != Biomes.SNOWY_TAIGA) return;
        IceologerEntity mob = Iceologer.TIPO.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (mob == null) return;
        mob.setPersistenceRequired();
        mob.snapTo(pos, 0.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
        level.addFreshEntityWithPassengers(mob);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        ci.cancel();
    }
}
