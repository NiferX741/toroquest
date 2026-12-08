package net.torocraft.toroquest;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.torocraft.toroquest.network.ModNetwork;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Port of ToroQuest 1.12.2-5.3 by ToroCraft, licensed under the GNU GPL v3.
 * Original source: https://github.com/ToroCraft/ToroQuest
 */
@Mod(ToroQuest.MODID)
public class ToroQuest {
    public static final String MODID = "toroquest";
    public static final String VERSION = "5.4.0";
    public static final Logger LOG = LoggerFactory.getLogger("ToroQuest");

    public ToroQuest(FMLJavaModLoadingContext context) {
        var bus = context.getModBusGroup();
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ModEntities.ENTITIES.register(bus);
        ModItems.ITEMS.register(bus);
        ModEffects.EFFECTS.register(bus);
        ModMenus.MENUS.register(bus);
        ModTabs.TABS.register(bus);
        FMLCommonSetupEvent.getBus(bus).addListener(this::commonSetup);
        net.minecraftforge.event.entity.EntityAttributeCreationEvent.BUS.addListener(ModEntities::attributes);
        GameEvents events = new GameEvents();
        MinecraftForge.EVENT_BUS.register(events);
        TickEvent.ServerTickEvent.Post.BUS.addListener(events::tick);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(events::playerTick);
        net.minecraftforge.event.level.BlockEvent.BreakEvent.BUS.addListener(events::broke);
        net.minecraftforge.event.server.ServerAboutToStartEvent.BUS.addListener(net.torocraft.toroquest.world.VillageHouses::attach);
        net.minecraftforge.event.entity.EntityJoinLevelEvent.BUS.addListener(events::join);
        net.minecraftforge.event.entity.living.LivingChangeTargetEvent.BUS.addListener(events::target);
        net.minecraftforge.event.entity.living.LivingConversionEvent.Post.BUS.addListener(events::cured);
        net.minecraftforge.event.entity.living.BabyEntitySpawnEvent.BUS.addListener(events::breed);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::init);
        QuestIds.init();
        LOG.info("ToroQuest {} ready", VERSION);
    }
}
