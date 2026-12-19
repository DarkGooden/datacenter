package com.gitgaming.datacenter;

import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Admin commands (permission level 2), handy for servers and automated tests:
 * <pre>/datacenter craft &lt;controller pos&gt; &lt;item&gt; [amount]
 * /datacenter cancel &lt;controller pos&gt; [job]   (job 1 = first in the queue; none = all)
 * /datacenter cloud &lt;cloud terminal pos&gt;   (1 if the terminal reaches an online network)
 * /datacenter owner &lt;controller pos&gt; &lt;player&gt;|none   (none = nobody owns it: open to everyone)
 * /datacenter members &lt;controller pos&gt; [add &lt;player&gt; | remove &lt;name&gt;]   (returns the number of members)
 * /datacenter crypto &lt;crypto console pos&gt; balance|grant|share|withdraw|deposit|sell|buy|towallet|fromwallet|shop [n]
 *     (what the Crypto Console's buttons do, as the player running it, if any; returns the network's balance in
 *     thousandths of a DataCoin, 0 when refused)</pre>
 */
public final class DatacenterCommands {
    private DatacenterCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("datacenter")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("craft")
                        .then(Commands.argument("controller", BlockPosArgument.blockPos())
                                .then(Commands.argument("item", ItemArgument.item(event.getBuildContext()))
                                        .executes(ctx -> craft(ctx, 1))
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 4096))
                                                .executes(ctx -> craft(ctx, IntegerArgumentType.getInteger(ctx, "amount")))))))
                .then(Commands.literal("owner")
                        .then(Commands.argument("controller", BlockPosArgument.blockPos())
                                .then(Commands.literal("none").executes(ctx -> owner(ctx, null)))
                                .then(Commands.argument("player", net.minecraft.commands.arguments.GameProfileArgument.gameProfile())
                                        .executes(ctx -> owner(ctx, single(ctx))))))
                .then(Commands.literal("members")
                        .then(Commands.argument("controller", BlockPosArgument.blockPos())
                                .executes(DatacenterCommands::listMembers)
                                .then(Commands.literal("add")
                                        .then(Commands.argument("player", net.minecraft.commands.arguments.GameProfileArgument.gameProfile())
                                                .executes(ctx -> addMember(ctx, single(ctx)))))
                                .then(Commands.literal("remove")
                                        .then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                                .executes(DatacenterCommands::removeMember)))))
                .then(Commands.literal("cancel")
                        .then(Commands.argument("controller", BlockPosArgument.blockPos())
                                .executes(ctx -> cancel(ctx, -1))
                                .then(Commands.argument("job", IntegerArgumentType.integer(1, ControllerBlockEntity.MAX_JOBS))
                                        .executes(ctx -> cancel(ctx, IntegerArgumentType.getInteger(ctx, "job") - 1)))))
                .then(Commands.literal("cloud")
                        .then(Commands.argument("terminal", BlockPosArgument.blockPos()).executes(DatacenterCommands::cloud)))
                .then(Commands.literal("crypto").requires(src -> com.gitgaming.datacenter.Features.CRYPTO)  // switched off for now
                        .then(Commands.argument("console", BlockPosArgument.blockPos())
                                .then(Commands.argument("op", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.List.of(
                                                "balance", "grant", "share", "withdraw", "deposit", "sell", "buy", "towallet", "fromwallet", "shop", "cloud"), b))
                                        .executes(ctx -> crypto(ctx, 1))
                                        .then(Commands.argument("n", IntegerArgumentType.integer(0, 100_000))
                                                .executes(ctx -> crypto(ctx, IntegerArgumentType.getInteger(ctx, "n"))))))));
    }

    private static int crypto(CommandContext<CommandSourceStack> ctx, int n) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "console");
        var level = ctx.getSource().getLevel();
        if (!(level.getBlockEntity(pos) instanceof com.gitgaming.datacenter.crypto.CryptoConsoleBlockEntity con)) {
            ctx.getSource().sendFailure(Component.literal("No crypto console at " + pos.toShortString()));
            return 0;
        }
        ControllerBlockEntity c = con.getOnlineController();
        if (c == null) {
            ctx.getSource().sendFailure(Component.literal("The crypto console is not on an online network"));
            return 0;
        }
        var m = com.gitgaming.datacenter.crypto.CryptoMarket.get(level);
        ItemStack wallet = con.wallet().getItem(0);
        String op = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "op");
        boolean ok = switch (op) {
            case "balance" -> true;
            case "grant" -> {
                c.addCrypto(n * com.gitgaming.datacenter.crypto.Wallet.COIN);
                yield true;
            }
            case "share" -> c.setMiningShare(n) || c.miningShare() == n;
            case "withdraw" -> com.gitgaming.datacenter.crypto.CryptoOps.withdraw(c, n);
            case "deposit" -> com.gitgaming.datacenter.crypto.CryptoOps.deposit(c, n);
            case "sell" -> com.gitgaming.datacenter.crypto.CryptoOps.sell(c, m, n);
            case "buy" -> com.gitgaming.datacenter.crypto.CryptoOps.buy(c, m, n);
            case "towallet" -> com.gitgaming.datacenter.crypto.CryptoOps.toWallet(c, wallet, n);
            case "fromwallet" -> com.gitgaming.datacenter.crypto.CryptoOps.fromWallet(c, wallet,
                    ctx.getSource().getEntity() instanceof net.minecraft.world.entity.player.Player p ? p : null);
            case "shop" -> com.gitgaming.datacenter.crypto.CryptoOps.shop(c, n);
            case "cloud" -> com.gitgaming.datacenter.crypto.CryptoOps.rentCloud(c);
            default -> false;
        };
        if (ok) con.wallet().setChanged();
        String msg = (ok ? "" : "Not done · ") + "balance " + com.gitgaming.datacenter.crypto.Wallet.fmt(c.cryptoBalance()) + " DC · "
                + String.format(java.util.Locale.ROOT, "%.2f H/s · price %.3f", c.hashrate(), m.price());
        Datacenter.LOGGER.info("[datacenter crypto] {} {}: {}", op, n, msg);
        ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
        return ok ? (int) Math.min(Integer.MAX_VALUE, Math.max(1, c.cryptoBalance())) : 0;
    }

    private static int cloud(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "terminal");
        if (!(ctx.getSource().getLevel().getBlockEntity(pos) instanceof com.gitgaming.datacenter.cloud.CloudTerminalBlockEntity t)) {
            ctx.getSource().sendFailure(Component.literal("No cloud terminal at " + pos.toShortString()));
            return 0;
        }
        boolean online = t.getOnlineController() != null;
        Component msg = t.describe().copy().append(online ? " · online" : " · unreachable");
        Datacenter.LOGGER.info("[datacenter cloud] {}", msg.getString());
        ctx.getSource().sendSuccess(() -> msg, false);
        return online ? 1 : 0;
    }

    @org.jetbrains.annotations.Nullable
    private static ControllerBlockEntity controller(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "controller");
        if (ctx.getSource().getLevel().getBlockEntity(pos) instanceof ControllerBlockEntity c) return c;
        ctx.getSource().sendFailure(Component.literal("No network controller at " + pos.toShortString()));
        return null;
    }

    private static com.mojang.authlib.GameProfile single(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var profiles = net.minecraft.commands.arguments.GameProfileArgument.getGameProfiles(ctx, "player");
        if (profiles.size() != 1) throw new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(Component.literal("Name exactly one player")).create();
        return profiles.iterator().next();
    }

    private static int owner(CommandContext<CommandSourceStack> ctx, @org.jetbrains.annotations.Nullable com.mojang.authlib.GameProfile gp)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ControllerBlockEntity c = controller(ctx);
        if (c == null) return 0;
        c.setOwner(gp == null ? null : gp.getId(), gp == null ? "" : gp.getName());
        ctx.getSource().sendSuccess(() -> gp == null ? Component.literal("The network has no owner now: open to everyone")
                : Component.translatable("message.datacenter.security.owner", gp.getName(), c.getAccess().members().size()), true);
        return 1;
    }

    private static int listMembers(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ControllerBlockEntity c = controller(ctx);
        if (c == null) return 0;
        var a = c.getAccess();
        String owner = a.hasOwner() ? a.ownerName() : "-";
        ctx.getSource().sendSuccess(() -> Component.literal("Owner: " + owner + " · members (" + a.members().size() + "): "
                + String.join(", ", a.memberNames())), false);
        return a.members().size();
    }

    private static int addMember(CommandContext<CommandSourceStack> ctx, com.mojang.authlib.GameProfile gp)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ControllerBlockEntity c = controller(ctx);
        if (c == null) return 0;
        if (!c.addMember(gp.getId(), gp.getName())) {
            ctx.getSource().sendFailure(Component.translatable("message.datacenter.security.already", gp.getName()));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.security.added", gp.getName()), true);
        return c.getAccess().members().size();
    }

    private static int removeMember(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ControllerBlockEntity c = controller(ctx);
        if (c == null) return 0;
        String name = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name");
        if (c.removeMember(name) == null) {
            ctx.getSource().sendFailure(Component.translatable("message.datacenter.security.not_member", name));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.security.removed", name), true);
        return 1;
    }

    /** Cancels one job (1 = the first in the queue) or, without a number, all of them. */
    private static int cancel(CommandContext<CommandSourceStack> ctx, int job) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "controller");
        if (!(ctx.getSource().getLevel().getBlockEntity(pos) instanceof ControllerBlockEntity controller)) {
            ctx.getSource().sendFailure(Component.literal("No network controller at " + pos.toShortString()));
            return 0;
        }
        if (job < 0) {
            int n = controller.getJobs().size();
            controller.cancelJobs();
            ctx.getSource().sendSuccess(() -> Component.translatable("message.datacenter.craft.cancelled"), true);
            return n;
        }
        if (!controller.cancelJob(job, ItemStack.EMPTY)) {
            ctx.getSource().sendFailure(Component.literal("No job " + (job + 1)));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.literal("Job " + (job + 1) + " cancelled"), true);
        return 1;
    }

    private static int craft(CommandContext<CommandSourceStack> ctx, int amount) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "controller");
        ItemStack target = ItemArgument.getItem(ctx, "item").createItemStack(1, false);
        if (!(ctx.getSource().getLevel().getBlockEntity(pos) instanceof ControllerBlockEntity controller)) {
            ctx.getSource().sendFailure(Component.literal("No network controller at " + pos.toShortString()));
            return 0;
        }
        Component result = controller.requestCraft(target, amount);
        Datacenter.LOGGER.info("[datacenter craft] {}", result.getString());
        ctx.getSource().sendSuccess(() -> result, true);
        return 1;
    }
}
