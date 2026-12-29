package com.hussain.gridline.network;

import com.hussain.gridline.blockentity.GeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WireNetwork extends SavedData {
    public record WireLink(BlockPos a, BlockPos b) {}

    private static final String DATA_NAME = "rocket_mod_wires";
    private final List<WireLink> links = new ArrayList<>();
    private static final List<WireLink> CLIENT_LINKS = new ArrayList<>();

    private static final class Node {
        final BlockPos pos;
        final int hops;
        Node(BlockPos pos, int hops) { this.pos = pos; this.hops = hops; }
    }

    public static WireNetwork get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(WireNetwork::load, WireNetwork::new, DATA_NAME);
    }

    public static List<WireLink> getClientLinks() {
        return CLIENT_LINKS;
    }

    public static void setClientLinks(List<WireLink> newLinks) {
        CLIENT_LINKS.clear();
        CLIENT_LINKS.addAll(newLinks);
    }

    public static WireNetwork load(CompoundTag tag) {
        WireNetwork net = new WireNetwork();
        ListTag list = tag.getList("links", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompound(i);
            BlockPos a = new BlockPos(c.getInt("ax"), c.getInt("ay"), c.getInt("az"));
            BlockPos b = new BlockPos(c.getInt("bx"), c.getInt("by"), c.getInt("bz"));
            net.links.add(new WireLink(a, b));
        }
        return net;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (WireLink l : links) {
            CompoundTag c = new CompoundTag();
            c.putInt("ax", l.a.getX()); c.putInt("ay", l.a.getY()); c.putInt("az", l.a.getZ());
            c.putInt("bx", l.b.getX()); c.putInt("by", l.b.getY()); c.putInt("bz", l.b.getZ());
            list.add(c);
        }
        tag.put("links", list);
        return tag;
    }

    public void addLink(ServerLevel level, BlockPos a, BlockPos b) {
        if (a.equals(b)) return;
        for (WireLink l : links) {
            if ((l.a.equals(a) && l.b.equals(b)) || (l.a.equals(b) && l.b.equals(a))) return;
        }
        links.add(new WireLink(a, b));
        setDirty();
    }

    public List<WireLink> getLinks() {
        return Collections.unmodifiableList(links);
    }

    public boolean isConnectedToGenerator(Level level, BlockPos target, int maxHops) {
        Set<BlockPos> visited = new HashSet<>();
        Deque<Node> q = new ArrayDeque<>();
        q.add(new Node(target, 0));
        visited.add(target);

        while (!q.isEmpty()) {
            Node cur = q.poll();
            BlockPos pos = cur.pos;
            int hops = cur.hops;
            if (level.getBlockEntity(pos) instanceof GeneratorBlockEntity gen && gen.hasPower()) {
                return true;
            }
            if (hops >= maxHops) continue;
            for (WireLink l : links) {
                BlockPos next = null;
                if (l.a.equals(pos)) next = l.b;
                else if (l.b.equals(pos)) next = l.a;
                if (next != null && visited.add(next)) {
                    q.add(new Node(next, hops + 1));
                }
            }
        }
        return false;
    }
}
