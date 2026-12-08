package net.torocraft.toroquest;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.torocraft.toroquest.item.ToroHelmetItem;
import net.torocraft.toroquest.item.TorchArrowItem;

import java.util.function.Supplier;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ToroQuest.MODID);

    public static final ArmorMaterial ROYAL = material("royal_armor", 36, new int[]{3, 6, 8, 3}, 25, 2f, () -> Ingredient.of(Items.DIAMOND));
    public static final ArmorMaterial REINFORCED = material("reinforced_diamondArmor", 30, new int[]{3, 6, 8, 3}, 5, 2f, () -> Ingredient.of(Items.DIAMOND));
    public static final ArmorMaterial TORO = material("toro_armor", 10, new int[]{2, 5, 4, 1}, 25, 0f, () -> Ingredient.of(ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(ToroQuest.MODID, "toro_leather"))));
    public static final ArmorMaterial SAMURAI = material("samurai_armor", 10, new int[]{3, 6, 8, 3}, 25, 0f, () -> Ingredient.of(ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(ToroQuest.MODID, "toro_leather"))));

    public static final RegistryObject<Item> TORO_LEATHER = ITEMS.register("toro_leather", () -> new Item(new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> OBSIDIAN_SWORD = ITEMS.register("obsidian_sword", () -> new SwordItem(TqTier.OBSIDIAN, 3, -2.6f, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> FIRE_SWORD = ITEMS.register("fire_sword", FireSword::new);
    public static final RegistryObject<Item> DIAMOND_BATTLE_AXE = ITEMS.register("diamond_battle_axe", () -> new AxeItem(Tiers.DIAMOND, 12.0f, -3.15f, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> IRON_BATTLE_AXE = ITEMS.register("iron_battle_axe", () -> new AxeItem(Tiers.IRON, 9.0f, -3.2f, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> SWORD_OF_PAIN = ITEMS.register("sword_of_pain", () -> new SwordItem(Tiers.IRON, 3, -2.4f, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> PICKAXE_OF_GREED = ITEMS.register("pickaxe_of_greed", () -> new PickaxeItem(Tiers.IRON, 1, -2.8f, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> SPICY_CHICKEN = ITEMS.register("spicy_chicken", SpicyChicken::new);
    public static final RegistryObject<Item> TORCH_ARROW = ITEMS.register("torch_arrow", () -> new TorchArrowItem(new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> TORO_SPAWNER = ITEMS.register("torospawnerblock", () -> new BlockItem(ModBlocks.TORO_SPAWNER.get(), new Item.Properties().tab(ModTabs.TAB)));

    public static final RegistryObject<Item> ROYAL_HELMET = armor("royal_helmet", ROYAL, EquipmentSlot.HEAD);
    public static final RegistryObject<Item> ROYAL_CHESTPLATE = armor("royal_chestplate", ROYAL, EquipmentSlot.CHEST);
    public static final RegistryObject<Item> ROYAL_LEGGINGS = armor("royal_leggings", ROYAL, EquipmentSlot.LEGS);
    public static final RegistryObject<Item> ROYAL_BOOTS = armor("royal_boots", ROYAL, EquipmentSlot.FEET);
    public static final RegistryObject<Item> REINFORCED_HELMET = armor("reinforced_diamond_helmet", REINFORCED, EquipmentSlot.HEAD);
    public static final RegistryObject<Item> REINFORCED_CHESTPLATE = armor("reinforced_diamond_chestplate", REINFORCED, EquipmentSlot.CHEST);
    public static final RegistryObject<Item> REINFORCED_LEGGINGS = armor("reinforced_diamond_leggings", REINFORCED, EquipmentSlot.LEGS);
    public static final RegistryObject<Item> REINFORCED_BOOTS = armor("reinforced_diamond_boots", REINFORCED, EquipmentSlot.FEET);
    public static final RegistryObject<Item> TORO_HELMET = ITEMS.register("toro_armor_helmet", () -> new ToroHelmetItem(TORO, EquipmentSlot.HEAD, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> TORO_CHESTPLATE = armor("toro_armor_chestplate", TORO, EquipmentSlot.CHEST);
    public static final RegistryObject<Item> TORO_LEGGINGS = armor("toro_armor_leggings", TORO, EquipmentSlot.LEGS);
    public static final RegistryObject<Item> TORO_BOOTS = armor("toro_armor_boots", TORO, EquipmentSlot.FEET);
    public static final RegistryObject<Item> SAMURAI_HELMET = armor("samurai_helmet", SAMURAI, EquipmentSlot.HEAD);
    public static final RegistryObject<Item> SAMURAI_CHESTPLATE = armor("samurai_chestplate", SAMURAI, EquipmentSlot.CHEST);
    public static final RegistryObject<Item> SAMURAI_LEGGINGS = armor("samurai_leggings", SAMURAI, EquipmentSlot.LEGS);
    public static final RegistryObject<Item> SAMURAI_BOOTS = armor("samurai_boots", SAMURAI, EquipmentSlot.FEET);

    public static final RegistryObject<Item> GUARD_SPAWN_EGG = egg("guard_spawn_egg", () -> ModEntities.GUARD.get(), 0xECA58C, 0x334455);
    public static final RegistryObject<Item> LORD_SPAWN_EGG = egg("village_lord_spawn_egg", () -> ModEntities.LORD.get(), 0xECA58C, 0xBA12C8);
    public static final RegistryObject<Item> SHOP_SPAWN_EGG = egg("shopkeeper_spawn_egg", () -> ModEntities.SHOPKEEPER.get(), 0x8B5A2B, 0xE0C090);
    public static final RegistryObject<Item> MAGE_SPAWN_EGG = egg("mage_spawn_egg", () -> ModEntities.MAGE.get(), 0x3B1D6E, 0xE74C3C);
    public static final RegistryObject<Item> SENTRY_SPAWN_EGG = egg("sentry_spawn_egg", () -> ModEntities.SENTRY.get(), 0x555555, 0xC0392B);
    public static final RegistryObject<Item> FUGITIVE_SPAWN_EGG = egg("fugitive_spawn_egg", () -> ModEntities.FUGITIVE.get(), 0x6B4F2A, 0x222222);
    public static final RegistryObject<Item> TORO_SPAWN_EGG = egg("toro_spawn_egg", () -> ModEntities.TORO.get(), 0x4A2C17, 0xC0392B);
    public static final RegistryObject<Item> BAT_SPAWN_EGG = egg("vampire_bat_spawn_egg", () -> ModEntities.VAMPIRE_BAT.get(), 0x1A1A1A, 0x8E1B1B);
    public static final RegistryObject<Item> EYE_SPAWN_EGG = egg("monolith_eye_spawn_egg", () -> ModEntities.MONOLITH_EYE.get(), 0x111111, 0x7D3C98);
    public static final RegistryObject<Item> BAS_SPAWN_EGG = egg("bas_spawn_egg", () -> ModEntities.BAS.get(), 0x2C2C2C, 0xF1C40F);
    public static final RegistryObject<Item> RAINBOW_GUARD_SPAWN_EGG = egg("rainbow_guard_spawn_egg", () -> ModEntities.RAINBOW_GUARD.get(), 0xFF66CC, 0x66CCFF);
    public static final RegistryObject<Item> RAINBOW_KING_SPAWN_EGG = egg("rainbow_king_spawn_egg", () -> ModEntities.RAINBOW_KING.get(), 0xFFD700, 0xFF66CC);

    private ModItems() {}

    private static RegistryObject<Item> armor(String name, ArmorMaterial material, EquipmentSlot type) {
        return ITEMS.register(name, () -> new ArmorItem(material, type, new Item.Properties().tab(ModTabs.TAB)));
    }

    private static RegistryObject<Item> egg(String name, Supplier<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> type, int base, int spots) {
        return ITEMS.register(name, () -> new ForgeSpawnEggItem(type, base, spots, new Item.Properties().tab(ModTabs.TAB)));
    }

    public static boolean isReinforced(ItemStack stack) {
        return stack.is(REINFORCED_HELMET.get()) || stack.is(REINFORCED_CHESTPLATE.get())
                || stack.is(REINFORCED_LEGGINGS.get()) || stack.is(REINFORCED_BOOTS.get());
    }

    private static ArmorMaterial material(String name, int factor, int[] defense, int enchant, float toughness, Supplier<Ingredient> repair) {
        return new ArmorMaterial() {
            @Override
            public int getDurabilityForSlot(EquipmentSlot type) {
                int base = switch (type) {
                    case FEET -> 13;
                    case LEGS -> 15;
                    case CHEST -> 16;
                    case HEAD -> 11;
                    default -> 0;
                };
                return base * factor;
            }

            @Override
            public int getDefenseForSlot(EquipmentSlot type) {
                return switch (type) {
                    case FEET -> defense[0];
                    case LEGS -> defense[1];
                    case CHEST -> defense[2];
                    case HEAD -> defense[3];
                    default -> 0;
                };
            }

            @Override
            public int getEnchantmentValue() { return enchant; }

            @Override
            public net.minecraft.sounds.SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_DIAMOND; }

            @Override
            public Ingredient getRepairIngredient() { return repair.get(); }

            @Override
            public String getName() { return ToroQuest.MODID + ":" + name; }

            @Override
            public float getToughness() { return toughness; }

            @Override
            public float getKnockbackResistance() { return 0; }
        };
    }

    public enum TqTier implements Tier {
        OBSIDIAN(3, 10, 10f, 16f, 12, () -> Ingredient.of(Items.OBSIDIAN)),
        FIRE(3, 1000, 8f, 5f, 20, () -> Ingredient.of(Items.MAGMA_CREAM));

        private final int level;
        private final int uses;
        private final float speed;
        private final float damage;
        private final int enchantment;
        private final Supplier<Ingredient> repair;

        TqTier(int level, int uses, float speed, float damage, int enchantment, Supplier<Ingredient> repair) {
            this.level = level;
            this.uses = uses;
            this.speed = speed;
            this.damage = damage;
            this.enchantment = enchantment;
            this.repair = repair;
        }

        @Override public int getUses() { return uses; }
        @Override public float getSpeed() { return speed; }
        @Override public float getAttackDamageBonus() { return damage; }
        @Override public int getLevel() { return level; }
        @Override public int getEnchantmentValue() { return enchantment; }
        @Override public Ingredient getRepairIngredient() { return repair.get(); }
    }

    public static final class FireSword extends SwordItem {
        public FireSword() {
            super(TqTier.FIRE, 3, -2.4f, new Item.Properties().tab(ModTabs.TAB));
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            target.setSecondsOnFire(8);
            return super.hurtEnemy(stack, target, attacker);
        }
    }

    public static final class SpicyChicken extends Item {
        public SpicyChicken() {
            super(new Item.Properties().tab(ModTabs.TAB).food(new FoodProperties.Builder().nutrition(8).saturationMod(0.8f).meat().build()));
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            ItemStack result = super.finishUsingItem(stack, level, entity);
            entity.setSecondsOnFire(6);
            entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0));
            return result;
        }
    }

    public static void tickReinforced(LivingEntity entity) {
        int pieces = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.ARMOR && isReinforced(entity.getItemBySlot(slot))) {
                pieces++;
            }
        }
        if (pieces > 0 && (entity.getEffect(MobEffects.MOVEMENT_SLOWDOWN) == null || entity.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getDuration() <= 20)) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, Math.min(2, pieces - 1), true, false));
        }
    }
}
