package io.github.miig1.flecheiro;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class Extras {
    public static Identifier id(String nome) {
        return Identifier.fromNamespaceAndPath("vanillalike", nome);
    }

    static Item ovo(String mob, EntityType<? extends net.minecraft.world.entity.Mob> tipo) {
        ResourceKey<Item> chave = ResourceKey.create(Registries.ITEM, id(mob + "_spawn_egg"));
        Item item = Registry.register(BuiltInRegistries.ITEM, chave, new SpawnEggItem(new Item.Properties().setId(chave).spawns(tipo)));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(tab -> tab.accept(item));
        return item;
    }

    static void registrar() {
        ovo("illusioner", EntityTypes.ILLUSIONER);
    }
}
