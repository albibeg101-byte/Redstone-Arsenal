package com.example.redstonearsenal.client;

import com.example.redstonearsenal.RedstoneArsenal;
import com.example.redstonearsenal.entity.RedstoneGolemEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.model.IronGolemModel;
import net.minecraft.util.ResourceLocation;

public class RedstoneGolemRenderer extends MobRenderer<RedstoneGolemEntity, IronGolemModel<RedstoneGolemEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            RedstoneArsenal.MOD_ID, "textures/entity/redstone_golem.png");

    public RedstoneGolemRenderer(EntityRendererManager manager) {
        super(manager, new IronGolemModel<>(), 0.7F);
    }

    @Override
    public ResourceLocation getTextureLocation(RedstoneGolemEntity entity) {
        return TEXTURE;
    }
}
