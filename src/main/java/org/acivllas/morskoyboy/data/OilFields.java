package org.acivllas.morskoyboy.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.List;
import java.util.Set;

public final class OilFields extends SavedData {
    public static final int DEFAULT_RADIUS = 64, MAX_RADIUS = 512;
    public static final double MIN_RATE = 0.1, MAX_RATE = 60;
    private static final int FUSE_TICKS = 5 * 60 * 20;
    public static final int CAPTURE_SECONDS = 15;
    private static final int CAPACITY = 4;
    private final Map<BlockPos, Field> fields = new HashMap<>();
    private final Map<BlockPos, Integer> speakers = new HashMap<>();

    public static final class Field {
        public final BlockPos pos;
        public final boolean central;
        public String owner = "", challenger = "";
        public int progress, stock;
        private int rigId;

        public int rigId() { return rigId; }
        public boolean contested;
        public int radius = DEFAULT_RADIUS;
        public double barrelsPerMinute;
        private long poweredUntil;
        private double nextBarrel;

        Field(BlockPos pos, boolean central, long now) {
            this.pos = pos.immutable();
            this.central = central;
            barrelsPerMinute = central ? 0.5 : 0.2;
            nextBarrel = now + interval();
        }

        private double interval() { return 1200.0 / barrelsPerMinute; }
        public boolean active(long now) { return !central || now < poweredUntil; }

        public int fuseSecondsLeft(long now) {
            if (!central || now >= poweredUntil) return 0;
            return (int) ((poweredUntil - now + 19) / 20);
        }

        private void clearCapture() {
            challenger = "";
            progress = 0;
            contested = false;
        }

        private void capture(Set<String> teams) {
            if (teams.size() != 1) {
                clearCapture();
                contested = teams.size() > 1;
                return;
            }
            String team = teams.iterator().next();
            contested = false;
            if (team.equals(owner)) {
                clearCapture();
                return;
            }
            if (!team.equals(challenger)) progress = 0;
            challenger = team;
            if (++progress >= CAPTURE_SECONDS) {
                owner = team;
                clearCapture();
            }
        }
    }

    public static OilFields get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(OilFields::load, OilFields::new, "morskoyboy_oil_fields");
    }

    public Field register(BlockPos pos, boolean central, long now) {
        Field previous = fields.get(pos);
        if (previous != null && previous.central == central) return previous;
        Field field = new Field(pos, central, now);
        fields.put(field.pos, field);
        setDirty();
        return field;
    }

    public Collection<Field> all() { return fields.values(); }

    public void assignSpeaker(BlockPos pos, int rigId) {
        if (rigId <= 0) speakers.remove(pos);
        else speakers.put(pos.immutable(), rigId);
        setDirty();
    }

    public void removeSpeaker(BlockPos pos) { if (speakers.remove(pos) != null) setDirty(); }

    public List<BlockPos> speakersFor(int rigId) {
        return speakers.entrySet().stream().filter(e -> e.getValue() == rigId).map(Map.Entry::getKey).toList();
    }

    public Field findById(int id) {
        if (id <= 0) return null;
        for (Field field : fields.values()) {
            if (field.rigId == id) return field;
        }
        return null;
    }

    public boolean assignId(Field field, int id) {
        Field existing = findById(id);
        if (id < 0 || (existing != null && existing != field)) return false;
        field.rigId = id;
        setDirty();
        return true;
    }

    public void remove(BlockPos pos) {
        if (fields.remove(pos) != null) setDirty();
    }

    public static boolean validSettings(int radius, double rate) {
        return radius >= 1 && radius <= MAX_RADIUS && rate >= MIN_RATE && rate <= MAX_RATE;
    }

    public void configure(Field field, int radius, double rate, long now) {
        if (!validSettings(radius, rate)) return;
        field.radius = radius;
        if (rate != field.barrelsPerMinute) {
            double remaining = Math.min(1, Math.max(0, (field.nextBarrel - now) / field.interval()));
            field.barrelsPerMinute = rate;
            field.nextBarrel = now + remaining * field.interval();
        }
        setDirty();
    }

    public void power(Field field, long now) {
        field.owner = "";
        field.clearCapture();
        field.stock = 0;
        field.nextBarrel = now + field.interval();
        field.poweredUntil = now + FUSE_TICKS;
        setDirty();
    }

    public void collect(Field field) {
        field.stock--;
        setDirty();
    }

    public void tick(ServerLevel level) {
        long now = level.getGameTime();
        for (Field field : fields.values()) {
            if (!field.active(now)) {
                if (field.poweredUntil != 0) {
                    field.poweredUntil = 0;
                    field.stock = 0;
                    field.owner = "";
                    field.clearCapture();
                    setDirty();
                }
                continue;
            }

            if (now >= field.nextBarrel) {
                long periods = 1 + (long) ((now - field.nextBarrel) / field.interval());
                field.stock = (int) Math.min(CAPACITY, field.stock + periods);
                field.nextBarrel += periods * field.interval();
                setDirty();
            }
            Set<String> teams = new HashSet<>();
            for (ServerPlayer p : level.players()) {
                double dx = p.getX() - (field.pos.getX() + 0.5);
                double dz = p.getZ() - (field.pos.getZ() + 0.5);
                if (p.isAlive() && !p.isSpectator() && p.getTeam() != null
                        && dx * dx + dz * dz <= field.radius * field.radius) {
                    teams.add(p.getTeam().getName());
                }
            }
            String previousOwner = field.owner;
            field.capture(teams);
            if (!previousOwner.equals(field.owner)) setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Field field : fields.values()) {
            CompoundTag entry = new CompoundTag();
            entry.putLong("pos", field.pos.asLong());
            entry.putInt("rigId", field.rigId);
            entry.putBoolean("central", field.central);
            entry.putString("owner", field.owner);
            entry.putLong("power", field.poweredUntil);
            entry.putInt("radius", field.radius);
            entry.putDouble("rate", field.barrelsPerMinute);
            entry.putDouble("next", field.nextBarrel);
            entry.putInt("stock", field.stock);
            list.add(entry);
        }
        tag.put("fields", list);
        ListTag speakerList = new ListTag();
        for (var entry : speakers.entrySet()) {
            CompoundTag speaker = new CompoundTag();
            speaker.putLong("pos", entry.getKey().asLong());
            speaker.putInt("rigId", entry.getValue());
            speakerList.add(speaker);
        }
        tag.put("speakers", speakerList);
        return tag;
    }

    private static OilFields load(CompoundTag tag) {
        OilFields data = new OilFields();
        for (Tag item : tag.getList("fields", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) item;
            Field field = new Field(BlockPos.of(entry.getLong("pos")), entry.getBoolean("central"), 0);
            field.rigId = entry.getInt("rigId");
            field.owner = entry.getString("owner");
            field.poweredUntil = entry.getLong("power");
            if (validSettings(entry.getInt("radius"), entry.getDouble("rate"))) {
                field.radius = entry.getInt("radius");
                field.barrelsPerMinute = entry.getDouble("rate");
            }
            field.nextBarrel = entry.getDouble("next");
            field.stock = entry.getInt("stock");
            data.fields.put(field.pos, field);
        }
        for (Tag item : tag.getList("speakers", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) item;
            data.speakers.put(BlockPos.of(entry.getLong("pos")), entry.getInt("rigId"));
        }
        return data;
    }
}
