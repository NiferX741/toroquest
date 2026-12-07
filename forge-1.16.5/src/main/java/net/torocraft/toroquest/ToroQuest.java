package net.torocraft.toroquest;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.torocraft.toroquest.civilization.PlayerCiv;
import net.torocraft.toroquest.network.ModNetwork;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Port of ToroQuest 1.12.2-5.3 by ToroCraft, licensed under the GNU GPL v3.
 * Original source: https://github.com/ToroCraft/ToroQuest
 */
@Mod(ToroQuest.MODID)
public class ToroQuest {
    public static final String MODID = "toroquest";
    public static final String VERSION = "5.4.0";
    public static final Logger LOG = LogManager.getLogger();

    public ToroQuest() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ModBlocks.BLOCKS.register(bus);
        ModBlocks.BLOCK_ENTITIES.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModEffects.EFFECTS.register(bus);
        ModMenus.MENUS.register(bus);
        bus.addListener(this::commonSetup);
        bus.addListener(ModEntities::attributes);
        MinecraftForge.EVENT_BUS.register(new GameEvents());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            PlayerCiv.register();
            ModNetwork.init();
        });
        QuestIds.init();
        LOG.info("ToroQuest {} ready", VERSION);
    }
}
