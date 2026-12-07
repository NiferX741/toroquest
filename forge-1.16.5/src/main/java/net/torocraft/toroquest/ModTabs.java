package net.torocraft.toroquest;

import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;

public final class ModTabs {
    public static final ItemGroup TAB = new ItemGroup(ToroQuest.MODID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModItems.ROYAL_HELMET.get());
        }
    };

    private ModTabs() {}
}
