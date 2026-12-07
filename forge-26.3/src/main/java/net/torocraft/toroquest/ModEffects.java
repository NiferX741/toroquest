package net.torocraft.toroquest;

import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.UUID;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ToroQuest.MODID);
    public static final UUID ROYAL_UUID = UUID.fromString("5c1a0e2e-7b1d-4a6e-9c3d-1f2a6b8c4d10");

    public static final RegistryObject<MobEffect> ROYALTY = EFFECTS.register("royalty", () -> new TqEffect(MobEffectCategory.BENEFICIAL, 0x800080)
            .addAttributeModifier(Attributes.ARMOR, Identifier.fromNamespaceAndPath(ToroQuest.MODID, "royalty_armor"), 4.0, AttributeModifier.Operation.ADD_VALUE));
    public static final RegistryObject<MobEffect> LOYALTY = EFFECTS.register("loyalty", () -> new TqEffect(MobEffectCategory.BENEFICIAL, 0x2E86C1));

    private ModEffects() {}

    public static boolean loyal(LivingEntity entity) {
        return LOYALTY.getHolder().map(entity::hasEffect).orElse(false);
    }

    public static boolean royal(LivingEntity entity) {
        return ROYALTY.getHolder().map(entity::hasEffect).orElse(false);
    }

    public static class TqEffect extends MobEffect {
        public TqEffect(MobEffectCategory category, int color) {
            super(category, color);
        }
    }
}
