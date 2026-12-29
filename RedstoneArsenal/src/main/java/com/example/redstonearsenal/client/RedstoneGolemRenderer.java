package com.example.redstonearsenal.client;

import com.example.redstonearsenal.RedstoneArsenal;
import com.example.redstonearsenal.entity.RedstoneGolemEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

public class RedstoneGolemRenderer extends MobRenderer<RedstoneGolemEntity, RedstoneGolemModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            RedstoneArsenal.MOD_ID, "textures/entity/redstone_golem.png");

    public RedstoneGolemRenderer(EntityRendererManager manager) {
        super(manager, new RedstoneGolemModel(), 0.82F);
    }

    @Override
    public ResourceLocation getTextureLocation(RedstoneGolemEntity entity) {
        return TEXTURE;
    }

    /**
     * Always show the capacitor readout nearby, even when the player has not
     * assigned a custom name to the golem.
     */
    @Override
    protected boolean shouldShowName(RedstoneGolemEntity entity) {
        return entityRenderDispatcher.distanceToSqr(entity) < 256.0D;
    }

    @Override
    protected void renderNameTag(RedstoneGolemEntity entity, ITextComponent ignoredName,
                                 com.mojang.blaze3d.matrix.MatrixStack matrixStack,
                                 net.minecraft.client.renderer.IRenderTypeBuffer buffer,
                                 int packedLight) {
        int energy = entity.getEnergy();
        int maxEnergy = entity.getMaxEnergy();
        int filled = Math.max(0, Math.min(12, Math.round(energy * 12.0F / maxEnergy)));

        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 12; i++) {
            bar.append(i < filled ? '#' : '-');
        }
        bar.append(']');

        ITextComponent readout = new StringTextComponent(
                "ЗАРЯД " + energy + "/" + maxEnergy + " " + bar);
        super.renderNameTag(entity, readout, matrixStack, buffer, packedLight);
    }
}
