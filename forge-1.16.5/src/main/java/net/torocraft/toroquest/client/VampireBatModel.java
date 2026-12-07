package net.torocraft.toroquest.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

/** The original vampire bat: a bat body with ears, tail and flapping wings. */
public class VampireBatModel<T extends LivingEntity> extends EntityModel<T> {
    private final ModelRenderer head;
    private final ModelRenderer body;
    private final ModelRenderer rightWing;
    private final ModelRenderer leftWing;
    private final ModelRenderer outerRight;
    private final ModelRenderer outerLeft;

    public VampireBatModel() {
        texWidth = 64;
        texHeight = 64;
        head = new ModelRenderer(this, 0, 0);
        head.addBox(-3, -3, -3, 6, 6, 6);
        ModelRenderer earRight = new ModelRenderer(this, 24, 0);
        earRight.addBox(-4, -6, -2, 3, 4, 1);
        head.addChild(earRight);
        ModelRenderer earLeft = new ModelRenderer(this, 24, 0);
        earLeft.mirror = true;
        earLeft.addBox(1, -6, -2, 3, 4, 1);
        head.addChild(earLeft);
        body = new ModelRenderer(this, 0, 16);
        body.addBox(-3, 4, -3, 6, 12, 6);
        body.texOffs(0, 34).addBox(-5, 16, 0, 10, 6, 1);
        rightWing = new ModelRenderer(this, 42, 0);
        rightWing.addBox(-12, 1, 1.5F, 10, 16, 1);
        outerRight = new ModelRenderer(this, 24, 16);
        outerRight.setPos(-12, 1, 1.5F);
        outerRight.addBox(-8, 1, 0, 8, 12, 1);
        leftWing = new ModelRenderer(this, 42, 0);
        leftWing.mirror = true;
        leftWing.addBox(2, 1, 1.5F, 10, 16, 1);
        outerLeft = new ModelRenderer(this, 24, 16);
        outerLeft.mirror = true;
        outerLeft.setPos(12, 1, 1.5F);
        outerLeft.addBox(0, 1, 0, 8, 12, 1);
        body.addChild(rightWing);
        body.addChild(leftWing);
        rightWing.addChild(outerRight);
        leftWing.addChild(outerLeft);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        head.xRot = pitch * ((float) Math.PI / 180F);
        head.yRot = yaw * ((float) Math.PI / 180F);
        body.xRot = ((float) Math.PI / 4F) + MathHelper.cos(age * 0.1F) * 0.15F;
        rightWing.yRot = MathHelper.cos(age * 1.3F) * (float) Math.PI * 0.25F;
        leftWing.yRot = -rightWing.yRot;
        outerRight.yRot = rightWing.yRot * 0.5F;
        outerLeft.yRot = -rightWing.yRot * 0.5F;
    }

    @Override
    public void renderToBuffer(MatrixStack pose, IVertexBuilder buffer, int light, int overlay, float r, float g, float b, float a) {
        head.render(pose, buffer, light, overlay, r, g, b, a);
        body.render(pose, buffer, light, overlay, r, g, b, a);
    }
}
