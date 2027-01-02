package io.github.miig1.flecheiro;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/** Pinguim: desliza no gelo, procria com pedras, e domado com peixe e empurra o barco do dono. */
public class PinguimEntity extends TamableAnimal {
    private static final EntityDataAccessor<Boolean> DESLIZANDO = SynchedEntityData.defineId(PinguimEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> EMPURRANDO = SynchedEntityData.defineId(PinguimEntity.class, EntityDataSerializers.BOOLEAN);
    private static final Set<String> PEDRAS = Set.of("stone", "cobblestone", "granite", "diorite", "andesite", "deepslate",
            "calcite", "tuff", "cinnabar", "blackstone");

    public PinguimEntity(EntityType<? extends PinguimEntity> tipo, Level level) {
        super(tipo, level);
        setPathfindingMalus(PathType.WATER, 0.0F);
        moveControl = new SmoothSwimmingMoveControl<>(this, 85, 10, 1.0F, 1.0F, true);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void travelInWater(Vec3 entrada, double gravidade, boolean caindo, double yAntigo) {
        moveRelative(0.12F, entrada);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.9));
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    public static AttributeSupplier.Builder atributos() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.18);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DESLIZANDO, false);
        builder.define(EMPURRANDO, false);
    }

    public boolean deslizando() {
        return entityData.get(DESLIZANDO);
    }

    public boolean empurrando() {
        return entityData.get(EMPURRANDO);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new EmpurrarBarco());
        goalSelector.addGoal(2, new PanicGoal(this, 1.6));
        goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        goalSelector.addGoal(4, new TemptGoal(this, 1.1, s -> isFood(s) || peixe(s), false));
        goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
        goalSelector.addGoal(6, new RandomSwimmingGoal(this, 1.0, 20) {
            @Override
            public boolean canUse() {
                return isInWater() && super.canUse();
            }
        });
        goalSelector.addGoal(6, new RandomStrollGoal(this, 1.0, 60) {
            @Override
            public boolean canUse() {
                return !isInWater() && super.canUse();
            }
        });
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    private static boolean peixe(ItemStack s) {
        return s.is(Items.COD) || s.is(Items.SALMON);
    }

    @Override
    public boolean isFood(ItemStack s) {
        return PEDRAS.contains(BuiltInRegistries.ITEM.getKey(s.getItem()).getPath());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack item = player.getItemInHand(hand);
        if (peixe(item) && !isTame()) {
            if (!level().isClientSide()) {
                usePlayerItem(player, hand, item);
                if (random.nextInt(3) == 0) {
                    tame(player);
                    level().broadcastEntityEvent(this, (byte) 7);
                } else {
                    level().broadcastEntityEvent(this, (byte) 6);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob outro) {
        return Extras.PINGUIM.create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            // o barco e movido pelo jogo de quem pilota, entao o empurrao tambem e dado la
            if (empurrando()) {
                for (AbstractBoat barco : level().getEntitiesOfClass(AbstractBoat.class, getBoundingBox().inflate(1.8))) {
                    LivingEntity piloto = barco.getControllingPassenger();
                    if (piloto instanceof Player p && p.isLocalPlayer()) {
                        Vec3 frente = Vec3.directionFromRotation(0.0F, barco.getYRot());
                        Vec3 v = barco.getDeltaMovement();
                        if (v.horizontalDistance() < 0.6) barco.setDeltaMovement(v.add(frente.scale(0.025)));
                    }
                }
            }
            return;
        }
        boolean gelo = onGround() && level().getBlockState(getBlockPosBelowThatAffectsMyMovement()).is(BlockTags.ICE);
        Vec3 v = getDeltaMovement();
        double rapidez = v.horizontalDistance();
        boolean desliza = gelo && (!getNavigation().isDone() || (deslizando() && rapidez > 0.04));
        entityData.set(DESLIZANDO, desliza);
        if ((desliza || isInWater()) && !empurrando() && v.horizontalDistance() > 0.02) {
            float rumo = (float) Math.toDegrees(Math.atan2(v.z, v.x)) - 90.0F;
            setYRot(rumo);
            yBodyRot = rumo;
            yHeadRot = rumo;
        }
        if (desliza && !getNavigation().isDone() && rapidez > 0.01 && rapidez < 0.3) {
            setDeltaMovement(v.x * 1.25, v.y, v.z * 1.25);
        }
    }

    /** Quando o dono esta num barco, vai para tras dele e empurra. */
    private class EmpurrarBarco extends Goal {
        EmpurrarBarco() {
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        private AbstractBoat barco() {
            LivingEntity dono = getOwner();
            return isTame() && !isBaby() && dono != null && dono.getVehicle() instanceof AbstractBoat b
                    && distanceToSqr(b) < 24 * 24 ? b : null;
        }

        @Override
        public boolean canUse() {
            return barco() != null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            AbstractBoat b = barco();
            if (b == null) return;
            Vec3 atras = b.position().subtract(Vec3.directionFromRotation(0.0F, b.getYRot()).scale(1.05))
                    .add(0.0, b.isInWater() ? -0.3 : 0.0, 0.0);
            Vec3 falta = atras.subtract(position());
            boolean molhado = b.isInWater() || isInWater();
            getLookControl().setLookAt(b, 30.0F, 30.0F);
            boolean colado = molhado && falta.horizontalDistanceSqr() < 2.5 * 2.5;
            if (colado) {
                // gruda na popa; a posicao exata na tela e acertada no desenho, junto com o barco
                getNavigation().stop();
                setPos(atras.x, atras.y, atras.z);
                setDeltaMovement(Vec3.ZERO);
                setYRot(b.getYRot());
                yBodyRot = b.getYRot();
            } else if (molhado && falta.horizontalDistanceSqr() < 7 * 7) {
                getNavigation().stop();
                setDeltaMovement(falta.normalize().scale(0.6));
            } else {
                getNavigation().moveTo(atras.x, atras.y, atras.z, 1.8);
            }
            entityData.set(EMPURRANDO, colado);
        }

        @Override
        public void stop() {
            entityData.set(EMPURRANDO, false);
        }
    }
}
