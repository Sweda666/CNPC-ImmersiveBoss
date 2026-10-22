package sweda.cnpc_immersiveboss.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import sweda.cnpc_immersiveboss.network.NetworkHandler;
import sweda.cnpc_immersiveboss.network.packet.SyncCinematicBarsPacket;

/** /cinematicbars <player> <mode> <fadeIn> <hold> <fadeOut> <width> [filter] */
public final class CinematicBarsCommand {
    private static final SuggestionProvider<net.minecraft.commands.CommandSourceStack> MODES =
        (ctx, b) -> SharedSuggestionProvider.suggest(new String[]{"transparent", "vertical", "horizontal"}, b);
    private static final SuggestionProvider<net.minecraft.commands.CommandSourceStack> FILTERS =
        (ctx, b) -> SharedSuggestionProvider.suggest(new String[]{"none", "entities", "particles", "both"}, b);

    private CinematicBarsCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        var root = Commands.literal("cinematicbars").requires(s -> s.hasPermission(2));
        var filter = Commands.argument("filter", StringArgumentType.word()).suggests(FILTERS)
            .executes(c -> execute(c, StringArgumentType.getString(c, "filter")));
        var width = Commands.argument("width", IntegerArgumentType.integer(0, 10000))
            .executes(c -> execute(c, "none")).then(filter);
        var fadeOut = Commands.argument("fadeOut", IntegerArgumentType.integer(0, 20 * 60)).then(width);
        var hold = Commands.argument("hold", IntegerArgumentType.integer(0, 20 * 60 * 60)).then(fadeOut);
        var fadeIn = Commands.argument("fadeIn", IntegerArgumentType.integer(0, 20 * 60)).then(hold);
        var mode = Commands.argument("mode", StringArgumentType.word()).suggests(MODES).then(fadeIn);
        root.then(Commands.argument("player", EntityArgument.player()).then(mode));
        root.then(Commands.literal("clear")
            .then(Commands.argument("player", EntityArgument.player())
                .executes(CinematicBarsCommand::clear)));
        event.getDispatcher().register(root);
    }

    private static int execute(CommandContext<net.minecraft.commands.CommandSourceStack> context, String filter) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var source = context.getSource();
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        String modeName = StringArgumentType.getString(context, "mode").toLowerCase(java.util.Locale.ROOT);
        int mode = switch (modeName) {
            case "vertical", "vertical_slide", "up_down" -> 1;
            case "horizontal", "horizontal_slide", "left_right" -> 2;
            default -> 0;
        };
        int in = IntegerArgumentType.getInteger(context, "fadeIn");
        int hold = IntegerArgumentType.getInteger(context, "hold");
        int out = IntegerArgumentType.getInteger(context, "fadeOut");
        int width = IntegerArgumentType.getInteger(context, "width");
        String f = filter.toLowerCase(java.util.Locale.ROOT);
        boolean entities = f.equals("entities") || f.equals("both");
        boolean particles = f.equals("particles") || f.equals("both");
        NetworkHandler.sendToPlayer(player, new SyncCinematicBarsPacket(mode, in, hold, out, width, entities, particles));
        source.sendSuccess(() -> Component.literal("Cinematic bars started for " + player.getGameProfile().getName()), true);
        return 1;
    }

    private static int clear(CommandContext<net.minecraft.commands.CommandSourceStack> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var source = context.getSource();
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        NetworkHandler.sendToPlayer(player, new SyncCinematicBarsPacket(0, 0, 0, 0, 0, false, false));
        source.sendSuccess(() -> Component.literal("Cinematic bars cleared for " + player.getGameProfile().getName()), true);
        return 1;
    }
}
