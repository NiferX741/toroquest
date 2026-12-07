package net.torocraft.toroquest;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.event.HoverEvent;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.server.ServerWorld;
import net.torocraft.toroquest.civilization.CivWorldData;
import net.torocraft.toroquest.util.BookCreator;
import net.torocraft.toroquest.world.WorldGen;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.PlayerCiv;
import net.torocraft.toroquest.civilization.Province;
import net.torocraft.toroquest.civilization.ReputationLevel;

@Mod.EventBusSubscriber(modid = ToroQuest.MODID)
public final class TqCommands {
    private static final String[] PLACES = {"village", "monolith", "mage_tower", "bastions_lair", "throne_room", "graveyard"};
    private static final String[] STRUCTURES = {"village", "monolith", "mage_tower", "bastions_lair", "throne_room", "graveyard"};

    private TqCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("toroquest")
                .then(Commands.literal("rep").executes(ctx -> {
                    ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
                    Province province = Province.at((net.minecraft.world.server.ServerWorld) player.level, player.blockPosition());
                    if (province == null) {
                        ctx.getSource().sendSuccess(new net.minecraft.util.text.TranslationTextComponent("toroquest.command.no_province"), false);
                        return 0;
                    }
                    int rep = PlayerCiv.get(player).map(civ -> civ.reputation(province.civilization)).orElse(0);
                    ReputationLevel level = ReputationLevel.fromReputation(rep);
                    ctx.getSource().sendSuccess(new net.minecraft.util.text.TranslationTextComponent("toroquest.command.rep", province.name, province.civilization.displayName(), rep, level.displayName()), false);
                    return 1;
                }))
                .then(Commands.literal("setrep")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("civ", StringArgumentType.word())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(-10000, 10000))
                                        .executes(ctx -> {
                                            ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
                                            CivilizationType type = CivilizationType.valueOf(StringArgumentType.getString(ctx, "civ").toUpperCase());
                                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                            PlayerCiv.get(player).ifPresent(civ -> {
                                                civ.setReputation(type, amount);
                                                PlayerCiv.sync(player);
                                            });
                                            ctx.getSource().sendSuccess(new net.minecraft.util.text.TranslationTextComponent("toroquest.command.set", type.displayName(), amount), true);
                                            return 1;
                                        }))))
                .then(Commands.literal("locate")
                        .executes(ctx -> locate(ctx, "village"))
                        .then(Commands.argument("place", StringArgumentType.word())
                                .suggests((ctx, builder) -> net.minecraft.command.ISuggestionProvider.suggest(PLACES, builder))
                                .executes(ctx -> locate(ctx, StringArgumentType.getString(ctx, "place")))))
                .then(Commands.literal("gen")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("place", StringArgumentType.word())
                                .suggests((ctx, builder) -> net.minecraft.command.ISuggestionProvider.suggest(STRUCTURES, builder))
                                .executes(ctx -> generate(ctx, StringArgumentType.getString(ctx, "place")))))
                .then(Commands.literal("book")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
                            ItemStack book = BookCreator.createBook(BookCreator.BookTypes.CIV_LORE, "pantheon_unbiased_book_1");
                            if (!player.inventory.add(book)) player.drop(book, false);
                            ctx.getSource().sendSuccess(new net.minecraft.util.text.TranslationTextComponent("toroquest.command.book", book.getHoverName()), false);
                            return 1;
                        })));
    }

    private static int generate(CommandContext<CommandSource> ctx, String place) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
        ServerWorld level = (ServerWorld) player.level;
        if (!level.dimension().equals(World.OVERWORLD)) {
            ctx.getSource().sendFailure(new TranslationTextComponent("toroquest.command.locate.dimension"));
            return 0;
        }
        if ("village".equals(place)) {
            if (WorldGen.villageSite(level, player.blockPosition()) == null) {
                ctx.getSource().sendFailure(new TranslationTextComponent("toroquest.command.gen.failed", place));
                return 0;
            }
            Province province = Province.at(level, player.blockPosition());
            CivilizationType civ = province == null ? CivilizationType.EARTH : province.civilization;
            WorldGen.village(level, player.blockPosition(), civ);
            if (province != null) CivWorldData.get(level).markVillage(province.cellX, province.cellZ);
            ctx.getSource().sendSuccess(new TranslationTextComponent("toroquest.command.gen", place), true);
            return 1;
        }
        boolean known = false;
        for (String candidate : STRUCTURES) {
            if (candidate.equals(place)) {
                known = true;
                break;
            }
        }
        if (!known) {
            ctx.getSource().sendFailure(new TranslationTextComponent("toroquest.command.locate.unknown", place));
            return 0;
        }
        BlockPos placed = WorldGen.special(level, player.blockPosition(), place);
        if (placed == null) {
            ctx.getSource().sendFailure(new TranslationTextComponent("toroquest.command.gen.failed", place));
            return 0;
        }
        CivWorldData.get(level).markStructure(place, player.blockPosition().getX() >> 4, player.blockPosition().getZ() >> 4, placed.getX(), placed.getZ());
        ctx.getSource().sendSuccess(new TranslationTextComponent("toroquest.command.gen", place), true);
        return 1;
    }

    private static int locate(CommandContext<CommandSource> ctx, String place) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
        ServerWorld level = (ServerWorld) player.level;
        if (!level.dimension().equals(World.OVERWORLD)) {
            ctx.getSource().sendFailure(new TranslationTextComponent("toroquest.command.locate.dimension"));
            return 0;
        }
        boolean known = false;
        for (String candidate : PLACES) {
            if (candidate.equals(place)) {
                known = true;
                break;
            }
        }
        if (!known) {
            ctx.getSource().sendFailure(new TranslationTextComponent("toroquest.command.locate.unknown", place));
            return 0;
        }
        BlockPos pos;
        ITextComponent message;
        if ("village".equals(place)) {
            pos = level.findNearestMapFeature(Structure.VILLAGE, player.blockPosition(), 100, false);
            if (pos == null) {
                ctx.getSource().sendFailure(new TranslationTextComponent("toroquest.command.locate.none", place));
                return 0;
            }
            Province province = Province.at(level, pos);
            int distance = horizontal(player.blockPosition(), pos);
            Object name = province == null ? "" : province.name;
            Object civ = province == null ? "" : province.civilization.displayName();
            message = new TranslationTextComponent("toroquest.command.locate.village", name, civ, distance, coords(pos));
        } else {
            pos = CivWorldData.get(level).nearestStructure(place, player.blockPosition().getX(), player.blockPosition().getZ());
            if (pos == null) {
                ctx.getSource().sendFailure(new TranslationTextComponent("toroquest.command.locate.none", place));
                return 0;
            }
            int distance = horizontal(player.blockPosition(), pos);
            message = new TranslationTextComponent("toroquest.command.locate.structure", place, distance, coords(pos));
        }
        ctx.getSource().sendSuccess(message, false);
        return horizontal(player.blockPosition(), pos);
    }

    private static int horizontal(BlockPos from, BlockPos to) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        return MathHelper.floor(Math.sqrt(dx * dx + dz * dz));
    }

    private static ITextComponent coords(BlockPos pos) {
        return new StringTextComponent(pos.getX() + " ~ " + pos.getZ()).withStyle(style -> style
                .withColor(TextFormatting.GREEN)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tp @s " + pos.getX() + " ~ " + pos.getZ()))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TranslationTextComponent("chat.coordinates.tooltip"))));
    }
}
