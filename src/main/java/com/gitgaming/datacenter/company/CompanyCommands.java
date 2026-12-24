package com.gitgaming.datacenter.company;

import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.incident.Outages;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.authlib.GameProfile;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * For every player:
 * <pre>/sla          your company: stage, revenue, uptime, tickets
 * /sla top      the leaderboard
 * /sla tickets  the open incident tickets of your networks</pre>
 * For admins (permission level 2):
 * <pre>/datacenter incident &lt;controller pos&gt; heat_wave|grid_fault|psu_fault|fiber_cut|resolve
 * /datacenter company &lt;player&gt; revenue &lt;amount&gt;   (sets the total; the stage follows it up)
 * /datacenter season reset   (every company's figures back to zero; stages stay)</pre>
 */
public final class CompanyCommands {
    private CompanyCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("sla")
                .executes(CompanyCommands::mine)
                .then(Commands.literal("top").executes(CompanyCommands::top))
                .then(Commands.literal("tickets").executes(CompanyCommands::tickets)));
        event.getDispatcher().register(Commands.literal("datacenter")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("incident")
                        .then(Commands.argument("controller", BlockPosArgument.blockPos())
                                .then(Commands.argument("kind", StringArgumentType.word())
                                        .suggests((ctx, b) -> SharedSuggestionProvider.suggest(
                                                java.util.stream.Stream.concat(Outages.KINDS.stream(), java.util.stream.Stream.of("resolve")), b))
                                        .executes(CompanyCommands::incident))))
                .then(Commands.literal("company")
                        .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                .then(Commands.literal("revenue")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                .executes(CompanyCommands::setRevenue)))))
                .then(Commands.literal("season")
                        .then(Commands.literal("reset").executes(CompanyCommands::resetSeason))));
    }

    private static String pct(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    private static int mine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer p = ctx.getSource().getPlayerOrException();
        CompanyData data = CompanyData.get(ctx.getSource().getServer());
        CompanyData.Company c = data.of(p.getUUID());
        if (c == null) {
            ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.company.none"), false);
            return 0;
        }
        CompanyStage next = c.stage.next();
        ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.company.header", c.name,
                Component.translatable(c.stage.key())).withStyle(ChatFormatting.GOLD), false);
        ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.company.figures", c.revenue,
                pct(c.uptime()), c.met, c.cycles, c.ticketsMet, c.ticketsMissed), false);
        if (next != null) {
            ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.supplier.next", Component.translatable(next.key()),
                    c.revenue, next.threshold()).withStyle(ChatFormatting.GRAY), false);
        }
        List<CompanyData.Company> rank = data.ranking();
        int place = rank.indexOf(c) + 1;
        ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.company.place", place, rank.size()), false);
        return (int) Math.min(Integer.MAX_VALUE, c.revenue);
    }

    private static int top(CommandContext<CommandSourceStack> ctx) {
        List<CompanyData.Company> rank = CompanyData.get(ctx.getSource().getServer()).ranking();
        if (rank.isEmpty()) {
            ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.company.empty"), false);
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.company.top").withStyle(ChatFormatting.GOLD), false);
        for (int i = 0; i < Math.min(10, rank.size()); i++) {
            CompanyData.Company c = rank.get(i);
            int n = i + 1;
            ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.company.row", n, c.name,
                    Component.translatable(c.stage.key()), c.revenue, pct(c.uptime()), c.ticketsMet, c.ticketsMet + c.ticketsMissed), false);
        }
        return rank.size();
    }

    private static int tickets(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer p = ctx.getSource().getPlayer();
        boolean admin = ctx.getSource().hasPermission(2);
        int n = 0;
        for (Map.Entry<GlobalPos, Outages.Ticket> e : Outages.open().entrySet()) {
            ServerLevel level = ctx.getSource().getServer().getLevel(e.getKey().dimension());
            if (level == null || !(level.getBlockEntity(e.getKey().pos()) instanceof ControllerBlockEntity c)) continue;
            if (!admin && (p == null || !c.getAccess().canAccess(p.getUUID()) || !c.getAccess().hasOwner())) continue;
            Outages.Ticket t = e.getValue();
            long now = level.getGameTime();
            ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.ticket.row", t.id,
                    Component.translatable("ticket.datacenter.kind." + t.kind), Outages.where(t.pos), t.secondsLeft(now)), false);
            n++;
        }
        if (n == 0) ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.ticket.none").withStyle(ChatFormatting.GREEN), false);
        return n;
    }

    private static int incident(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "controller");
        ServerLevel level = ctx.getSource().getLevel();
        if (!(level.getBlockEntity(pos) instanceof ControllerBlockEntity c)) {
            ctx.getSource().sendFailure(Component.literal("No network controller there"));
            return 0;
        }
        String kind = StringArgumentType.getString(ctx, "kind");
        boolean ok = kind.equals("resolve") ? c.outages().resolve(level, level.getGameTime()) : c.outages().start(level, level.getGameTime(), kind);
        if (ok) ctx.getSource().sendSuccess(() -> Component.literal("Incident " + kind + ": done"), true);
        else ctx.getSource().sendFailure(Component.literal("Incident " + kind + ": not possible (a ticket is already open, or nothing for it to hit)"));
        return ok ? 1 : 0;
    }

    private static int setRevenue(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        var profiles = GameProfileArgument.getGameProfiles(ctx, "player");
        if (profiles.size() != 1) throw net.minecraft.commands.arguments.EntityArgument.ERROR_NOT_SINGLE_PLAYER.create();
        GameProfile gp = profiles.iterator().next();
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        CompanyData.get(ctx.getSource().getServer()).setRevenue(ctx.getSource().getLevel(), gp.getId(), gp.getName(), amount);
        ctx.getSource().sendSuccess(() -> Component.literal(gp.getName() + ": revenue " + amount), true);
        return amount;
    }

    private static int resetSeason(CommandContext<CommandSourceStack> ctx) {
        int n = CompanyData.get(ctx.getSource().getServer()).resetSeason(ctx.getSource().getServer());
        ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.company.season", n), true);
        return n;
    }
}
