package net.torocraft.toroquest;

import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

import java.util.UUID;

public final class ModEffects {
    public static final DeferredRegister<Effect> EFFECTS = DeferredRegister.create(ForgeRegistries.POTIONS, ToroQuest.MODID);
    public static final UUID ROYAL_UUID = UUID.fromString("5c1a0e2e-7b1d-4a6e-9c3d-1f2a6b8c4d10");

    public static final RegistryObject<Effect> ROYALTY = EFFECTS.register("royalty", () -> new TqEffect(EffectType.BENEFICIAL, 0x800080)
            .addAttributeModifier(Attributes.ARMOR, ROYAL_UUID.toString(), 4.0, AttributeModifier.Operation.ADDITION));
    public static final RegistryObject<Effect> LOYALTY = EFFECTS.register("loyalty", () -> new TqEffect(EffectType.BENEFICIAL, 0x2E86C1));

    private ModEffects() {}

    public static boolean loyal(LivingEntity entity) {
        return entity.hasEffect(LOYALTY.get());
    }

    public static boolean royal(LivingEntity entity) {
        return entity.hasEffect(ROYALTY.get());
    }

    public static class TqEffect extends Effect {
        public TqEffect(EffectType category, int color) {
            super(category, color);
        }
    }
}
