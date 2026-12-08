package net.torocraft.toroquest.entity;

import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.Blocks;
import net.torocraft.toroquest.ModItems;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.ReputationLevel;

/** The original shop lists: one set of goods per civilization, unlocked by reputation. */
public final class ShopTrades {
    private ShopTrades() {}

    public static MerchantOffers build(CivilizationType civ, ReputationLevel rep) {
        MerchantOffers offers = new MerchantOffers();
        if (civ == null || rep == null || !rep.canTrade()) {
            return offers;
        }
        switch (civ) {
            case SUN: sun(offers, rep); break;
            case MOON: moon(offers, rep); break;
            case EARTH: earth(offers, rep); break;
            case WATER: water(offers, rep); break;
            case WIND: wind(offers, rep); break;
            case FIRE: fire(offers, rep); break;
        }
        return offers;
    }

    private static void sun(MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(5), sword(Items.IRON_SWORD, "Svarog Sword", Enchantments.SMITE, 1, Enchantments.SHARPNESS, 1));
        trade(offers, rep.adjustPrice(10), sword(Items.IRON_SWORD, "Sol Sword", Enchantments.SMITE, 3, Enchantments.SHARPNESS, 3));
        trade(offers, rep.adjustPrice(20), sword(Items.DIAMOND_SWORD, "Helios Sword", Enchantments.SMITE, 2, Enchantments.SHARPNESS, 2));
        trade(offers, rep.adjustPrice(30), sword(Items.DIAMOND_SWORD, "Amaterasu Sword", Enchantments.SMITE, 3, Enchantments.SHARPNESS, 3));
        trade(offers, rep.adjustPrice(40), sword(Items.DIAMOND_SWORD, "Ra Sword", Enchantments.SMITE, 5, Enchantments.SHARPNESS, 5, Enchantments.MENDING, 1));
        trade(offers, rep.adjustPrice(3), book(null, Enchantments.BLAST_PROTECTION, 1));
        trade(offers, rep.adjustPrice(6), book(null, Enchantments.BLAST_PROTECTION, 2));
        trade(offers, rep.adjustPrice(9), book(null, Enchantments.BLAST_PROTECTION, 3));
        trade(offers, rep.adjustPrice(15), book(null, Enchantments.BLAST_PROTECTION, 4));
        if (rep.isAllyOrBetter()) {
            trade(offers, new ItemStack(Items.DIAMOND, 3), emeralds(rep.adjustPrice(5)), new ItemStack(ModItems.DIAMOND_BATTLE_AXE.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 5), emeralds(5), new ItemStack(ModItems.SAMURAI_HELMET.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 7), emeralds(5), new ItemStack(ModItems.SAMURAI_LEGGINGS.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 4), emeralds(5), new ItemStack(ModItems.SAMURAI_BOOTS.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 8), emeralds(5), new ItemStack(ModItems.SAMURAI_CHESTPLATE.get()));
        }
    }

    private static void moon(MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(5), sword(Items.IRON_SWORD, "Moon Sword I", Enchantments.SMITE, 1, Enchantments.BANE_OF_ARTHROPODS, 1));
        trade(offers, rep.adjustPrice(10), sword(Items.IRON_SWORD, "Moon Sword II", Enchantments.SHARPNESS, 1, Enchantments.SMITE, 2, Enchantments.BANE_OF_ARTHROPODS, 2));
        trade(offers, rep.adjustPrice(20), sword(Items.DIAMOND_SWORD, "Moon Sword III", Enchantments.SHARPNESS, 1, Enchantments.SMITE, 2, Enchantments.BANE_OF_ARTHROPODS, 2));
        trade(offers, rep.adjustPrice(30), sword(Items.DIAMOND_SWORD, "Moon Sword IV", Enchantments.SHARPNESS, 2, Enchantments.SMITE, 4, Enchantments.BANE_OF_ARTHROPODS, 4));
        trade(offers, rep.adjustPrice(5), armor(Items.LEATHER_CHESTPLATE, "Moon Chestplate I", Enchantments.THORNS, 1));
        trade(offers, rep.adjustPrice(10), armor(Items.LEATHER_CHESTPLATE, "Moon Chestplate II", Enchantments.ALL_DAMAGE_PROTECTION, 1, Enchantments.THORNS, 4));
        trade(offers, rep.adjustPrice(20), armor(Items.DIAMOND_CHESTPLATE, "Moon Chestplate III", Enchantments.ALL_DAMAGE_PROTECTION, 1, Enchantments.THORNS, 1));
        trade(offers, rep.adjustPrice(30), armor(Items.DIAMOND_CHESTPLATE, "Moon Chestplate IV", Enchantments.ALL_DAMAGE_PROTECTION, 2, Enchantments.THORNS, 3));
        trade(offers, rep.adjustPrice(40), armor(Items.DIAMOND_CHESTPLATE, "Moon Chestplate V", Enchantments.ALL_DAMAGE_PROTECTION, 4, Enchantments.THORNS, 4, Enchantments.MENDING, 1));
        if (rep.isFriendOrBetter()) {
            trade(offers, emeralds(rep.adjustPrice(5)), new ItemStack(Items.QUARTZ, 20), new ItemStack(ModItems.PICKAXE_OF_GREED.get()));
            trade(offers, emeralds(rep.adjustPrice(5)), new ItemStack(Items.QUARTZ, 20), new ItemStack(ModItems.SWORD_OF_PAIN.get()));
        }
        if (rep.isAllyOrBetter()) {
            trade(offers, emeralds(rep.adjustPrice(5)), new ItemStack(Blocks.OBSIDIAN, 3), new ItemStack(ModItems.OBSIDIAN_SWORD.get()));
        }
    }

    private static void earth(MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(5), tool(Items.IRON_PICKAXE, "Zeme Pickaxe", Enchantments.BLOCK_EFFICIENCY, 1));
        trade(offers, rep.adjustPrice(10), tool(Items.IRON_PICKAXE, "Demeter Pickaxe", Enchantments.BLOCK_EFFICIENCY, 3));
        trade(offers, rep.adjustPrice(20), tool(Items.DIAMOND_PICKAXE, "Terra Pickaxe", Enchantments.BLOCK_EFFICIENCY, 1, Enchantments.UNBREAKING, 1));
        trade(offers, rep.adjustPrice(30), tool(Items.DIAMOND_PICKAXE, "Gaea Pickaxe", Enchantments.BLOCK_EFFICIENCY, 3, Enchantments.UNBREAKING, 2, Enchantments.BLOCK_FORTUNE, 1));
        trade(offers, rep.adjustPrice(40), tool(Items.DIAMOND_PICKAXE, "Paul's Prick", Enchantments.BLOCK_EFFICIENCY, 5, Enchantments.UNBREAKING, 3, Enchantments.BLOCK_FORTUNE, 3));
        trade(offers, rep.adjustPrice(9), book(null, Enchantments.SILK_TOUCH, 1));
        if (rep.isAllyOrBetter()) {
            trade(offers, new ItemStack(Items.DIAMOND, 3), emeralds(rep.adjustPrice(5)), new ItemStack(ModItems.DIAMOND_BATTLE_AXE.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 5), emeralds(5), new ItemStack(ModItems.TORO_HELMET.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 7), emeralds(5), new ItemStack(ModItems.TORO_LEGGINGS.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 4), emeralds(5), new ItemStack(ModItems.TORO_BOOTS.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 8), emeralds(5), new ItemStack(ModItems.TORO_CHESTPLATE.get()));
        }
    }

    private static void water(MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(5), armor(Items.LEATHER_BOOTS, "Delphin Boots", Enchantments.DEPTH_STRIDER, 1));
        trade(offers, rep.adjustPrice(10), armor(Items.LEATHER_BOOTS, "Brizo Boots", Enchantments.DEPTH_STRIDER, 4, Enchantments.ALL_DAMAGE_PROTECTION, 1));
        trade(offers, rep.adjustPrice(20), armor(Items.DIAMOND_BOOTS, "Charybdis Boots", Enchantments.ALL_DAMAGE_PROTECTION, 1, Enchantments.DEPTH_STRIDER, 2));
        trade(offers, rep.adjustPrice(30), armor(Items.DIAMOND_BOOTS, "Oceanus Boots", Enchantments.ALL_DAMAGE_PROTECTION, 2, Enchantments.DEPTH_STRIDER, 4));
        trade(offers, rep.adjustPrice(40), armor(Items.DIAMOND_BOOTS, "Poseidon Boots", Enchantments.ALL_DAMAGE_PROTECTION, 4, Enchantments.DEPTH_STRIDER, 4, Enchantments.MENDING, 1));
        trade(offers, rep.adjustPrice(5), armor(Items.LEATHER_HELMET, "Delphin Helmet", Enchantments.AQUA_AFFINITY, 1));
        trade(offers, rep.adjustPrice(10), armor(Items.LEATHER_HELMET, "Brizo Helmet", Enchantments.RESPIRATION, 2, Enchantments.AQUA_AFFINITY, 4));
        trade(offers, rep.adjustPrice(20), armor(Items.DIAMOND_HELMET, "Charybdis Helmet", Enchantments.ALL_DAMAGE_PROTECTION, 1, Enchantments.AQUA_AFFINITY, 2, Enchantments.RESPIRATION, 2));
        trade(offers, rep.adjustPrice(30), armor(Items.DIAMOND_HELMET, "Oceanus Helmet", Enchantments.ALL_DAMAGE_PROTECTION, 2, Enchantments.AQUA_AFFINITY, 4, Enchantments.RESPIRATION, 4));
        trade(offers, rep.adjustPrice(40), armor(Items.DIAMOND_HELMET, "Poseidon Helmet", Enchantments.ALL_DAMAGE_PROTECTION, 4, Enchantments.AQUA_AFFINITY, 4, Enchantments.RESPIRATION, 4, Enchantments.MENDING, 1));
        if (rep.isAllyOrBetter()) {
            trade(offers, new ItemStack(Items.DIAMOND, 3), emeralds(rep.adjustPrice(5)), new ItemStack(ModItems.DIAMOND_BATTLE_AXE.get()));
            trade(offers, rep.adjustPrice(25), tool(Items.FISHING_ROD, "Lo Chang's Rod", Enchantments.FISHING_LUCK, 4, Enchantments.UNBREAKING, 4, Enchantments.FISHING_SPEED, 4));
        }
    }

    private static void wind(MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(15), sword(Items.IRON_SWORD, null, Enchantments.KNOCKBACK, 1));
        trade(offers, rep.adjustPrice(30), sword(Items.DIAMOND_SWORD, null, Enchantments.KNOCKBACK, 2));
        trade(offers, rep.adjustPrice(15), tool(Items.BOW, null, Enchantments.PUNCH_ARROWS, 1));
        trade(offers, rep.adjustPrice(30), tool(Items.BOW, null, Enchantments.PUNCH_ARROWS, 2, Enchantments.POWER_ARROWS, 1));
        trade(offers, rep.adjustPrice(5), armor(Items.LEATHER_BOOTS, "Wind Boots I", Enchantments.FALL_PROTECTION, 1));
        trade(offers, rep.adjustPrice(10), armor(Items.LEATHER_BOOTS, "Wind Boots II", Enchantments.FALL_PROTECTION, 4, Enchantments.ALL_DAMAGE_PROTECTION, 1));
        trade(offers, rep.adjustPrice(20), armor(Items.DIAMOND_BOOTS, "Wind Boots III", Enchantments.ALL_DAMAGE_PROTECTION, 1, Enchantments.FALL_PROTECTION, 2));
        trade(offers, rep.adjustPrice(30), armor(Items.DIAMOND_BOOTS, "Wind Boots IV", Enchantments.ALL_DAMAGE_PROTECTION, 2, Enchantments.FALL_PROTECTION, 4));
        trade(offers, rep.adjustPrice(40), armor(Items.DIAMOND_BOOTS, "Wind Boots V", Enchantments.ALL_DAMAGE_PROTECTION, 4, Enchantments.FALL_PROTECTION, 4, Enchantments.MENDING, 1));
        if (rep.isAllyOrBetter()) {
            trade(offers, new ItemStack(Items.DIAMOND, 3), emeralds(rep.adjustPrice(5)), new ItemStack(ModItems.DIAMOND_BATTLE_AXE.get()));
            trade(offers, new ItemStack(Items.DIAMOND, 5), emeralds(5), new ItemStack(ModItems.ROYAL_HELMET.get()));
            trade(offers, new ItemStack(Items.DIAMOND, 7), emeralds(5), new ItemStack(ModItems.ROYAL_LEGGINGS.get()));
            trade(offers, new ItemStack(Items.DIAMOND, 4), emeralds(5), new ItemStack(ModItems.ROYAL_BOOTS.get()));
            trade(offers, new ItemStack(Items.DIAMOND, 8), emeralds(5), new ItemStack(ModItems.ROYAL_CHESTPLATE.get()));
        }
    }

    private static void fire(MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(5), sword(Items.IRON_SWORD, "Logi Sword", Enchantments.FIRE_ASPECT, 1));
        trade(offers, rep.adjustPrice(10), sword(Items.IRON_SWORD, "Vulcan Sword", Enchantments.FIRE_ASPECT, 2));
        trade(offers, rep.adjustPrice(20), sword(Items.DIAMOND_SWORD, "Agni Sword", Enchantments.FIRE_ASPECT, 1));
        trade(offers, rep.adjustPrice(30), sword(Items.DIAMOND_SWORD, "Hephaestus Sword", Enchantments.FIRE_ASPECT, 2));
        trade(offers, rep.adjustPrice(40), sword(Items.DIAMOND_SWORD, "Apollo Sword", Enchantments.SHARPNESS, 2, Enchantments.FIRE_ASPECT, 2, Enchantments.MENDING, 1));
        trade(offers, rep.adjustPrice(7), tool(Items.BOW, "Agni Bow", Enchantments.FLAMING_ARROWS, 1));
        trade(offers, rep.adjustPrice(15), tool(Items.BOW, "Apollo Bow", Enchantments.POWER_ARROWS, 5, Enchantments.FLAMING_ARROWS, 1));
        trade(offers, rep.adjustPrice(3), book("Fire Protection I", Enchantments.FIRE_PROTECTION, 1));
        trade(offers, rep.adjustPrice(6), book("Fire Protection II", Enchantments.FIRE_PROTECTION, 2));
        trade(offers, rep.adjustPrice(9), book("Fire Protection III", Enchantments.FIRE_PROTECTION, 3));
        trade(offers, rep.adjustPrice(15), book("Fire Protection IV", Enchantments.FIRE_PROTECTION, 4));
        trade(offers, rep.adjustPrice(20), book("Fire Protection V", Enchantments.FIRE_PROTECTION, 5));
        if (rep.isFriendOrBetter()) {
            trade(offers, emeralds(rep.adjustPrice(4)), new ItemStack(Items.CHICKEN), new ItemStack(ModItems.SPICY_CHICKEN.get()));
        }
        if (rep.isAllyOrBetter()) {
            trade(offers, emeralds(rep.adjustPrice(5)), new ItemStack(Blocks.MAGMA_BLOCK, 3), new ItemStack(ModItems.FIRE_SWORD.get()));
        }
    }

    private static ItemStack emeralds(int count) {
        return new ItemStack(Items.EMERALD, Math.max(1, count));
    }

    private static void trade(MerchantOffers offers, int price, ItemStack result) {
        offers.add(new MerchantOffer(emeralds(price), result, 12, 4, 0.05F));
    }

    private static void trade(MerchantOffers offers, ItemStack cost, ItemStack extra, ItemStack result) {
        offers.add(new MerchantOffer(cost, extra, result, 0, 12, 4, 0.05F));
    }

    private static ItemStack sword(Item item, String name, Enchantment a, int al) {
        return enchant(item, name, a, al);
    }

    private static ItemStack sword(Item item, String name, Enchantment a, int al, Enchantment b, int bl) {
        return enchant(enchant(item, name, a, al), b, bl);
    }

    private static ItemStack sword(Item item, String name, Enchantment a, int al, Enchantment b, int bl, Enchantment c, int cl) {
        return enchant(sword(item, name, a, al, b, bl), c, cl);
    }

    private static ItemStack tool(Item item, String name, Enchantment a, int al) {
        return sword(item, name, a, al);
    }

    private static ItemStack tool(Item item, String name, Enchantment a, int al, Enchantment b, int bl) {
        return sword(item, name, a, al, b, bl);
    }

    private static ItemStack tool(Item item, String name, Enchantment a, int al, Enchantment b, int bl, Enchantment c, int cl) {
        return sword(item, name, a, al, b, bl, c, cl);
    }

    private static ItemStack armor(Item item, String name, Enchantment a, int al) {
        return sword(item, name, a, al);
    }

    private static ItemStack armor(Item item, String name, Enchantment a, int al, Enchantment b, int bl) {
        return sword(item, name, a, al, b, bl);
    }

    private static ItemStack armor(Item item, String name, Enchantment a, int al, Enchantment b, int bl, Enchantment c, int cl) {
        return sword(item, name, a, al, b, bl, c, cl);
    }

    private static ItemStack armor(Item item, String name, Enchantment a, int al, Enchantment b, int bl, Enchantment c, int cl, Enchantment d, int dl) {
        return enchant(armor(item, name, a, al, b, bl, c, cl), d, dl);
    }

    private static ItemStack enchant(Item item, String name, Enchantment enchantment, int level) {
        ItemStack stack = new ItemStack(item);
        if (name != null) {
            stack.setHoverName(new TextComponent(name));
        }
        stack.enchant(enchantment, level);
        return stack;
    }

    private static ItemStack enchant(ItemStack stack, Enchantment enchantment, int level) {
        stack.enchant(enchantment, level);
        return stack;
    }

    private static ItemStack book(String name, Enchantment enchantment, int level) {
        ItemStack stack = new ItemStack(Items.ENCHANTED_BOOK);
        if (name != null) {
            stack.setHoverName(new TextComponent(name));
        }
        EnchantedBookItem.addEnchantment(stack, new EnchantmentInstance(enchantment, level));
        return stack;
    }
}
