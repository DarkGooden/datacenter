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
 * /datacenter cloud &lt;cloud terminal pos&gt;   (1 if the terminal reaches an online network)</pre>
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
                .then(Commands.literal("cancel")
                        .then(Commands.argument("controller", BlockPosArgument.blockPos())
                                .executes(ctx -> cancel(ctx, -1))
                                .then(Commands.argument("job", IntegerArgumentType.integer(1, ControllerBlockEntity.MAX_JOBS))
                                        .executes(ctx -> cancel(ctx, IntegerArgumentType.getInteger(ctx, "job") - 1)))))
                .then(Commands.literal("cloud")
                        .then(Commands.argument("terminal", BlockPosArgument.blockPos()).executes(DatacenterCommands::cloud))));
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
