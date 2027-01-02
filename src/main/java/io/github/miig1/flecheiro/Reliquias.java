package io.github.miig1.flecheiro;

import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Itens unicos dos illagers: Livro de Bencaos, Pedra Magnetica e Gema do Inverno. */
public final class Reliquias {
    public static Item LIVRO, PEDRA, GEMA;

    private static Item item(String nome, Item.Properties props, Function<Item.Properties, Item> fabrica) {
        ResourceKey<Item> chave = ResourceKey.create(Registries.ITEM, Extras.id(nome));
        Item item = Registry.register(BuiltInRegistries.ITEM, chave, fabrica.apply(props.setId(chave).rarity(Rarity.UNCOMMON)));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(tab -> tab.accept(item));
        return item;
    }

    private static void gastar(Player jogador, InteractionHand mao, int recarga) {
        ItemStack pilha = jogador.getItemInHand(mao);
        jogador.getCooldowns().addCooldown(pilha, recarga);
        pilha.hurtAndBreak(1, jogador, mao == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
    }

    private static boolean aliado(LivingEntity e, Player dono) {
        if (e instanceof Player p) return p == dono || dono.getTeam() == null || dono.isAlliedTo(p);
        if (e.getType() == EntityTypes.IRON_GOLEM) return true;
        return e instanceof OwnableEntity d && d.getOwner() != null && e.getAttribute(Attributes.ATTACK_DAMAGE) != null;
    }

    static class LivroBencaos extends Item {
        LivroBencaos(Properties p) {
            super(p);
        }

        @Override
        public InteractionResult use(Level level, Player jogador, InteractionHand mao) {
            if (level instanceof ServerLevel nivel) {
                for (LivingEntity e : nivel.getEntitiesOfClass(LivingEntity.class, jogador.getBoundingBox().inflate(10),
                        e -> e.distanceTo(jogador) <= 10 && aliado(e, jogador))) {
                    e.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 1200, 1));
                    e.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 1200, 1));
                    nivel.sendParticles(ParticleTypes.ENCHANT, e.getX(), e.getY() + e.getBbHeight() + 0.4, e.getZ(), 30, 0.4, 0.3, 0.4, 0.5);
                }
                nivel.playSound(null, jogador.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
                gastar(jogador, mao, 400);
            }
            return InteractionResult.SUCCESS;
        }
    }

    static class GemaInverno extends Item {
        GemaInverno(Properties p) {
            super(p);
        }

        @Override
        public InteractionResult use(Level level, Player jogador, InteractionHand mao) {
            if (level instanceof ServerLevel nivel) {
                for (LivingEntity e : nivel.getEntitiesOfClass(LivingEntity.class, jogador.getBoundingBox().inflate(5),
                        e -> e != jogador && e.distanceTo(jogador) <= 5 && !e.isSpectator())) {
                    e.setTicksFrozen(e.getTicksRequiredToFreeze() + 200);
                    e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 6));
                    nivel.sendParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 25, 0.3, 0.5, 0.3, 0.02);
                }
                BlockPos centro = jogador.blockPosition();
                for (BlockPos p : BlockPos.betweenClosed(centro.offset(-5, -5, -5), centro.offset(5, 5, 5))) {
                    if (p.distSqr(centro) <= 25 && nivel.getBlockState(p).is(Blocks.WATER) && nivel.getFluidState(p).isSource()) {
                        nivel.setBlockAndUpdate(p, Blocks.FROSTED_ICE.defaultBlockState());
                    }
                }
                nivel.sendParticles(ParticleTypes.SNOWFLAKE, jogador.getX(), jogador.getY() + 0.2, jogador.getZ(), 200, 2.5, 0.2, 2.5, 0.05);
                nivel.playSound(null, centro, SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1.0F, 0.6F);
                gastar(jogador, mao, 80);
            }
            return InteractionResult.SUCCESS;
        }
    }

    /** Puxa os itens soltos num raio de 10 blocos para perto de quem segura a pedra. */
    private static void puxar(ServerLevel nivel, Entity alvo) {
        for (ItemEntity solto : nivel.getEntitiesOfClass(ItemEntity.class, alvo.getBoundingBox().inflate(10),
                i -> !i.hasPickUpDelay() && i.distanceTo(alvo) <= 10)) {
            Vec3 falta = alvo.position().add(0, alvo.getBbHeight() / 2, 0).subtract(solto.position());
            if (falta.lengthSqr() < 0.6) continue;
            solto.setDeltaMovement(falta.normalize().scale(0.35));
            solto.needsSync = true;
        }
    }

    static void registrar() {
        LIVRO = item("blessing_book", new Item.Properties().durability(5), LivroBencaos::new);
        GEMA = item("winter_gem", new Item.Properties().durability(256), GemaInverno::new);
        PEDRA = item("magnetic_stone", new Item.Properties().stacksTo(1), Item::new);
        ServerTickEvents.END_LEVEL_TICK.register(nivel -> {
            if (nivel.getGameTime() % 2 != 0) return;
            java.util.List<Entity> imas = new java.util.ArrayList<>();
            for (Entity e : nivel.getAllEntities()) {
                if (e instanceof LivingEntity v && (v.getMainHandItem().is(PEDRA) || v.getOffhandItem().is(PEDRA)) && !v.isSpectator()) imas.add(e);
                else if (e instanceof ItemFrame m && m.getItem().is(PEDRA)) imas.add(e);
            }
            imas.forEach(e -> puxar(nivel, e));
        });
    }
}
