package net.torocraft.toroquest;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ToroQuest.MODID);

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.toroquest"))
            .icon(() -> new ItemStack(ModItems.ROYAL_HELMET.get()))
            .displayItems((params, output) -> {
                output.accept(ModItems.TORO_LEATHER.get());
                output.accept(ModItems.SPICY_CHICKEN.get());
                output.accept(ModItems.TORCH_ARROW.get());
                output.accept(ModItems.TORO_SPAWNER.get());
                output.accept(ModItems.OBSIDIAN_SWORD.get());
                output.accept(ModItems.FIRE_SWORD.get());
                output.accept(ModItems.SWORD_OF_PAIN.get());
                output.accept(ModItems.DIAMOND_BATTLE_AXE.get());
                output.accept(ModItems.IRON_BATTLE_AXE.get());
                output.accept(ModItems.PICKAXE_OF_GREED.get());
                output.accept(ModItems.ROYAL_HELMET.get());
                output.accept(ModItems.ROYAL_CHESTPLATE.get());
                output.accept(ModItems.ROYAL_LEGGINGS.get());
                output.accept(ModItems.ROYAL_BOOTS.get());
                output.accept(ModItems.REINFORCED_HELMET.get());
                output.accept(ModItems.REINFORCED_CHESTPLATE.get());
                output.accept(ModItems.REINFORCED_LEGGINGS.get());
                output.accept(ModItems.REINFORCED_BOOTS.get());
                output.accept(ModItems.TORO_HELMET.get());
                output.accept(ModItems.TORO_CHESTPLATE.get());
                output.accept(ModItems.TORO_LEGGINGS.get());
                output.accept(ModItems.TORO_BOOTS.get());
                output.accept(ModItems.SAMURAI_HELMET.get());
                output.accept(ModItems.SAMURAI_CHESTPLATE.get());
                output.accept(ModItems.SAMURAI_LEGGINGS.get());
                output.accept(ModItems.SAMURAI_BOOTS.get());
                output.accept(ModItems.GUARD_SPAWN_EGG.get());
                output.accept(ModItems.LORD_SPAWN_EGG.get());
                output.accept(ModItems.SHOP_SPAWN_EGG.get());
                output.accept(ModItems.MAGE_SPAWN_EGG.get());
                output.accept(ModItems.SENTRY_SPAWN_EGG.get());
                output.accept(ModItems.FUGITIVE_SPAWN_EGG.get());
                output.accept(ModItems.TORO_SPAWN_EGG.get());
                output.accept(ModItems.BAT_SPAWN_EGG.get());
                output.accept(ModItems.EYE_SPAWN_EGG.get());
                output.accept(ModItems.BAS_SPAWN_EGG.get());
                output.accept(ModItems.RAINBOW_GUARD_SPAWN_EGG.get());
                output.accept(ModItems.RAINBOW_KING_SPAWN_EGG.get());
            })
            .build());

    private ModTabs() {}
}
