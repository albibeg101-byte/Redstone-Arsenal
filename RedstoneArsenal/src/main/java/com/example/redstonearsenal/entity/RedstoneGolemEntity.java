package com.example.redstonearsenal.entity;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RedstoneGolemEntity extends IronGolemEntity {
    private int energy = 1000;

    public RedstoneGolemEntity(EntityType<? extends IronGolemEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return IronGolemEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && tickCount % 20 == 0) {
            BlockPos pos = blockPosition();
            if (level.getBlockState(pos.below()).getBlock() == Blocks.REDSTONE_BLOCK) {
                energy = Math.min(1000, energy + 25);
            } else if (energy > 0) {
                energy--;
            }
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.entity.Entity target) {
        if (energy < 30) return false;
        energy -= 30;
        return super.doHurtTarget(target);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RedstoneEnergy", energy);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("RedstoneEnergy")) energy = tag.getInt("RedstoneEnergy");
    }

    public int getEnergy() {
        return energy;
    }
}
