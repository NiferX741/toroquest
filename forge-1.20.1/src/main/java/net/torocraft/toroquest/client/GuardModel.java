package net.torocraft.toroquest.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.entity.GuardEntity;

/** Biped with one cape per civilization, matching the original guard model. */
public class GuardModel extends HumanoidModel<GuardEntity> {
    private static final String[] CAPES = {"cape_earth", "cape_wind", "cape_fire", "cape_water", "cape_moon", "cape_sun"};
    private final ModelPart[] capes = new ModelPart[CAPES.length];

    public GuardModel(ModelPart root) {
        super(root);
        for (int i = 0; i < CAPES.length; i++) {
            capes[i] = body.getChild(CAPES[i]);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        PartDefinition body = mesh.getRoot().getChild("body");
        cape(body, "cape_sun", 0, 32);
        cape(body, "cape_earth", 20, 32);
        cape(body, "cape_water", 40, 32);
        cape(body, "cape_wind", 0, 47);
        cape(body, "cape_moon", 20, 47);
        cape(body, "cape_fire", 40, 47);
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void cape(PartDefinition body, String name, int u, int v) {
        body.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(-4.5F, 0.05F, 0.17F, 9, 14, 1), PartPose.ZERO);
    }

    @Override
    public void setupAnim(GuardEntity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, age, yaw, pitch);
        for (ModelPart cape : capes) {
            cape.visible = false;
        }
        CivilizationType civ = entity.getCivilization();
        if (civ == null) return;
        ModelPart cape = capes[civ.ordinal()];
        cape.visible = true;
        float speed = (float) (entity.getDeltaMovement().x * entity.getDeltaMovement().x + entity.getDeltaMovement().z * entity.getDeltaMovement().z);
        cape.xRot = Math.min(0.6F, speed * 40F) + Mth.sin(age * 0.15F) * 0.04F;
    }
}
