package net.torocraft.toroquest.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.torocraft.toroquest.entity.MonolithEyeEntity;

public class MonolithEyeModel extends EntityModel<MonolithEyeEntity> {
    private final ModelRenderer body;
    private final ModelRenderer eye;

    public MonolithEyeModel() {
        texWidth = 64;
        texHeight = 64;
        body = new ModelRenderer(this);
        body.texOffs(0, 0).addBox(-6, 10, -8, 12, 12, 16);
        body.texOffs(0, 28).addBox(-8, 10, -6, 2, 12, 12);
        body.texOffs(0, 28).addBox(6, 10, -6, 2, 12, 12);
        body.texOffs(16, 40).addBox(-6, 8, -6, 12, 2, 12);
        body.texOffs(16, 40).addBox(-6, 22, -6, 12, 2, 12);
        eye = new ModelRenderer(this, 8, 0);
        eye.addBox(-1, 15, 0, 2, 2, 1);
        eye.setPos(0, 0, -8.25F);
        body.addChild(eye);
    }

    @Override
    public void setupAnim(MonolithEyeEntity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        body.yRot = yaw * ((float) Math.PI / 180F);
        body.xRot = pitch * ((float) Math.PI / 180F);
        eye.x = 0;
        eye.y = 0;
        eye.z = -8.25F;
        LivingEntity target = entity.getTarget();
        if (target == null) return;
        eye.y = target.getEyeY() - entity.getEyeY() > 0 ? 0 : 1;
        double dx = target.getX() - entity.getX();
        double dz = target.getZ() - entity.getZ();
        float side = MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(dx, dz)) - entity.yRot);
        eye.x = MathHelper.clamp(side / 40F, -2F, 2F);
    }

    @Override
    public void renderToBuffer(MatrixStack pose, IVertexBuilder buffer, int light, int overlay, float r, float g, float b, float a) {
        body.render(pose, buffer, light, overlay, r, g, b, a);
    }
}
