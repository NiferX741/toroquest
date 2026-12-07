package net.torocraft.toroquest.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.world.entity.LivingEntity;

/** Biped that holds still and presents its weapon, as the rainbow guard did. */
public class RainbowModel<T extends LivingEntity> extends HumanoidModel<T> {
    public RainbowModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, limbSwingAmount < 0.05F ? 0 : age, yaw, pitch);
        if (limbSwingAmount < 0.05F) {
            rightArm.xRot = -1F;
        }
    }
}
