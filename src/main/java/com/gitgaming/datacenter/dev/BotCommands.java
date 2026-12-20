package com.gitgaming.datacenter.dev;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.machine.ProcessingRecipe;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * {@code /dcbot}: a survival test player driven by commands (over RCON, by the playtest MCP in ../uptime), so a
 * modpack can be played without a client. It can only do what a player could: it mines with the tools it carries and
 * picks up what drops, places and uses blocks within reach, crafts from its own inventory (3x3 only next to a
 * crafting table), moves items in and out of blocks and clicks menu slots. Moving is a teleport to a standable spot
 * (the distance is counted) and digging is instant (the ticks a player would spend are counted). Every answer is one
 * line of JSON. Off unless {@code dev.botCommands} is true in the config; needs permission level 2.
 */
public final class BotCommands {
    private BotCommands() {}

    private static final String NAME = "ClaudeBot";
    private static final Set<String> BORING = Set.of("minecraft:stone", "minecraft:dirt", "minecraft:grass_block",
            "minecraft:deepslate", "minecraft:water", "minecraft:tuff", "minecraft:granite", "minecraft:diorite",
            "minecraft:andesite", "minecraft:bedrock", "minecraft:netherrack", "minecraft:short_grass", "minecraft:tall_grass",
            "minecraft:sand", "minecraft:gravel", "minecraft:sandstone", "minecraft:lava", "minecraft:cave_air", "minecraft:air",
            "minecraft:void_air");

