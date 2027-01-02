package io.github.miig1.flecheiro;

import io.github.miig1.flecheiro.mixin.ObjetivosAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ItemBasedSteering;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SpearUseGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Urso polar de montaria: dois lugares; Frostbite com lanca e Stray com arco; com sela, guiado por vara com bacalhau. */
public class UrsoEntity extends Animal implements ItemSteerable {
    private static final EntityDataAccessor<Integer> IMPULSO = SynchedEntityData.defineId(UrsoEntity.class, EntityDataSerializers.INT);
    private final ItemBasedSteering direcao;
    private Entity lanceiroPronto;

    public UrsoEntity(EntityType<? extends UrsoEntity> tipo, Level level) {
        super(tipo, level);
        direcao = new ItemBasedSteering(entityData, IMPULSO);
    }

    public static AttributeSupplier.Builder atributos() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.SCALE, 1.15);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IMPULSO, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
        if (IMPULSO.equals(chave) && level().isClientSide()) direcao.onSynced();
        super.onSyncedDataUpdated(chave);
    }

    @Override
    public void tick() {
        super.tick();
        // o Frostbite montado usa a lanca em investida (o jogo nao da esse ataque a ele)
        if (!level().isClientSide() && getFirstPassenger() instanceof Mob m && m != lanceiroPronto
                && m.getMainHandItem().is(Items.IRON_SPEAR)) {
            lanceiroPronto = m;
            ((ObjetivosAccessor) m).flecheiro$objetivos().addGoal(1, new SpearUseGoal<>((Monster) m, 1.0, 1.0, 10.0F, 2.0F));
        }
    }

    // ---- passageiros ----

    @Override
    protected boolean canAddPassenger(Entity novo) {
        return getPassengers().size() < 2;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity quem, EntityDimensions dim, float escala) {
        boolean atras = getPassengers().indexOf(quem) == 1;
        return new Vec3(0.0, 1.42 * escala, (atras ? -0.48 : 0.42) * escala).yRot(-getYRot() * ((float) Math.PI / 180.0F));
    }

    @Override
    public LivingEntity getControllingPassenger() {
        if (getFirstPassenger() instanceof Player p) {
            return isSaddled() && p.isHolding(Extras.VARA_BACALHAU) ? p : null;
        }
        return super.getControllingPassenger();
    }

    @Override
    public InteractionResult mobInteract(Player jogador, InteractionHand mao) {
        boolean soJogadores = getPassengers().stream().allMatch(e -> e instanceof Player);
        if (isSaddled() && soJogadores && getPassengers().size() < 2 && !jogador.isSecondaryUseActive()) {
            if (!level().isClientSide()) {
                setPersistenceRequired();
                setTarget(null);
                jogador.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(jogador, mao);
    }

    @Override
    protected void tickRidden(Player jogador, Vec3 entrada) {
        super.tickRidden(jogador, entrada);
        setRot(jogador.getYRot(), jogador.getXRot() * 0.5F);
        yRotO = yBodyRot = yHeadRot = getYRot();
        direcao.tickBoost();
    }

    @Override
    protected Vec3 getRiddenInput(Player jogador, Vec3 entrada) {
        return new Vec3(0.0, 0.0, 1.0);
    }

    @Override
    protected float getRiddenSpeed(Player jogador) {
        return (float) (getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.6 * direcao.boostFactor());
    }

    @Override
    public boolean boost() {
        return direcao.boost(getRandom());
    }

    // ---- sela ----

    @Override
    public boolean canUseSlot(EquipmentSlot vaga) {
        if (vaga != EquipmentSlot.SADDLE) return super.canUseSlot(vaga);
        return isAlive() && getPassengers().stream().allMatch(e -> e instanceof Player);
    }

    @Override
    protected boolean canDispenserEquipIntoSlot(EquipmentSlot vaga) {
        return vaga == EquipmentSlot.SADDLE || super.canDispenserEquipIntoSlot(vaga);
    }

    @Override
    public Holder<SoundEvent> getSaddleEquipSound() {
        return Saddleable.DEFAULT_EQUIP_SOUND;
    }

    // ---- nascimento ----

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance dif, EntitySpawnReason motivo, SpawnGroupData dados) {
        SpawnGroupData r = super.finalizeSpawn(level, dif, motivo, dados);
        // o ovo traz o joquei completo
        if (motivo == EntitySpawnReason.SPAWN_ITEM_USE || motivo == EntitySpawnReason.DISPENSER) {
            cavaleiro(level, dif, EntityTypes.FROSTBITE);
            cavaleiro(level, dif, EntityTypes.STRAY);
        }
        return r;
    }

    private void cavaleiro(ServerLevelAccessor level, DifficultyInstance dif, EntityType<? extends Mob> tipo) {
        Mob m = tipo.create(level.getLevel(), EntitySpawnReason.JOCKEY);
        if (m == null) return;
        m.snapTo(getX(), getY(), getZ(), getYRot(), 0.0F);
        m.finalizeSpawn(level, dif, EntitySpawnReason.JOCKEY, null);
        armar(m);
        m.startRiding(this, true, false);
        level.addFreshEntity(m);
    }

    private static void armar(Mob m) {
        m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(m.getType() == EntityTypes.FROSTBITE ? Items.IRON_SPEAR : Items.BOW));
    }

    /** Chance de um Frostbite ou Stray que nasce ao ar livre vir montado, ja com o companheiro. */
    public static void tentarJoquei(Mob quem, ServerLevelAccessor level, DifficultyInstance dif, EntitySpawnReason motivo) {
        boolean frostbite = quem.getType() == EntityTypes.FROSTBITE;
        if (!frostbite && quem.getType() != EntityTypes.STRAY) return;
        if (motivo != EntitySpawnReason.NATURAL || quem.isPassenger() || quem.isBaby()) return;
        if (quem.getRandom().nextFloat() >= 0.05F || !level.canSeeSky(BlockPos.containing(quem.position()))) return;
        UrsoEntity urso = Extras.URSO.create(level.getLevel(), EntitySpawnReason.JOCKEY);
        if (urso == null) return;
        urso.snapTo(quem.getX(), quem.getY(), quem.getZ(), quem.getYRot(), 0.0F);
        if (!level.noCollision(urso)) return;
        urso.finalizeSpawn(level, dif, EntitySpawnReason.JOCKEY, null);
        armar(quem);
        if (frostbite) {
            quem.startRiding(urso, true, false);
            urso.cavaleiro(level, dif, EntityTypes.STRAY);
        } else {
            // o Frostbite vai na frente, porque e ele quem conduz
            urso.cavaleiro(level, dif, EntityTypes.FROSTBITE);
            quem.startRiding(urso, true, false);
        }
        level.addFreshEntity(urso);
    }

    // ---- resto ----

    @Override
    public boolean canAttack(LivingEntity alvo) {
        return !hasPassenger(alvo) && super.canAttack(alvo);
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return !isSaddled();
    }

    @Override
    public boolean isFood(ItemStack item) {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob outro) {
        return null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.POLAR_BEAR_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return SoundEvents.POLAR_BEAR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.POLAR_BEAR_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState bloco) {
        playSound(SoundEvents.POLAR_BEAR_STEP, 0.15F, 1.0F);
    }
}
