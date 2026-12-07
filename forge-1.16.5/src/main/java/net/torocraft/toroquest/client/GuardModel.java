package net.torocraft.toroquest.client;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.entity.GuardEntity;

/** Biped with one cape per civilization, matching the original guard model. */
public class GuardModel extends BipedModel<GuardEntity> {
    private final ModelRenderer[] capes = new ModelRenderer[CivilizationType.values().length];

    public GuardModel() {
        super(0.0F, 0.0F, 64, 64);
        capes[CivilizationType.SUN.ordinal()] = cape(0, 32);
        capes[CivilizationType.EARTH.ordinal()] = cape(20, 32);
        capes[CivilizationType.WATER.ordinal()] = cape(40, 32);
        capes[CivilizationType.WIND.ordinal()] = cape(0, 47);
        capes[CivilizationType.MOON.ordinal()] = cape(20, 47);
        capes[CivilizationType.FIRE.ordinal()] = cape(40, 47);
    }

    private ModelRenderer cape(int u, int v) {
        ModelRenderer cape = new ModelRenderer(this, u, v);
        cape.addBox(-4.5F, 0.05F, 0.17F, 9, 14, 1);
        cape.setPos(0, 0, 0);
        cape.visible = false;
        body.addChild(cape);
        return cape;
    }

    @Override
    public void setupAnim(GuardEntity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, age, yaw, pitch);
        for (int i = 0; i < capes.length; i++) {
            capes[i].visible = false;
        }
        CivilizationType civ = entity.getCivilization();
        if (civ == null) return;
        ModelRenderer cape = capes[civ.ordinal()];
        cape.visible = true;
        float speed = (float) (entity.getDeltaMovement().x * entity.getDeltaMovement().x + entity.getDeltaMovement().z * entity.getDeltaMovement().z);
        cape.xRot = Math.min(0.6F, speed * 40F) + MathHelper.sin(age * 0.15F) * 0.04F;
    }
}
