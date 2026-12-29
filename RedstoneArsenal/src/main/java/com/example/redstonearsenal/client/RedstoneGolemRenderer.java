package com.example.redstonearsenal.client;

import com.example.redstonearsenal.RedstoneArsenal;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.util.ResourceLocation;

public class RedstoneGolemRenderer extends IronGolemRenderer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            RedstoneArsenal.MOD_ID, "textures/entity/redstone_golem.png");

    public RedstoneGolemRenderer(EntityRendererManager manager) {
        super(manager);
    }

    @Override
    public ResourceLocation getTextureLocation(IronGolemEntity entity) {
        return TEXTURE;
    }
}
