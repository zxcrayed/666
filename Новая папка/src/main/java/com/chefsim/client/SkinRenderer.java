package com.chefsim.client;

import java.util.function.Function;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class SkinRenderer<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
    private final Function<T, ResourceLocation> tex;
    public SkinRenderer(EntityRendererProvider.Context ctx, Function<T, ResourceLocation> tex) {
        super(ctx, new HumanoidModel<T>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        this.tex = tex;
    }
    @Override public ResourceLocation getTextureLocation(T e) { return tex.apply(e); }
}
