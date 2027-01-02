package com.example.tamecreeper;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.CreeperEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Обычный крипер, но с двумя руками. */
public class TamedCreeperRenderer
        extends MobEntityRenderer<TamedCreeperEntity, CreeperEntityModel<TamedCreeperEntity>> {
    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/entity/creeper/creeper.png");

    public TamedCreeperRenderer(EntityRendererFactory.Context context) {
        super(context, new CreeperEntityModel<>(context.getPart(EntityModelLayers.CREEPER)), 0.5F);
        addFeature(new Arms(this));
    }

    @Override
    public Identifier getTexture(TamedCreeperEntity entity) {
        return TEXTURE;
    }

    private static class Arms extends FeatureRenderer<TamedCreeperEntity, CreeperEntityModel<TamedCreeperEntity>> {
        private final ModelPart right;
        private final ModelPart left;

        Arms(FeatureRendererContext<TamedCreeperEntity, CreeperEntityModel<TamedCreeperEntity>> context) {
            super(context);
            ModelData data = new ModelData();
            data.getRoot().addChild("right", ModelPartBuilder.create().uv(16, 16)
                    .cuboid(-3.0F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F), ModelTransform.pivot(-4.0F, 8.0F, 0.0F));
            data.getRoot().addChild("left", ModelPartBuilder.create().uv(16, 16)
                    .cuboid(0.0F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F), ModelTransform.pivot(4.0F, 8.0F, 0.0F));
            ModelPart root = TexturedModelData.of(data, 64, 32).createModel();
            right = root.getChild("right");
            left = root.getChild("left");
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider vertices, int light, TamedCreeperEntity entity,
                           float limbAngle, float limbDistance, float tickDelta, float age, float headYaw,
                           float headPitch) {
            if (entity.isInvisible()) {
                return;
            }
            float walk = MathHelper.cos(limbAngle * 0.66F) * limbDistance;
            right.pitch = walk;
            left.pitch = -walk;
            float punch = MathHelper.sin(entity.getHandSwingProgress(tickDelta) * MathHelper.PI) * 1.9F;
            if (punch > 0) {
                ModelPart arm = entity.preferredHand == Hand.OFF_HAND ? left : right;
                arm.pitch = -punch;
            }
            VertexConsumer out = vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
            right.render(matrices, out, light, OverlayTexture.DEFAULT_UV);
            left.render(matrices, out, light, OverlayTexture.DEFAULT_UV);
        }
    }
}
