package net.torocraft.toroquest.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

/** Toro helmet. Horns rise from the sides of the head and point up. */
public class ToroHelmetModel extends HumanoidModel<LivingEntity> {
    private static ToroHelmetModel instance;

    public ToroHelmetModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition mesh() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(1.0F), 0.0F);
        PartDefinition head = mesh.getRoot().getChild("head");
        horn(head, "right_horn", -5.0F, -0.35F, -0.15F);
        horn(head, "left_horn", 5.0F, 0.35F, 0.15F);
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static void horn(PartDefinition head, String name, float x, float roll, float tipRoll) {
        PartDefinition horn = head.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(56, 16).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(x, -8.0F, -1.0F, 0.25F, 0.0F, roll));
        horn.addOrReplaceChild(name + "_tip",
                CubeListBuilder.create().texOffs(56, 16).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.1F, 0.0F, tipRoll));
    }

    @SuppressWarnings("unchecked")
    public static <A extends HumanoidModel<?>> A worn(A from) {
        if (instance == null) {
            instance = new ToroHelmetModel(mesh().bakeRoot());
        }
        instance.young = from.young;
        instance.crouching = from.crouching;
        instance.riding = from.riding;
        instance.leftArmPose = from.leftArmPose;
        instance.rightArmPose = from.rightArmPose;
        instance.head.copyFrom(from.head);
        instance.hat.copyFrom(from.hat);
        instance.body.copyFrom(from.body);
        instance.rightArm.copyFrom(from.rightArm);
        instance.leftArm.copyFrom(from.leftArm);
        instance.rightLeg.copyFrom(from.rightLeg);
        instance.leftLeg.copyFrom(from.leftLeg);
        instance.head.visible = true;
        instance.hat.visible = true;
        instance.body.visible = false;
        instance.rightArm.visible = false;
        instance.leftArm.visible = false;
        instance.rightLeg.visible = false;
        instance.leftLeg.visible = false;
        return (A) instance;
    }
}
