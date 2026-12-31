package io.github.miig1.flecheiro;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.warden.WardenAi;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Efeitos {
    private record Barulho(ServerLevel nivel, BlockPos pos, long fim) { }

    private static final List<Barulho> BARULHOS = new ArrayList<>();

    static void pocao(FlechaEntity flecha, LivingEntity alvo, float escala) {
        PotionContents pocao = flecha.getPickupItemStackOrigin().get(DataComponents.POTION_CONTENTS);
        if (pocao == null || !(flecha.level() instanceof ServerLevel nivel)) return;
        for (MobEffectInstance e : pocao.getAllEffects()) {
            if (e.getEffect().value().isInstantaneous()) {
                e.getEffect().value().applyInstantaneousEffect(nivel, flecha, flecha.getOwner(), alvo, e.getAmplifier(), 0.5);
            } else {
                alvo.addEffect(new MobEffectInstance(e.getEffect(), Math.max(20, (int) (e.getDuration() * escala)), e.getAmplifier()));
            }
        }
    }

    static void barulho(ServerLevel nivel, BlockPos pos) {
        BARULHOS.add(new Barulho(nivel, pos, nivel.getGameTime() + 200));
        nivel.playSound(null, pos, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.BLOCKS, 3F, 1F);
        nivel.sendParticles(ParticleTypes.SONIC_BOOM, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
    }

    private static BlockPos maisPerto(ServerLevel nivel, Vec3 de) {
        BlockPos melhor = null;
        double d = 48 * 48;
        for (Barulho b : BARULHOS) {
            if (b.nivel() != nivel) continue;
            double atual = Vec3.atCenterOf(b.pos()).distanceToSqr(de);
            if (atual < d) {
                d = atual;
                melhor = b.pos();
            }
        }
        return melhor;
    }

    static void registrar() {
        ServerTickEvents.END_LEVEL_TICK.register(nivel -> {
            if (BARULHOS.isEmpty()) return;
            BARULHOS.removeIf(b -> b.nivel() == nivel && nivel.getGameTime() > b.fim());
            for (Barulho b : BARULHOS) {
                if (b.nivel() != nivel) continue;
                AABB area = new AABB(b.pos()).inflate(48);
                if (nivel.getGameTime() % 10 == 0) {
                    for (Warden w : nivel.getEntitiesOfClass(Warden.class, area)) {
                        BlockPos alvo = maisPerto(nivel, w.position());
                        if (alvo != null) WardenAi.setDisturbanceLocation(w, alvo);
                    }
                }
                for (Bat bat : nivel.getEntitiesOfClass(Bat.class, area)) {
                    BlockPos alvo = maisPerto(nivel, bat.position());
                    if (alvo == null) continue;
                    bat.setResting(false);
                    Vec3 ate = Vec3.atCenterOf(alvo).subtract(bat.position());
                    if (ate.lengthSqr() > 2) bat.setDeltaMovement(ate.normalize().scale(0.25));
                }
            }
        });
    }
}
