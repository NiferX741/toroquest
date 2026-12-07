package net.torocraft.toroquest.client;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.entity.LivingEntity;

/** Public biped. The four-argument constructor on BipedModel is protected. */
public class SizedBiped<T extends LivingEntity> extends BipedModel<T> {
    public SizedBiped(int textureHeight) {
        super(0.0F, 0.0F, 64, textureHeight);
    }
}
