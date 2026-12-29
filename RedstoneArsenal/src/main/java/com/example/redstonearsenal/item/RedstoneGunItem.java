package com.example.redstonearsenal.item;

import com.example.redstonearsenal.registry.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class RedstoneGunItem extends Item {
    private final boolean automatic;

    public RedstoneGunItem(boolean automatic, Properties properties) {
        super(properties);
        this.automatic = automatic;
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        return ActionResultType.PASS;
    }

    @Override
    public net.minecraft.util.ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack gun = player.getItemInHand(hand);
        if (!player.isCreative() && !hasCell(player)) {
            return net.minecraft.util.ActionResult.fail(gun);
        }

        if (!world.isClientSide) {
            if (!player.isCreative()) consumeCell(player);
            Vector3d start = player.getEyePosition(1.0F);
            Vector3d end = start.add(player.getLookAngle().scale(automatic ? 22.0D : 30.0D));
            RayTraceResult blockHit = world.clip(new RayTraceContext(start, end,
                    RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, player));
            EntityRayTraceResult entityHit = rayEntity(world, player, start, end);

            if (entityHit != null && (blockHit.getType() == RayTraceResult.Type.MISS
                    || start.distanceToSqr(entityHit.getLocation()) < start.distanceToSqr(blockHit.getLocation()))) {
                Entity target = entityHit.getEntity();
                if (target instanceof LivingEntity) {
                    ((LivingEntity) target).hurt(net.minecraft.util.DamageSource.playerAttack(player),
                            automatic ? 4.0F : 7.0F);
                }
            }

            world.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST,
                    SoundCategory.PLAYERS, 0.7F, automatic ? 1.4F : 0.9F);
            gun.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }

        player.getCooldowns().addCooldown(this, automatic ? 3 : 10);
        return net.minecraft.util.ActionResult.success(gun);
    }

    private boolean hasCell(PlayerEntity player) {
        for (ItemStack stack : player.inventory.items) {
            if (stack.getItem() == ModItems.REDSTONE_CELL.get()) return true;
        }
        return false;
    }

    private void consumeCell(PlayerEntity player) {
        for (ItemStack stack : player.inventory.items) {
            if (stack.getItem() == ModItems.REDSTONE_CELL.get()) {
                stack.shrink(1);
                return;
            }
        }
    }

    private EntityRayTraceResult rayEntity(World world, PlayerEntity player, Vector3d start, Vector3d end) {
        Entity best = null;
        double bestDistance = Double.MAX_VALUE;
        AxisAlignedBB box = player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.0D);
        for (Entity entity : world.getEntities(player, box,
                candidate -> candidate instanceof LivingEntity && candidate.isPickable())) {
            java.util.Optional<Vector3d> hit = entity.getBoundingBox().inflate(0.3D).clip(start, end);
            if (hit.isPresent()) {
                double distance = start.distanceToSqr(hit.get());
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = entity;
                }
            }
        }
        return best == null ? null : new EntityRayTraceResult(best);
    }
}
