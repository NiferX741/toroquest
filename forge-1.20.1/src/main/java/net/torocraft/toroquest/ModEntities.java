package net.torocraft.toroquest;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.torocraft.toroquest.entity.BasEntity;
import net.torocraft.toroquest.entity.FugitiveEntity;
import net.torocraft.toroquest.entity.GuardEntity;
import net.torocraft.toroquest.entity.LordEntity;
import net.torocraft.toroquest.entity.MageEntity;
import net.torocraft.toroquest.entity.MonolithEyeEntity;
import net.torocraft.toroquest.entity.RainbowGuardEntity;
import net.torocraft.toroquest.entity.RainbowKingEntity;
import net.torocraft.toroquest.entity.SentryEntity;
import net.torocraft.toroquest.entity.ShopkeeperEntity;
import net.torocraft.toroquest.entity.ToroEntity;
import net.torocraft.toroquest.entity.TorchArrow;
import net.torocraft.toroquest.entity.VampireBatEntity;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ToroQuest.MODID);

    public static final RegistryObject<EntityType<GuardEntity>> GUARD = register("guard", GuardEntity::new, 0.6f, 1.95f);
    public static final RegistryObject<EntityType<LordEntity>> LORD = register("village_lord", LordEntity::new, 0.6f, 1.95f);
    public static final RegistryObject<EntityType<ShopkeeperEntity>> SHOPKEEPER = register("shopkeeper", ShopkeeperEntity::new, 0.6f, 1.95f);
    public static final RegistryObject<EntityType<MageEntity>> MAGE = register("mage", MageEntity::new, 0.6f, 1.95f);
    public static final RegistryObject<EntityType<SentryEntity>> SENTRY = register("sentry", SentryEntity::new, 0.6f, 1.95f);
    public static final RegistryObject<EntityType<FugitiveEntity>> FUGITIVE = register("fugitive", FugitiveEntity::new, 0.6f, 1.95f);
    public static final RegistryObject<EntityType<ToroEntity>> TORO = register("toro", ToroEntity::new, 1.4f, 1.6f);
    public static final RegistryObject<EntityType<VampireBatEntity>> VAMPIRE_BAT = register("vampire_bat", VampireBatEntity::new, 0.5f, 0.9f);
    public static final RegistryObject<EntityType<MonolithEyeEntity>> MONOLITH_EYE = register("monolith_eye", MonolithEyeEntity::new, 1.2f, 1.2f);
    public static final RegistryObject<EntityType<BasEntity>> BAS = register("bas", BasEntity::new, 0.7f, 2.2f);
    public static final RegistryObject<EntityType<RainbowGuardEntity>> RAINBOW_GUARD = register("rainbow_guard", RainbowGuardEntity::new, 0.6f, 1.95f);
    public static final RegistryObject<EntityType<RainbowKingEntity>> RAINBOW_KING = register("rainbow_king", RainbowKingEntity::new, 0.6f, 2.1f);
    public static final RegistryObject<EntityType<TorchArrow>> TORCH_ARROW = ENTITIES.register("torch_arrow", () -> EntityType.Builder.<TorchArrow>of(TorchArrow::new, MobCategory.MISC)
            .sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(20).build(ToroQuest.MODID + ":torch_arrow"));

    private ModEntities() {}

    private static <T extends net.minecraft.world.entity.Mob> RegistryObject<EntityType<T>> register(String name, EntityType.EntityFactory<T> factory, float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.CREATURE)
                .sized(width, height)
                .clientTrackingRange(10)
                .build(ToroQuest.MODID + ":" + name));
    }

    public static void attributes(EntityAttributeCreationEvent event) {
        put(event, GUARD, GuardEntity.createAttributes());
        put(event, LORD, LordEntity.createAttributes());
        put(event, SHOPKEEPER, ShopkeeperEntity.createAttributes());
        put(event, MAGE, MageEntity.createAttributes());
        put(event, SENTRY, SentryEntity.createAttributes());
        put(event, FUGITIVE, FugitiveEntity.createAttributes());
        put(event, TORO, ToroEntity.createAttributes());
        put(event, VAMPIRE_BAT, VampireBatEntity.createAttributes());
        put(event, MONOLITH_EYE, MonolithEyeEntity.createAttributes());
        put(event, BAS, BasEntity.createAttributes());
        put(event, RAINBOW_GUARD, RainbowGuardEntity.createAttributes());
        put(event, RAINBOW_KING, RainbowKingEntity.createAttributes());
    }

    private static <T extends net.minecraft.world.entity.LivingEntity> void put(EntityAttributeCreationEvent event, RegistryObject<EntityType<T>> type, AttributeSupplier.Builder builder) {
        event.put(type.get(), builder.build());
    }

    public static void scale(net.minecraft.world.entity.LivingEntity entity, double health, double damage) {
        if (entity.getAttribute(Attributes.MAX_HEALTH) != null) {
            entity.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
            entity.setHealth(entity.getMaxHealth());
        }
        if (damage > 0 && entity.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            entity.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(damage);
        }
    }
}