    @Nullable private static BotPlayer bot;
    private static final Set<Long> forced = new HashSet<>();
    private static final java.util.UUID BOT_OWNER = java.util.UUID.nameUUIDFromBytes("datacenter:bot".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    @Nullable private static ServerLevel forcedLevel;

    public static void init() {
        NeoForge.EVENT_BUS.addListener(BotCommands::register);
        NeoForge.EVENT_BUS.addListener(BotCommands::onStopping);
    }

    private static void register(RegisterCommandsEvent event) {
        CommandBuildContext items = event.getBuildContext();
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("dcbot")
                .requires(s -> s.hasPermission(2) && Config.BOT_COMMANDS.get());
        root.then(Commands.literal("spawn").executes(ctx -> spawn(ctx, false, null))
                .then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> spawn(ctx, false, BlockPosArgument.getBlockPos(ctx, "pos")))));
        root.then(Commands.literal("reset").executes(ctx -> spawn(ctx, true, null)));
        root.then(Commands.literal("status").executes(BotCommands::status));
        root.then(Commands.literal("pickup").executes(ctx -> {
            BotPlayer b = bot(ctx);
            if (b == null) return 0;
            JsonObject o = new JsonObject();
            o.add("got", pickUp(b, b.blockPosition()));
            if (leftBehind > 0) o.addProperty("warning", "inventory full: " + leftBehind + " items left on the ground");
            o.addProperty("freeSlots", (int) b.getInventory().items.stream().filter(ItemStack::isEmpty).count());
            return send(ctx, o);
        }));
        root.then(Commands.literal("portal").executes(BotCommands::portal));
        // Ad Astra reads the jump key a client sends (a rocket lifts off, a lander brakes): hold or release it
        root.then(Commands.literal("jump").then(Commands.argument("down", com.mojang.brigadier.arguments.BoolArgumentType.bool())
                .executes(ctx -> jump(ctx, com.mojang.brigadier.arguments.BoolArgumentType.getBool(ctx, "down")))));
        root.then(Commands.literal("land").then(Commands.argument("dimension", StringArgumentType.greedyString())
                .executes(ctx -> land(ctx, StringArgumentType.getString(ctx, "dimension")))));
        root.then(Commands.literal("inv").executes(BotCommands::inv));
        root.then(Commands.literal("goto").then(Commands.argument("pos", BlockPosArgument.blockPos())
                .executes(ctx -> moveTo(ctx, BlockPosArgument.getBlockPos(ctx, "pos"), false))));
        root.then(Commands.literal("surface").then(Commands.argument("x", IntegerArgumentType.integer())
                .then(Commands.argument("z", IntegerArgumentType.integer()).executes(ctx -> moveTo(ctx,
                        new BlockPos(IntegerArgumentType.getInteger(ctx, "x"), 0, IntegerArgumentType.getInteger(ctx, "z")), true)))));
        root.then(Commands.literal("scan").executes(ctx -> scan(ctx, 8, ""))
                .then(Commands.argument("radius", IntegerArgumentType.integer(1, 24)).executes(ctx -> scan(ctx, IntegerArgumentType.getInteger(ctx, "radius"), ""))
                        .then(Commands.argument("filter", StringArgumentType.word())
                                .executes(ctx -> scan(ctx, IntegerArgumentType.getInteger(ctx, "radius"), StringArgumentType.getString(ctx, "filter"))))));
        root.then(Commands.literal("block").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(BotCommands::block)));
        root.then(Commands.literal("break").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(BotCommands::dig)));
        root.then(Commands.literal("place").then(Commands.argument("pos", BlockPosArgument.blockPos())
                .then(Commands.argument("item", ItemArgument.item(items)).executes(ctx -> place(ctx, null))
                        .then(Commands.argument("look", StringArgumentType.word()).executes(ctx -> place(ctx, StringArgumentType.getString(ctx, "look")))))));
        root.then(Commands.literal("use").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> use(ctx, null))
                .then(Commands.argument("item", ItemArgument.item(items)).executes(ctx -> use(ctx, ItemArgument.getItem(ctx, "item").getItem())))));
        root.then(Commands.literal("useitem").then(Commands.argument("item", ItemArgument.item(items))
                .executes(ctx -> useItem(ctx, ItemArgument.getItem(ctx, "item").getItem(), null))
                .then(Commands.literal("offhand").then(Commands.argument("off", ItemArgument.item(items))
                        .executes(ctx -> useItem(ctx, ItemArgument.getItem(ctx, "item").getItem(), ItemArgument.getItem(ctx, "off").getItem()))))));
        root.then(Commands.literal("craft").then(Commands.argument("item", ItemArgument.item(items)).executes(ctx -> craft(ctx, 1))
                .then(Commands.argument("count", IntegerArgumentType.integer(1, 576)).executes(ctx -> craft(ctx, IntegerArgumentType.getInteger(ctx, "count"))))));
        root.then(Commands.literal("recipes").then(Commands.argument("item", ItemArgument.item(items)).executes(BotCommands::recipes)));
        root.then(Commands.literal("insert").then(Commands.argument("pos", BlockPosArgument.blockPos())
                .then(Commands.argument("item", ItemArgument.item(items)).executes(ctx -> insert(ctx, 64, null))
                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 2304)).executes(ctx -> insert(ctx, IntegerArgumentType.getInteger(ctx, "count"), null))
                                .then(Commands.argument("side", StringArgumentType.word())
                                        .executes(ctx -> insert(ctx, IntegerArgumentType.getInteger(ctx, "count"), StringArgumentType.getString(ctx, "side"))))))));
        root.then(Commands.literal("extract").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> extract(ctx, null, 2304, null))
                .then(Commands.argument("item", ItemArgument.item(items)).executes(ctx -> extract(ctx, ItemArgument.getItem(ctx, "item").getItem(), 2304, null))
                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 2304))
                                .executes(ctx -> extract(ctx, ItemArgument.getItem(ctx, "item").getItem(), IntegerArgumentType.getInteger(ctx, "count"), null))
                                .then(Commands.argument("side", StringArgumentType.word()).executes(ctx -> extract(ctx, ItemArgument.getItem(ctx, "item").getItem(),
                                        IntegerArgumentType.getInteger(ctx, "count"), StringArgumentType.getString(ctx, "side"))))))));
        root.then(Commands.literal("contents").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> contents(ctx, null))
                .then(Commands.argument("side", StringArgumentType.word()).executes(ctx -> contents(ctx, StringArgumentType.getString(ctx, "side"))))));
        root.then(Commands.literal("drop").then(Commands.argument("item", ItemArgument.item(items))
                .then(Commands.argument("count", IntegerArgumentType.integer(1, 2304)).executes(BotCommands::drop))));
        root.then(Commands.literal("menu").executes(ctx -> menuOut(ctx, new JsonObject())));
        root.then(Commands.literal("click").then(Commands.argument("slot", IntegerArgumentType.integer(-999, 999)).executes(ctx -> click(ctx, 0, "pickup"))
                .then(Commands.argument("button", IntegerArgumentType.integer(0, 40)).executes(ctx -> click(ctx, IntegerArgumentType.getInteger(ctx, "button"), "pickup"))
                        .then(Commands.argument("type", StringArgumentType.word())
                                .executes(ctx -> click(ctx, IntegerArgumentType.getInteger(ctx, "button"), StringArgumentType.getString(ctx, "type")))))));
        root.then(Commands.literal("mobs").executes(ctx -> mobs(ctx, 16, ""))
                .then(Commands.argument("radius", IntegerArgumentType.integer(1, 48)).executes(ctx -> mobs(ctx, IntegerArgumentType.getInteger(ctx, "radius"), ""))
                        .then(Commands.argument("filter", StringArgumentType.word()).executes(ctx -> mobs(ctx, IntegerArgumentType.getInteger(ctx, "radius"), StringArgumentType.getString(ctx, "filter"))))));
        root.then(Commands.literal("attack").then(Commands.argument("filter", StringArgumentType.word()).executes(BotCommands::attack)));
        root.then(Commands.literal("useon").then(Commands.argument("filter", StringArgumentType.word()).executes(ctx -> useOn(ctx, null))
                .then(Commands.argument("item", ItemArgument.item(items)).executes(ctx -> useOn(ctx, ItemArgument.getItem(ctx, "item").getItem())))));
        // shift + right-click: a vehicle's own inventory (a rocket's fuel slot), a villager's...
        root.then(Commands.literal("sneakon").then(Commands.argument("filter", StringArgumentType.word()).executes(ctx -> {
            BotPlayer sb = bot(ctx);
            if (sb != null) sb.setShiftKeyDown(true);
            try { return useOn(ctx, null); } finally { if (sb != null) sb.setShiftKeyDown(false); }
        })));
        root.then(Commands.literal("take").then(Commands.argument("item", ItemArgument.item(items)).executes(ctx -> take(ctx, 64))
                .then(Commands.argument("count", IntegerArgumentType.integer(1, 2304)).executes(ctx -> take(ctx, IntegerArgumentType.getInteger(ctx, "count"))))));
        root.then(Commands.literal("store").then(Commands.argument("item", ItemArgument.item(items)).executes(BotCommands::store)));
        root.then(Commands.literal("san").then(Commands.argument("action", IntegerArgumentType.integer(0, 5))
                .then(Commands.argument("pos", BlockPosArgument.blockPos()).then(Commands.argument("slot", IntegerArgumentType.integer(-1, 99))
                        .then(Commands.argument("value", IntegerArgumentType.integer(-1, 999)).executes(ctx -> san(ctx, ""))
                                .then(Commands.argument("text", StringArgumentType.word()).executes(ctx -> san(ctx, StringArgumentType.getString(ctx, "text")))))))));
        root.then(Commands.literal("button").then(Commands.argument("id", IntegerArgumentType.integer(0, 999)).executes(BotCommands::button)));
        root.then(Commands.literal("close").executes(BotCommands::close));
        event.getDispatcher().register(root);
    }

    // ---- output

    private static int send(CommandContext<CommandSourceStack> ctx, JsonObject o) {
        if (!o.has("ok")) o.addProperty("ok", true);
        if (bot != null && !bot.messages.isEmpty()) {
            JsonArray m = new JsonArray();
            bot.takeMessages().forEach(m::add);
            o.add("msgs", m);
        }
        String text = o.toString();
        ctx.getSource().sendSuccess(() -> Component.literal(text), false);
        return o.get("ok").getAsBoolean() ? 1 : 0;
    }

    private static int fail(CommandContext<CommandSourceStack> ctx, String error) {
        JsonObject o = new JsonObject();
        o.addProperty("ok", false);
        o.addProperty("error", error);
        return send(ctx, o);
    }

    private static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private static String id(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    private static String pos(BlockPos p) {
        return p.getX() + " " + p.getY() + " " + p.getZ();
    }

    private static String stack(ItemStack s) {
        return s.isEmpty() ? "" : id(s.getItem()) + (s.getCount() > 1 ? "*" + s.getCount() : "");
    }

    private static String ingredient(Ingredient ing) {
        ItemStack[] options = ing.getItems();
        if (options.length == 0) return "?";
        StringBuilder sb = new StringBuilder(id(options[0].getItem()));
        for (int i = 1; i < Math.min(3, options.length); i++) sb.append('|').append(id(options[i].getItem()));
        if (options.length > 3) sb.append("|…");
        return sb.toString();
    }

    // ---- the bot

    @Nullable
    private static BotPlayer bot(CommandContext<CommandSourceStack> ctx) {
        if (bot == null || bot.isRemoved()) {
            fail(ctx, "no bot: run /dcbot spawn first");
            return null;
        }
        return bot;
    }

    private static Path saveFile(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("dcbot.dat");
    }

    private static int spawn(CommandContext<CommandSourceStack> ctx, boolean fresh, @Nullable BlockPos at) {
        MinecraftServer server = ctx.getSource().getServer();
        ServerLevel level = server.overworld();
        if (bot == null) {
            bot = new BotPlayer(level, new GameProfile(UUID.nameUUIDFromBytes(("dcbot:" + NAME).getBytes()), NAME));
            bot.getInventory().clearContent();
            if (!fresh) load(server);
        }
        if (fresh) {
            bot.getInventory().clearContent();
            bot.travelled = 0;
            bot.workTicks = 0;
            bot.closeContainer();
        }
        if (fresh || at != null || bot.position().equals(Vec3.ZERO)) {
            if (at != null && !fresh) level = bot.serverLevel(); // "spawn x y z" stays in the bot's dimension
            BlockPos target = at != null ? at : level.getSharedSpawnPos();
            BlockPos stand = standable(level, target, at == null);
            if (stand == null) return fail(ctx, "nowhere to stand near " + pos(target));
            teleport(level, stand);
        }
        JsonObject o = new JsonObject();
        o.addProperty("bot", NAME);
        describe(o);
        return send(ctx, o);
    }

    private static void describe(JsonObject o) {
        BotPlayer b = bot;
        o.addProperty("pos", pos(b.blockPosition()));
        o.addProperty("travelled", Math.round(b.travelled));
        o.addProperty("workTicks", b.workTicks);
        if (b.containerMenu != b.inventoryMenu) o.addProperty("menu", b.menuTitle);
    }

    private static int status(CommandContext<CommandSourceStack> ctx) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        JsonObject o = new JsonObject();
        describe(o);
        o.addProperty("dimension", b.level().dimension().location().toString());
        o.addProperty("time", b.level().getDayTime() % 24000);
        o.addProperty("freeSlots", (int) b.getInventory().items.stream().filter(ItemStack::isEmpty).count());
        return send(ctx, o);
    }

    private static int inv(CommandContext<CommandSourceStack> ctx) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        Map<String, Integer> counts = new LinkedHashMap<>();
        int free = 0;
        for (ItemStack s : b.getInventory().items) {
            if (s.isEmpty()) free++;
            else counts.merge(id(s.getItem()), s.getCount(), Integer::sum);
        }
        for (ItemStack s : b.getInventory().armor) if (!s.isEmpty()) counts.merge(id(s.getItem()), s.getCount(), Integer::sum);
        for (ItemStack s : b.getInventory().offhand) if (!s.isEmpty()) counts.merge(id(s.getItem()), s.getCount(), Integer::sum);
        JsonObject items = new JsonObject();
        counts.forEach(items::addProperty);
        JsonObject o = new JsonObject();
        o.add("items", items);
        o.addProperty("freeSlots", free);
        return send(ctx, o);
    }

    // ---- moving

    /** A spot where the bot fits (two passable blocks over a solid one), searching up and down from target. */
    @Nullable
    private static BlockPos standable(ServerLevel level, BlockPos target, boolean surface) {
        level.getChunk(target.getX() >> 4, target.getZ() >> 4);
        if (!surface) return standableColumn(level, target);
        // on the surface (e.g. over a river or lake): the nearest dry column, up to 8 blocks away
        for (int r = 0; r <= 8; r++)
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int x = target.getX() + dx, z = target.getZ() + dz;
                    level.getChunk(x >> 4, z >> 4);
                    BlockPos p = standableColumn(level, new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z));
                    if (p != null) return p;
                }
        return null;
    }

    @Nullable
    private static BlockPos standableColumn(ServerLevel level, BlockPos target) {
        BlockPos dry = standableColumn(level, target, false);
        // no dry spot: under water, as a player swimming to the bottom (a river bed of clay...)
        return dry != null ? dry : standableColumn(level, target, true);
    }

    @Nullable
    private static BlockPos standableColumn(ServerLevel level, BlockPos target, boolean swim) {
        for (int d = 0; d <= 24; d++) {
            for (int sign : d == 0 ? new int[]{1} : new int[]{1, -1}) {
                BlockPos p = target.above(d * sign);
                if (p.getY() <= level.getMinBuildHeight() || p.getY() >= level.getMaxBuildHeight() - 1) continue;
                if (level.getBlockState(p).getCollisionShape(level, p).isEmpty()
                        && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                        && !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()
                        && (level.getFluidState(p).isEmpty()
                            || swim && level.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER)
                                && !level.getFluidState(p.above()).is(net.minecraft.tags.FluidTags.LAVA))) return p;
            }
        }
        return null;
    }

    private static void teleport(ServerLevel level, BlockPos p) {
        BotPlayer b = bot;
        if (b.serverLevel() != level) b.setServerLevel(level);
        else if (!b.position().equals(Vec3.ZERO)) b.travelled += Math.sqrt(b.blockPosition().distSqr(p));
        if (forcedLevel != null && forcedLevel != level) {
            for (long l : forced) botTicket(forcedLevel, l, false);
            forced.clear();
        }
        forcedLevel = level;
        b.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, b.getYRot(), 0);
        b.setOnGround(true); // standable() put it on a solid block (and digging in the air is 5x slower)
        // keep the 3x3 chunks around the bot loaded and ticking, like a player would
        Set<Long> want = new HashSet<>();
        ChunkPos c = new ChunkPos(p);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) want.add(ChunkPos.asLong(c.x + dx, c.z + dz));
        for (long l : new ArrayList<>(forced)) {
            if (!want.contains(l)) {
                botTicket(level, l, false);
                forced.remove(l);
            }
        }
        for (long l : want) {
            if (!forced.contains(l)) {
                botTicket(level, l, true);
                forced.add(l);
            }
        }
    }

    /** A ticking ticket: like a player nearby, the chunk gets random ticks (crops, sugar cane) and natural spawns. */
    private static void botTicket(ServerLevel level, long chunk, boolean add) {
        com.gitgaming.datacenter.cloud.CloudChunks.BOT.forceChunk(level, BOT_OWNER, ChunkPos.getX(chunk), ChunkPos.getZ(chunk), add, true);
    }

    /** Goes through the portal the bot stands in (nether or end), as a player standing in it would. */
    private static int portal(CommandContext<CommandSourceStack> ctx) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        ServerLevel level = b.serverLevel();
        BlockPos at = null;
        for (BlockPos p : new BlockPos[]{b.blockPosition(), b.blockPosition().above(), b.blockPosition().below()})
            if (level.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.Portal) { at = p; break; }
        if (at == null) return fail(ctx, "not standing in a portal");
        var portal = (net.minecraft.world.level.block.Portal) level.getBlockState(at).getBlock();
        var t = portal.getPortalDestination(level, b, at);
        if (t == null) return fail(ctx, "the portal leads nowhere from here");
        b.closeContainer();
        BlockPos dest = BlockPos.containing(t.pos());
        BlockPos stand = standable(t.newLevel(), dest, false);
        teleport(t.newLevel(), stand != null ? stand : dest);
        JsonObject o = new JsonObject();
        describe(o);
        o.addProperty("dimension", t.newLevel().dimension().location().toString());
        return send(ctx, o);
    }

    /**
     * Ad Astra's planet screen: a player clicks a planet, rides a lander down (holding jump to brake) and opens it on
     * the ground for the rocket item and the cargo. The bot has no client and no jump key, and Ad Astra's own landing
     * teleports it the way a real player is moved (which a fake player with no connection cannot survive), so this
     * does the same steps with the bot's own teleport: only from the planet screen, i.e. a rocket in orbit.
     */
    private static int land(CommandContext<CommandSourceStack> ctx, String dimension) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        net.minecraft.world.entity.Entity rocket = b.getVehicle();
        if (rocket == null || !rocket.getClass().getName().startsWith("earth.terrarium.adastra.common.entities.vehicles.Rocket"))
            return fail(ctx, "not in a rocket");
        if (!b.containerMenu.getClass().getName().contains("Planets")) return fail(ctx, "the rocket is not in orbit yet (no planet screen open)");
        ServerLevel to = b.server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                net.minecraft.resources.ResourceLocation.parse(dimension)));
        if (to == null) return fail(ctx, "no dimension " + dimension);
        List<ItemStack> cargo = new ArrayList<>();
        try {
            int tier = (int) rocket.getClass().getMethod("tier").invoke(rocket);
            Class<?> api = Class.forName("earth.terrarium.adastra.api.planets.PlanetApi");
            Object planets = api.getField("API").get(null);
            Object planet = api.getMethod("getPlanet", net.minecraft.resources.ResourceKey.class).invoke(planets, to.dimension());
            if (planet == null) return fail(ctx, dimension + " is not a planet");
            int need = (int) planet.getClass().getMethod("tier").invoke(planet);
            if (need > tier) return fail(ctx, dimension + " needs a tier " + need + " rocket");
            cargo.add((ItemStack) rocket.getClass().getMethod("getDropStack").invoke(rocket));
            net.minecraft.world.Container inv = (net.minecraft.world.Container) rocket.getClass().getMethod("inventory").invoke(rocket);
            for (int i = 0; i < inv.getContainerSize(); i++) if (!inv.getItem(i).isEmpty()) cargo.add(inv.getItem(i).copy());
        } catch (ReflectiveOperationException | RuntimeException e) {
            return fail(ctx, "could not land: " + e);
        }
        BlockPos stand = standable(to, new BlockPos(b.getBlockX(), 100, b.getBlockZ()), true);
        if (stand == null) return fail(ctx, "nowhere to land near " + b.getBlockX() + " ~ " + b.getBlockZ());
        b.closeContainer();
        b.stopRiding();
        rocket.discard();
        teleport(to, stand);
        for (ItemStack st : cargo) give(b, st);
        JsonObject o = new JsonObject();
        describe(o);
        o.addProperty("dimension", to.dimension().location().toString());
        JsonArray got = new JsonArray();
        for (ItemStack st : cargo) got.add(stack(st));
        o.add("got", got);
        return send(ctx, o);
    }

    private static int jump(CommandContext<CommandSourceStack> ctx, boolean down) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        b.setJumping(down);
        try {
            Class.forName("earth.terrarium.adastra.common.utils.KeybindManager")
                    .getMethod("set", net.minecraft.world.entity.player.Player.class, boolean.class, boolean.class, boolean.class)
                    .invoke(null, b, down, false, false);
        } catch (ClassNotFoundException e) {
            // no Ad Astra: the vanilla jump flag is all there is
        } catch (ReflectiveOperationException e) {
            return fail(ctx, "could not press jump: " + e);
        }
        JsonObject o = new JsonObject();
        o.addProperty("jump", down);
        return send(ctx, o);
    }

    private static int moveTo(CommandContext<CommandSourceStack> ctx, BlockPos target, boolean surface) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        ServerLevel level = b.serverLevel();
        BlockPos stand = standable(level, target, surface);
        if (stand == null) return fail(ctx, "nowhere to stand near " + (surface ? target.getX() + " ~ " + target.getZ() : pos(target)));
        b.closeContainer();
        teleport(level, stand);
        JsonObject o = new JsonObject();
        describe(o);
        o.addProperty("below", id(level.getBlockState(stand.below())));
        return send(ctx, o);
    }

    // ---- looking

    private static int scan(CommandContext<CommandSourceStack> ctx, int r, String filter) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        ServerLevel level = b.serverLevel();
        BlockPos c = b.blockPosition();
        Map<String, int[]> found = new LinkedHashMap<>(); // id -> count, nearest dist², x, y, z
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r; dx++) for (int dy = -r; dy <= r; dy++) for (int dz = -r; dz <= r; dz++) {
            p.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
            if (!level.isLoaded(p)) continue;
            String id = id(level.getBlockState(p));
            if (filter.isEmpty() ? BORING.contains(id) : !id.contains(filter)) continue;
            int d2 = dx * dx + dy * dy + dz * dz;
            int[] e = found.computeIfAbsent(id, k -> new int[]{0, Integer.MAX_VALUE, 0, 0, 0});
            e[0]++;
            if (d2 < e[1]) {
                e[1] = d2;
                e[2] = p.getX();
                e[3] = p.getY();
                e[4] = p.getZ();
            }
        }
        JsonObject blocks = new JsonObject();
        found.entrySet().stream().sorted((a, z) -> Integer.compare(a.getValue()[1], z.getValue()[1])).limit(40)
                .forEach(e -> blocks.addProperty(e.getKey(), e.getValue()[0] + " nearest " + e.getValue()[2] + " " + e.getValue()[3] + " " + e.getValue()[4]));
        JsonObject o = new JsonObject();
        o.addProperty("pos", pos(c));
        o.add("blocks", blocks);
        if (found.size() > 40) o.addProperty("more", found.size() - 40);
        return send(ctx, o);
    }

    private static int block(CommandContext<CommandSourceStack> ctx) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        BlockPos p = BlockPosArgument.getBlockPos(ctx, "pos");
        ServerLevel level = b.serverLevel();
        if (!level.isLoaded(p)) return fail(ctx, "not loaded");
        JsonObject o = new JsonObject();
        o.addProperty("state", level.getBlockState(p).toString().replace("Block{", "").replace("}", ""));
        BlockEntity be = level.getBlockEntity(p);
        if (be != null) {
            String nbt = be.saveWithoutMetadata(level.registryAccess()).toString();
            o.addProperty("data", nbt.length() > 700 ? nbt.substring(0, 700) + "…" : nbt);
        }
        o.addProperty("reach", b.canInteractWithBlock(p, 1.0));
        return send(ctx, o);
    }

    // ---- acting

    private static boolean reach(CommandContext<CommandSourceStack> ctx, BotPlayer b, BlockPos p) {
        if (!b.canInteractWithBlock(p, 1.0)) {
            fail(ctx, "out of reach (" + String.format(Locale.ROOT, "%.1f", Math.sqrt(b.getEyePosition().distanceToSqr(Vec3.atCenterOf(p))))
                    + " blocks): goto somewhere next to it first");
            return false;
        }
        // a player only reaches what it sees: the first block on the line to it must be it (or another part of it)
        // aim at the centre, then at each face (a player can hit any face it sees, not only the centre)
        BlockPos blocker = null;
        Vec3 c = Vec3.atCenterOf(p);
        java.util.List<Vec3> aims = new java.util.ArrayList<>();
        aims.add(c);
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values())
            aims.add(c.add(d.getStepX() * 0.45, d.getStepY() * 0.45, d.getStepZ() * 0.45));
        for (Vec3 aim : aims) {
            BlockHitResult hit = b.level().clip(new ClipContext(b.getEyePosition(), aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, b));
            if (hit.getType() != HitResult.Type.BLOCK || hit.getBlockPos().equals(p)
                    || b.level().getBlockState(hit.getBlockPos()).getBlock() == b.level().getBlockState(p).getBlock()) return true;
            if (blocker == null) blocker = hit.getBlockPos();
        }
        fail(ctx, "not in sight: " + id(b.level().getBlockState(blocker)) + " at " + pos(blocker) + " is in the way");
        return false;
    }

    /** After the ground under it is dug, the bot falls to the next solid block. */
    private static void settle(BotPlayer b) {
        BlockPos at = b.blockPosition();
        ServerLevel level = b.serverLevel();
        if (!level.getBlockState(at.below()).getCollisionShape(level, at.below()).isEmpty()) return;
        BlockPos p = at;
        while (p.getY() > level.getMinBuildHeight() + 1 && level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) p = p.below();
        if (level.getFluidState(p).isEmpty()) teleport(level, p);
    }

    /** Puts inventory slot i in the main hand. */
    private static void hold(BotPlayer b, int i) {
        Inventory inv = b.getInventory();
        if (i == inv.selected) return;
        if (Inventory.isHotbarSlot(i)) {
            inv.selected = i;
            return;
        }
        ItemStack a = inv.getItem(i);
        inv.setItem(i, inv.getItem(inv.selected));
        inv.setItem(inv.selected, a);
    }

    private static int find(BotPlayer b, Item item) {
        Inventory inv = b.getInventory();
        for (int i = 0; i < inv.items.size(); i++) if (inv.items.get(i).is(item)) return i;
        return -1;
    }

    private static void holdEmpty(BotPlayer b) {
        Inventory inv = b.getInventory();
        if (b.getMainHandItem().isEmpty()) return;
        for (int i = 0; i < inv.items.size(); i++) {
            if (inv.items.get(i).isEmpty()) {
                hold(b, i);
                return;
            }
        }
    }

    private static void lookAt(BotPlayer b, Vec3 target) {
        Vec3 d = target.subtract(b.getEyePosition());
        double h = Math.sqrt(d.x * d.x + d.z * d.z);
        b.setYRot((float) (Math.toDegrees(Math.atan2(d.z, d.x)) - 90));
        b.setXRot((float) -Math.toDegrees(Math.atan2(d.y, h)));
        b.setYHeadRot(b.getYRot());
    }

    /** Into the bag; what does not fit falls at the bot's feet (counted in {@link #droppedFull}). */
    private static void give(BotPlayer b, ItemStack s) {
        if (!b.getInventory().add(s) && !s.isEmpty()) {
            droppedFull += s.getCount();
            // straight down at the feet: a thrown stack can roll into a hole or a cave out of reach
            net.minecraft.world.entity.item.ItemEntity e = new net.minecraft.world.entity.item.ItemEntity(b.level(), b.getX(), b.getY() + 0.25, b.getZ(), s);
            e.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            e.setPickUpDelay(10);
            b.level().addFreshEntity(e);
        }
    }

    private static int droppedFull;

    /** Picks up the items and experience lying around p, as a player walking over them. */
    private static JsonArray pickUp(BotPlayer b, BlockPos p) {
        JsonArray got = new JsonArray();
        leftBehind = 0;
        AABB box = new AABB(p).inflate(3.5);   // what a player walking around there picks up (dropped items fly a little)
        for (ItemEntity e : b.level().getEntitiesOfClass(ItemEntity.class, box)) {
            ItemStack s = e.getItem().copy();
            String what = stack(s);
            int before = s.getCount();
            b.getInventory().add(s);
            if (s.getCount() < before) got.add(what);
            if (s.isEmpty()) e.discard();
            else {
                e.setItem(s);
                leftBehind += s.getCount();
            }
        }
        for (ExperienceOrb orb : b.level().getEntitiesOfClass(ExperienceOrb.class, box)) {
            b.giveExperiencePoints(orb.getValue());
            orb.discard();
        }
        return got;
    }

    private static int leftBehind;

    private static int dig(CommandContext<CommandSourceStack> ctx) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        BlockPos p = BlockPosArgument.getBlockPos(ctx, "pos");
        ServerLevel level = b.serverLevel();
        BlockState state = level.getBlockState(p);
        if (state.isAir()) return fail(ctx, "nothing there");
        if (state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) return fail(ctx, "a fluid cannot be broken: pick it up with a bucket");
        if (state.getDestroySpeed(level, p) < 0) return fail(ctx, id(state) + " cannot be broken");
        if (!reach(ctx, b, p)) return 0;
        b.closeContainer();
        // the best tool it carries: one that harvests the block, then the fastest
        Inventory inv = b.getInventory();
        int best = -1;
        float bestScore = -1;
        for (int i = 0; i < inv.items.size(); i++) {
            ItemStack s = inv.items.get(i);
            float score = s.getDestroySpeed(state) + (s.isCorrectToolForDrops(state) ? 1000 : 0);
            if (!s.isEmpty() && score > bestScore && score > 1) {
                best = i;
                bestScore = score;
            }
        }
        if (best >= 0) hold(b, best);
        else holdEmpty(b);
        lookAt(b, Vec3.atCenterOf(p));
        boolean harvest = state.canHarvestBlock(level, p, b);
        float progress = state.getDestroyProgress(b, level, p);
        int ticks = progress <= 0 ? -1 : (int) Math.ceil(1 / progress);
        // no player spends minutes on obsidian or debris by hand for nothing: stone in the way is fine, those are not
        if (!harvest && state.getDestroySpeed(level, p) >= 10)
            return fail(ctx, id(state) + " needs a better tool (it would drop nothing): carry one first");
        String tool = stack(b.getMainHandItem());
        net.minecraft.world.item.ItemStack held = b.getMainHandItem();
        if (!b.gameMode.destroyBlock(p)) return fail(ctx, "could not break " + id(state));
        b.workTicks += Math.max(ticks, 0);
        JsonObject o = new JsonObject();
        o.addProperty("broke", id(state));
        o.addProperty("tool", tool.isEmpty() ? "hand" : tool);
        o.addProperty("ticks", ticks);
        if (!harvest) o.addProperty("warning", "wrong tool: nothing drops");
        if (!tool.isEmpty() && held.isEmpty()) o.addProperty("toolBroke", tool);
        else if (held.isDamageableItem() && held.getMaxDamage() - held.getDamageValue() <= 10)
            o.addProperty("toolDurability", held.getMaxDamage() - held.getDamageValue());
        o.add("got", pickUp(b, p));
        if (leftBehind > 0) o.addProperty("warning", "inventory full: " + leftBehind + " items left on the ground");
        BlockPos was = b.blockPosition();
        settle(b);
        if (!was.equals(b.blockPosition())) o.addProperty("fell", pos(b.blockPosition()));
        return send(ctx, o);
    }

    @Nullable
    private static Direction direction(@Nullable String s) {
        if (s == null) return null;
        for (Direction d : Direction.values()) if (d.getName().equalsIgnoreCase(s)) return d;
        return null;
    }

    private static int place(CommandContext<CommandSourceStack> ctx, @Nullable String look) throws CommandSyntaxException {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        BlockPos p = BlockPosArgument.getBlockPos(ctx, "pos");
        Item item = ItemArgument.getItem(ctx, "item").getItem();
        ServerLevel level = b.serverLevel();
        Direction lookDir = direction(look);
        if (look != null && lookDir == null) return fail(ctx, "look must be north, south, east, west, up or down");
        int slot = find(b, item);
        if (slot < 0) return fail(ctx, "no " + id(item) + " in the inventory");
        if (!level.getBlockState(p).canBeReplaced()) return fail(ctx, "occupied by " + id(level.getBlockState(p)));
        if (!reach(ctx, b, p)) return 0;
        if (b.getBoundingBox().intersects(new AABB(p))) return fail(ctx, "the bot stands there: goto somewhere else first");
        // click the face of a neighbour, as a player must
        Direction against = null;
        // with a direction, a player looking that way clicks the face of the block there (a bus, a hopper attach to it)
        if (lookDir != null) {
            BlockState n = level.getBlockState(p.relative(lookDir));
            if (!n.isAir() && !n.canBeReplaced()) against = lookDir;
        }
        if (against == null) for (Direction d : Direction.values()) {
            BlockState n = level.getBlockState(p.relative(d));
            if (!n.isAir() && !n.canBeReplaced()) {
                against = d;
                break;
            }
        }
        if (against == null) return fail(ctx, "nothing next to " + pos(p) + " to place against");
        b.closeContainer();
        hold(b, slot);
        if (lookDir == null) lookAt(b, Vec3.atCenterOf(p));
        else {
            b.setYRot(lookDir.getAxis().isHorizontal() ? lookDir.toYRot() : b.getYRot());
            b.setXRot(lookDir == Direction.UP ? -90 : lookDir == Direction.DOWN ? 90 : 0);
            b.setYHeadRot(b.getYRot());
        }
        BlockPos on = p.relative(against);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(p).relative(against, 0.5), against.getOpposite(), on, false);
        // a full bucket pours where the player looks rather than through the clicked block (useItemOn passes)
        if (b.getMainHandItem().getItem() instanceof net.minecraft.world.item.BucketItem bucket
                && bucket.content != net.minecraft.world.level.material.Fluids.EMPTY) {
            ItemStack held = b.getMainHandItem();
            if (!bucket.emptyContents(b, level, p, hit, held)) return fail(ctx, "could not pour " + id(item));
            bucket.checkExtraContent(b, level, held, p);
            b.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.BucketItem.getEmptySuccessItem(held, b));
            JsonObject o = new JsonObject();
            o.addProperty("placed", level.getBlockState(p).toString().replace("Block{", "").replace("}", ""));
            return send(ctx, o);
        }
        b.setShiftKeyDown(true); // so the neighbour's own use (a chest, a machine) does not get in the way
        InteractionResult r = b.gameMode.useItemOn(b, level, b.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        b.setShiftKeyDown(false);
        if (b.containerMenu != b.inventoryMenu) b.closeContainer();
        BlockState now = level.getBlockState(p);
        if (now.isAir() || !r.consumesAction()) return fail(ctx, "could not place " + id(item) + " (" + r + ")");
        JsonObject o = new JsonObject();
        o.addProperty("placed", now.toString().replace("Block{", "").replace("}", ""));
        return send(ctx, o);
    }

    private static int use(CommandContext<CommandSourceStack> ctx, @Nullable Item item) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        BlockPos p = BlockPosArgument.getBlockPos(ctx, "pos");
        ServerLevel level = b.serverLevel();
        if (!reach(ctx, b, p)) return 0;
        if (item != null) {
            int slot = find(b, item);
            if (slot < 0) return fail(ctx, "no " + id(item) + " in the inventory");
            hold(b, slot);
        } else holdEmpty(b);
        b.closeContainer();
        lookAt(b, Vec3.atCenterOf(p));
        Direction face = Direction.getNearest(b.getEyePosition().subtract(Vec3.atCenterOf(p)));
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(p).relative(face, 0.5), face, p, false);
        InteractionResult r = b.gameMode.useItemOn(b, level, b.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        // like the client: when the block does nothing, the item is used on its own (a bucket on water, food, a flint and steel...)
        if (!r.consumesAction() && !b.getMainHandItem().isEmpty())
            r = b.gameMode.useItem(b, level, b.getMainHandItem(), InteractionHand.MAIN_HAND);
        JsonObject o = new JsonObject();
        o.addProperty("result", r.toString());
        if (item != null) o.addProperty("holding", stack(b.getMainHandItem()));
        o.addProperty("state", level.getBlockState(p).toString().replace("Block{", "").replace("}", ""));
        if (b.containerMenu != b.inventoryMenu) return menuOut(ctx, o);
        return send(ctx, o);
    }

    /** Right-click with an item in the air and hold until done (eat, a bucket of milk, Create's sandpaper with what to polish in the off hand...). */
    private static int useItem(CommandContext<CommandSourceStack> ctx, Item item, @Nullable Item off) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        ServerLevel level = b.serverLevel();
        Inventory inv = b.getInventory();
        int slot = find(b, item);
        if (slot < 0) return fail(ctx, "no " + id(item) + " in the inventory");
        b.closeContainer();
        if (off != null) {
            int o = find(b, off);
            if (o < 0) return fail(ctx, "no " + id(off) + " in the inventory");
            ItemStack was = inv.offhand.get(0);
            inv.offhand.set(0, inv.items.get(o));
            inv.items.set(o, was);
            slot = find(b, item);
        }
        hold(b, slot);
        InteractionResult r = b.gameMode.useItem(b, level, b.getMainHandItem(), InteractionHand.MAIN_HAND);
        int ticks = 0;
        if (b.isUsingItem()) {
            ticks = b.getUseItem().getUseDuration(b);
            b.finishUsing();
        }
        b.workTicks += ticks;
        JsonObject o = new JsonObject();
        o.addProperty("result", r.toString());
        o.addProperty("ticks", ticks);
        o.addProperty("holding", stack(b.getMainHandItem()));
        ItemStack left = inv.offhand.get(0);
        if (off != null && !left.isEmpty()) {   // back into the bag
            inv.offhand.set(0, ItemStack.EMPTY);
            if (!inv.add(left)) b.drop(left, false);
        }
        return send(ctx, o);
    }

    // ---- mobs

    private static String id(net.minecraft.world.entity.Entity e) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
    }

    private static int mobs(CommandContext<CommandSourceStack> ctx, int r, String filter) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        Map<String, int[]> found = new LinkedHashMap<>();
        for (net.minecraft.world.entity.LivingEntity e : b.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, b.getBoundingBox().inflate(r))) {
            if (e == b || !e.isAlive() || !id(e).contains(filter)) continue;
            int d2 = (int) e.distanceToSqr(b);
            int[] v = found.computeIfAbsent(id(e), k -> new int[]{0, Integer.MAX_VALUE, 0, 0, 0});
            v[0]++;
            if (d2 < v[1]) { v[1] = d2; v[2] = e.getBlockX(); v[3] = e.getBlockY(); v[4] = e.getBlockZ(); }
        }
        JsonObject m = new JsonObject();
        found.forEach((k, v) -> m.addProperty(k, v[0] + " nearest " + v[2] + " " + v[3] + " " + v[4]));
        JsonObject o = new JsonObject();
        o.addProperty("pos", pos(b.blockPosition()));
        o.add("mobs", m);
        return send(ctx, o);
    }

    /** The nearest living entity whose id contains filter, within 24 blocks; the bot walks next to it. */
    @Nullable
    private static net.minecraft.world.entity.LivingEntity approach(CommandContext<CommandSourceStack> ctx, BotPlayer b, String filter) {
        return approach(ctx, b, filter, Set.of());
    }

    @Nullable
    private static net.minecraft.world.entity.LivingEntity approach(CommandContext<CommandSourceStack> ctx, BotPlayer b, String filter,
                                                                    Set<net.minecraft.world.entity.Entity> skip) {
        return approach(ctx, b, filter, skip, net.minecraft.world.entity.LivingEntity.class);
    }

    /** Any entity class: useon also right-clicks vehicles (a rocket to board or fuel), not only mobs. */
    @Nullable
    private static <T extends net.minecraft.world.entity.Entity> T approach(CommandContext<CommandSourceStack> ctx, BotPlayer b, String filter,
                                                                            Set<net.minecraft.world.entity.Entity> skip, Class<T> cls) {
        T best = null;
        for (T e : b.level().getEntitiesOfClass(cls, b.getBoundingBox().inflate(24)))
            if (e != b && e.isAlive() && !skip.contains(e) && !(e instanceof net.minecraft.world.entity.player.Player)
                    && !(e instanceof net.minecraft.world.entity.item.ItemEntity) && id(e).contains(filter)
                    && (best == null || e.distanceToSqr(b) < best.distanceToSqr(b))) best = e;
        if (best == null) {
            if (skip.isEmpty()) fail(ctx, "no " + filter + " within 24 blocks");
            return null;
        }
        if (best.distanceTo(b) > 2.5) {
            BlockPos stand = standable(b.serverLevel(), best.blockPosition(), false);
            if (stand == null) {
                fail(ctx, "cannot get next to the " + id(best) + " at " + pos(best.blockPosition()));
                return null;
            }
            b.closeContainer();
            teleport(b.serverLevel(), stand);
        }
        lookAt(b, best.getEyePosition());
        return best;
    }

    /** Hits the nearest matching mob with the best weapon it carries until it dies, and picks up the drops. */
    private static int attack(CommandContext<CommandSourceStack> ctx) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        net.minecraft.world.entity.LivingEntity e = approach(ctx, b, StringArgumentType.getString(ctx, "filter"));
        if (e == null) return 0;
        Inventory inv = b.getInventory();
        int best = -1;
        double bestDmg = 1;
        for (int i = 0; i < inv.items.size(); i++) {
            ItemStack s = inv.items.get(i);
            double dmg = s.getAttributeModifiers().modifiers().stream()
                    .filter(m -> m.attribute().is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE))
                    .mapToDouble(m -> m.modifier().amount()).sum() + 1;
            if (dmg > bestDmg) { bestDmg = dmg; best = i; }
        }
        if (best >= 0) hold(b, best);
        else holdEmpty(b);
        String weapon = stack(b.getMainHandItem());
        // a fake player never ticks, so the held weapon's attack damage is not applied by itself: apply it as equipping would
        List<Runnable> unequip = new ArrayList<>();
        b.getMainHandItem().forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (attr, mod) -> {
            var inst = b.getAttribute(attr);
            if (inst != null && !inst.hasModifier(mod.id())) {
                inst.addTransientModifier(mod);
                unequip.add(() -> inst.removeModifier(mod.id()));
            }
        });
        String what = id(e);
        int hits = 0;
        while (e.isAlive() && hits < 40) {
            b.chargeAttack();   // a fully charged swing, as a player waiting for the cooldown
            e.invulnerableTime = 0;
            b.attack(e);
            hits++;
            if (e.isAlive() && e.distanceTo(b) > 4) approach(ctx, b, what);
        }
        unequip.forEach(Runnable::run);
        b.workTicks += hits * 12L;
        BlockPos at = e.blockPosition();
        JsonObject o = new JsonObject();
        o.addProperty("target", what);
        o.addProperty("weapon", weapon.isEmpty() ? "hand" : weapon);
        o.addProperty("hits", hits);
        o.addProperty("killed", !e.isAlive());
        o.add("got", pickUp(b, at));
        o.addProperty("health", Math.round(b.getHealth()));
        return send(ctx, o);
    }

    /** Right-clicks the nearest matching mob, with an item or an empty hand (shears on a sheep, a bucket on a cow...). */
    private static int useOn(CommandContext<CommandSourceStack> ctx, @Nullable Item item) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        if (item != null && find(b, item) < 0) return fail(ctx, "no " + id(item) + " in the inventory");
        // the nearest one where it does something (a sheep not yet shorn...), trying up to 8
        Set<net.minecraft.world.entity.Entity> tried = new HashSet<>();
        net.minecraft.world.entity.Entity e = null;
        InteractionResult r = InteractionResult.PASS;
        while (tried.size() < 8) {
            net.minecraft.world.entity.Entity next = approach(ctx, b, StringArgumentType.getString(ctx, "filter"), tried, net.minecraft.world.entity.Entity.class);
            if (next == null) {
                if (e == null) return 0;
                break;
            }
            e = next;
            tried.add(e);
            if (item != null) {
                int slot = find(b, item);
                if (slot < 0) break; // used up by the last try (an event handler can take it and still answer PASS)
                hold(b, slot);
            } else holdEmpty(b);
            ItemStack before = b.getMainHandItem().copy();
            r = b.interactOn(e, InteractionHand.MAIN_HAND);
            if (r.consumesAction() || !ItemStack.matches(before, b.getMainHandItem())) break;
        }
        JsonObject o = new JsonObject();
        o.addProperty("target", id(e));
        o.addProperty("result", r.toString());
        if (item != null) o.addProperty("holding", stack(b.getMainHandItem()));
        o.add("got", pickUp(b, e.blockPosition()));
        if (b.containerMenu != b.inventoryMenu) return menuOut(ctx, o);
        return send(ctx, o);
    }

    // ---- crafting

    private static boolean nearCraftingTable(BotPlayer b) {
        BlockPos c = b.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-4, -3, -4), c.offset(4, 3, 4))) {
            String path = BuiltInRegistries.BLOCK.getKey(b.level().getBlockState(p).getBlock()).getPath();
            if ((path.endsWith("crafting_table") || path.endsWith("workbench")) && b.canInteractWithBlock(p, 1.0)) return true;
        }
        return false;
    }

    private static int craft(CommandContext<CommandSourceStack> ctx, int wanted) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        Item target = ItemArgument.getItem(ctx, "item").getItem();
        ServerLevel level = b.serverLevel();
        var registries = level.registryAccess();
        List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
        for (RecipeHolder<CraftingRecipe> h : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (!h.value().isSpecial() && h.value().getResultItem(registries).is(target)) recipes.add(h);
        }
        if (recipes.isEmpty()) return fail(ctx, "no crafting-table recipe makes " + id(target) + ": try /dcbot recipes");
        boolean table = nearCraftingTable(b);
        Inventory inv = b.getInventory();
        int made = 0;
        droppedFull = 0;
        String why = "";
        JsonArray missing = new JsonArray();
        outer:
        while (made < wanted) {
            for (RecipeHolder<CraftingRecipe> h : recipes) {
                CraftingRecipe r = h.value();
                NonNullList<Ingredient> ings = r.getIngredients();
                int w, ht;
                List<Ingredient> grid = new ArrayList<>(ings);
                if (r instanceof ShapedRecipe s) {
                    w = s.getWidth();
                    ht = s.getHeight();
                } else {
                    w = ht = ings.size() <= 4 ? 2 : 3;
                    while (grid.size() < w * ht) grid.add(Ingredient.EMPTY);
                }
                if ((w > 2 || ht > 2) && !table) {
                    why = "needs a crafting table within reach (3x3 recipe)";
                    continue;
                }
                List<ItemStack> copy = new ArrayList<>();
                for (ItemStack s : inv.items) copy.add(s.copy());
                List<ItemStack> input = new ArrayList<>();
                JsonArray lack = new JsonArray();
                for (Ingredient ing : grid) {
                    if (ing.isEmpty()) {
                        input.add(ItemStack.EMPTY);
                        continue;
                    }
                    int k = -1;
                    for (int i = 0; i < copy.size(); i++) if (!copy.get(i).isEmpty() && ing.test(copy.get(i))) { k = i; break; }
                    if (k < 0) {
                        lack.add(ingredient(ing));
                        input.add(ItemStack.EMPTY);
                        continue;
                    }
                    input.add(copy.get(k).copyWithCount(1));
                    copy.get(k).shrink(1);
                }
                if (!lack.isEmpty()) {
                    if (missing.isEmpty()) missing = lack;
                    why = "missing ingredients";
                    continue;
                }
                CraftingInput in = CraftingInput.of(w, ht, input);
                if (!r.matches(in, level)) {
                    why = "the recipe did not match";
                    continue;
                }
                ItemStack out = r.assemble(in, registries);
                NonNullList<ItemStack> rem = r.getRemainingItems(in);
                for (int i = 0; i < copy.size(); i++) inv.items.set(i, copy.get(i));
                made += out.getCount();
                out.onCraftedBy(level, b, out.getCount());
                give(b, out);
                for (ItemStack s : rem) if (!s.isEmpty()) give(b, s.copy());
                continue outer;
            }
            break;
        }
        JsonObject o = new JsonObject();
        o.addProperty("ok", made > 0);
        o.addProperty("made", made);
        o.addProperty("item", id(target));
        if (droppedFull > 0) o.addProperty("warning", "inventory full: " + droppedFull + " dropped at the bot's feet (pickup)");
        if (made < wanted) {
            o.addProperty("stopped", why);
            if (!missing.isEmpty()) o.add("missing", missing);
        }
        return send(ctx, o);
    }

    private static int recipes(CommandContext<CommandSourceStack> ctx) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        Item target = ItemArgument.getItem(ctx, "item").getItem();
        ServerLevel level = b.serverLevel();
        JsonArray list = new JsonArray();
        for (RecipeHolder<?> h : level.getRecipeManager().getRecipes()) {
            Recipe<?> r = h.value();
            ItemStack res;
            try {
                res = r.getResultItem(level.registryAccess());
            } catch (RuntimeException e) {
                continue;
            }
            if (res == null || !res.is(target)) continue;
            JsonObject e = new JsonObject();
            e.addProperty("id", h.id().toString());
            e.addProperty("type", String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(r.getType())));
            e.addProperty("makes", res.getCount());
            JsonArray in = new JsonArray();
            if (r instanceof ProcessingRecipe pr) {
                e.addProperty("machine", pr.machine().name().toLowerCase(Locale.ROOT));
                for (ProcessingRecipe.Input i : pr.inputs()) in.add(ingredient(i.ingredient()) + (i.count() > 1 ? "*" + i.count() : ""));
                pr.tool().ifPresent(t -> e.addProperty("tool", ingredient(t)));
                e.addProperty("ticks", pr.time());
            } else {
                Map<String, Integer> merged = new LinkedHashMap<>();
                for (Ingredient i : r.getIngredients()) if (!i.isEmpty()) merged.merge(ingredient(i), 1, Integer::sum);
                merged.forEach((k, v) -> in.add(k + (v > 1 ? "*" + v : "")));
                if (r instanceof ShapedRecipe s) e.addProperty("grid", s.getWidth() + "x" + s.getHeight());
            }
            e.add("in", in);
            list.add(e);
            if (list.size() >= 8) break;
        }
        JsonObject o = new JsonObject();
        o.addProperty("ok", !list.isEmpty());
        o.add("recipes", list);
        return send(ctx, o);
    }

    // ---- containers

    @Nullable
    private static IItemHandler handler(BotPlayer b, BlockPos p, @Nullable String side) {
        ServerLevel level = b.serverLevel();
        Direction d = direction(side);
        IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, p, d);
        if (h == null && side == null) h = level.getCapability(Capabilities.ItemHandler.BLOCK, p, Direction.UP);
        return h;
    }

    private static int insert(CommandContext<CommandSourceStack> ctx, int count, @Nullable String side) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        BlockPos p = BlockPosArgument.getBlockPos(ctx, "pos");
        Item item = ItemArgument.getItem(ctx, "item").getItem();
        if (!reach(ctx, b, p)) return 0;
        IItemHandler h = handler(b, p, side);
        if (h == null) return fail(ctx, "that block takes no items" + (side == null ? "" : " from " + side));
        int moved = 0;
        Inventory inv = b.getInventory();
        for (int i = 0; i < inv.items.size() && moved < count; i++) {
            ItemStack s = inv.items.get(i);
            if (!s.is(item)) continue;
            ItemStack part = s.split(Math.min(s.getCount(), count - moved));
            int n = part.getCount();
            ItemStack rest = ItemHandlerHelper.insertItemStacked(h, part, false);
            moved += n - rest.getCount();
            if (!rest.isEmpty()) {
                s.grow(rest.getCount());
                break;
            }
        }
        JsonObject o = new JsonObject();
        o.addProperty("ok", moved > 0);
        o.addProperty("inserted", moved);
        if (moved < count) o.addProperty("note", find(b, item) < 0 ? "ran out of " + id(item) : "the block is full or refuses it");
        return send(ctx, o);
    }

    private static int extract(CommandContext<CommandSourceStack> ctx, @Nullable Item item, int count, @Nullable String side) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        BlockPos p = BlockPosArgument.getBlockPos(ctx, "pos");
        if (!reach(ctx, b, p)) return 0;
        IItemHandler h = handler(b, p, side);
        if (h == null) return fail(ctx, "that block gives no items" + (side == null ? "" : " from " + side));
        int moved = 0;
        Map<String, Integer> got = new LinkedHashMap<>();
        for (int i = 0; i < h.getSlots() && moved < count; i++) {
            ItemStack in = h.getStackInSlot(i);
            if (in.isEmpty() || (item != null && !in.is(item))) continue;
            ItemStack s = h.extractItem(i, Math.min(count - moved, in.getMaxStackSize()), false);
            if (s.isEmpty()) continue;
            moved += s.getCount();
            got.merge(id(s.getItem()), s.getCount(), Integer::sum);
            give(b, s);
        }
        JsonObject o = new JsonObject();
        o.addProperty("ok", moved > 0);
        JsonObject g = new JsonObject();
        got.forEach(g::addProperty);
        o.add("got", g);
        return send(ctx, o);
    }

    private static int contents(CommandContext<CommandSourceStack> ctx, @Nullable String side) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        BlockPos p = BlockPosArgument.getBlockPos(ctx, "pos");
        IItemHandler h = handler(b, p, side);
        if (h == null) return fail(ctx, "that block has no item slots" + (side == null ? "" : " on " + side));
        JsonObject slots = new JsonObject();
        for (int i = 0; i < h.getSlots(); i++) {
            ItemStack s = h.getStackInSlot(i);
            if (!s.isEmpty()) slots.addProperty(String.valueOf(i), stack(s));
        }
        JsonObject o = new JsonObject();
        o.addProperty("slots", h.getSlots());
        o.add("items", slots);
        return send(ctx, o);
    }

    private static int drop(CommandContext<CommandSourceStack> ctx) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        Item item = ItemArgument.getItem(ctx, "item").getItem();
        int count = IntegerArgumentType.getInteger(ctx, "count");
        int left = count;
        for (ItemStack s : b.getInventory().items) {
            if (left <= 0) break;
            if (!s.is(item)) continue;
            int n = Math.min(left, s.getCount());
            s.shrink(n);
            left -= n;
        }
        JsonObject o = new JsonObject();
        o.addProperty("ok", left < count);
        o.addProperty("dropped", count - left);
        return send(ctx, o);
    }

    // ---- menus

    private static int menuOut(CommandContext<CommandSourceStack> ctx, JsonObject o) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        AbstractContainerMenu m = b.containerMenu;
        if (m == b.inventoryMenu) {
            o.addProperty("menu", "none");
            return send(ctx, o);
        }
        o.addProperty("menu", b.menuTitle);
        try {
            o.addProperty("type", String.valueOf(BuiltInRegistries.MENU.getKey(m.getType())));
        } catch (UnsupportedOperationException ignored) {
        }
        JsonObject slots = new JsonObject();
        JsonObject bag = new JsonObject();   // the bot's own items: where to click them in this menu
        int firstPlayer = -1;
        for (Slot s : m.slots) {
            if (s.container instanceof Inventory) {
                if (firstPlayer < 0) firstPlayer = s.index;
                if (s.hasItem()) {
                    String k = id(s.getItem().getItem());
                    if (!bag.has(k)) bag.addProperty(k, s.index);
                }
                continue;
            }
            slots.addProperty(String.valueOf(s.index), s.hasItem() ? stack(s.getItem()) : "");
        }
        o.add("slots", slots);
        if (m instanceof com.gitgaming.datacenter.menu.TerminalMenu tm) {   // the terminal's grid, as the player sees it
            JsonObject stored = new JsonObject();
            tm.botContents().entrySet().stream().sorted((a, z) -> Long.compare(z.getValue(), a.getValue())).limit(80)
                    .forEach(e -> stored.addProperty(id(e.getKey().stack().getItem()), e.getValue()));
            o.add("stored", stored);
            String problem = tm.botProblem();
            if (problem != null) o.addProperty("warning", problem);
        }
        if (m instanceof com.gitgaming.datacenter.san.SanMenu sm) {   // what the SAN screen lists
            com.gitgaming.datacenter.san.SanState st = sm.botState();
            JsonArray luns = new JsonArray();
            for (int i = 0; i < st.luns().size(); i++) {
                var l = st.luns().get(i);
                luns.add(i + " " + l.name() + " " + l.used() + "/" + l.capacity() + " devices=" + l.devices() + " hosts=" + l.hosts());
            }
            JsonArray devs = new JsonArray();
            for (var d : st.devices()) devs.add("kind=" + d.kind() + " " + d.pos().toShortString().replace(",", "") + " slot=" + d.slot()
                    + " lun=" + d.lun() + " " + d.used() + "/" + d.capacity() + " " + d.detail());
            JsonArray hosts = new JsonArray();
            for (var h : st.hosts()) hosts.add("kind=" + h.kind() + " " + h.pos().toShortString().replace(",", "") + " mask=" + h.mask());
            o.add("luns", luns);
            o.add("devices", devs);
            o.add("hosts", hosts);
            o.addProperty("mappingRequired", st.mappingRequired());
        }
        if (firstPlayer >= 0) o.addProperty("playerSlots", firstPlayer + "-" + (m.slots.size() - 1));
        if (bag.size() > 0) o.add("bag", bag);
        if (!m.getCarried().isEmpty()) o.addProperty("carried", stack(m.getCarried()));
        return send(ctx, o);
    }

    /** In an open terminal: takes items out to the inventory (as shift-clicking them in the grid). */
    private static int take(CommandContext<CommandSourceStack> ctx, int count) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        if (!(b.containerMenu instanceof com.gitgaming.datacenter.menu.TerminalMenu tm)) return fail(ctx, "open a terminal first (use x y z)");
        Item item = ItemArgument.getItem(ctx, "item").getItem();
        ItemStack template = null;
        for (var k : tm.botContents().keySet()) if (k.stack().is(item)) { template = k.stack(); break; }
        if (template == null) return fail(ctx, "the terminal shows no " + id(item));
        int got = tm.botTake(b, template, count);
        JsonObject o = new JsonObject();
        o.addProperty("took", got);
        if (got == 0) o.addProperty("ok", false);
        return send(ctx, o);
    }

    /** In an open terminal: puts every stack of an item from the inventory into the network. */
    private static int store(CommandContext<CommandSourceStack> ctx) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        if (!(b.containerMenu instanceof com.gitgaming.datacenter.menu.TerminalMenu tm)) return fail(ctx, "open a terminal first (use x y z)");
        Item item = ItemArgument.getItem(ctx, "item").getItem();
        int before = b.getInventory().countItem(item);
        for (Slot s : tm.slots) if (s.hasItem() && s.getItem().is(item))
            tm.handleAction(b, com.gitgaming.datacenter.menu.TerminalMenu.ACTION_INSERT_SLOT, ItemStack.EMPTY, s.index);
        JsonObject o = new JsonObject();
        o.addProperty("stored", before - b.getInventory().countItem(item));
        if (before == b.getInventory().countItem(item)) o.addProperty("ok", false);
        return send(ctx, o);
    }

    private static int click(CommandContext<CommandSourceStack> ctx, int button, String type) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        AbstractContainerMenu m = b.containerMenu;
        if (m == b.inventoryMenu) return fail(ctx, "no menu open: /dcbot use a block first");
        int slot = IntegerArgumentType.getInteger(ctx, "slot");
        if (slot != -999 && (slot < 0 || slot >= m.slots.size())) return fail(ctx, "slot must be 0-" + (m.slots.size() - 1) + " or -999 (outside)");
        ClickType t;
        try {
            t = ClickType.valueOf(type.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return fail(ctx, "type: pickup, quick_move, swap, clone, throw, quick_craft or pickup_all");
        }
        m.clicked(slot, button, t, b);
        m.broadcastChanges();
        return menuOut(ctx, new JsonObject());
    }

    /** In an open SAN console: what its screen's clicks send (0 set LUN, 1 toggle host, 2 rename, 3/4 member, 5 claim). */
    private static int san(CommandContext<CommandSourceStack> ctx, String text) throws CommandSyntaxException {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        if (!(b.containerMenu instanceof com.gitgaming.datacenter.san.SanMenu sm)) return fail(ctx, "open a SAN console first (use x y z)");
        sm.handleAction(b, new com.gitgaming.datacenter.network.SanActionPayload(sm.containerId, IntegerArgumentType.getInteger(ctx, "action"),
                BlockPosArgument.getLoadedBlockPos(ctx, "pos"), IntegerArgumentType.getInteger(ctx, "slot"), IntegerArgumentType.getInteger(ctx, "value"), text));
        return menuOut(ctx, new JsonObject());
    }

    private static int button(CommandContext<CommandSourceStack> ctx) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        AbstractContainerMenu m = b.containerMenu;
        if (m == b.inventoryMenu) return fail(ctx, "no menu open");
        boolean ok = m.clickMenuButton(b, IntegerArgumentType.getInteger(ctx, "id"));
        JsonObject o = new JsonObject();
        o.addProperty("ok", ok);
        return menuOut(ctx, o);
    }

    private static int close(CommandContext<CommandSourceStack> ctx) {
        BotPlayer b = bot(ctx);
        if (b == null) return 0;
        b.closeContainer();
        return send(ctx, new JsonObject());
    }

    // ---- saving between runs

    private static void load(MinecraftServer server) {
        Path f = saveFile(server);
        if (!Files.exists(f)) return;
        try {
            CompoundTag tag = NbtIo.readCompressed(f, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            bot.getInventory().load(tag.getList("inv", Tag.TAG_COMPOUND));
            bot.moveTo(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"));
            bot.travelled = tag.getDouble("travelled");
            bot.workTicks = tag.getLong("work");
            ServerLevel lvl = server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                    net.minecraft.resources.ResourceLocation.parse(tag.contains("dim") ? tag.getString("dim") : "minecraft:overworld")));
            teleport(lvl != null ? lvl : server.overworld(), bot.blockPosition());
        } catch (Exception e) {
            Datacenter.LOGGER.warn("[dcbot] could not read {}: {}", f, e.toString());
        }
    }

    private static void onStopping(ServerStoppingEvent event) {
        MinecraftServer server = event.getServer();
        ServerLevel level = forcedLevel != null ? forcedLevel : server.overworld();
        for (long l : forced) botTicket(level, l, false);
        forced.clear();
        if (bot == null) return;
        try {
            bot.closeContainer();
            CompoundTag tag = new CompoundTag();
            tag.put("inv", bot.getInventory().save(new ListTag()));
            tag.putString("dim", bot.serverLevel().dimension().location().toString());
            tag.putDouble("x", bot.getX());
            tag.putDouble("y", bot.getY());
            tag.putDouble("z", bot.getZ());
            tag.putDouble("travelled", bot.travelled);
            tag.putLong("work", bot.workTicks);
            NbtIo.writeCompressed(tag, saveFile(server));
        } catch (Exception e) {
            Datacenter.LOGGER.warn("[dcbot] could not save: {}", e.toString());
        }
        bot = null;
    }
}
