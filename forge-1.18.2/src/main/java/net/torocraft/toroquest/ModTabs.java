package net.torocraft.toroquest;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModTabs {
    public static final CreativeModeTab TAB = new CreativeModeTab(ToroQuest.MODID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModItems.ROYAL_HELMET.get());
        }
    };

    private ModTabs() {}
}
