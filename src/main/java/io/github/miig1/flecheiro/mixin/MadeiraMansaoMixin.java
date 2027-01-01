package io.github.miig1.flecheiro.mixin;

import io.github.miig1.flecheiro.Mansao;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WoodlandMansionStructure.class)
public class MadeiraMansaoMixin {
    @Inject(method = "afterPlace", at = @At("TAIL"))
    private void flecheiro$madeiras(WorldGenLevel level, StructureManager manager, ChunkGenerator gerador,
                                    RandomSource random, BoundingBox caixa, ChunkPos chunk, PiecesContainer pecas,
                                    CallbackInfo ci) {
        BoundingBox toda = pecas.calculateBoundingBox();
        if (!toda.intersects(caixa)) return;
        Mansao.trocarMadeiras(level, new BoundingBox(
                Math.max(toda.minX(), caixa.minX()), toda.minY(), Math.max(toda.minZ(), caixa.minZ()),
                Math.min(toda.maxX(), caixa.maxX()), toda.maxY(), Math.min(toda.maxZ(), caixa.maxZ())));
    }
}
