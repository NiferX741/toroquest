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
import net.torocraft.toroquest.entity.MonolithEyeEntity;

public class MonolithEyeModel extends EntityModel<MonolithEyeEntity> {
    private final ModelPart body;
    private final ModelPart eye;

    public MonolithEyeModel(ModelPart root) {
        this.body = root.getChild("body");
        this.eye = body.getChild("eye");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6, 10, -8, 12, 12, 16)
                .texOffs(0, 28).addBox(-8, 10, -6, 2, 12, 12)
                .texOffs(0, 28).addBox(6, 10, -6, 2, 12, 12)
                .texOffs(16, 40).addBox(-6, 8, -6, 12, 2, 12)
                .texOffs(16, 40).addBox(-6, 22, -6, 12, 2, 12), PartPose.ZERO);
        body.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(8, 0).addBox(-1, 15, 0, 2, 2, 1), PartPose.offset(0, 0, -8.25f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(MonolithEyeEntity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        body.yRot = yaw * ((float) Math.PI / 180f);
        body.xRot = pitch * ((float) Math.PI / 180f);
        eye.x = 0;
        eye.y = 0;
        eye.z = -8.25F;
        LivingEntity target = entity.getTarget();
        if (target == null) return;
        eye.y = target.getEyeY() - entity.getEyeY() > 0 ? 0 : 1;
        double dx = target.getX() - entity.getX();
        double dz = target.getZ() - entity.getZ();
        float side = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(dx, dz)) - entity.yBodyRot);
        eye.x = Mth.clamp(side / 40F, -2F, 2F);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        body.render(pose, buffer, light, overlay, r, g, b, a);
    }
}
