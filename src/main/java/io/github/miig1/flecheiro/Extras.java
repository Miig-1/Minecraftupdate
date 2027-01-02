package io.github.miig1.flecheiro;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biomes;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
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

    public static final EntityType<GeomanteEntity> GEOMANTE = conjurador("geomancer", GeomanteEntity::new);
    public static final EntityType<EncantadorEntity> ENCANTADOR = conjurador("enchanter", EncantadorEntity::new);

    private static final ResourceKey<EntityType<?>> COLUNA_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("column"));
    public static final EntityType<ColunaEntity> COLUNA = Registry.register(BuiltInRegistries.ENTITY_TYPE, COLUNA_KEY,
            EntityType.Builder.<ColunaEntity>of(ColunaEntity::new, MobCategory.MISC)
                    .sized(0.875F, 3.125F).noSave().clientTrackingRange(8).build(COLUNA_KEY));

    public static final Item TOTEM_DESENTERRADO = totem("totem_desenterrado",
            new MobEffectInstance(MobEffects.ABSORPTION, 100, 1),
            new MobEffectInstance(MobEffects.HASTE, 800, 1),
            new MobEffectInstance(MobEffects.SPEED, 800, 1));
    public static final Item TOTEM_ENCANTADO = totem("totem_encantado",
            new MobEffectInstance(MobEffects.ABSORPTION, 100, 1),
            new MobEffectInstance(MobEffects.LEVITATION, 60, 0),
            new MobEffectInstance(MobEffects.REGENERATION, 900, 1));

    private static <T extends ConjuradorEntity> EntityType<T> conjurador(String nome, EntityType.EntityFactory<T> fabrica) {
        ResourceKey<EntityType<?>> chave = ResourceKey.create(Registries.ENTITY_TYPE, id(nome));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, chave, EntityType.Builder.<T>of(fabrica, MobCategory.MONSTER)
                .sized(0.6F, 1.95F).passengerAttachments(2.0F).ridingOffset(-0.6F).clientTrackingRange(8).build(chave));
    }

    private static Item totem(String nome, MobEffectInstance... efeitos) {
        ResourceKey<Item> chave = ResourceKey.create(Registries.ITEM, id(nome));
        return Registry.register(BuiltInRegistries.ITEM, chave, new Item(new Item.Properties().setId(chave).stacksTo(1)
                .rarity(Rarity.UNCOMMON).component(DataComponents.DEATH_PROTECTION, new DeathProtection(List.of(
                        ClearAllStatusEffectsConsumeEffect.INSTANCE, new ApplyStatusEffectsConsumeEffect(List.of(efeitos)))))));
    }

    /** Blocos so visuais (usados em block_display pelo Iceologer). */
    private static void bloco(String nome) {
        ResourceKey<net.minecraft.world.level.block.Block> chave = ResourceKey.create(Registries.BLOCK, id(nome));
        Registry.register(BuiltInRegistries.BLOCK, chave, new net.minecraft.world.level.block.Block(
                net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(chave).noCollision().noOcclusion().noLootTable()));
    }

    private static final ResourceKey<EntityType<?>> URSO_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("polar_mount"));
    public static final EntityType<UrsoEntity> URSO = Registry.register(BuiltInRegistries.ENTITY_TYPE, URSO_KEY,
            EntityType.Builder.<UrsoEntity>of(UrsoEntity::new, MobCategory.CREATURE)
                    .sized(1.4F, 1.4F).immuneTo(net.minecraft.world.level.block.Blocks.POWDER_SNOW).clientTrackingRange(10).build(URSO_KEY));

    private static final ResourceKey<Item> VARA_KEY = ResourceKey.create(Registries.ITEM, id("cod_on_a_stick"));
    public static final Item VARA_BACALHAU = Registry.register(BuiltInRegistries.ITEM, VARA_KEY,
            new net.minecraft.world.item.FoodOnAStickItem<>(URSO, 3, new Item.Properties().setId(VARA_KEY).durability(100)));

    static void registrar() {
        FabricDefaultAttributeRegistry.register(URSO, UrsoEntity.atributos());
        ovo("polar_mount", URSO);
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(tab -> tab.accept(VARA_BACALHAU));
        bloco("gelo_nevado");
        bloco("pingente_base");
        bloco("pingente_ponta");
        Ilusoes.registrar();
        FabricDefaultAttributeRegistry.register(GEOMANTE, ConjuradorEntity.atributos());
        FabricDefaultAttributeRegistry.register(ENCANTADOR, ConjuradorEntity.atributos());
        ovo("geomancer", GEOMANTE);
        ovo("enchanter", ENCANTADOR);
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(tab -> {
            tab.accept(TOTEM_DESENTERRADO);
            tab.accept(TOTEM_ENCANTADO);
        });
        FabricDefaultAttributeRegistry.register(PINGUIM, PinguimEntity.atributos());
        ovo("penguin", PINGUIM);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.FROZEN_RIVER, Biomes.STONY_SHORE, Biomes.FROZEN_OCEAN,
                Biomes.DEEP_FROZEN_OCEAN), MobCategory.CREATURE, PINGUIM, 12, 2, 4);
        ovo("illusioner", EntityTypes.ILLUSIONER);
    }
}
