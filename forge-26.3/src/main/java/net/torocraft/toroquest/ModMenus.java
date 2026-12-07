package net.torocraft.toroquest;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.torocraft.toroquest.menu.LordMenu;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ToroQuest.MODID);
    public static final RegistryObject<MenuType<LordMenu>> LORD = MENUS.register("village_lord",
            () -> IForgeMenuType.create((id, inventory, data) -> new LordMenu(id, inventory, null)));

    private ModMenus() {}
}
