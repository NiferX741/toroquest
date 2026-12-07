package net.torocraft.toroquest.world;

import com.mojang.datafixers.util.Pair;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.feature.jigsaw.JigsawPattern;
import net.minecraft.world.gen.feature.jigsaw.JigsawPiece;
import net.minecraft.world.gen.feature.structure.StructureFeatures;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerAboutToStartEvent;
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

    /** Snowy taiga, taiga hills and the giant taigas have no village in 1.16. Snow villages belong on the snow, taiga villages in the spruce forests. */
    @SubscribeEvent
    public static void biomes(BiomeLoadingEvent event) {
        if (event.getName() == null) {
            return;
        }
        String path = event.getName().getPath();
        if (path.equals("snowy_taiga") || path.equals("snowy_taiga_hills") || path.equals("snowy_taiga_mountains")
                || path.equals("snowy_mountains") || path.equals("ice_spikes")) {
            event.getGeneration().getStructures().add(() -> StructureFeatures.VILLAGE_SNOWY);
        } else if (path.equals("taiga_hills") || path.equals("taiga_mountains")
                || path.equals("giant_tree_taiga") || path.equals("giant_tree_taiga_hills")
                || path.equals("giant_spruce_taiga") || path.equals("giant_spruce_taiga_hills")) {
            event.getGeneration().getStructures().add(() -> StructureFeatures.VILLAGE_TAIGA);
        }
    }

    @SubscribeEvent
    public static void attach(FMLServerAboutToStartEvent event) {
        Registry<JigsawPattern> pools = event.getServer().registryAccess().registryOrThrow(Registry.TEMPLATE_POOL_REGISTRY);
        int houses = 0;
        int centers = 0;
        for (ResourceLocation id : pools.keySet()) {
            String path = id.getPath();
            if (!path.startsWith("village/")) {
                continue;
            }
            JigsawPattern pattern = pools.get(id);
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
                ToroQuest.LOG.info("Village houses added to {} ({} pieces)", id, pattern.size());
            } else if (path.endsWith("/town_centers")) {
                String[] parts = path.split("/");
                String biome = parts[1];
                boolean zombie = parts.length >= 4 && "zombie".equals(parts[2]);
                String structure = "toroquest:village/keep_" + biome + (zombie ? "_zombie" : "");
                add(pattern, structure, 4000);
                centers++;
                ToroQuest.LOG.info("Village castle added to {} ({} pieces)", id, pattern.size());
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
    private static void add(JigsawPattern pattern, String structure, int weight) {
        try {
            Field templatesField = field("templates", "field_214953_e");
            List<JigsawPiece> existing = (List<JigsawPiece>) templatesField.get(pattern);
            for (JigsawPiece piece : existing) {
                if (String.valueOf(piece).contains(structure)) {
                    return;
                }
            }
            // single places the air in the template, which clears grass and plants already on the plot.
            // Rigid keeps the castle in one piece. Terrain matching shifts each column and tears the walls apart.
            JigsawPiece piece = JigsawPiece.single(structure).apply(JigsawPattern.PlacementBehaviour.RIGID);
            Field rawField = field("rawTemplates", "field_214952_d");
            List<Pair<JigsawPiece, Integer>> raw = new ArrayList<>((List<Pair<JigsawPiece, Integer>>) rawField.get(pattern));
            List<JigsawPiece> templates = new ArrayList<>(existing);
            raw.add(Pair.of(piece, weight));
            for (int i = 0; i < weight; i++) {
                templates.add(piece);
            }
            rawField.set(pattern, raw);
            templatesField.set(pattern, templates);
            try {
                Field size = field("maxSize", "field_214956_h");
                size.setInt(pattern, Integer.MIN_VALUE);
            } catch (NoSuchFieldException ignored) {
            }
        } catch (ReflectiveOperationException e) {
            ToroQuest.LOG.error("Could not add {} to a village", structure, e);
        }
    }

    private static Field field(String mapped, String srg) throws NoSuchFieldException {
        try {
            Field field = JigsawPattern.class.getDeclaredField(mapped);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException ignored) {
            Field field = JigsawPattern.class.getDeclaredField(srg);
            field.setAccessible(true);
            return field;
        }
    }
}
