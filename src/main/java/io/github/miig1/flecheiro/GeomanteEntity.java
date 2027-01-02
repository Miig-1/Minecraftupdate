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
    public static final int CONJURO = 40;

    public GeomanteEntity(EntityType<? extends GeomanteEntity> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    protected void feitico() {
        goalSelector.addGoal(3, new ColunasGoal());
    }

    private void coluna(ServerLevel nivel, double x, double y, double z) {
        BlockPos p = BlockPos.containing(x, y, z);
        for (int i = 0; i < 4 && nivel.getBlockState(p.below()).isAir(); i++) p = p.below();
        for (int i = 0; i < 3 && !nivel.getBlockState(p).canBeReplaced(); i++) p = p.above();
        ColunaEntity c = Extras.COLUNA.create(nivel, EntitySpawnReason.MOB_SUMMONED);
        if (c == null) return;
        c.snapTo(x, p.getY(), z, 0.0F, 0.0F);
        c.setExplosiva(random.nextInt(4) == 0);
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
            for (int i = 0; i < 4; i++) {
                double a = caminho + i * Math.PI / 2 + (i == 0 ? 0.25 : 0.65) * (random.nextDouble() * 2 - 1);
                coluna(nivel, alvo.getX() + Math.cos(a) * 2.0, alvo.getY(), alvo.getZ() + Math.sin(a) * 2.0);
            }
        }

        @Override
        protected int getCastingTime() {
            return CONJURO;
        }

        /** 3 s de colunas + 3 s de espera, contados depois do aquecimento. */
        @Override
        protected int getCastingInterval() {
            return 140;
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
