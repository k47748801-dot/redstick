package com.example.eraser;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

/** «Пустая текстура» поверх модели моба. */
public class ErasedFeature<T extends LivingEntity, M extends EntityModel<T>> extends FeatureRenderer<T, M> {
    public ErasedFeature(FeatureRendererContext<T, M> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertices, int light, T entity,
                       float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
        int stage = ((Erasable) entity).eraser$getStage();
        if (stage <= 0 || entity.isInvisible()) {
            return;
        }
        VertexConsumer out = vertices.getBuffer(RenderLayer.getEntityCutoutNoCullZOffset(
                Identifier.of(EraserMod.MOD_ID, "textures/entity/mob_" + Math.min(16, stage) + ".png")));
        getContextModel().render(matrices, out, light, OverlayTexture.DEFAULT_UV);
    }
}
