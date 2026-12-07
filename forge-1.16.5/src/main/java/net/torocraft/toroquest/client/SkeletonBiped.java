package net.torocraft.toroquest.client;

import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;

/**
 * Biped with the thin arms and legs of the vanilla skeleton model.
 * The skeleton texture is painted for 2x12x2 limbs; a player-sized 4x12x4 box stretches it.
 */
public class SkeletonBiped<T extends LivingEntity> extends BipedModel<T> {
    public SkeletonBiped() {
        super(0.0F);
        this.rightArm = limb(40, 16, false, -1.0F, -2.0F, -1.0F, -5.0F, 2.0F);
        this.leftArm = limb(40, 16, true, -1.0F, -2.0F, -1.0F, 5.0F, 2.0F);
        this.rightLeg = limb(0, 16, false, -1.0F, 0.0F, -1.0F, -2.0F, 12.0F);
        this.leftLeg = limb(0, 16, true, -1.0F, 0.0F, -1.0F, 2.0F, 12.0F);
    }

    private ModelRenderer limb(int u, int v, boolean mirror, float x, float y, float z, float posX, float posY) {
        ModelRenderer part = new ModelRenderer(this, u, v);
        part.mirror = mirror;
        part.addBox(x, y, z, 2.0F, 12.0F, 2.0F, 0.0F);
        part.setPos(posX, posY, 0.0F);
        return part;
    }
}
