package net.torocraft.toroquest.entity;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.Blocks;
import net.torocraft.toroquest.ModItems;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.ReputationLevel;

import java.util.Optional;

/** The original shop lists: one set of goods per civilization, unlocked by reputation. */
public final class ShopTrades {
    private ShopTrades() {}

    public static MerchantOffers build(ServerLevel level, CivilizationType civ, ReputationLevel rep) {
        MerchantOffers offers = new MerchantOffers();
        if (civ == null || rep == null || !rep.canTrade()) {
            return offers;
        }
        switch (civ) {
            case SUN -> sun(level, offers, rep);
            case MOON -> moon(level, offers, rep);
            case EARTH -> earth(level, offers, rep);
            case WATER -> water(level, offers, rep);
            case WIND -> wind(level, offers, rep);
            case FIRE -> fire(level, offers, rep);
        }
        return offers;
    }

    private static void sun(ServerLevel level, MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(5), sword(level, Items.IRON_SWORD, "Svarog Sword", Enchantments.SMITE, 1, Enchantments.SHARPNESS, 1));
        trade(offers, rep.adjustPrice(10), sword(level, Items.IRON_SWORD, "Sol Sword", Enchantments.SMITE, 3, Enchantments.SHARPNESS, 3));
        trade(offers, rep.adjustPrice(20), sword(level, Items.DIAMOND_SWORD, "Helios Sword", Enchantments.SMITE, 2, Enchantments.SHARPNESS, 2));
        trade(offers, rep.adjustPrice(30), sword(level, Items.DIAMOND_SWORD, "Amaterasu Sword", Enchantments.SMITE, 3, Enchantments.SHARPNESS, 3));
        trade(offers, rep.adjustPrice(40), sword(level, Items.DIAMOND_SWORD, "Ra Sword", Enchantments.SMITE, 5, Enchantments.SHARPNESS, 5, Enchantments.MENDING, 1));
        trade(offers, rep.adjustPrice(3), book(level, null, Enchantments.BLAST_PROTECTION, 1));
        trade(offers, rep.adjustPrice(6), book(level, null, Enchantments.BLAST_PROTECTION, 2));
        trade(offers, rep.adjustPrice(9), book(level, null, Enchantments.BLAST_PROTECTION, 3));
        trade(offers, rep.adjustPrice(15), book(level, null, Enchantments.BLAST_PROTECTION, 4));
        if (rep.isAllyOrBetter()) {
            trade(offers, new ItemStack(Items.DIAMOND, 3), emeralds(rep.adjustPrice(5)), new ItemStack(ModItems.DIAMOND_BATTLE_AXE.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 5), emeralds(5), new ItemStack(ModItems.SAMURAI_HELMET.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 7), emeralds(5), new ItemStack(ModItems.SAMURAI_LEGGINGS.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 4), emeralds(5), new ItemStack(ModItems.SAMURAI_BOOTS.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 8), emeralds(5), new ItemStack(ModItems.SAMURAI_CHESTPLATE.get()));
        }
    }

    private static void moon(ServerLevel level, MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(5), sword(level, Items.IRON_SWORD, "Moon Sword I", Enchantments.SMITE, 1, Enchantments.BANE_OF_ARTHROPODS, 1));
        trade(offers, rep.adjustPrice(10), sword(level, Items.IRON_SWORD, "Moon Sword II", Enchantments.SHARPNESS, 1, Enchantments.SMITE, 2, Enchantments.BANE_OF_ARTHROPODS, 2));
        trade(offers, rep.adjustPrice(20), sword(level, Items.DIAMOND_SWORD, "Moon Sword III", Enchantments.SHARPNESS, 1, Enchantments.SMITE, 2, Enchantments.BANE_OF_ARTHROPODS, 2));
        trade(offers, rep.adjustPrice(30), sword(level, Items.DIAMOND_SWORD, "Moon Sword IV", Enchantments.SHARPNESS, 2, Enchantments.SMITE, 4, Enchantments.BANE_OF_ARTHROPODS, 4));
        trade(offers, rep.adjustPrice(5), armor(level, Items.LEATHER_CHESTPLATE, "Moon Chestplate I", Enchantments.THORNS, 1));
        trade(offers, rep.adjustPrice(10), armor(level, Items.LEATHER_CHESTPLATE, "Moon Chestplate II", Enchantments.PROTECTION, 1, Enchantments.THORNS, 4));
        trade(offers, rep.adjustPrice(20), armor(level, Items.DIAMOND_CHESTPLATE, "Moon Chestplate III", Enchantments.PROTECTION, 1, Enchantments.THORNS, 1));
        trade(offers, rep.adjustPrice(30), armor(level, Items.DIAMOND_CHESTPLATE, "Moon Chestplate IV", Enchantments.PROTECTION, 2, Enchantments.THORNS, 3));
        trade(offers, rep.adjustPrice(40), armor(level, Items.DIAMOND_CHESTPLATE, "Moon Chestplate V", Enchantments.PROTECTION, 4, Enchantments.THORNS, 4, Enchantments.MENDING, 1));
        if (rep.isFriendOrBetter()) {
            trade(offers, emeralds(rep.adjustPrice(5)), new ItemStack(Items.QUARTZ, 20), new ItemStack(ModItems.PICKAXE_OF_GREED.get()));
            trade(offers, emeralds(rep.adjustPrice(5)), new ItemStack(Items.QUARTZ, 20), new ItemStack(ModItems.SWORD_OF_PAIN.get()));
        }
        if (rep.isAllyOrBetter()) {
            trade(offers, emeralds(rep.adjustPrice(5)), new ItemStack(Blocks.OBSIDIAN, 3), new ItemStack(ModItems.OBSIDIAN_SWORD.get()));
        }
    }

    private static void earth(ServerLevel level, MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(5), tool(level, Items.IRON_PICKAXE, "Zeme Pickaxe", Enchantments.EFFICIENCY, 1));
        trade(offers, rep.adjustPrice(10), tool(level, Items.IRON_PICKAXE, "Demeter Pickaxe", Enchantments.EFFICIENCY, 3));
        trade(offers, rep.adjustPrice(20), tool(level, Items.DIAMOND_PICKAXE, "Terra Pickaxe", Enchantments.EFFICIENCY, 1, Enchantments.UNBREAKING, 1));
        trade(offers, rep.adjustPrice(30), tool(level, Items.DIAMOND_PICKAXE, "Gaea Pickaxe", Enchantments.EFFICIENCY, 3, Enchantments.UNBREAKING, 2, Enchantments.FORTUNE, 1));
        trade(offers, rep.adjustPrice(40), tool(level, Items.DIAMOND_PICKAXE, "Paul's Prick", Enchantments.EFFICIENCY, 5, Enchantments.UNBREAKING, 3, Enchantments.FORTUNE, 3));
        trade(offers, rep.adjustPrice(9), book(level, null, Enchantments.SILK_TOUCH, 1));
        if (rep.isAllyOrBetter()) {
            trade(offers, new ItemStack(Items.DIAMOND, 3), emeralds(rep.adjustPrice(5)), new ItemStack(ModItems.DIAMOND_BATTLE_AXE.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 5), emeralds(5), new ItemStack(ModItems.TORO_HELMET.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 7), emeralds(5), new ItemStack(ModItems.TORO_LEGGINGS.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 4), emeralds(5), new ItemStack(ModItems.TORO_BOOTS.get()));
            trade(offers, new ItemStack(ModItems.TORO_LEATHER.get(), 8), emeralds(5), new ItemStack(ModItems.TORO_CHESTPLATE.get()));
        }
    }

    private static void water(ServerLevel level, MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(5), armor(level, Items.LEATHER_BOOTS, "Delphin Boots", Enchantments.DEPTH_STRIDER, 1));
        trade(offers, rep.adjustPrice(10), armor(level, Items.LEATHER_BOOTS, "Brizo Boots", Enchantments.DEPTH_STRIDER, 4, Enchantments.PROTECTION, 1));
        trade(offers, rep.adjustPrice(20), armor(level, Items.DIAMOND_BOOTS, "Charybdis Boots", Enchantments.PROTECTION, 1, Enchantments.DEPTH_STRIDER, 2));
        trade(offers, rep.adjustPrice(30), armor(level, Items.DIAMOND_BOOTS, "Oceanus Boots", Enchantments.PROTECTION, 2, Enchantments.DEPTH_STRIDER, 4));
        trade(offers, rep.adjustPrice(40), armor(level, Items.DIAMOND_BOOTS, "Poseidon Boots", Enchantments.PROTECTION, 4, Enchantments.DEPTH_STRIDER, 4, Enchantments.MENDING, 1));
        trade(offers, rep.adjustPrice(5), armor(level, Items.LEATHER_HELMET, "Delphin Helmet", Enchantments.AQUA_AFFINITY, 1));
        trade(offers, rep.adjustPrice(10), armor(level, Items.LEATHER_HELMET, "Brizo Helmet", Enchantments.RESPIRATION, 2, Enchantments.AQUA_AFFINITY, 4));
        trade(offers, rep.adjustPrice(20), armor(level, Items.DIAMOND_HELMET, "Charybdis Helmet", Enchantments.PROTECTION, 1, Enchantments.AQUA_AFFINITY, 2, Enchantments.RESPIRATION, 2));
        trade(offers, rep.adjustPrice(30), armor(level, Items.DIAMOND_HELMET, "Oceanus Helmet", Enchantments.PROTECTION, 2, Enchantments.AQUA_AFFINITY, 4, Enchantments.RESPIRATION, 4));
        trade(offers, rep.adjustPrice(40), armor(level, Items.DIAMOND_HELMET, "Poseidon Helmet", Enchantments.PROTECTION, 4, Enchantments.AQUA_AFFINITY, 4, Enchantments.RESPIRATION, 4, Enchantments.MENDING, 1));
        if (rep.isAllyOrBetter()) {
            trade(offers, new ItemStack(Items.DIAMOND, 3), emeralds(rep.adjustPrice(5)), new ItemStack(ModItems.DIAMOND_BATTLE_AXE.get()));
            trade(offers, rep.adjustPrice(25), tool(level, Items.FISHING_ROD, "Lo Chang's Rod", Enchantments.LUCK_OF_THE_SEA, 4, Enchantments.UNBREAKING, 4, Enchantments.LURE, 4));
        }
    }

    private static void wind(ServerLevel level, MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(15), sword(level, Items.IRON_SWORD, null, Enchantments.KNOCKBACK, 1));
        trade(offers, rep.adjustPrice(30), sword(level, Items.DIAMOND_SWORD, null, Enchantments.KNOCKBACK, 2));
        trade(offers, rep.adjustPrice(15), tool(level, Items.BOW, null, Enchantments.PUNCH, 1));
        trade(offers, rep.adjustPrice(30), tool(level, Items.BOW, null, Enchantments.PUNCH, 2, Enchantments.POWER, 1));
        trade(offers, rep.adjustPrice(5), armor(level, Items.LEATHER_BOOTS, "Wind Boots I", Enchantments.FEATHER_FALLING, 1));
        trade(offers, rep.adjustPrice(10), armor(level, Items.LEATHER_BOOTS, "Wind Boots II", Enchantments.FEATHER_FALLING, 4, Enchantments.PROTECTION, 1));
        trade(offers, rep.adjustPrice(20), armor(level, Items.DIAMOND_BOOTS, "Wind Boots III", Enchantments.PROTECTION, 1, Enchantments.FEATHER_FALLING, 2));
        trade(offers, rep.adjustPrice(30), armor(level, Items.DIAMOND_BOOTS, "Wind Boots IV", Enchantments.PROTECTION, 2, Enchantments.FEATHER_FALLING, 4));
        trade(offers, rep.adjustPrice(40), armor(level, Items.DIAMOND_BOOTS, "Wind Boots V", Enchantments.PROTECTION, 4, Enchantments.FEATHER_FALLING, 4, Enchantments.MENDING, 1));
        if (rep.isAllyOrBetter()) {
            trade(offers, new ItemStack(Items.DIAMOND, 3), emeralds(rep.adjustPrice(5)), new ItemStack(ModItems.DIAMOND_BATTLE_AXE.get()));
            trade(offers, new ItemStack(Items.DIAMOND, 5), emeralds(5), new ItemStack(ModItems.ROYAL_HELMET.get()));
            trade(offers, new ItemStack(Items.DIAMOND, 7), emeralds(5), new ItemStack(ModItems.ROYAL_LEGGINGS.get()));
            trade(offers, new ItemStack(Items.DIAMOND, 4), emeralds(5), new ItemStack(ModItems.ROYAL_BOOTS.get()));
            trade(offers, new ItemStack(Items.DIAMOND, 8), emeralds(5), new ItemStack(ModItems.ROYAL_CHESTPLATE.get()));
        }
    }

    private static void fire(ServerLevel level, MerchantOffers offers, ReputationLevel rep) {
        trade(offers, rep.adjustPrice(5), sword(level, Items.IRON_SWORD, "Logi Sword", Enchantments.FIRE_ASPECT, 1));
        trade(offers, rep.adjustPrice(10), sword(level, Items.IRON_SWORD, "Vulcan Sword", Enchantments.FIRE_ASPECT, 2));
        trade(offers, rep.adjustPrice(20), sword(level, Items.DIAMOND_SWORD, "Agni Sword", Enchantments.FIRE_ASPECT, 1));
        trade(offers, rep.adjustPrice(30), sword(level, Items.DIAMOND_SWORD, "Hephaestus Sword", Enchantments.FIRE_ASPECT, 2));
        trade(offers, rep.adjustPrice(40), sword(level, Items.DIAMOND_SWORD, "Apollo Sword", Enchantments.SHARPNESS, 2, Enchantments.FIRE_ASPECT, 2, Enchantments.MENDING, 1));
        trade(offers, rep.adjustPrice(7), tool(level, Items.BOW, "Agni Bow", Enchantments.FLAME, 1));
        trade(offers, rep.adjustPrice(15), tool(level, Items.BOW, "Apollo Bow", Enchantments.POWER, 5, Enchantments.FLAME, 1));
        trade(offers, rep.adjustPrice(3), book(level, "Fire Protection I", Enchantments.FIRE_PROTECTION, 1));
        trade(offers, rep.adjustPrice(6), book(level, "Fire Protection II", Enchantments.FIRE_PROTECTION, 2));
        trade(offers, rep.adjustPrice(9), book(level, "Fire Protection III", Enchantments.FIRE_PROTECTION, 3));
        trade(offers, rep.adjustPrice(15), book(level, "Fire Protection IV", Enchantments.FIRE_PROTECTION, 4));
        trade(offers, rep.adjustPrice(20), book(level, "Fire Protection V", Enchantments.FIRE_PROTECTION, 5));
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
        offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, Math.max(1, price)), result, 12, 4, 0.05f));
    }

    private static void trade(MerchantOffers offers, ItemStack cost, ItemStack extra, ItemStack result) {
        offers.add(new MerchantOffer(costOf(cost), Optional.of(costOf(extra)), result, 12, 4, 0.05f));
    }

    private static ItemCost costOf(ItemStack stack) {
        return new ItemCost(stack.getItem(), stack.getCount());
    }

    private static ItemStack sword(ServerLevel level, Item item, String name, ResourceKey<Enchantment> a, int al) {
        return enchant(level, item, name, a, al);
    }

    private static ItemStack sword(ServerLevel level, Item item, String name, ResourceKey<Enchantment> a, int al, ResourceKey<Enchantment> b, int bl) {
        return enchant(enchant(level, item, name, a, al), level, b, bl);
    }

    private static ItemStack sword(ServerLevel level, Item item, String name, ResourceKey<Enchantment> a, int al, ResourceKey<Enchantment> b, int bl, ResourceKey<Enchantment> c, int cl) {
        return enchant(sword(level, item, name, a, al, b, bl), level, c, cl);
    }

    private static ItemStack tool(ServerLevel level, Item item, String name, ResourceKey<Enchantment> a, int al) {
        return sword(level, item, name, a, al);
    }

    private static ItemStack tool(ServerLevel level, Item item, String name, ResourceKey<Enchantment> a, int al, ResourceKey<Enchantment> b, int bl) {
        return sword(level, item, name, a, al, b, bl);
    }

    private static ItemStack tool(ServerLevel level, Item item, String name, ResourceKey<Enchantment> a, int al, ResourceKey<Enchantment> b, int bl, ResourceKey<Enchantment> c, int cl) {
        return sword(level, item, name, a, al, b, bl, c, cl);
    }

    private static ItemStack armor(ServerLevel level, Item item, String name, ResourceKey<Enchantment> a, int al) {
        return sword(level, item, name, a, al);
    }

    private static ItemStack armor(ServerLevel level, Item item, String name, ResourceKey<Enchantment> a, int al, ResourceKey<Enchantment> b, int bl) {
        return sword(level, item, name, a, al, b, bl);
    }

    private static ItemStack armor(ServerLevel level, Item item, String name, ResourceKey<Enchantment> a, int al, ResourceKey<Enchantment> b, int bl, ResourceKey<Enchantment> c, int cl) {
        return sword(level, item, name, a, al, b, bl, c, cl);
    }

    private static ItemStack armor(ServerLevel level, Item item, String name, ResourceKey<Enchantment> a, int al, ResourceKey<Enchantment> b, int bl, ResourceKey<Enchantment> c, int cl, ResourceKey<Enchantment> d, int dl) {
        return enchant(armor(level, item, name, a, al, b, bl, c, cl), level, d, dl);
    }

    private static ItemStack enchant(ServerLevel level, Item item, String name, ResourceKey<Enchantment> enchantment, int power) {
        ItemStack stack = new ItemStack(item);
        if (name != null) {
            stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        }
        stack.enchant(holder(level, enchantment), power);
        return stack;
    }

    private static ItemStack enchant(ItemStack stack, ServerLevel level, ResourceKey<Enchantment> enchantment, int power) {
        stack.enchant(holder(level, enchantment), power);
        return stack;
    }

    private static ItemStack book(ServerLevel level, String name, ResourceKey<Enchantment> enchantment, int power) {
        ItemStack stack = EnchantmentHelper.createBook(new EnchantmentInstance(holder(level, enchantment), power));
        if (name != null) {
            stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        }
        return stack;
    }

    private static Holder<Enchantment> holder(ServerLevel level, ResourceKey<Enchantment> enchantment) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment);
    }
}
