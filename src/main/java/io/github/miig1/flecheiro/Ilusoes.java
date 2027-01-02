package io.github.miig1.flecheiro;

import io.github.miig1.flecheiro.mixin.ObjetivosAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** No lugar de ficar invisivel, o ilusionista se mistura com clones identicos; acertar um clone solta fumaca. */
public final class Ilusoes {
    private static final String CLONE = "vl_clone";
    private static final String DONO = "vl_dono_";

    public static void registrar() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((alvo, fonte, dano) -> {
            // as flechas dos clones sao de mentira
            Entity autor = fonte.getEntity();
            if (autor != null && autor.entityTags().contains(CLONE)) return false;
            if (alvo.entityTags().contains(CLONE) && alvo.level() instanceof ServerLevel nivel) {
                sumir(nivel, alvo);
                return false;
            }
            return true;
        });
    }

    private static void fumaca(ServerLevel nivel, Vec3 onde) {
        nivel.sendParticles(ParticleTypes.LARGE_SMOKE, onde.x, onde.y + 1, onde.z, 20, 0.25, 0.6, 0.25, 0.01);
    }

    private static void sumir(ServerLevel nivel, Entity clone) {
        fumaca(nivel, clone.position());
        nivel.playSound(null, clone.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.6F, 1.4F);
        clone.discard();
    }

    public static void tick(Illusioner mob) {
        if (!(mob.level() instanceof ServerLevel nivel) || !mob.isAlive()) return;
        if (mob.entityTags().contains(CLONE)) {
            // clones nao conjuram
            if (mob.tickCount % 20 == 1) {
                ((ObjetivosAccessor) mob).flecheiro$objetivos()
                        .removeAllGoals(g -> g.getClass().getName().contains("Spell"));
            }
            if (mob.tickCount > 600 || !donoVivo(nivel, mob)) sumir(nivel, mob);
        } else if (mob.hasEffect(MobEffects.INVISIBILITY)) {
            mob.removeEffect(MobEffects.INVISIBILITY);
            misturar(nivel, mob);
        }
    }

    private static boolean donoVivo(ServerLevel nivel, Illusioner clone) {
        for (String tag : clone.entityTags()) {
            if (tag.startsWith(DONO)) {
                Entity dono = nivel.getEntity(UUID.fromString(tag.substring(DONO.length())));
                return dono != null && dono.isAlive();
            }
        }
        return false;
    }

    private static void misturar(ServerLevel nivel, Illusioner mob) {
        String dono = DONO + mob.getStringUUID();
        AABB perto = mob.getBoundingBox().inflate(32);
        for (Illusioner velho : nivel.getEntitiesOfClass(Illusioner.class, perto, i -> i.entityTags().contains(dono))) {
            sumir(nivel, velho);
        }
        List<Vec3> lugares = new ArrayList<>();
        lugares.add(mob.position());
        double giro = mob.getRandom().nextDouble() * Math.PI * 2;
        for (int i = 0; i < 12 && lugares.size() < 5; i++) {
            double a = giro + i * Math.PI * 2 / 6 + (i >= 6 ? 0.5 : 0);
            double raio = i >= 6 ? 2.0 : 3.5;
            BlockPos p = BlockPos.containing(mob.getX() + Math.cos(a) * raio, mob.getY() + 1, mob.getZ() + Math.sin(a) * raio);
            for (int k = 0; k < 3 && nivel.getBlockState(p.below()).isAir(); k++) p = p.below();
            if (nivel.getBlockState(p).canBeReplaced() && nivel.getBlockState(p.above()).canBeReplaced()
                    && !nivel.getBlockState(p.below()).isAir()) {
                lugares.add(new Vec3(p.getX() + 0.5, p.getY(), p.getZ() + 0.5));
            }
        }
        Vec3 verdadeiro = lugares.remove(mob.getRandom().nextInt(lugares.size()));
        for (Vec3 onde : lugares) {
            Illusioner clone = EntityTypes.ILLUSIONER.create(nivel, EntitySpawnReason.MOB_SUMMONED);
            if (clone == null) continue;
            clone.snapTo(onde.x, onde.y, onde.z, mob.getYRot(), 0.0F);
            clone.finalizeSpawn(nivel, nivel.getCurrentDifficultyAt(BlockPos.containing(onde)), EntitySpawnReason.MOB_SUMMONED, null);
            clone.setItemInHand(InteractionHand.MAIN_HAND, mob.getMainHandItem().copy());
            clone.addTag(CLONE);
            clone.addTag(dono);
            clone.setTarget(mob.getTarget());
            nivel.addFreshEntity(clone);
            fumaca(nivel, onde);
        }
        mob.teleportTo(verdadeiro.x, verdadeiro.y, verdadeiro.z);
        fumaca(nivel, verdadeiro);
    }
}
