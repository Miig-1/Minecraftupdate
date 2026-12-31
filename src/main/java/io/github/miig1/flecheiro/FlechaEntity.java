package io.github.miig1.flecheiro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class FlechaEntity extends AbstractArrow {
    private static final EntityDataAccessor<String> VISUAL =
            SynchedEntityData.defineId(FlechaEntity.class, EntityDataSerializers.STRING);

    /** Dano base antes da ponta. */
    private double danoBase = 2.0;
    private boolean preparada;
    private boolean chamaDoArco;
    private boolean guiada;

    public FlechaEntity(EntityType<? extends FlechaEntity> tipo, Level level) {
        super(tipo, level);
    }

    public FlechaEntity(Level level, LivingEntity dono, ItemStack flecha, ItemStack arma) {
        super(Flecheiro.ENTIDADE, dono, level, flecha, arma);
        atualizar();
    }

    public FlechaEntity(Level level, double x, double y, double z, ItemStack flecha, ItemStack arma) {
        super(Flecheiro.ENTIDADE, x, y, z, level, flecha, arma);
        atualizar();
    }

    public Flecha dados() {
        return getPickupItemStackOrigin().getOrDefault(Flecheiro.FLECHA, Flecha.PADRAO);
    }

    public String visual() {
        return getEntityData().get(VISUAL);
    }

    private String extra() {
        return dados().extra();
    }

    private void atualizar() {
        getEntityData().set(VISUAL, dados().visual());
        aplicarDano();
    }

    private void aplicarDano() {
        super.setBaseDamage(danoBase * dados().dano() * (guiada ? 2.0 / 3.0 : 1.0));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VISUAL, Flecha.PADRAO.visual());
    }

    @Override
    protected void setPickupItemStack(ItemStack stack) {
        super.setPickupItemStack(stack);
        getEntityData().set(VISUAL, dados().visual());
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return Flecha.PADRAO.pilha(1);
    }

    @Override
    public void setBaseDamageFromMob(float forca) {
        danoBase = forca * 2.0F + random.triangle(level().getDifficulty().getId() * 0.11, 0.57425);
        aplicarDano();
    }

    @Override
    public void shoot(double x, double y, double z, float velocidade, float desvio) {
        super.shoot(x, y, z, velocidade * dados().velocidade(), desvio);
    }

    @Override
    protected double getDefaultGravity() {
        String e = extra();
        double g = super.getDefaultGravity();
        return e.equals("fire") || e.equals("ice") ? g * 4.0 / 3.0 : g;
    }

    @Override
    public void tick() {
        if (!preparada && !level().isClientSide()) {
            preparada = true;
            chamaDoArco = isOnFire();
            if (extra().equals("fire")) igniteForSeconds(100);
            if (extra().equals("ice")) setRemainingFireTicks(0);
        }
        if (extra().equals("pearl") && !guiada && !isInGround()) guiar();
        super.tick();
        if (!level().isClientSide() || isInGround()) return;
        PotionContents pocao = getPickupItemStackOrigin().get(DataComponents.POTION_CONTENTS);
        String v = visual();
        if (v.endsWith("/potion")) {
            int cor = pocao == null ? 0x385DC6 : pocao.getColor();
            level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0xFF000000 | cor),
                    getX(), getY(), getZ(), 0, 0, 0);
        }
    }

    /** Corrige a rota quando a flecha passaria a ate 2 blocos de um alvo. */
    private void guiar() {
        Vec3 vel = getDeltaMovement();
        if (vel.lengthSqr() < 0.25) return;
        Vec3 pos = position();
        Vec3 dir = vel.normalize();
        for (LivingEntity alvo : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(5.0))) {
            if (alvo == getOwner() || !alvo.isAlive() || !canHitEntity(alvo)) continue;
            AABB caixa = alvo.getBoundingBox();
            Vec3 centro = caixa.getCenter();
            double frente = centro.subtract(pos).dot(dir);
            if (frente < 0 || frente > 5) continue;
            if (caixa.inflate(0.3).clip(pos, pos.add(dir.scale(8))).isPresent()) return;
            double folga = centro.distanceTo(pos.add(dir.scale(frente)));
            if (folga > 2.0 + caixa.getXsize() / 2) continue;
            setDeltaMovement(centro.subtract(pos).normalize().scale(vel.length()));
            guiada = true;
            needsSync = true;
            aplicarDano();
            return;
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        Entity alvo = hit.getEntity();
        super.onHitEntity(hit);
        if (!(level() instanceof ServerLevel)) return;
        impacto(hit.getLocation());
    }

    @Override
    protected void doPostHurtEffects(LivingEntity alvo) {
        super.doPostHurtEffects(alvo);
        String e = extra();
        if (e.equals("fire")) {
            alvo.setRemainingFireTicks(alvo.getRemainingFireTicks() + 100);
        } else if (e.equals("ice") && !chamaDoArco) {
            alvo.setTicksFrozen(Math.max(alvo.getTicksFrozen(), alvo.getTicksRequiredToFreeze() + 200));
        } else if (e.equals("glow")) {
            alvo.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200));
        } else if (e.startsWith("dye_")) {
            alvo.setAttached(Flecheiro.TINTA, new Tinta(Tinta.cor(e.substring(4)), level().getGameTime()));
        } else if (e.equals("potion_normal")) {
            Efeitos.pocao(this, alvo, 1F / 16F);
        } else if (e.equals("potion_lingering")) {
            Efeitos.pocao(this, alvo, 1F / 8F);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (!(level() instanceof ServerLevel nivel)) return;
        if (extra().equals("tnt")) quebrar(nivel, hit);
        impacto(hit.getLocation());
    }

    /** Efeitos que acontecem em qualquer acerto. */
    private void impacto(Vec3 onde) {
        ServerLevel nivel = (ServerLevel) level();
        switch (extra()) {
            case "wind" -> {
                nivel.explode(this, null, AbstractWindCharge.EXPLOSION_DAMAGE_CALCULATOR, onde.x, onde.y, onde.z, 1.2F, false,
                        Level.ExplosionInteraction.TRIGGER, ParticleTypes.GUST_EMITTER_SMALL, ParticleTypes.GUST_EMITTER_LARGE,
                        WeightedList.of(), SoundEvents.WIND_CHARGE_BURST);
                discard();
            }
            case "sonic" -> {
                Efeitos.barulho(nivel, BlockPos.containing(onde));
                discard();
            }
            case "potion_splash" -> {
                for (LivingEntity e : nivel.getEntitiesOfClass(LivingEntity.class, new AABB(onde, onde).inflate(3.0))) {
                    Efeitos.pocao(this, e, 1F / 16F);
                }
                nivel.playSound(null, onde.x, onde.y, onde.z, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1F, 1F);
                discard();
            }
            default -> { }
        }
    }

    private void quebrar(ServerLevel nivel, BlockHitResult hit) {
        if (!nivel.getGameRules().get(Flecheiro.TNT_QUEBRA)) return;
        Entity dono = getOwner();
        if (dono instanceof Mob && !nivel.getGameRules().get(GameRules.MOB_GRIEFING)) return;
        Direction dir = hit.getDirection().getOpposite();
        BlockPos pos = hit.getBlockPos();
        int limite = 1 + getPierceLevel();
        for (int i = 0; i < limite; i++, pos = pos.relative(dir)) {
            BlockState estado = nivel.getBlockState(pos);
            if (estado.isAir()) continue;
            float dureza = estado.getDestroySpeed(nivel, pos);
            boolean minerio = BuiltInRegistriesHolder.ehMinerio(estado);
            boolean pode = dureza >= 0 && !estado.hasBlockEntity() && (dureza < 3.0F || (minerio && dureza <= 3.0F));
            if (!pode || !mayInteract(nivel, pos)) break;
            Block.dropResources(estado, nivel, pos, null, dono, new ItemStack(Items.DIAMOND_PICKAXE));
            nivel.destroyBlock(pos, false, dono, 512);
        }
        nivel.playSound(null, getX(), getY(), getZ(), SoundEvents.WIND_CHARGE_BURST, SoundSource.BLOCKS, 1F, 0.6F);
        discard();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putDouble("flecheiro_dano", danoBase);
        out.putBoolean("flecheiro_preparada", preparada);
        out.putBoolean("flecheiro_chama", chamaDoArco);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        danoBase = in.getDoubleOr("flecheiro_dano", 2.0);
        preparada = in.getBooleanOr("flecheiro_preparada", false);
        chamaDoArco = in.getBooleanOr("flecheiro_chama", false);
        atualizar();
    }
}
