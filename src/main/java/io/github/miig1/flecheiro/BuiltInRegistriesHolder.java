package io.github.miig1.flecheiro;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

final class BuiltInRegistriesHolder {
    private static final TagKey<Block> MINERIOS = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "ores"));

    static boolean ehMinerio(BlockState estado) {
        return estado.is(MINERIOS);
    }
}
