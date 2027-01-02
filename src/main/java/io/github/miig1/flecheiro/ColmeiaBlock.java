package io.github.miig1.flecheiro;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Colmeia artificial: bancada do apicultor, com a entrada virada para quem colocou. */
public class ColmeiaBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<ColmeiaBlock> CODEC = simpleCodec(ColmeiaBlock::new);

    public ColmeiaBlock(Properties propriedades) {
        super(propriedades);
    }

    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> estados) {
        estados.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contexto) {
        return defaultBlockState().setValue(FACING, contexto.getHorizontalDirection().getOpposite());
    }
}
