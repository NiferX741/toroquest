package net.torocraft.toroquest.client;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;

/** Toro helmet. Horns rise from the sides of the head and point up. */
public class ToroHelmetModel extends BipedModel<LivingEntity> {
    private static ToroHelmetModel instance;

    public ToroHelmetModel() {
        super(1.0F);
        this.head.addChild(horn(-5.0F, -0.35F, -0.15F));
        this.head.addChild(horn(5.0F, 0.35F, 0.15F));
    }

    private ModelRenderer horn(float x, float roll, float tipRoll) {
        ModelRenderer horn = new ModelRenderer(this, 56, 16);
        horn.setPos(x, -8.0F, -1.0F);
        horn.xRot = 0.25F;
        horn.zRot = roll;
        horn.addBox(-1.0F, -6.0F, -1.0F, 2, 6, 2);
        ModelRenderer tip = new ModelRenderer(this, 56, 16);
        tip.setPos(0.0F, -6.0F, 0.0F);
        tip.xRot = -0.1F;
        tip.zRot = tipRoll;
        tip.addBox(-0.5F, -4.0F, -0.5F, 1, 4, 1);
        horn.addChild(tip);
        return horn;
    }

    public static BipedModel<?> worn(BipedModel<?> from) {
        if (instance == null) {
            instance = new ToroHelmetModel();
        }
        instance.young = from.young;
        instance.crouching = from.crouching;
        instance.riding = from.riding;
        instance.rightArmPose = from.rightArmPose;
        instance.leftArmPose = from.leftArmPose;
        copy(instance.head, from.head);
        copy(instance.hat, from.hat);
        copy(instance.body, from.body);
        copy(instance.rightArm, from.rightArm);
        copy(instance.leftArm, from.leftArm);
        copy(instance.rightLeg, from.rightLeg);
        copy(instance.leftLeg, from.leftLeg);
        instance.head.visible = true;
        instance.hat.visible = true;
        instance.body.visible = false;
        instance.rightArm.visible = false;
        instance.leftArm.visible = false;
        instance.rightLeg.visible = false;
        instance.leftLeg.visible = false;
        return instance;
    }

    private static void copy(ModelRenderer to, ModelRenderer from) {
        to.x = from.x;
        to.y = from.y;
        to.z = from.z;
        to.xRot = from.xRot;
        to.yRot = from.yRot;
        to.zRot = from.zRot;
    }
}
