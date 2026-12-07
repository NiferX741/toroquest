package net.torocraft.toroquest.quest;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.torocraft.toroquest.ToroQuest;

public final class Advancements {
    private Advancements() {}

    public static void grant(ServerPlayer player, String id) {
        if (player.level().getServer() == null) return;
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(Identifier.fromNamespaceAndPath(ToroQuest.MODID, id));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "code");
        }
    }
}
