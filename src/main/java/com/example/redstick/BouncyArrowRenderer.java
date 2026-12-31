package com.example.redstick;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ProjectileEntityRenderer;
import net.minecraft.util.Identifier;

public class BouncyArrowRenderer extends ProjectileEntityRenderer<BouncyArrowEntity> {
    public BouncyArrowRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(BouncyArrowEntity entity) {
        return Identifier.ofVanilla("textures/entity/projectiles/spectral_arrow.png");
    }
}
