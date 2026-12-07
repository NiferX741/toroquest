package net.torocraft.toroquest.client;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.torocraft.toroquest.entity.MageEntity;

/** Biped holding the staff from the original mage model. */
public class MageModel extends BipedModel<MageEntity> {
    private final ModelRenderer staff;

    public MageModel() {
        super(0.0F, 0.0F, 64, 64);
        staff = new ModelRenderer(this, 0, 32);
        staff.setPos(-1F, 8F, 0F);
        staff.addBox(0F, 0F, -13F, 1, 1, 30);
        ModelRenderer head = new ModelRenderer(this, 0, 32);
        head.setPos(0F, 0F, -13F);
        head.addBox(1.3F, 0F, -3F, 1, 1, 5);
        head.addBox(-1.3F, 0F, -3F, 1, 1, 5);
        head.addBox(0F, 1.3F, -3F, 1, 1, 5);
        head.addBox(0F, -1.3F, -3F, 1, 1, 5);
        head.texOffs(7, 32);
        head.addBox(0F, 0F, 0F, 1, 1, 2, 0.3F);
        staff.addChild(head);
        rightArm.addChild(staff);
    }

    @Override
    public void setupAnim(MageEntity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, age, yaw, pitch);
        staff.xRot = 0F;
        if (entity.getTarget() != null) {
            rightArm.xRot += -1.2F;
            leftArm.xRot += -1.4F;
            staff.xRot = 1.1F;
        } else {
            rightArm.xRot += -1.1F;
        }
    }
}
