package io.github.miig1.flecheiro;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class Iceologer {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("iceologer", "iceologer");

    private static final ResourceKey<EntityType<?>> KEY = ResourceKey.create(Registries.ENTITY_TYPE, ID);
    public static final EntityType<IceologerEntity> TIPO = Registry.register(BuiltInRegistries.ENTITY_TYPE, KEY,
            EntityType.Builder.<IceologerEntity>of(IceologerEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).passengerAttachments(2.0F).ridingOffset(-0.6F).clientTrackingRange(8).build(KEY));

    private static final ResourceKey<Item> OVO_KEY = ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("iceologer", "iceologer_spawn_egg"));
    public static final Item OVO = Registry.register(BuiltInRegistries.ITEM, OVO_KEY,
            new SpawnEggItem(new Item.Properties().setId(OVO_KEY).spawns(TIPO)));

    static void registrar() {
        FabricDefaultAttributeRegistry.register(TIPO, IceologerEntity.atributos());
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(tab -> tab.accept(OVO));
    }
}
