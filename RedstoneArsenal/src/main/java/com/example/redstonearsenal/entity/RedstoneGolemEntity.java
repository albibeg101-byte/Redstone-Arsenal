package com.example.redstonearsenal.entity;

import com.example.redstonearsenal.registry.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.Path;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * A capacitor-powered sentinel. Its identity is based on energy management,
 * a rechargeable barrier, an area pulse and a player-controlled guard/patrol mode.
 */
public class RedstoneGolemEntity extends IronGolemEntity {
    private static final int MAX_ENERGY = 1200;
    private static final int ATTACK_COST = 18;
    private static final int CORE_CHARGE = 420;
    private static final int PULSE_COST = 180;
    private static final int OVERLOAD_PULSE_COST = 260;
    private static final int PULSE_COOLDOWN_TICKS = 180;

    private static final int LOW_ENERGY_THRESHOLD = 220;
    private static final int RECHARGE_SEARCH_RADIUS = 24;
    private static final int RECHARGE_VERTICAL_RADIUS = 8;
    private static final int RECHARGE_SEARCH_INTERVAL = 40;

    private static final DataParameter<Integer> ENERGY =
            EntityDataManager.defineId(RedstoneGolemEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> GUARD_MODE =
            EntityDataManager.defineId(RedstoneGolemEntity.class, DataSerializers.BOOLEAN);

    private int pulseCooldown;
    private BlockPos guardPosition;
    private boolean guardPositionInitialized;
    private boolean seekingRecharge;
    private boolean rechargingOnBlock;
    private BlockPos rechargeTarget;

    public RedstoneGolemEntity(EntityType<? extends RedstoneGolemEntity> type, World world) {
        super(type, world);
        setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ENERGY, MAX_ENERGY);
        entityData.define(GUARD_MODE, true);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return IronGolemEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 110.0D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.90D);
    }

    @Override
    public void tick() {
        super.tick();

        if (level.isClientSide) {
            showCoreParticles();
            return;
        }

        if (!guardPositionInitialized) {
            guardPosition = blockPosition();
            guardPositionInitialized = true;
        }

        if (pulseCooldown > 0) {
            pulseCooldown--;
        }

        updateCapacitor();
        updateRechargeSeeking();
        updateGuardAnchor();
        tryCapacitorPulse();
    }

    /**
     * A redstone block is a fast charger; a powered circuit is a slower charger.
     * Away from a circuit the capacitor leaks only one unit every five seconds.
     */
    private void updateCapacitor() {
        if (tickCount % 20 != 0) {
            return;
        }

        BlockPos underfoot = blockPosition().below();
        if (level.getBlockState(underfoot).getBlock() == Blocks.REDSTONE_BLOCK) {
            setEnergy(getEnergy() + 45);
            if (tickCount % 100 == 0) {
                level.playSound(null, blockPosition(), SoundEvents.BEACON_AMBIENT,
                        SoundCategory.BLOCKS, 0.25F, 1.65F);
            }
            return;
        }

        int signal = level.getBestNeighborSignal(blockPosition());
        if (signal > 0) {
            setEnergy(getEnergy() + Math.max(2, signal * 2));
        } else if (tickCount % 100 == 0 && getEnergy() > 0) {
            setEnergy(getEnergy() - 1);
        }
    }


    /**
     * At 220 energy or less, the golem temporarily overrides normal post/patrol
     * movement and looks for a reachable redstone block. It stays there until
     * the capacitor is full, then resumes its regular movement behavior.
     */
    private void updateRechargeSeeking() {
        // Once low-energy mode starts, charging takes priority over combat and patrol.
        if (!seekingRecharge && getEnergy() <= LOW_ENERGY_THRESHOLD) {
            seekingRecharge = true;
        }

        // Do not leave the charging state until the capacitor is completely full.
        if (seekingRecharge) {
            if (getTarget() != null) {
                setTarget(null);
            }

            if (getEnergy() >= MAX_ENERGY) {
                seekingRecharge = false;
                rechargingOnBlock = false;
                rechargeTarget = null;
                getNavigation().stop();
                return;
            }

            // Confirm that the redstone block is directly beneath the golem.
            // Stop navigation every server tick so it remains planted on the block while charging.
            if (isStandingOnRedstoneBlock()) {
                rechargingOnBlock = true;
                rechargeTarget = blockPosition().below();
                getNavigation().stop();
                setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
                return;
            }

            rechargingOnBlock = false;
            if (tickCount % RECHARGE_SEARCH_INTERVAL != 0) {
                return;
            }

            if (rechargeTarget == null || !isValidCharger(rechargeTarget)) {
                rechargeTarget = findNearestReachableCharger();
            }

            if (rechargeTarget != null) {
                BlockPos standingPosition = rechargeTarget.above();
                getNavigation().moveTo(
                        standingPosition.getX() + 0.5D,
                        standingPosition.getY(),
                        standingPosition.getZ() + 0.5D,
                        1.15D
                );
            }
            // Do not allow the guard anchor or ordinary target AI to override charging movement.
            return;
        }

        rechargingOnBlock = false;
        rechargeTarget = null;
    }

    private boolean isStandingOnRedstoneBlock() {
        return level.getBlockState(blockPosition().below()).getBlock() == Blocks.REDSTONE_BLOCK;
    }

    private boolean isValidCharger(BlockPos charger) {
        if (level.getBlockState(charger).getBlock() != Blocks.REDSTONE_BLOCK) {
            return false;
        }
        // The golem is 2.7 blocks tall, so reserve three clear blocks above the charger.
        for (int height = 1; height <= 3; height++) {
            if (!level.getBlockState(charger.above(height)).isAir()) {
                return false;
            }
        }
        return true;
    }

    private BlockPos findNearestReachableCharger() {
        BlockPos origin = blockPosition();
        List<BlockPos> candidates = new ArrayList<>();

        for (int x = -RECHARGE_SEARCH_RADIUS; x <= RECHARGE_SEARCH_RADIUS; x++) {
            for (int y = -RECHARGE_VERTICAL_RADIUS; y <= RECHARGE_VERTICAL_RADIUS; y++) {
                for (int z = -RECHARGE_SEARCH_RADIUS; z <= RECHARGE_SEARCH_RADIUS; z++) {
                    BlockPos candidate = origin.offset(x, y, z);
                    if (isValidCharger(candidate)) {
                        candidates.add(candidate);
                    }
                }
            }
        }

        candidates.sort(Comparator.comparingDouble(pos -> {
            double dx = pos.getX() + 0.5D - getX();
            double dy = pos.getY() + 1.0D - getY();
            double dz = pos.getZ() + 0.5D - getZ();
            return dx * dx + dy * dy + dz * dz;
        }));

        for (BlockPos candidate : candidates) {
            Path path = getNavigation().createPath(candidate.above(), 0);
            if (path != null && path.canReach()) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Guard mode remembers a post and returns to it when the golem wanders too far.
     * Sneak + empty hand switches to patrol mode.
     */
    private void updateGuardAnchor() {
        if ((seekingRecharge && rechargeTarget != null) || rechargingOnBlock || !isGuardMode()
                || guardPosition == null || getTarget() != null || tickCount % 30 != 0) {
            return;
        }

        double distance = distanceToSqr(
                guardPosition.getX() + 0.5D,
                guardPosition.getY(),
                guardPosition.getZ() + 0.5D
        );

        if (distance > 100.0D) {
            getNavigation().moveTo(
                    guardPosition.getX() + 0.5D,
                    guardPosition.getY(),
                    guardPosition.getZ() + 0.5D,
                    1.05D
            );
        }
    }

    /**
     * The capacitor emits a non-damaging repulsion pulse when hostile mobs close in.
     * At high charge it becomes an Overload pulse with a wider radius and longer slow.
     */
    private void tryCapacitorPulse() {
        if (pulseCooldown > 0 || getEnergy() < PULSE_COST) {
            return;
        }

        Entity currentTarget = getTarget();
        if (!(currentTarget instanceof MonsterEntity) || distanceToSqr(currentTarget) > 30.25D) {
            return;
        }

        boolean overload = getEnergy() >= 850;
        int cost = overload ? OVERLOAD_PULSE_COST : PULSE_COST;
        if (getEnergy() < cost) {
            return;
        }

        double radius = overload ? 7.0D : 5.25D;
        float pushStrength = overload ? 2.15F : 1.35F;
        int slowTicks = overload ? 100 : 55;

        AxisAlignedBB area = getBoundingBox().inflate(radius);
        List<MonsterEntity> nearbyHostiles = level.getEntitiesOfClass(
                MonsterEntity.class,
                area,
                mob -> mob.isAlive()
        );

        if (nearbyHostiles.isEmpty()) {
            return;
        }

        setEnergy(getEnergy() - cost);
        pulseCooldown = PULSE_COOLDOWN_TICKS;

        for (MonsterEntity mob : nearbyHostiles) {
            double dx = mob.getX() - getX();
            double dz = mob.getZ() - getZ();
            if (Math.abs(dx) + Math.abs(dz) < 0.001D) {
                dx = 0.01D;
            }
            mob.knockback(pushStrength, dx, dz);
            mob.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, slowTicks, overload ? 1 : 0));
        }

        level.broadcastEntityEvent(this, (byte) 61);
        level.playSound(null, blockPosition(), SoundEvents.BEACON_POWER_SELECT,
                SoundCategory.HOSTILE, 0.9F, overload ? 0.65F : 1.1F);
    }

    /**
     * Capacitor barrier converts stored energy into damage reduction.
     * It never fully negates a hit, so it cannot make the golem invulnerable.
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level.isClientSide && amount > 0.0F && getEnergy() > 0) {
            float absorbed = Math.min(amount * 0.40F, getEnergy() / 8.0F);
            if (absorbed > 0.0F) {
                int energyCost = Math.max(1, (int) Math.ceil(absorbed * 8.0F));
                setEnergy(getEnergy() - energyCost);
                amount = Math.max(0.1F, amount - absorbed);
                level.broadcastEntityEvent(this, (byte) 60);
                level.playSound(null, blockPosition(), SoundEvents.SHIELD_BLOCK,
                        SoundCategory.HOSTILE, 0.55F, 1.35F);
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        // The sentinel does not stop to fight while its low-energy recharge routine is active.
        if (seekingRecharge || getEnergy() < ATTACK_COST) {
            return false;
        }

        boolean hit = super.doHurtTarget(target);
        if (hit) {
            setEnergy(getEnergy() - ATTACK_COST);
        }
        return hit;
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack held = player.getItemInHand(hand);

        if (held.getItem() == Items.IRON_INGOT || held.getItem() == Items.IRON_BLOCK) {
            if (!level.isClientSide) {
                player.displayClientMessage(new StringTextComponent(
                        "Железо не подходит для ремонта редстоунового голема. Используй редстоуновое ядро."), true);
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }

        if (held.getItem() == ModItems.REDSTONE_CORE.get()) {
            if (!level.isClientSide) {
                int before = getEnergy();
                setEnergy(getEnergy() + CORE_CHARGE);
                heal(8.0F);

                if (!player.abilities.instabuild) {
                    held.shrink(1);
                }

                player.displayClientMessage(new StringTextComponent(
                        "Конденсатор: " + getEnergy() + "/" + MAX_ENERGY
                                + " | Барьер: " + (getEnergy() > 0 ? "готов" : "разряжен")), true);

                if (getEnergy() > before) {
                    level.playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_REPAIR,
                            SoundCategory.NEUTRAL, 0.9F, 1.2F);
                }
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }

        if (held.isEmpty()) {
            if (!level.isClientSide) {
                if (player.isCrouching()) {
                    boolean nextMode = !isGuardMode();
                    entityData.set(GUARD_MODE, nextMode);
                    if (nextMode) {
                        guardPosition = blockPosition();
                        guardPositionInitialized = true;
                        getNavigation().stop();
                    }

                    player.displayClientMessage(new StringTextComponent(
                            nextMode
                                    ? "Режим голема: ОХРАНА — пост установлен"
                                    : "Режим голема: ПАТРУЛЬ — свободное перемещение"), true);
                    level.playSound(null, blockPosition(), SoundEvents.COMPARATOR_CLICK,
                            SoundCategory.NEUTRAL, 0.7F, nextMode ? 0.8F : 1.2F);
                } else {
                    guardPosition = blockPosition();
                    guardPositionInitialized = true;
                    entityData.set(GUARD_MODE, true);
                    getNavigation().stop();
                    player.displayClientMessage(new StringTextComponent(
                            "Точка охраны установлена. Sneak + ПКМ переключает режим патруля."), true);
                }
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    private void showCoreParticles() {
        if (getEnergy() <= 0 || tickCount % 8 != 0) {
            return;
        }

        Vector3d pos = position();
        double radius = getEnergy() >= 850 ? 0.75D : 0.48D;
        for (int i = 0; i < 3; i++) {
            double angle = (tickCount * 0.13D) + (Math.PI * 2.0D * i / 3.0D);
            level.addParticle(ParticleTypes.END_ROD,
                    pos.x + Math.cos(angle) * radius,
                    pos.y + 1.25D + (i % 2) * 0.25D,
                    pos.z + Math.sin(angle) * radius,
                    0.0D, 0.015D, 0.0D);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 60) {
            for (int i = 0; i < 10; i++) {
                double ox = (random.nextDouble() - 0.5D) * 1.2D;
                double oy = random.nextDouble() * 2.2D;
                double oz = (random.nextDouble() - 0.5D) * 1.2D;
                level.addParticle(ParticleTypes.CRIT, getX() + ox, getY() + oy, getZ() + oz,
                        0.0D, 0.04D, 0.0D);
            }
            return;
        }

        if (id == 61) {
            for (int i = 0; i < 32; i++) {
                double angle = (Math.PI * 2.0D * i) / 32.0D;
                level.addParticle(ParticleTypes.END_ROD,
                        getX() + Math.cos(angle) * 2.0D,
                        getY() + 0.25D,
                        getZ() + Math.sin(angle) * 2.0D,
                        Math.cos(angle) * 0.08D,
                        0.025D,
                        Math.sin(angle) * 0.08D);
            }
            return;
        }

        super.handleEntityEvent(id);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RedstoneEnergy", getEnergy());
        tag.putInt("PulseCooldown", pulseCooldown);
        tag.putBoolean("GuardMode", isGuardMode());
        tag.putBoolean("HasGuardPosition", guardPositionInitialized);
        tag.putBoolean("SeekingRecharge", seekingRecharge);

        if (guardPosition != null) {
            tag.putInt("GuardX", guardPosition.getX());
            tag.putInt("GuardY", guardPosition.getY());
            tag.putInt("GuardZ", guardPosition.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        setEnergy(tag.contains("RedstoneEnergy") ? tag.getInt("RedstoneEnergy") : MAX_ENERGY);
        pulseCooldown = Math.max(0, tag.getInt("PulseCooldown"));
        entityData.set(GUARD_MODE, !tag.contains("GuardMode") || tag.getBoolean("GuardMode"));
        guardPositionInitialized = tag.getBoolean("HasGuardPosition");
        seekingRecharge = tag.getBoolean("SeekingRecharge") || getEnergy() <= LOW_ENERGY_THRESHOLD;
        rechargeTarget = null;
        rechargingOnBlock = false;

        if (guardPositionInitialized && tag.contains("GuardX") && tag.contains("GuardY") && tag.contains("GuardZ")) {
            guardPosition = new BlockPos(tag.getInt("GuardX"), tag.getInt("GuardY"), tag.getInt("GuardZ"));
        } else {
            guardPosition = blockPosition();
            guardPositionInitialized = false;
        }
    }

    private void setEnergy(int value) {
        entityData.set(ENERGY, Math.max(0, Math.min(MAX_ENERGY, value)));
    }

    public int getEnergy() {
        return entityData.get(ENERGY);
    }

    public int getMaxEnergy() {
        return MAX_ENERGY;
    }

    public boolean isPowered() {
        return getEnergy() > 0;
    }

    public boolean isGuardMode() {
        return entityData.get(GUARD_MODE);
    }
}
