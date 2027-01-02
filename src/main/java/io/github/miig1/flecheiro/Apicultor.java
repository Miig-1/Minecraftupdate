package io.github.miig1.flecheiro;

import com.google.common.collect.ImmutableSet;
import io.github.miig1.flecheiro.mixin.PoiTypesAccessor;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Profissao de aldeao apicultor e a sua bancada, a colmeia artificial. */
public final class Apicultor {
    static void registrar() {
        ResourceKey<Block> chaveBloco = ResourceKey.create(Registries.BLOCK, Extras.id("artificial_hive"));
        Block colmeia = Registry.register(BuiltInRegistries.BLOCK, chaveBloco, new ColmeiaBlock(
                BlockBehaviour.Properties.of().setId(chaveBloco).strength(2.5F).sound(SoundType.WOOD).noOcclusion()));
        ResourceKey<Item> chaveItem = ResourceKey.create(Registries.ITEM, Extras.id("artificial_hive"));
        Item item = Registry.register(BuiltInRegistries.ITEM, chaveItem,
                new BlockItem(colmeia, new Item.Properties().setId(chaveItem).useBlockDescriptionPrefix()));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(tab -> tab.accept(item));

        ResourceKey<PoiType> ponto = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Extras.id("beekeeper"));
        PoiTypesAccessor.flecheiro$registrar(ponto, ImmutableSet.copyOf(colmeia.getStateDefinition().getPossibleStates()), 1, 1);

        Int2ObjectMap<ResourceKey<TradeSet>> trocas = new Int2ObjectOpenHashMap<>();
        for (int nivel = 1; nivel <= 5; nivel++) {
            trocas.put(nivel, ResourceKey.create(Registries.TRADE_SET, Extras.id("beekeeper/level_" + nivel)));
        }
        java.util.function.Predicate<Holder<PoiType>> bancada = tipo -> tipo.is(ponto);
        Registry.register(BuiltInRegistries.VILLAGER_PROFESSION,
                ResourceKey.create(Registries.VILLAGER_PROFESSION, Extras.id("beekeeper")),
                new VillagerProfession(Component.translatable("entity.vanillalike.villager.beekeeper"), bancada, bancada,
                        ImmutableSet.of(), ImmutableSet.of(), SoundEvents.BEEHIVE_WORK, trocas));
    }
}
