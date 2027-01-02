package io.github.miig1.flecheiro;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

public class Flecheiro implements ModInitializer {
    public static Identifier id(String nome) {
        return Identifier.fromNamespaceAndPath("flecheiro", nome);
    }

    public static final DataComponentType<Flecha> FLECHA = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("flecha"),
            DataComponentType.<Flecha>builder().persistent(Flecha.CODEC).networkSynchronized(Flecha.STREAM).build());

    private static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("flecha"));
    public static final Item ITEM = Registry.register(BuiltInRegistries.ITEM, ITEM_KEY,
            new FlechaItem(new Item.Properties().setId(ITEM_KEY).dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE)));

    private static final ResourceKey<EntityType<?>> ENTIDADE_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("flecha"));
    public static final EntityType<FlechaEntity> ENTIDADE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ENTIDADE_KEY,
            EntityType.Builder.<FlechaEntity>of(FlechaEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).eyeHeight(0.13F).clientTrackingRange(4).updateInterval(20).build(ENTIDADE_KEY));

    public static final MenuType<FlecheiroMenu> MENU = Registry.register(BuiltInRegistries.MENU, id("flecheiro"),
            new MenuType<>(FlecheiroMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final AttachmentType<Tinta> TINTA = AttachmentRegistry.<Tinta>builder()
            .syncWith(Tinta.STREAM.cast(), AttachmentSyncPredicate.all()).buildAndRegister(id("tinta"));

    public static final AttachmentType<ItemStack> ALJAVA = AttachmentRegistry.<ItemStack>builder()
            .persistent(ItemStack.CODEC).buildAndRegister(id("aljava"));

    public static GameRule<Boolean> TNT_QUEBRA;

    @Override
    public void onInitialize() {
        TNT_QUEBRA = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.MISC).buildAndRegister(id("tnt_quebra_blocos"));

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!level.getBlockState(hit.getBlockPos()).is(Blocks.FLETCHING_TABLE)
                    || player.isSpectator() || player.isSecondaryUseActive()) return InteractionResult.PASS;
            if (!level.isClientSide()) {
                player.openMenu(new SimpleMenuProvider(
                        (n, inv, p) -> new FlecheiroMenu(n, inv, ContainerLevelAccess.create(level, hit.getBlockPos())),
                        Component.translatable("container.flecheiro")));
            }
            return InteractionResult.SUCCESS;
        });

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(tab -> {
            for (String p : new String[] {"stone", "copper", "iron", "gold", "diamond"}) tab.accept(new Flecha(p, "none").pilha(1));
            for (String e : new String[] {"pearl", "fire", "ice", "glow", "wind", "sonic", "tnt", "dye_red", "dye_blue"}) {
                tab.accept(new Flecha("iron", e).pilha(1));
            }
        });

        Efeitos.registrar();
        Mundo.registrar();
        Iceologer.registrar();
        Extras.registrar();
        Apicultor.registrar();
        Reliquias.registrar();
    }
}
