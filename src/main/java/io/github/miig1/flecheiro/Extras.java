package io.github.miig1.flecheiro;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biomes;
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

    private static final ResourceKey<EntityType<?>> PINGUIM_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("penguin"));
    public static final EntityType<PinguimEntity> PINGUIM = Registry.register(BuiltInRegistries.ENTITY_TYPE, PINGUIM_KEY,
            EntityType.Builder.<PinguimEntity>of(PinguimEntity::new, MobCategory.CREATURE)
                    .sized(0.7F, 1.2F).clientTrackingRange(10).build(PINGUIM_KEY));

    static void registrar() {
        FabricDefaultAttributeRegistry.register(PINGUIM, PinguimEntity.atributos());
        ovo("penguin", PINGUIM);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.FROZEN_RIVER, Biomes.STONY_SHORE, Biomes.FROZEN_OCEAN,
                Biomes.DEEP_FROZEN_OCEAN), MobCategory.CREATURE, PINGUIM, 12, 2, 4);
        ovo("illusioner", EntityTypes.ILLUSIONER);
    }
}
