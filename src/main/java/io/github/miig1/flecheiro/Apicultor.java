package io.github.miig1.flecheiro;

import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;

/** Profissao de aldeao apicultor ; a bancada e a colmeia do jogo. */
public final class Apicultor {
    static void registrar() {
        Int2ObjectMap<ResourceKey<TradeSet>> trocas = new Int2ObjectOpenHashMap<>();
        for (int nivel = 1; nivel <= 5; nivel++) {
            trocas.put(nivel, ResourceKey.create(Registries.TRADE_SET, Extras.id("beekeeper/level_" + nivel)));
        }
        java.util.function.Predicate<Holder<PoiType>> bancada = tipo -> tipo.is(PoiTypes.BEEHIVE);
        Registry.register(BuiltInRegistries.VILLAGER_PROFESSION,
                ResourceKey.create(Registries.VILLAGER_PROFESSION, Extras.id("beekeeper")),
                new VillagerProfession(Component.translatable("entity.vanillalike.villager.beekeeper"), bancada, bancada,
                        ImmutableSet.of(), ImmutableSet.of(), SoundEvents.BEEHIVE_WORK, trocas));
    }
}
