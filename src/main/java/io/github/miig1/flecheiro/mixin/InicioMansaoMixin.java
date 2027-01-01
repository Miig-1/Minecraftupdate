package io.github.miig1.flecheiro.mixin;

import io.github.miig1.flecheiro.Mansao;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Anota o bioma da mansao enquanto ela e colocada (o mesmo para todos os pedacos). */
@Mixin(StructureStart.class)
public class InicioMansaoMixin {
    @Inject(method = "placeInChunk", at = @At("HEAD"))
    private void flecheiro$antes(WorldGenLevel level, StructureManager manager, ChunkGenerator gerador,
                                 RandomSource random, BoundingBox caixa, ChunkPos chunk, CallbackInfo ci) {
        StructureStart inicio = (StructureStart) (Object) this;
        Mansao.BIOMA.remove();
        if (!(inicio.getStructure() instanceof WoodlandMansionStructure) || inicio.getPieces().isEmpty()) return;
        BoundingBox primeira = inicio.getPieces().get(0).getBoundingBox();
        BlockPos centro = primeira.getCenter();
        gerador.getBiomeSource().createUncachedResolver(level.getLevel().getChunkSource().randomState())
                .getNoiseBiome(centro.getX() >> 2, primeira.minY() >> 2, centro.getZ() >> 2)
                .unwrapKey().ifPresent(Mansao.BIOMA::set);
    }

    @Inject(method = "placeInChunk", at = @At("RETURN"))
    private void flecheiro$depois(WorldGenLevel level, StructureManager manager, ChunkGenerator gerador,
                                  RandomSource random, BoundingBox caixa, ChunkPos chunk, CallbackInfo ci) {
        Mansao.BIOMA.remove();
    }
}
