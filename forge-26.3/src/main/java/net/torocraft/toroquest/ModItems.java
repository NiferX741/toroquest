package net.torocraft.toroquest;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.torocraft.toroquest.item.ToroHelmetItem;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ToroQuest.MODID);

    private static final ToolMaterial OBSIDIAN = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 10, 10f, 16f, 12, tag("repair_obsidian"));
    private static final ToolMaterial FIRE = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1000, 8f, 5f, 20, tag("repair_magma"));

    private static final ArmorMaterial ROYAL = armor(36, new int[]{3, 6, 8, 3}, 25, 2f, "repair_diamond", EquipmentAssets.DIAMOND);
    private static final ArmorMaterial REINFORCED = armor(30, new int[]{3, 6, 8, 3}, 5, 2f, "repair_diamond", EquipmentAssets.DIAMOND);
    private static final ResourceKey<EquipmentAsset> TORO_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(ToroQuest.MODID, "toro_armor"));
    private static final ArmorMaterial TORO = armor(10, new int[]{2, 5, 4, 1}, 25, 0f, "repair_toro_leather", TORO_ASSET);
    private static final ArmorMaterial SAMURAI = armor(10, new int[]{3, 6, 8, 3}, 25, 0f, "repair_toro_leather", EquipmentAssets.IRON);

    public static final RegistryObject<Item> TORO_LEATHER = ITEMS.register("toro_leather", () -> new Item(props("toro_leather")));
    public static final RegistryObject<Item> OBSIDIAN_SWORD = ITEMS.register("obsidian_sword", () -> new Item(props("obsidian_sword").sword(OBSIDIAN, 3, -2.6f)));
    public static final RegistryObject<Item> FIRE_SWORD = ITEMS.register("fire_sword", FireSword::new);
    public static final RegistryObject<Item> DIAMOND_BATTLE_AXE = ITEMS.register("diamond_battle_axe", () -> new Item(props("diamond_battle_axe").axe(ToolMaterial.DIAMOND, 12.0f, -3.15f)));
    public static final RegistryObject<Item> IRON_BATTLE_AXE = ITEMS.register("iron_battle_axe", () -> new Item(props("iron_battle_axe").axe(ToolMaterial.IRON, 9.0f, -3.2f)));
    public static final RegistryObject<Item> SWORD_OF_PAIN = ITEMS.register("sword_of_pain", () -> new Item(props("sword_of_pain").sword(ToolMaterial.IRON, 3, -2.4f)));
    public static final RegistryObject<Item> PICKAXE_OF_GREED = ITEMS.register("pickaxe_of_greed", () -> new Item(props("pickaxe_of_greed").pickaxe(ToolMaterial.IRON, 1, -2.8f)));
    public static final RegistryObject<Item> SPICY_CHICKEN = ITEMS.register("spicy_chicken", SpicyChicken::new);

    public static final RegistryObject<Item> ROYAL_HELMET = piece("royal_helmet", ROYAL, ArmorType.HELMET);
    public static final RegistryObject<Item> ROYAL_CHESTPLATE = piece("royal_chestplate", ROYAL, ArmorType.CHESTPLATE);
    public static final RegistryObject<Item> ROYAL_LEGGINGS = piece("royal_leggings", ROYAL, ArmorType.LEGGINGS);
    public static final RegistryObject<Item> ROYAL_BOOTS = piece("royal_boots", ROYAL, ArmorType.BOOTS);
    public static final RegistryObject<Item> REINFORCED_HELMET = piece("reinforced_diamond_helmet", REINFORCED, ArmorType.HELMET);
    public static final RegistryObject<Item> REINFORCED_CHESTPLATE = piece("reinforced_diamond_chestplate", REINFORCED, ArmorType.CHESTPLATE);
    public static final RegistryObject<Item> REINFORCED_LEGGINGS = piece("reinforced_diamond_leggings", REINFORCED, ArmorType.LEGGINGS);
    public static final RegistryObject<Item> REINFORCED_BOOTS = piece("reinforced_diamond_boots", REINFORCED, ArmorType.BOOTS);
    public static final RegistryObject<Item> TORO_HELMET = ITEMS.register("toro_armor_helmet", () -> new ToroHelmetItem(props("toro_armor_helmet").humanoidArmor(TORO, ArmorType.HELMET)));
    public static final RegistryObject<Item> TORO_CHESTPLATE = piece("toro_armor_chestplate", TORO, ArmorType.CHESTPLATE);
    public static final RegistryObject<Item> TORO_LEGGINGS = piece("toro_armor_leggings", TORO, ArmorType.LEGGINGS);
    public static final RegistryObject<Item> TORO_BOOTS = piece("toro_armor_boots", TORO, ArmorType.BOOTS);
    public static final RegistryObject<Item> SAMURAI_HELMET = piece("samurai_helmet", SAMURAI, ArmorType.HELMET);
    public static final RegistryObject<Item> SAMURAI_CHESTPLATE = piece("samurai_chestplate", SAMURAI, ArmorType.CHESTPLATE);
    public static final RegistryObject<Item> SAMURAI_LEGGINGS = piece("samurai_leggings", SAMURAI, ArmorType.LEGGINGS);
    public static final RegistryObject<Item> SAMURAI_BOOTS = piece("samurai_boots", SAMURAI, ArmorType.BOOTS);

    public static final RegistryObject<Item> GUARD_SPAWN_EGG = egg("guard_spawn_egg", () -> ModEntities.GUARD.get());
    public static final RegistryObject<Item> LORD_SPAWN_EGG = egg("village_lord_spawn_egg", () -> ModEntities.LORD.get());
    public static final RegistryObject<Item> SHOP_SPAWN_EGG = egg("shopkeeper_spawn_egg", () -> ModEntities.SHOPKEEPER.get());
    public static final RegistryObject<Item> MAGE_SPAWN_EGG = egg("mage_spawn_egg", () -> ModEntities.MAGE.get());
    public static final RegistryObject<Item> SENTRY_SPAWN_EGG = egg("sentry_spawn_egg", () -> ModEntities.SENTRY.get());
    public static final RegistryObject<Item> FUGITIVE_SPAWN_EGG = egg("fugitive_spawn_egg", () -> ModEntities.FUGITIVE.get());
    public static final RegistryObject<Item> TORO_SPAWN_EGG = egg("toro_spawn_egg", () -> ModEntities.TORO.get());
    public static final RegistryObject<Item> BAT_SPAWN_EGG = egg("vampire_bat_spawn_egg", () -> ModEntities.VAMPIRE_BAT.get());
    public static final RegistryObject<Item> EYE_SPAWN_EGG = egg("monolith_eye_spawn_egg", () -> ModEntities.MONOLITH_EYE.get());
    public static final RegistryObject<Item> BAS_SPAWN_EGG = egg("bas_spawn_egg", () -> ModEntities.BAS.get());
    public static final RegistryObject<Item> RAINBOW_GUARD_SPAWN_EGG = egg("rainbow_guard_spawn_egg", () -> ModEntities.RAINBOW_GUARD.get());
    public static final RegistryObject<Item> RAINBOW_KING_SPAWN_EGG = egg("rainbow_king_spawn_egg", () -> ModEntities.RAINBOW_KING.get());

    private ModItems() {}

    private static RegistryObject<Item> piece(String name, ArmorMaterial material, ArmorType type) {
        return ITEMS.register(name, () -> new Item(props(name).humanoidArmor(material, type)));
    }

    private static RegistryObject<Item> egg(String name, Supplier<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> type) {
        return ITEMS.register(name, () -> new SpawnEggItem(props(name).spawnEgg(type.get())));
    }

    private static Item.Properties props(String name) {
        return new Item.Properties().setId(ITEMS.key(name));
    }

    public static boolean isReinforced(ItemStack stack) {
        return stack.is(REINFORCED_HELMET.get()) || stack.is(REINFORCED_CHESTPLATE.get())
                || stack.is(REINFORCED_LEGGINGS.get()) || stack.is(REINFORCED_BOOTS.get());
    }

    private static TagKey<Item> tag(String path) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ToroQuest.MODID, path));
    }

    private static ArmorMaterial armor(int factor, int[] defense, int enchant, float toughness, String repair, ResourceKey<EquipmentAsset> asset) {
        Map<ArmorType, Integer> points = new EnumMap<>(ArmorType.class);
        points.put(ArmorType.BOOTS, defense[0]);
        points.put(ArmorType.LEGGINGS, defense[1]);
        points.put(ArmorType.CHESTPLATE, defense[2]);
        points.put(ArmorType.HELMET, defense[3]);
        points.put(ArmorType.BODY, defense[2]);
        return new ArmorMaterial(factor, points, enchant, SoundEvents.ARMOR_EQUIP_DIAMOND, toughness, 0f, tag(repair), asset);
    }

    public static final class FireSword extends Item {
        public FireSword() {
            super(props("fire_sword").sword(FIRE, 3, -2.4f));
        }

        @Override
        public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            target.igniteForSeconds(8);
            super.hurtEnemy(stack, target, attacker);
        }
    }

    public static final class SpicyChicken extends Item {
        public SpicyChicken() {
            super(props("spicy_chicken").food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.8f).build()));
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            ItemStack result = super.finishUsingItem(stack, level, entity);
            entity.igniteForSeconds(6);
            entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0));
            return result;
        }
    }

    public static void tickReinforced(LivingEntity entity) {
        int pieces = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.isArmor() && isReinforced(entity.getItemBySlot(slot))) {
                pieces++;
            }
        }
        if (pieces > 0 && (entity.getEffect(MobEffects.SLOWNESS) == null || entity.getEffect(MobEffects.SLOWNESS).getDuration() <= 20)) {
            entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, Math.min(2, pieces - 1), true, false));
        }
    }
}
