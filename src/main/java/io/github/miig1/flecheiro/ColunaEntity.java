package io.github.miig1.flecheiro;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Coluna de pedra do Geomante: solida, some em 3 s; a explosiva pisca 2 s e explode sem quebrar blocos. */
public class ColunaEntity extends Entity {
    public static final int DURACAO = 60;
    public static final int PAVIO = 40;
    private static final EntityDataAccessor<Boolean> EXPLOSIVA = SynchedEntityData.defineId(ColunaEntity.class, EntityDataSerializers.BOOLEAN);

    public ColunaEntity(EntityType<? extends ColunaEntity> tipo, Level level) {
        super(tipo, level);
    }

    public boolean explosiva() {
        return entityData.get(EXPLOSIVA);
    }

    public void setExplosiva(boolean sim) {
        entityData.set(EXPLOSIVA, sim);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(EXPLOSIVA, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel nivel)) return;
        if (explosiva() && tickCount >= PAVIO) {
            discard();
            nivel.explode(this, getX(), getY() + 1, getZ(), 2.0F, Level.ExplosionInteraction.NONE);
        } else if (tickCount >= DURACAO) {
            discard();
        }
    }

    @Override
    public boolean canBeCollidedWith(Entity outro) {
        return isAlive();
    }

    @Override
    public boolean isPickable() {
        return isAlive();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saida) {
    }
}
