package com.example.redstonearsenal.entity;

import com.example.redstonearsenal.registry.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;

/**
 * A redstone-powered iron golem variant. It keeps the vanilla iron golem AI,
 * so it naturally defends villages and attacks hostile mobs without custom
 * target code that could cause server/client desynchronisation.
 */
public class RedstoneGolemEntity extends IronGolemEntity {
    private static final int MAX_ENERGY = 1000;
    private static final int ATTACK_COST = 25;
    private static final int CORE_CHARGE = 350;
    private int energy = MAX_ENERGY;

    public RedstoneGolemEntity(EntityType<? extends IronGolemEntity> type, World world) {
        super(type, world);
        setPersistenceRequired();
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return IronGolemEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide) {
            if (isPowered() && tickCount % 5 == 0) {
                Vector3d p = position();
                level.addParticle(ParticleTypes.REDSTONE,
                        p.x + (random.nextDouble() - 0.5D) * 0.9D,
                        p.y + 1.2D + random.nextDouble() * 0.8D,
                        p.z + (random.nextDouble() - 0.5D) * 0.9D,
                        0.8D, 0.05D, 0.03D);
            }
            return;
        }

        if (tickCount % 20 == 0) {
            BlockPos below = blockPosition().below();
            if (level.getBlockState(below).getBlock() == Blocks.REDSTONE_BLOCK) {
                energy = Math.min(MAX_ENERGY, energy + 20);
                if (energy == MAX_ENERGY && tickCount % 100 == 0) {
                    playSound(SoundEvents.BEACON_AMBIENT, 0.25F, 1.7F);
                }
            } else if (energy > 0) {
                energy = Math.max(0, energy - 1);
            }
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.entity.Entity target) {
        if (energy < ATTACK_COST) {
            return false;
        }
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            energy = Math.max(0, energy - ATTACK_COST);
            if (!level.isClientSide) {
                level.playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_ATTACK,
                        SoundCategory.HOSTILE, 0.55F, 1.45F);
            }
        }
        return hit;
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() == ModItems.REDSTONE_CORE.get()) {
            if (!level.isClientSide) {
                int oldEnergy = energy;
                energy = Math.min(MAX_ENERGY, energy + CORE_CHARGE);
                heal(8.0F);
                if (!player.abilities.instabuild) {
                    held.shrink(1);
                }
                player.displayClientMessage(new StringTextComponent(
                        "Редстоун-голем заряжен: " + energy + "/" + MAX_ENERGY), true);
                if (energy > oldEnergy) {
                    level.playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_REPAIR,
                            SoundCategory.NEUTRAL, 0.9F, 1.2F);
                }
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RedstoneEnergy", energy);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("RedstoneEnergy")) {
            energy = Math.max(0, Math.min(MAX_ENERGY, tag.getInt("RedstoneEnergy")));
        }
    }

    public int getEnergy() {
        return energy;
    }

    public boolean isPowered() {
        return energy > 0;
    }
}