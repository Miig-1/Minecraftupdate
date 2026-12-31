package io.github.miig1.flecheiro;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Marca deixada por uma flecha de corante: cor e momento do acerto. */
public record Tinta(int cor, long inicio) {
    public static final int DURACAO = 6000;
    public static final StreamCodec<ByteBuf, Tinta> STREAM = StreamCodec.composite(
            ByteBufCodecs.INT, Tinta::cor, ByteBufCodecs.VAR_LONG, Tinta::inicio, Tinta::new);

    public static int cor(String corante) {
        return switch (corante) {
            case "white" -> 0xF9FFFE; case "orange" -> 0xF9801D; case "magenta" -> 0xC74EBD;
            case "light_blue" -> 0x3AB3DA; case "yellow" -> 0xFED83D; case "lime" -> 0x80C71F;
            case "pink" -> 0xF38BAA; case "gray" -> 0x474F52; case "light_gray" -> 0x9D9D97;
            case "cyan" -> 0x169C9C; case "purple" -> 0x8932B8; case "blue" -> 0x3C44AA;
            case "brown" -> 0x835432; case "green" -> 0x5E7C16; case "red" -> 0xB02E26;
            default -> 0x1D1D21;
        };
    }
}
