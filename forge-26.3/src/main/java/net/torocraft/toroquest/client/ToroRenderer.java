package net.torocraft.toroquest.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.torocraft.toroquest.ToroQuest;
import net.torocraft.toroquest.entity.ToroEntity;

public class ToroRenderer extends MobRenderer<ToroEntity, ToroModel.State, ToroModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(ToroQuest.MODID, "toro"), "main");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ToroQuest.MODID, "textures/entity/toro/toro.png");

    public ToroRenderer(EntityRendererProvider.Context context) {
        super(context, new ToroModel(context.bakeLayer(LAYER)), 0.8F);
    }

    @Override
    public ToroModel.State createRenderState() {
        return new ToroModel.State();
    }

    @Override
    public void extractRenderState(ToroEntity entity, ToroModel.State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.saddled = entity.isSaddled();
        state.charging = entity.isCharging();
    }

    @Override
    public Identifier getTextureLocation(ToroModel.State state) {
        return TEXTURE;
    }

    @Override
    protected void scale(ToroModel.State state, PoseStack pose) {
        float size = state.isBaby ? 0.675F : 1.35F;
        pose.scale(size, size, size);
    }
}
