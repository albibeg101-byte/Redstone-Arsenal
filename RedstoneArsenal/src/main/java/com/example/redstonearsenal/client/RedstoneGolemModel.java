package com.example.redstonearsenal.client;

import com.example.redstonearsenal.entity.RedstoneGolemEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;

/**
 * Custom block-built Redstone Sentinel model.
 * The 128x128 UV atlas uses a separate, non-overlapping region for every cube.
 */
public class RedstoneGolemModel extends EntityModel<RedstoneGolemEntity> {
    private final ModelRenderer head;
    private final ModelRenderer torso;
    private final ModelRenderer coreFrame;
    private final ModelRenderer coreCrystal;
    private final ModelRenderer leftShoulder;
    private final ModelRenderer rightShoulder;
    private final ModelRenderer leftArm;
    private final ModelRenderer rightArm;
    private final ModelRenderer leftLeg;
    private final ModelRenderer rightLeg;
    private final ModelRenderer rearCapacitor;

    public RedstoneGolemModel() {
        texWidth = 128;
        texHeight = 128;

        head = new ModelRenderer(this);
        head.setPos(0.0F, -7.0F, 0.0F);
        head.texOffs(0, 0).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 8.0F, 8.0F);

        torso = new ModelRenderer(this);
        torso.setPos(0.0F, -7.0F, 0.0F);
        torso.texOffs(36, 0).addBox(-7.0F, -5.0F, -4.0F, 14.0F, 12.0F, 8.0F);

        // Raised power housing and the red crystal sitting inside it.
        coreFrame = new ModelRenderer(this);
        coreFrame.setPos(0.0F, -7.0F, -4.0F);
        coreFrame.texOffs(84, 0).addBox(-4.0F, -4.0F, -1.0F, 8.0F, 8.0F, 2.0F);

        coreCrystal = new ModelRenderer(this);
        coreCrystal.setPos(0.0F, -7.0F, -5.65F);
        coreCrystal.texOffs(108, 0).addBox(-2.0F, -2.0F, -0.5F, 4.0F, 4.0F, 1.0F);

        leftShoulder = new ModelRenderer(this);
        leftShoulder.setPos(-9.0F, -8.0F, 0.0F);
        leftShoulder.texOffs(0, 24).addBox(-4.0F, -3.0F, -4.0F, 8.0F, 6.0F, 8.0F);

        rightShoulder = new ModelRenderer(this);
        rightShoulder.setPos(9.0F, -8.0F, 0.0F);
        rightShoulder.texOffs(36, 24).addBox(-4.0F, -3.0F, -4.0F, 8.0F, 6.0F, 8.0F);

        leftArm = new ModelRenderer(this);
        leftArm.setPos(-10.0F, -4.0F, 0.0F);
        leftArm.texOffs(72, 24).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 13.0F, 6.0F);

        rightArm = new ModelRenderer(this);
        rightArm.setPos(10.0F, -4.0F, 0.0F);
        rightArm.texOffs(100, 24).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 13.0F, 6.0F);

        leftLeg = new ModelRenderer(this);
        leftLeg.setPos(-4.0F, 11.0F, 0.0F);
        // Upper thigh armor bridges the pelvis to the lower-leg segment.
        leftLeg.texOffs(0, 84).addBox(-4.0F, -11.0F, -3.0F, 8.0F, 11.0F, 6.0F);
        leftLeg.texOffs(0, 48).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 11.0F, 6.0F);
        leftLeg.texOffs(56, 48).addBox(-4.0F, 8.0F, -4.0F, 8.0F, 4.0F, 8.0F);

        rightLeg = new ModelRenderer(this);
        rightLeg.setPos(4.0F, 11.0F, 0.0F);
        // Mirrored upper thigh armor; dedicated UV island avoids texture overlap.
        rightLeg.texOffs(30, 84).addBox(-4.0F, -11.0F, -3.0F, 8.0F, 11.0F, 6.0F);
        rightLeg.texOffs(28, 48).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 11.0F, 6.0F);
        rightLeg.texOffs(92, 48).addBox(-4.0F, 8.0F, -4.0F, 8.0F, 4.0F, 8.0F);

        rearCapacitor = new ModelRenderer(this);
        rearCapacitor.setPos(0.0F, -7.0F, 4.0F);
        rearCapacitor.texOffs(0, 70).addBox(-3.0F, -4.0F, 0.0F, 6.0F, 8.0F, 2.0F);
    }

    @Override
    public void setupAnim(RedstoneGolemEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        head.xRot = headPitch * ((float) Math.PI / 180.0F);

        float walk = Math.min(1.0F, limbSwingAmount);
        leftArm.xRot = (float) Math.cos(limbSwing * 0.6662F + Math.PI) * 1.35F * walk;
        rightArm.xRot = (float) Math.cos(limbSwing * 0.6662F) * 1.35F * walk;
        leftLeg.xRot = (float) Math.cos(limbSwing * 0.6662F) * 1.15F * walk;
        rightLeg.xRot = (float) Math.cos(limbSwing * 0.6662F + Math.PI) * 1.15F * walk;

        // The central crystal pulses faster when the capacitor is nearly empty.
        float pulseSpeed = entity.getEnergy() < 180 ? 0.34F : 0.12F;
        coreCrystal.xRot = (float) Math.sin(ageInTicks * pulseSpeed) * 0.035F;
        leftShoulder.xRot = leftArm.xRot * 0.18F;
        rightShoulder.xRot = rightArm.xRot * 0.18F;
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        rearCapacitor.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        torso.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        coreFrame.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        coreCrystal.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        leftShoulder.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        rightShoulder.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        leftArm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        rightArm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        leftLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        rightLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
