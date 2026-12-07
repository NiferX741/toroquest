package net.torocraft.toroquest.entity;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.torocraft.toroquest.ModItems;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.ReputationLevel;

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
            case EARTH -> earth(offers, rep);
            case WATER -> water(offers, rep);
            case WIND -> wind(level, offers, rep);
            case FIRE -> fire(offers, rep);
        }
        return offers;
    }

    private static void sun(ServerLevel level, MerchantOffers offers, ReputationLevel rep) {
        offers.add(offer(emeralds(rep.adjustPrice(5)), named(level, Items.IRON_SWORD, "Svarog Sword", Enchantments.SHARPNESS, 1)));
        offers.add(offer(emeralds(rep.adjustPrice(20)), named(level, Items.DIAMOND_SWORD, "Helios Sword", Enchantments.FIRE_ASPECT, 2)));
        offers.add(offer(emeralds(rep.adjustPrice(8)), enchantedBook(level, Enchantments.BLAST_PROTECTION, 2)));
        if (rep.isAllyOrBetter()) {
            offers.add(offer(new ItemStack(Items.DIAMOND, 3), new ItemStack(ModItems.DIAMOND_BATTLE_AXE.get())));
            offers.add(offer(new ItemStack(ModItems.TORO_LEATHER.get(), 8), new ItemStack(ModItems.SAMURAI_CHESTPLATE.get())));
            offers.add(offer(new ItemStack(ModItems.TORO_LEATHER.get(), 5), new ItemStack(ModItems.SAMURAI_HELMET.get())));
        }
        if (rep == ReputationLevel.HERO) {
            offers.add(offer(emeralds(32), new ItemStack(ModItems.ROYAL_CHESTPLATE.get())));
        }
    }

    private static void moon(ServerLevel level, MerchantOffers offers, ReputationLevel rep) {
        offers.add(offer(emeralds(rep.adjustPrice(6)), new ItemStack(Items.BOW)));
        offers.add(offer(emeralds(rep.adjustPrice(4)), new ItemStack(Items.SPECTRAL_ARROW, 16)));
        offers.add(offer(emeralds(rep.adjustPrice(8)), new ItemStack(Items.ENDER_PEARL, 4)));
        offers.add(offer(emeralds(rep.adjustPrice(6)), net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION, net.minecraft.world.item.alchemy.Potions.NIGHT_VISION)));
        if (rep.isAllyOrBetter()) {
            offers.add(offer(emeralds(rep.adjustPrice(16)), named(level, Items.BOW, "Wolf Bow", Enchantments.POWER, 3)));
        }
    }

    private static void earth(MerchantOffers offers, ReputationLevel rep) {
        offers.add(offer(emeralds(rep.adjustPrice(4)), new ItemStack(Items.IRON_PICKAXE)));
        offers.add(offer(new ItemStack(Items.IRON_INGOT, 8), emeralds(rep.adjustPrice(3))));
        offers.add(offer(emeralds(rep.adjustPrice(6)), new ItemStack(Items.GOLDEN_CARROT, 8)));
        if (rep.isAllyOrBetter()) {
            offers.add(offer(emeralds(rep.adjustPrice(12)), new ItemStack(ModItems.TORO_LEATHER.get(), 4)));
            offers.add(offer(new ItemStack(ModItems.TORO_LEATHER.get(), 6), new ItemStack(ModItems.TORO_CHESTPLATE.get())));
        }
    }

    private static void water(MerchantOffers offers, ReputationLevel rep) {
        offers.add(offer(emeralds(rep.adjustPrice(3)), new ItemStack(Items.COD, 8)));
        offers.add(offer(emeralds(rep.adjustPrice(6)), new ItemStack(Items.PRISMARINE_SHARD, 8)));
        offers.add(offer(emeralds(rep.adjustPrice(8)), new ItemStack(Items.HEART_OF_THE_SEA)));
        if (rep == ReputationLevel.HERO) {
            offers.add(offer(emeralds(24), new ItemStack(Items.TRIDENT)));
        }
    }

    private static void wind(ServerLevel level, MerchantOffers offers, ReputationLevel rep) {
        offers.add(offer(emeralds(rep.adjustPrice(2)), new ItemStack(Items.FEATHER, 16)));
        offers.add(offer(emeralds(rep.adjustPrice(5)), new ItemStack(Items.FIREWORK_ROCKET, 16)));
        offers.add(offer(emeralds(rep.adjustPrice(8)), named(level, Items.BOW, "Gust Bow", Enchantments.PUNCH, 2)));
        if (rep.isAllyOrBetter()) {
            offers.add(offer(emeralds(rep.adjustPrice(20)), new ItemStack(Items.ELYTRA)));
        }
    }

    private static void fire(MerchantOffers offers, ReputationLevel rep) {
        offers.add(offer(emeralds(rep.adjustPrice(3)), new ItemStack(Items.FIRE_CHARGE, 8)));
        offers.add(offer(emeralds(rep.adjustPrice(4)), new ItemStack(Items.MAGMA_CREAM, 4)));
        offers.add(offer(emeralds(rep.adjustPrice(8)), new ItemStack(Items.FLINT_AND_STEEL)));
        if (rep.isAllyOrBetter()) {
            offers.add(offer(new ItemStack(Items.BLAZE_ROD, 4), new ItemStack(ModItems.FIRE_SWORD.get())));
        }
    }

    private static ItemStack emeralds(int count) {
        return new ItemStack(Items.EMERALD, Math.max(1, count));
    }

    private static MerchantOffer offer(ItemStack cost, ItemStack result) {
        return new MerchantOffer(new net.minecraft.world.item.trading.ItemCost(cost.getItem(), cost.getCount()), result, 12, 4, 0.05f);
    }

    private static ItemStack named(ServerLevel level, net.minecraft.world.item.Item item, String name, ResourceKey<Enchantment> enchantment, int power) {
        ItemStack stack = new ItemStack(item);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal(name));
        stack.enchant(holder(level, enchantment), power);
        return stack;
    }

    private static ItemStack enchantedBook(ServerLevel level, ResourceKey<Enchantment> enchantment, int power) {
        return EnchantmentHelper.createBook(new EnchantmentInstance(holder(level, enchantment), power));
    }

    private static Holder<Enchantment> holder(ServerLevel level, ResourceKey<Enchantment> enchantment) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment);
    }
}
