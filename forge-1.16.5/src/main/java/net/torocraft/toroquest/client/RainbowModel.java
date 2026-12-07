package net.torocraft.toroquest.client;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.entity.LivingEntity;

/** Biped that holds still and presents its weapon, as the rainbow guard did. */
public class RainbowModel<T extends LivingEntity> extends BipedModel<T> {
    public RainbowModel() {
        super(0.0F, 0.0F, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, limbSwingAmount < 0.05F ? 0 : age, yaw, pitch);
        if (limbSwingAmount < 0.05F) {
            rightArm.xRot = -1F;
        }
    }
}
