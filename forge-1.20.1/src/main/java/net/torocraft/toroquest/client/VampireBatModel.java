package net.torocraft.toroquest.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** The original vampire bat: a bat body with ears, tail and flapping wings. */
public class VampireBatModel<T extends LivingEntity> extends EntityModel<T> {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart outerRight;
    private final ModelPart outerLeft;

    public VampireBatModel(ModelPart root) {
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightWing = body.getChild("right_wing");
        this.leftWing = body.getChild("left_wing");
        this.outerRight = rightWing.getChild("outer");
        this.outerLeft = leftWing.getChild("outer");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3, -3, -3, 6, 6, 6), PartPose.ZERO);
        head.addOrReplaceChild("ear_right", CubeListBuilder.create().texOffs(24, 0).addBox(-4, -6, -2, 3, 4, 1), PartPose.ZERO);
        head.addOrReplaceChild("ear_left", CubeListBuilder.create().texOffs(24, 0).mirror().addBox(1, -6, -2, 3, 4, 1), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3, 4, -3, 6, 12, 6)
                .texOffs(0, 34).addBox(-5, 16, 0, 10, 6, 1), PartPose.ZERO);
        PartDefinition right = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(42, 0).addBox(-12, 1, 1.5F, 10, 16, 1), PartPose.ZERO);
        PartDefinition left = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(42, 0).mirror().addBox(2, 1, 1.5F, 10, 16, 1), PartPose.ZERO);
        right.addOrReplaceChild("outer", CubeListBuilder.create().texOffs(24, 16).addBox(-8, 1, 0, 8, 12, 1), PartPose.offset(-12, 1, 1.5F));
        left.addOrReplaceChild("outer", CubeListBuilder.create().texOffs(24, 16).mirror().addBox(0, 1, 0, 8, 12, 1), PartPose.offset(12, 1, 1.5F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        head.xRot = pitch * ((float) Math.PI / 180F);
        head.yRot = yaw * ((float) Math.PI / 180F);
        body.xRot = ((float) Math.PI / 4F) + Mth.cos(age * 0.1F) * 0.15F;
        rightWing.yRot = Mth.cos(age * 1.3F) * (float) Math.PI * 0.25F;
        leftWing.yRot = -rightWing.yRot;
        outerRight.yRot = rightWing.yRot * 0.5F;
        outerLeft.yRot = -rightWing.yRot * 0.5F;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        head.render(pose, buffer, light, overlay, r, g, b, a);
        body.render(pose, buffer, light, overlay, r, g, b, a);
    }
}
