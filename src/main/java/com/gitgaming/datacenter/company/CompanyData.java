package com.gitgaming.datacenter.company;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.incident.Incidents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The world's datacenter companies, one per network owner, kept in the overworld's saved data: what their customers
 * paid, how their billing cycles went, the incident tickets they met or missed, and their stage
 * ({@link CompanyStage}). The members of the owner's networks belong to the company too. Feeds the leaderboard
 * ({@code /sla top}) and the scoreboard objectives {@code dc_revenue} and {@code dc_sla}.
 */
public final class CompanyData extends SavedData {
    public static final String REVENUE_OBJECTIVE = "dc_revenue";
    public static final String SLA_OBJECTIVE = "dc_sla";
    private static final String NAME = Datacenter.MODID + "_companies";

    /** One company. */
    public static final class Company {
        public final UUID owner;
        public String name;
        public long revenue;
        public int cycles, met;
        /** Sum of every cycle's uptime in tenths of a percent (average = upTenths / cycles). */
        public long upTenths;
        public int ticketsMet, ticketsMissed;
        public CompanyStage stage = CompanyStage.GARAGE;
        public final Set<UUID> members = new HashSet<>();

        Company(UUID owner, String name) {
            this.owner = owner;
            this.name = name;
        }

        /** Average uptime of all billing cycles, in percent (100 before the first). */
        public double uptime() {
            return cycles == 0 ? 100.0 : upTenths / 10.0 / cycles;
        }
    }

    private final Map<UUID, Company> companies = new LinkedHashMap<>();

