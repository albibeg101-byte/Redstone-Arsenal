package com.example.redstonearsenal.client;

import com.example.redstonearsenal.RedstoneArsenal;
import com.example.redstonearsenal.entity.RedstoneGolemEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;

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

        // Plain yellow text only: no hash marks, brackets, box-drawing characters or ASCII bar.
        ITextComponent readout = new StringTextComponent(
                "ЗАРЯД: " + energy + " / " + maxEnergy)
                .withStyle(TextFormatting.YELLOW);
        super.renderNameTag(entity, readout, matrixStack, buffer, packedLight);
    }
}
