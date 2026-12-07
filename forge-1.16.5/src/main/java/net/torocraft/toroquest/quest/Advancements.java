package net.torocraft.toroquest.quest;

import net.minecraft.advancements.Advancement;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.torocraft.toroquest.ToroQuest;

public final class Advancements {
    private Advancements() {}

    public static void grant(ServerPlayerEntity player, String id) {
        if (player.getServer() == null) return;
        Advancement advancement = player.getServer().getAdvancements().getAdvancement(new ResourceLocation(ToroQuest.MODID, id));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "code");
        }
    }
}