    public static CompanyData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(CompanyData::new, CompanyData::load, null), NAME);
    }

    /** The company the player owns or is a member of, or null. */
    @Nullable
    public Company of(UUID player) {
        Company own = companies.get(player);
        if (own != null) return own;
        for (Company c : companies.values()) if (c.members.contains(player)) return c;
        return null;
    }

    /** The company of a network's owner (created on first use), or null for a network nobody owns. */
    @Nullable
    public Company of(ControllerBlockEntity network) {
        var access = network.getAccess();
        if (access.owner() == null) return null;
        Company c = companies.computeIfAbsent(access.owner(), id -> new Company(id, access.ownerName()));
        if (!access.ownerName().isEmpty()) c.name = access.ownerName();
        c.members.addAll(access.members().keySet());
        return c;
    }

    /** The stage of a network owner's company (GARAGE for a network nobody owns). */
    public CompanyStage stage(ControllerBlockEntity network) {
        UUID owner = network.getAccess().owner();
        Company c = owner == null ? null : companies.get(owner);
        return c == null ? CompanyStage.GARAGE : c.stage;
    }

    /** The stage of the player's company (GARAGE without one). */
    public CompanyStage stage(UUID player) {
        Company c = of(player);
        return c == null ? CompanyStage.GARAGE : c.stage;
    }

    public List<Company> ranking() {
        List<Company> list = new ArrayList<>(companies.values());
        list.sort(Comparator.comparingLong((Company c) -> c.revenue).reversed().thenComparing(c -> -c.uptime()));
        return list;
    }

    /** A billing cycle ended on the network: {@code pay} invoiced, the SLA met or not, the cycle's uptime. */
    public void recordCycle(ServerLevel level, BlockPos where, ControllerBlockEntity network, int pay, boolean met, int uptimeTenths) {
        Company c = of(network);
        if (c == null) return;
        c.revenue += pay;
        c.cycles++;
        if (met) c.met++;
        c.upTenths += Math.max(0, Math.min(1000, uptimeTenths));
        CompanyStage now = CompanyStage.of(c.revenue);
        if (now.ordinal() > c.stage.ordinal()) {
            c.stage = now;
            level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("message.datacenter.company.stage_up",
                    c.name, Component.translatable(now.key())).withStyle(ChatFormatting.GOLD), false);
            Incidents.award(level, where, network, Datacenter.id("stage_" + now.id()));
        }
        setDirty();
        sync(level.getServer(), c);
    }

    /** An incident ticket on the network was met (fixed in time) or missed. */
    public void recordTicket(ServerLevel level, ControllerBlockEntity network, boolean ok) {
        Company c = of(network);
        if (c == null) return;
        if (ok) c.ticketsMet++;
        else c.ticketsMissed++;
        setDirty();
    }

    /** Starts a new season: every company's figures back to zero (their stages stay). */
    public int resetSeason(MinecraftServer server) {
        for (Company c : companies.values()) {
            c.revenue = 0;
            c.cycles = c.met = c.ticketsMet = c.ticketsMissed = 0;
            c.upTenths = 0;
            sync(server, c);
        }
        setDirty();
        return companies.size();
    }

    /** Sets a company's total revenue (tests and admins); moves its stage up to match, never down. */
    public void setRevenue(ServerLevel level, UUID owner, String name, long revenue) {
        Company c = companies.computeIfAbsent(owner, id -> new Company(id, name));
        c.revenue = revenue;
        CompanyStage s = CompanyStage.of(revenue);
        if (s.ordinal() > c.stage.ordinal()) c.stage = s;
        setDirty();
        sync(level.getServer(), c);
    }

    // ---------------------------------------------------------------- scoreboard

    private static Objective objective(Scoreboard board, String name, String key) {
        Objective o = board.getObjective(name);
        if (o == null) {
            o = board.addObjective(name, ObjectiveCriteria.DUMMY, Component.translatable(key), ObjectiveCriteria.RenderType.INTEGER, false, null);
        }
        return o;
    }

    private void sync(MinecraftServer server, Company c) {
        Scoreboard board = server.getScoreboard();
        board.getOrCreatePlayerScore(net.minecraft.world.scores.ScoreHolder.forNameOnly(c.name),
                objective(board, REVENUE_OBJECTIVE, "scoreboard.datacenter.revenue")).set((int) Math.min(Integer.MAX_VALUE, c.revenue));
        board.getOrCreatePlayerScore(net.minecraft.world.scores.ScoreHolder.forNameOnly(c.name),
                objective(board, SLA_OBJECTIVE, "scoreboard.datacenter.sla")).set((int) Math.round(c.uptime() * 10));
    }

    /** On server start: every company's scores, and the revenue in the sidebar with {@code leaderboardSidebar}. */
    public void syncAll(MinecraftServer server) {
        for (Company c : companies.values()) sync(server, c);
        if (Config.LEADERBOARD_SIDEBAR.get()) {
            Scoreboard board = server.getScoreboard();
            Objective o = objective(board, REVENUE_OBJECTIVE, "scoreboard.datacenter.revenue");
            if (board.getDisplayObjective(DisplaySlot.SIDEBAR) == null) board.setDisplayObjective(DisplaySlot.SIDEBAR, o);
        }
    }

    // ---------------------------------------------------------------- persistence

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Company c : companies.values()) {
            CompoundTag t = new CompoundTag();
            t.put("owner", NbtUtils.createUUID(c.owner));
            t.putString("name", c.name);
            t.putLong("revenue", c.revenue);
            t.putInt("cycles", c.cycles);
            t.putInt("met", c.met);
            t.putLong("upTenths", c.upTenths);
            t.putInt("ticketsMet", c.ticketsMet);
            t.putInt("ticketsMissed", c.ticketsMissed);
            t.putString("stage", c.stage.id());
            ListTag m = new ListTag();
            for (UUID id : c.members) m.add(NbtUtils.createUUID(id));
            t.put("members", m);
            list.add(t);
        }
        tag.put("companies", list);
        return tag;
    }

    private static CompanyData load(CompoundTag tag, HolderLookup.Provider registries) {
        CompanyData d = new CompanyData();
        ListTag list = tag.getList("companies", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            Tag owner = t.get("owner");
            if (owner == null) continue;
            Company c = new Company(NbtUtils.loadUUID(owner), t.getString("name"));
            c.revenue = t.getLong("revenue");
            c.cycles = t.getInt("cycles");
            c.met = t.getInt("met");
            c.upTenths = t.getLong("upTenths");
            c.ticketsMet = t.getInt("ticketsMet");
            c.ticketsMissed = t.getInt("ticketsMissed");
            CompanyStage s = CompanyStage.byId(t.getString("stage"));
            c.stage = s == null ? CompanyStage.GARAGE : s;
            for (Tag m : t.getList("members", Tag.TAG_INT_ARRAY)) c.members.add(NbtUtils.loadUUID(m));
            d.companies.putIfAbsent(c.owner, c);
        }
        return d;
    }
}
