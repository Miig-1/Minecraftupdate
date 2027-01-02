package io.github.miig1.flecheiro.mixin;

import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Registro de pontos de interesse do jogo (liga cada estado do bloco ao tipo). */
@Mixin(PoiTypes.class)
public interface PoiTypesAccessor {
    @Invoker("register")
    static Holder<PoiType> flecheiro$registrar(ResourceKey<PoiType> chave, Set<BlockState> estados, int vagas, int alcance) {
        throw new AssertionError();
    }
}
