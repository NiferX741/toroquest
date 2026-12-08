package net.torocraft.toroquest;

import net.minecraft.util.SoundEvents;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Food;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemTier;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;
import net.torocraft.toroquest.item.ToroHelmetItem;
import net.torocraft.toroquest.item.TorchArrowItem;

import java.util.function.Supplier;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ToroQuest.MODID);

    public static final IArmorMaterial ROYAL = material("royal_armor", 36, new int[]{3, 6, 8, 3}, 25, 2f, () -> Ingredient.of(Items.DIAMOND));
    public static final IArmorMaterial REINFORCED = material("reinforced_diamond_armor", 30, new int[]{3, 6, 8, 3}, 5, 2f, () -> Ingredient.of(Items.DIAMOND));
    public static final IArmorMaterial TORO = material("toro_armor", 10, new int[]{2, 5, 4, 1}, 25, 0f, () -> Ingredient.of(ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation(ToroQuest.MODID, "toro_leather"))));
    public static final IArmorMaterial SAMURAI = material("samurai_armor", 10, new int[]{3, 6, 8, 3}, 25, 0f, () -> Ingredient.of(ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation(ToroQuest.MODID, "toro_leather"))));

    public static final RegistryObject<Item> TORO_LEATHER = ITEMS.register("toro_leather", () -> new Item(new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> OBSIDIAN_SWORD = ITEMS.register("obsidian_sword", () -> new SwordItem(TqTier.OBSIDIAN, 3, -2.6f, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> FIRE_SWORD = ITEMS.register("fire_sword", FireSword::new);
    public static final RegistryObject<Item> DIAMOND_BATTLE_AXE = ITEMS.register("diamond_battle_axe", () -> new AxeItem(ItemTier.DIAMOND, 12.0f, -3.15f, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> IRON_BATTLE_AXE = ITEMS.register("iron_battle_axe", () -> new AxeItem(ItemTier.IRON, 9.0f, -3.2f, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> SWORD_OF_PAIN = ITEMS.register("sword_of_pain", () -> new SwordItem(ItemTier.IRON, 3, -2.4f, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> PICKAXE_OF_GREED = ITEMS.register("pickaxe_of_greed", () -> new PickaxeItem(ItemTier.IRON, 1, -2.8f, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> SPICY_CHICKEN = ITEMS.register("spicy_chicken", SpicyChicken::new);
    public static final RegistryObject<Item> TORCH_ARROW = ITEMS.register("torch_arrow", () -> new TorchArrowItem(new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> TORO_SPAWNER = ITEMS.register("torospawnerblock", () -> new BlockItem(ModBlocks.TORO_SPAWNER.get(), new Item.Properties().tab(ModTabs.TAB)));

    public static final RegistryObject<Item> ROYAL_HELMET = armor("royal_helmet", ROYAL, EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> ROYAL_CHESTPLATE = armor("royal_chestplate", ROYAL, EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> ROYAL_LEGGINGS = armor("royal_leggings", ROYAL, EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> ROYAL_BOOTS = armor("royal_boots", ROYAL, EquipmentSlotType.FEET);
    public static final RegistryObject<Item> REINFORCED_HELMET = armor("reinforced_diamond_helmet", REINFORCED, EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> REINFORCED_CHESTPLATE = armor("reinforced_diamond_chestplate", REINFORCED, EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> REINFORCED_LEGGINGS = armor("reinforced_diamond_leggings", REINFORCED, EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> REINFORCED_BOOTS = armor("reinforced_diamond_boots", REINFORCED, EquipmentSlotType.FEET);
    public static final RegistryObject<Item> TORO_HELMET = ITEMS.register("toro_armor_helmet", () -> new ToroHelmetItem(TORO, EquipmentSlotType.HEAD, new Item.Properties().tab(ModTabs.TAB)));
    public static final RegistryObject<Item> TORO_CHESTPLATE = armor("toro_armor_chestplate", TORO, EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> TORO_LEGGINGS = armor("toro_armor_leggings", TORO, EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> TORO_BOOTS = armor("toro_armor_boots", TORO, EquipmentSlotType.FEET);
    public static final RegistryObject<Item> SAMURAI_HELMET = armor("samurai_helmet", SAMURAI, EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> SAMURAI_CHESTPLATE = armor("samurai_chestplate", SAMURAI, EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> SAMURAI_LEGGINGS = armor("samurai_leggings", SAMURAI, EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> SAMURAI_BOOTS = armor("samurai_boots", SAMURAI, EquipmentSlotType.FEET);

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

    private static RegistryObject<Item> armor(String name, IArmorMaterial material, EquipmentSlotType type) {
        return ITEMS.register(name, () -> new ArmorItem(material, type, new Item.Properties().tab(ModTabs.TAB)));
    }

    private static RegistryObject<Item> egg(String name, Supplier<net.minecraft.entity.EntityType<? extends net.minecraft.entity.MobEntity>> type, int base, int spots) {
        return ITEMS.register(name, () -> new ForgeSpawnEggItem(type, base, spots, new Item.Properties().tab(ModTabs.TAB)));
    }

    public static boolean isReinforced(ItemStack stack) {
        return stack.getItem() == REINFORCED_HELMET.get() || stack.getItem() == REINFORCED_CHESTPLATE.get()
                || stack.getItem() == REINFORCED_LEGGINGS.get() || stack.getItem() == REINFORCED_BOOTS.get();
    }

    private static IArmorMaterial material(String name, int factor, int[] defense, int enchant, float toughness, Supplier<Ingredient> repair) {
        return new IArmorMaterial() {
            @Override
            public int getDurabilityForSlot(EquipmentSlotType type) {
                int base = 0;
                if (type == EquipmentSlotType.FEET) base = 13;
                else if (type == EquipmentSlotType.LEGS) base = 15;
                else if (type == EquipmentSlotType.CHEST) base = 16;
                else if (type == EquipmentSlotType.HEAD) base = 11;
                return base * factor;
            }

            @Override
            public int getDefenseForSlot(EquipmentSlotType type) {
                if (type == EquipmentSlotType.FEET) return defense[0];
                if (type == EquipmentSlotType.LEGS) return defense[1];
                if (type == EquipmentSlotType.CHEST) return defense[2];
                if (type == EquipmentSlotType.HEAD) return defense[3];
                return 0;
            }

            @Override
            public int getEnchantmentValue() { return enchant; }

            @Override
            public net.minecraft.util.SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_DIAMOND; }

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

    public enum TqTier implements IItemTier {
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
            super(new Item.Properties().tab(ModTabs.TAB).food(new Food.Builder().nutrition(8).saturationMod(0.8f).meat().build()));
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, World level, LivingEntity entity) {
            ItemStack result = super.finishUsingItem(stack, level, entity);
            entity.setSecondsOnFire(6);
            entity.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 80, 0));
            return result;
        }
    }

    public static void tickReinforced(LivingEntity entity) {
        int pieces = 0;
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            if (slot.getType() == EquipmentSlotType.Group.ARMOR && isReinforced(entity.getItemBySlot(slot))) {
                pieces++;
            }
        }
        if (pieces > 0 && (entity.getEffect(Effects.MOVEMENT_SLOWDOWN) == null || entity.getEffect(Effects.MOVEMENT_SLOWDOWN).getDuration() <= 20)) {
            entity.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 80, Math.min(2, pieces - 1), true, false));
        }
    }
}
