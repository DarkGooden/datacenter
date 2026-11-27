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
 * <pre>/datacenter craft &lt;controller pos&gt; &lt;item&gt; [amount]</pre>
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
                                                .executes(ctx -> craft(ctx, IntegerArgumentType.getInteger(ctx, "amount"))))))));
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
