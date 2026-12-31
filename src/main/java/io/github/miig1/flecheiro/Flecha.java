package io.github.miig1.flecheiro;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomModelData;

/** Ponta + adicional de uma flecha. */
public record Flecha(String ponta, String extra) {
    public static final Codec<Flecha> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("ponta").forGetter(Flecha::ponta),
            Codec.STRING.fieldOf("extra").forGetter(Flecha::extra)).apply(i, Flecha::new));
    public static final StreamCodec<ByteBuf, Flecha> STREAM = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Flecha::ponta, ByteBufCodecs.STRING_UTF8, Flecha::extra, Flecha::new);
    public static final Flecha PADRAO = new Flecha("flint", "none");

    public String visual() {
        return ponta + "/" + (extra.startsWith("potion_") ? "potion" : extra);
    }

    public float dano() {
        return switch (ponta) {
            case "stone" -> 7F / 6F;
            case "copper" -> 7F / 6F / 1.05F;
            case "iron" -> 1.5F;
            case "gold" -> 1F / 1.2F;
            case "diamond" -> 2F;
            default -> 1F;
        };
    }

    public float velocidade() {
        return switch (ponta) {
            case "copper" -> 1.05F;
            case "gold" -> 1.2F;
            default -> 1F;
        };
    }

    public ItemStack pilha(int quantidade, PotionContents pocao) {
        ItemStack s = new ItemStack(Flecheiro.ITEM, quantidade);
        s.set(Flecheiro.FLECHA, this);
        s.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(visual()), List.of()));
        Component p = Component.translatable("flecheiro.ponta." + ponta);
        s.set(DataComponents.ITEM_NAME, extra.equals("none")
                ? Component.translatable("flecheiro.nome", p)
                : Component.translatable("flecheiro.nome_extra", p, Component.translatable("flecheiro.extra." + extra)));
        if (pocao != null) s.set(DataComponents.POTION_CONTENTS, pocao);
        return s;
    }

    public ItemStack pilha(int quantidade) {
        return pilha(quantidade, null);
    }
}
