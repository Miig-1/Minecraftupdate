package io.github.miig1.flecheiro.mixin;

import io.github.miig1.flecheiro.Iceologer;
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

/** O lugar do evoker ("Mage") e do illager do bioma (nevada, badlands ou betulas). */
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
        if (!nome.equals("Mage")) return;
        var bioma = io.github.miig1.flecheiro.Mansao.BIOMA.get();
        var tipo = bioma == Biomes.SNOWY_TAIGA ? Iceologer.TIPO
                : bioma == Biomes.WOODED_BADLANDS ? io.github.miig1.flecheiro.Extras.GEOMANTE
                : bioma == Biomes.OLD_GROWTH_BIRCH_FOREST ? io.github.miig1.flecheiro.Extras.ENCANTADOR : null;
        if (tipo == null) return;
        var mob = tipo.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (mob == null) return;
        mob.setPersistenceRequired();
        mob.snapTo(pos, 0.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
        level.addFreshEntityWithPassengers(mob);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        ci.cancel();
    }
}
