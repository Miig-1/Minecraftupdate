package io.github.miig1.flecheiro;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** Geomante: cerca o jogador com colunas de pedra, algumas explosivas. */
public class GeomanteEntity extends ConjuradorEntity {
    public static final int CONJURO = 30;

    public GeomanteEntity(EntityType<? extends GeomanteEntity> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    protected void feitico() {
        goalSelector.addGoal(3, new ColunasGoal());
    }

    private void coluna(ServerLevel nivel, double x, double y, double z, boolean explosiva) {
        BlockPos p = BlockPos.containing(x, y, z);
        for (int i = 0; i < 4 && nivel.getBlockState(p.below()).isAir(); i++) p = p.below();
        for (int i = 0; i < 3 && !nivel.getBlockState(p).canBeReplaced(); i++) p = p.above();
        ColunaEntity c = Extras.COLUNA.create(nivel, EntitySpawnReason.MOB_SUMMONED);
        if (c == null) return;
        c.snapTo(x, p.getY(), z, 0.0F, 0.0F);
        c.setExplosiva(explosiva);
        nivel.addFreshEntity(c);
    }

    private class ColunasGoal extends SpellcasterUseSpellGoal {
        @Override
        public boolean canUse() {
            LivingEntity alvo = getTarget();
            return super.canUse() && alvo != null && distanceToSqr(alvo) <= 16 * 16;
        }

        @Override
        protected void performSpellCasting() {
            LivingEntity alvo = getTarget();
            if (alvo == null) return;
            ServerLevel nivel = (ServerLevel) level();
            // uma sempre no caminho entre o alvo e o geomante; as outras espalhadas
            double caminho = Math.atan2(getZ() - alvo.getZ(), getX() - alvo.getX());
            // anel apertado em volta do alvo e um segundo anel barrando a fuga
            for (int anel = 0; anel < 2; anel++) {
                double raio = anel == 0 ? 2.0 : 3.9;
                for (int i = 0; i < 5; i++) {
                    double a = caminho + (i + anel * 0.5) * Math.PI * 2 / 5 + 0.3 * (random.nextDouble() * 2 - 1);
                    coluna(nivel, alvo.getX() + Math.cos(a) * raio, alvo.getY(), alvo.getZ() + Math.sin(a) * raio, i % 3 == anel);
                }
            }
        }

        @Override
        protected int getCastingTime() {
            return CONJURO;
        }

        /** 3 s de colunas + 2 s de espera, contados depois do aquecimento. */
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
