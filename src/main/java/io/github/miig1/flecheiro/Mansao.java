package io.github.miig1.flecheiro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** As variacoes de mansao: madeiras conforme o bioma onde a mansao nasce. */
public final class Mansao {
    /** Bioma da mansao que esta sendo colocada agora (null fora de uma mansao). */
    public static final ThreadLocal<ResourceKey<Biome>> BIOMA = new ThreadLocal<>();

    private static String[] madeiras() {
        ResourceKey<Biome> b = BIOMA.get();
        if (b == Biomes.OLD_GROWTH_BIRCH_FOREST) return new String[] {"birch", "oak"};
        if (b == Biomes.SNOWY_TAIGA) return new String[] {"spruce", "birch"};
        if (b == Biomes.WOODED_BADLANDS) return new String[] {"oak", "dark_oak"};
        return null;
    }

    /** Troca o carvalho escuro (estrutura) e a betula (pisos) dentro do pedaco dado. */
    public static void trocarMadeiras(WorldGenLevel level, BoundingBox area) {
        String[] novas = madeiras();
        if (novas == null) return;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = area.minX(); x <= area.maxX(); x++)
            for (int z = area.minZ(); z <= area.maxZ(); z++)
                for (int y = area.minY(); y <= area.maxY(); y++) {
                    BlockState antes = level.getBlockState(pos.set(x, y, z));
                    if (antes.isAir()) continue;
                    Identifier id = BuiltInRegistries.BLOCK.getKey(antes.getBlock());
                    String nome = id.getPath(), novo = null;
                    // nao mexe nas betulas naturais que encostam na mansao
                    if (nome.equals("birch_log") || nome.equals("birch_leaves")) continue;
                    if (nome.contains("dark_oak")) novo = nome.replace("dark_oak", novas[0]);
                    else if (nome.contains("birch")) novo = nome.replace("birch", novas[1]);
                    if (novo == null) continue;
                    // fora da mansao nevada, os troncos ficam descascados
                    if (BIOMA.get() != Biomes.SNOWY_TAIGA && (novo.endsWith("_log") || novo.endsWith("_wood"))
                            && !novo.startsWith("stripped_")) novo = "stripped_" + novo;
                    if (novo.equals(nome)) continue;
                    Block bloco = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(novo));
                    if (!bloco.defaultBlockState().isAir()) level.setBlock(pos, bloco.withPropertiesOf(antes), 2);
                }
    }

    private Mansao() {}
}
