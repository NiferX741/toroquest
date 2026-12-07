package net.torocraft.toroquest.world;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.torocraft.toroquest.ToroQuest;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Shops, barracks and guard towers are extra houses on the village streets.
 * The keep is the town center, placed before the streets and the other houses.
 */
@Mod.EventBusSubscriber(modid = ToroQuest.MODID)
public final class VillageHouses {
    private VillageHouses() {}

    @SubscribeEvent
    public static void attach(ServerAboutToStartEvent event) {
        Registry<StructureTemplatePool> pools = event.getServer().registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
        int houses = 0;
        int centers = 0;
        for (Identifier id : pools.keySet()) {
            String path = id.getPath();
            if (!path.startsWith("village/")) {
                continue;
            }
            StructureTemplatePool pattern = pools.get(id).map(net.minecraft.core.Holder::value).orElse(null);
            if (pattern == null) {
                continue;
            }
            if (path.endsWith("/houses")) {
                String biome = path.split("/")[1];
                if (!biome.equals("plains") && !biome.equals("desert") && !biome.equals("savanna") && !biome.equals("snowy") && !biome.equals("taiga")) {
                    biome = "plains";
                }
                add(pattern, "toroquest:village/shop_" + biome, 14);
                add(pattern, "toroquest:village/barracks_" + biome, 12);
                add(pattern, "toroquest:village/guard_tower_" + biome, 12);
                houses++;
                ToroQuest.LOG.info("Village houses added to {} ({} pieces)", id, size(pattern));
            } else if (path.endsWith("/town_centers")) {
                String[] parts = path.split("/");
                String biome = parts[1];
                boolean zombie = parts.length >= 4 && "zombie".equals(parts[2]);
                String structure = "toroquest:village/keep_" + biome + (zombie ? "_zombie" : "");
                add(pattern, structure, 4000);
                centers++;
                ToroQuest.LOG.info("Village castle added to {} ({} pieces)", id, size(pattern));
            }
        }
        if (houses == 0) {
            ToroQuest.LOG.warn("No village house pools were found");
        }
        if (centers == 0) {
            ToroQuest.LOG.warn("No village town center pools were found");
        }
    }

    @SuppressWarnings("unchecked")
    private static void add(StructureTemplatePool pattern, String structure, int weight) {
        try {
            Field templatesField = field(pattern.getClass(), "templates");
            List<StructurePoolElement> existing = (List<StructurePoolElement>) templatesField.get(pattern);
            for (StructurePoolElement piece : existing) {
                if (String.valueOf(piece).contains(structure)) {
                    return;
                }
            }
            StructurePoolElement piece = StructurePoolElement.single(structure).apply(StructureTemplatePool.Projection.RIGID);
            for (int i = 0; i < weight; i++) {
                existing.add(piece);
            }
            @SuppressWarnings("unchecked")
            List<Pair<StructurePoolElement, Integer>> raw = (List<Pair<StructurePoolElement, Integer>>) field(pattern.getClass(), "rawTemplates").get(pattern);
            raw.add(Pair.of(piece, weight));
        } catch (ReflectiveOperationException | UnsupportedOperationException e) {
            ToroQuest.LOG.error("Could not add {} to a village", structure, e);
        }
    }

    private static int size(StructureTemplatePool pattern) {
        try {
            List<?> templates = (List<?>) field(pattern.getClass(), "templates").get(pattern);
            return templates.size();
        } catch (ReflectiveOperationException e) {
            return 0;
        }
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}
