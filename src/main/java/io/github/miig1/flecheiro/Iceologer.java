package io.github.miig1.flecheiro;

import java.util.List;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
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

    public static final Holder<MobEffect> RESISTENCIA_FRIO = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
            Identifier.fromNamespaceAndPath("iceologer", "resistencia_frio"),
            new MobEffect(MobEffectCategory.BENEFICIAL, 0x8FD8FF) {
            });

    private static final ResourceKey<Item> TOTEM_KEY = ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("iceologer", "totem_congelado"));
    /** Salva da morte como o totem normal, mas com absorcao, resistencia ao frio e queda lenta. */
    public static final Item TOTEM = Registry.register(BuiltInRegistries.ITEM, TOTEM_KEY,
            new Item(new Item.Properties().setId(TOTEM_KEY).stacksTo(1).rarity(Rarity.UNCOMMON)
                    .component(DataComponents.DEATH_PROTECTION, new DeathProtection(List.of(
                            ClearAllStatusEffectsConsumeEffect.INSTANCE,
                            new ApplyStatusEffectsConsumeEffect(List.of(
                                    new MobEffectInstance(MobEffects.ABSORPTION, 100, 1),
                                    new MobEffectInstance(RESISTENCIA_FRIO, 800, 0),
                                    new MobEffectInstance(MobEffects.SLOW_FALLING, 800, 0))))))));

    static void registrar() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((alvo, fonte, dano) ->
                !(fonte.is(DamageTypeTags.IS_FREEZING) && alvo.hasEffect(RESISTENCIA_FRIO)));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(tab -> tab.accept(TOTEM));
        FabricDefaultAttributeRegistry.register(TIPO, IceologerEntity.atributos());
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(tab -> tab.accept(OVO));
    }
}
