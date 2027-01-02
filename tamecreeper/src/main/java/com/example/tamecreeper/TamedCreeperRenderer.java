package com.example.tamecreeper;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.CreeperEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

/** Выглядит как обычный крипер. */
public class TamedCreeperRenderer
        extends MobEntityRenderer<TamedCreeperEntity, CreeperEntityModel<TamedCreeperEntity>> {
    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/entity/creeper/creeper.png");

    public TamedCreeperRenderer(EntityRendererFactory.Context context) {
        super(context, new CreeperEntityModel<>(context.getPart(EntityModelLayers.CREEPER)), 0.5F);
    }

    @Override
    public Identifier getTexture(TamedCreeperEntity entity) {
        return TEXTURE;
    }
}
