package net.torocraft.toroquest;

import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;
import net.torocraft.toroquest.menu.LordMenu;

public final class ModMenus {
    public static final DeferredRegister<ContainerType<?>> MENUS = DeferredRegister.create(ForgeRegistries.CONTAINERS, ToroQuest.MODID);
    public static final RegistryObject<ContainerType<LordMenu>> LORD = MENUS.register("village_lord",
            () -> IForgeContainerType.create((id, inventory, data) -> new LordMenu(id, inventory, null)));

    private ModMenus() {}
}
