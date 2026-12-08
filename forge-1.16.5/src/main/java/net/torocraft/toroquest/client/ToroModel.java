package net.torocraft.toroquest.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;
import net.torocraft.toroquest.entity.ToroEntity;

public class ToroModel extends EntityModel<ToroEntity> {
    private final ModelRenderer head;
    private final ModelRenderer body;
    private final ModelRenderer leg1;
    private final ModelRenderer leg2;
    private final ModelRenderer leg3;
    private final ModelRenderer leg4;
    private final ModelRenderer saddle;

    public ToroModel() {
        texWidth = 100;
        texHeight = 100;
        head = new ModelRenderer(this, 0, 0);
        head.addBox(-5, -5, -8, 10, 10, 8);
        head.setPos(0, 3, -15);
        ModelRenderer horns = new ModelRenderer(this, 36, 0);
        horns.addBox(-6, -16, -3, 1, 10, 1);
        horns.texOffs(36, 0);
        horns.addBox(5, -16, -3, 1, 10, 1);
        horns.xRot = 0.5F;
        head.addChild(horns);
        body = new ModelRenderer(this, 0, 18);
        body.addBox(-7, -15, -12, 14, 15, 16);
        body.texOffs(0, 49);
        body.addBox(-6, 0, -12, 12, 24, 15);
        body.setPos(0, 1, 0);
        saddle = new ModelRenderer(this, 64, 0);
        saddle.addBox(-4.0F, -7.0F, 4.05F, 8, 12, 2);
        saddle.texOffs(64, 18);
        saddle.addBox(-4.0F, 4.0F, 4.05F, 8, 2, 4);
        saddle.texOffs(64, 26);
        saddle.addBox(-1.5F, -9.0F, 4.05F, 3, 2, 4);
        saddle.texOffs(64, 32);
        saddle.addBox(-5.2F, -5.0F, 0.5F, 1, 8, 4);
        saddle.texOffs(80, 32);
        saddle.addBox(4.2F, -5.0F, 0.5F, 1, 8, 4);
        saddle.visible = false;
        body.addChild(saddle);
        leg1 = leg(-3.8F, 20);
        leg2 = leg(3.8F, 20);
        leg3 = leg(-4, -8);
        leg4 = leg(4, -8);
    }

    private ModelRenderer leg(float x, float z) {
        ModelRenderer leg = new ModelRenderer(this, 40, 0);
        leg.addBox(-2, 0, -2, 4, 12, 4);
        leg.setPos(x, 12, z);
        return leg;
    }

    @Override
    public void setupAnim(ToroEntity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        head.xRot = pitch * ((float) Math.PI / 180F);
        head.yRot = yaw * ((float) Math.PI / 180F);
        head.y = 3;
        head.z = -15;
        body.xRot = ((float) Math.PI / 2F);
        body.y = 1;
        saddle.visible = entity.isSaddled();
        leg1.xRot = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        leg2.xRot = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        leg3.xRot = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        leg4.xRot = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        if (entity.isCharging()) {
            head.xRot = 0.8F;
            body.xRot = ((float) Math.PI / 2F) + 0.1F;
            head.y = 9;
            head.z = -13;
            body.y = 5;
        }
    }

    @Override
    public void renderToBuffer(MatrixStack pose, IVertexBuilder buffer, int light, int overlay, float r, float g, float b, float a) {
        head.render(pose, buffer, light, overlay, r, g, b, a);
        body.render(pose, buffer, light, overlay, r, g, b, a);
        leg1.render(pose, buffer, light, overlay, r, g, b, a);
        leg2.render(pose, buffer, light, overlay, r, g, b, a);
        leg3.render(pose, buffer, light, overlay, r, g, b, a);
        leg4.render(pose, buffer, light, overlay, r, g, b, a);
    }
}
