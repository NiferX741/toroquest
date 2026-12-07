package net.torocraft.toroquest;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.torocraft.toroquest.util.BookCreator;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.PlayerCiv;
import net.torocraft.toroquest.civilization.Province;
import net.torocraft.toroquest.civilization.ReputationLevel;

@Mod.EventBusSubscriber(modid = ToroQuest.MODID)
public final class TqCommands {
    private TqCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("toroquest")
                .then(Commands.literal("rep").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    Province province = Province.at(((net.minecraft.server.level.ServerLevel) player.level), player.blockPosition());
                    if (province == null) {
                        ctx.getSource().sendSuccess(new net.minecraft.network.chat.TranslatableComponent("toroquest.command.no_province"), false);
                        return 0;
                    }
                    int rep = PlayerCiv.get(player).map(civ -> civ.reputation(province.civilization)).orElse(0);
                    ReputationLevel level = ReputationLevel.fromReputation(rep);
                    ctx.getSource().sendSuccess(new net.minecraft.network.chat.TranslatableComponent("toroquest.command.rep", province.name, province.civilization.displayName(), rep, level.displayName()), false);
                    return 1;
                }))
                .then(Commands.literal("setrep")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("civ", StringArgumentType.word())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(-10000, 10000))
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            CivilizationType type = CivilizationType.valueOf(StringArgumentType.getString(ctx, "civ").toUpperCase());
                                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                            PlayerCiv.get(player).ifPresent(civ -> {
                                                civ.setReputation(type, amount);
                                                PlayerCiv.sync(player);
                                            });
                                            ctx.getSource().sendSuccess(new net.minecraft.network.chat.TranslatableComponent("toroquest.command.set", type.displayName(), amount), true);
                                            return 1;
                                        }))))
                .then(Commands.literal("book")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ItemStack book = BookCreator.createBook(BookCreator.BookTypes.CIV_LORE, "pantheon_unbiased_book_1");
                            if (!player.getInventory().add(book)) player.drop(book, false);
                            ctx.getSource().sendSuccess(new net.minecraft.network.chat.TranslatableComponent("toroquest.command.book", book.getHoverName()), false);
                            return 1;
                        })));
    }
}
