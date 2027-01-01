package io.github.miig1.flecheiro;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** Enchanter: conjura pelo livro um golpe de fogo, gelo ou eletricidade (a cor das particulas avisa qual). */
public class EncantadorEntity extends ConjuradorEntity {
    public static final int CONJURO = 60;
    private static final int DISPARO = 42;
    private static final int[] CORES = {0xFF8C00, 0x8CD7FF, 0xFFEB28};
    private int golpe;

    public EncantadorEntity(EntityType<? extends EncantadorEntity> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    protected void feitico() {
        goalSelector.addGoal(3, new GolpeGoal());
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel nivel) || ticksConjurando < 8 || ticksConjurando > DISPARO + 10) return;
        var po = new DustParticleOptions(CORES[golpe], 1.2F);
        for (int i = 0; i < 3; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double subida = ticksConjurando > DISPARO ? (ticksConjurando - DISPARO) * 0.2 : 0;
            nivel.sendParticles(po, getX() + Math.cos(a) * 0.8, getY() + random.nextDouble() * 2 + subida,
                    getZ() + Math.sin(a) * 0.8, 1, 0, 0, 0, 0);
        }
    }

    private class GolpeGoal extends SpellcasterUseSpellGoal {
        @Override
        public boolean canUse() {
            LivingEntity alvo = getTarget();
            return super.canUse() && alvo != null && distanceToSqr(alvo) <= 16 * 16;
        }

        @Override
        public void start() {
            super.start();
            golpe = random.nextInt(3);
        }

        @Override
        protected void performSpellCasting() {
            LivingEntity alvo = getTarget();
            // quem se esconde atras de blocos antes do disparo escapa
            if (alvo == null || !hasLineOfSight(alvo) || distanceToSqr(alvo) > 20 * 20) return;
            ServerLevel nivel = (ServerLevel) level();
            var magia = damageSources().indirectMagic(EncantadorEntity.this, EncantadorEntity.this);
            nivel.sendParticles(new DustParticleOptions(CORES[golpe], 1.5F), alvo.getX(), alvo.getY() + 1, alvo.getZ(),
                    50, 0.4, 0.7, 0.4, 0);
            if (golpe == 0) {
                alvo.hurtServer(nivel, magia, 5.0F);
                alvo.igniteForSeconds(5.0F);
            } else if (golpe == 1) {
                alvo.hurtServer(nivel, magia, 5.0F);
                alvo.setTicksFrozen(alvo.getTicksRequiredToFreeze() + 100);
                alvo.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1), EncantadorEntity.this);
            } else {
                LightningBolt raio = EntityTypes.LIGHTNING_BOLT.create(nivel, EntitySpawnReason.TRIGGERED);
                if (raio != null) {
                    raio.snapTo(alvo.getX(), alvo.getY(), alvo.getZ(), 0.0F, 0.0F);
                    raio.setVisualOnly(true);
                    nivel.addFreshEntity(raio);
                }
                alvo.hurtServer(nivel, magia, 8.0F);
            }
        }

        @Override
        protected int getCastWarmupTime() {
            return DISPARO;
        }

        @Override
        protected int getCastingTime() {
            return CONJURO;
        }

        @Override
        protected int getCastingInterval() {
            return 100;
        }

        @Override
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.EVOKER_PREPARE_ATTACK;
        }

        @Override
        protected IllagerSpell getSpell() {
            return IllagerSpell.FANGS;
        }
    }
}
