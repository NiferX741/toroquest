package net.torocraft.toroquest.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.torocraft.toroquest.entity.MageEntity;

/** Biped holding the staff from the original mage model. */
public class MageModel extends HumanoidModel<MageEntity> {
    private final ModelPart staff;

    public MageModel(ModelPart root) {
        super(root);
        this.staff = rightArm.getChild("staff");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        PartDefinition arm = mesh.getRoot().getChild("right_arm");
        PartDefinition staff = arm.addOrReplaceChild("staff",
                CubeListBuilder.create().texOffs(0, 32).addBox(0, 0, -13, 1, 1, 30),
                PartPose.offset(-1, 8, 0));
        staff.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 32).addBox(1.3F, 0, -3, 1, 1, 5)
                .texOffs(0, 32).addBox(-1.3F, 0, -3, 1, 1, 5)
                .texOffs(0, 32).addBox(0, 1.3F, -3, 1, 1, 5)
                .texOffs(0, 32).addBox(0, -1.3F, -3, 1, 1, 5)
                .texOffs(7, 32).addBox(0, 0, 0, 1, 1, 2, new CubeDeformation(0.3F)),
                PartPose.offset(0, 0, -13));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(MageEntity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, age, yaw, pitch);
        staff.xRot = 0;
        if (entity.getTarget() != null) {
            rightArm.xRot += -1.2F;
            leftArm.xRot += -1.4F;
            staff.xRot = 1.1F;
        } else {
            rightArm.xRot += -1.1F;
        }
    }
}
