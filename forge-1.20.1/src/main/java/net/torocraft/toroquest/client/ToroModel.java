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
import net.torocraft.toroquest.entity.ToroEntity;

public class ToroModel extends EntityModel<ToroEntity> {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart leg3;
    private final ModelPart leg4;

    public ToroModel(ModelPart root) {
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leg1 = root.getChild("leg1");
        this.leg2 = root.getChild("leg2");
        this.leg3 = root.getChild("leg3");
        this.leg4 = root.getChild("leg4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -5, -8, 10, 10, 8), PartPose.offset(0, 3, -15));
        head.addOrReplaceChild("horns", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-6, -16, -3, 1, 10, 1)
                .texOffs(36, 0).addBox(5, -16, -3, 1, 10, 1), PartPose.offsetAndRotation(0, 0, 0, 0.5f, 0, 0));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-7, -15, -12, 14, 15, 16)
                .texOffs(0, 49).addBox(-6, 0, -12, 12, 24, 15), PartPose.offset(0, 1, 0));
        body.addOrReplaceChild("saddle", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-4.0F, -7.0F, 4.05F, 8, 12, 2)
                .texOffs(64, 18).addBox(-4.0F, 4.0F, 4.05F, 8, 2, 4)
                .texOffs(64, 26).addBox(-1.5F, -9.0F, 4.05F, 3, 2, 4)
                .texOffs(64, 32).addBox(-5.2F, -5.0F, 0.5F, 1, 8, 4)
                .texOffs(80, 32).addBox(4.2F, -5.0F, 0.5F, 1, 8, 4), PartPose.ZERO);
        CubeListBuilder leg = CubeListBuilder.create().texOffs(40, 0).addBox(-2, 0, -2, 4, 12, 4);
        root.addOrReplaceChild("leg1", leg, PartPose.offset(-3.8f, 12, 20));
        root.addOrReplaceChild("leg2", leg, PartPose.offset(3.8f, 12, 20));
        root.addOrReplaceChild("leg3", leg, PartPose.offset(-4, 12, -8));
        root.addOrReplaceChild("leg4", leg, PartPose.offset(4, 12, -8));
        return LayerDefinition.create(mesh, 100, 100);
    }

    @Override
    public void setupAnim(ToroEntity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        head.xRot = pitch * ((float) Math.PI / 180f);
        head.yRot = yaw * ((float) Math.PI / 180f);
        head.y = 3;
        head.z = -15;
        body.xRot = ((float) Math.PI / 2F);
        body.y = 1;
        body.getChild("saddle").visible = entity.isSaddled();
        leg1.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount;
        leg2.xRot = Mth.cos(limbSwing * 0.6662f + (float) Math.PI) * 1.4f * limbSwingAmount;
        leg3.xRot = Mth.cos(limbSwing * 0.6662f + (float) Math.PI) * 1.4f * limbSwingAmount;
        leg4.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount;
        if (entity.isCharging()) {
            head.xRot = 0.8f;
            body.xRot = ((float) Math.PI / 2F) + 0.1F;
            head.y = 9;
            head.z = -13;
            body.y = 5;
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        head.render(pose, buffer, light, overlay, r, g, b, a);
        body.render(pose, buffer, light, overlay, r, g, b, a);
        leg1.render(pose, buffer, light, overlay, r, g, b, a);
        leg2.render(pose, buffer, light, overlay, r, g, b, a);
        leg3.render(pose, buffer, light, overlay, r, g, b, a);
        leg4.render(pose, buffer, light, overlay, r, g, b, a);
    }
}
