package io.github.miig1.flecheiro;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;

/** Illager de gelo: derruba um bloco de gelo sobre o jogador (funcoes iceologer:*). */
public class IceologerEntity extends SpellcasterIllager {
    public IceologerEntity(EntityType<? extends IceologerEntity> tipo, Level level) {
        super(tipo, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.5)
                .add(Attributes.FOLLOW_RANGE, 16.0)
                .add(Attributes.MAX_HEALTH, 36.0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SpellcasterCastingSpellGoal());
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 8.0F, 0.6, 1.0));
        goalSelector.addGoal(3, new EspinhosGoal());
        goalSelector.addGoal(4, new GeloGoal());
        goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
        goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true).setUnseenMemoryTicks(300));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false).setUnseenMemoryTicks(300));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, false));
    }

    private void comando(ServerLevel nivel, Vec3 onde, String texto) {
        var servidor = nivel.getServer();
        servidor.getCommands().performPrefixedCommand(servidor.createCommandSourceStack()
                .withLevel(nivel).withPosition(onde).withSuppressedOutput(), texto);
    }

    /** Um espinho de gelo no chao; "atraso" em ticks antes de comecar a subir. */
    private void espinho(ServerLevel nivel, double x, double y, double z, int atraso) {
        BlockPos p = BlockPos.containing(x, y, z);
        for (int i = 0; i < 4 && nivel.getBlockState(p.below()).isAir(); i++) p = p.below();
        for (int i = 0; i < 4 && !nivel.getBlockState(p).canBeReplaced(); i++) p = p.above();
        comando(nivel, new Vec3(x, p.getY(), z), "function iceologer:espinho {atraso:" + atraso + "}");
    }

    /** Como as presas do evoker: fila de espinhos ate o alvo, ou dois aneis quando ele chega perto. */
    private class EspinhosGoal extends SpellcasterUseSpellGoal {
        @Override
        public boolean canUse() {
            LivingEntity alvo = getTarget();
            return super.canUse() && alvo != null && distanceToSqr(alvo) <= 16 * 16;
        }

        @Override
        protected void performSpellCasting() {
            ServerLevel nivel = (ServerLevel) level();
            LivingEntity alvo = getTarget();
            if (alvo == null) return;
            double y = Math.max(alvo.getY(), getY());
            if (distanceToSqr(alvo) < 5 * 5) {
                for (int i = 0; i < 7; i++) {
                    double a = i * Math.PI * 2 / 7;
                    espinho(nivel, getX() + Math.cos(a) * 1.7, y, getZ() + Math.sin(a) * 1.7, 0);
                }
                for (int i = 0; i < 12; i++) {
                    double a = i * Math.PI * 2 / 12;
                    espinho(nivel, getX() + Math.cos(a) * 3.3, y, getZ() + Math.sin(a) * 3.3, 6);
                }
            } else {
                double a = Math.atan2(alvo.getZ() - getZ(), alvo.getX() - getX());
                for (int i = 0; i < 14; i++) {
                    espinho(nivel, getX() + Math.cos(a) * 1.25 * (i + 1), y, getZ() + Math.sin(a) * 1.25 * (i + 1), i);
                }
            }
        }

        @Override
        protected int getCastingTime() {
            return 20;
        }

        @Override
        protected int getCastingInterval() {
            return 55;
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

    private class GeloGoal extends SpellcasterUseSpellGoal {
        @Override
        public boolean canUse() {
            LivingEntity alvo = getTarget();
            return super.canUse() && alvo instanceof Player && distanceToSqr(alvo) <= 14 * 14
                    && level().getEntitiesOfClass(Display.BlockDisplay.class, getBoundingBox().inflate(48),
                            d -> d.entityTags().contains("ice.bloco")).isEmpty();
        }

        @Override
        protected void performSpellCasting() {
            ServerLevel nivel = (ServerLevel) level();
            var servidor = nivel.getServer();
            servidor.getCommands().performPrefixedCommand(servidor.createCommandSourceStack()
                    .withEntity(IceologerEntity.this).withLevel(nivel).withPosition(position()).withSuppressedOutput(),
                    "function iceologer:atacar");
        }

        @Override
        protected int getCastingTime() {
            return 40;
        }

        @Override
        protected int getCastingInterval() {
            return 70;
        }

        @Override
        protected SoundEvent getSpellPrepareSound() {
            return null;
        }

        @Override
        protected IllagerSpell getSpell() {
            return IllagerSpell.FANGS;
        }
    }

    @Override
    public void applyRaidBuffs(ServerLevel level, int onda, boolean extra) {
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.EVOKER_CELEBRATE;
    }

    @Override
    protected SoundEvent getCastingSoundEvent() {
        return SoundEvents.EVOKER_CAST_SPELL;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return SoundEvents.EVOKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }
}
