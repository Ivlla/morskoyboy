package org.acivllas.morskoyboy.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.config.WorldEventConfig;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.List;
import java.util.Set;

public final class OilFields extends SavedData {
    public static final int DEFAULT_RADIUS = 64, MAX_RADIUS = 512;
    public static final double MIN_RATE = 0.1, MAX_RATE = 60;
    public static final int FUSE_TICKS = 5 * 60 * 20;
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
        private long legacyPower, soundStartsAt;
        private int faultMask, untilFault;
        private double production, wearFraction;
        private boolean hadPower;
        public final SimpleContainer fuses = new SimpleContainer(5);
        public int faultMask() { return faultMask; }
        public boolean broken(RigSystem system) { return (faultMask & system.bit()) != 0; }

        public double speed() {
            var cfg = WorldEventConfig.settings;
            return switch (Integer.bitCount(faultMask)) {
                case 0 -> 1;
                case 1 -> cfg.oneFaultSpeed;
                case 2 -> cfg.twoFaultSpeed;
                default -> 0;
            };
        }

        public int charge() {
            int ticks = 0;
            for (int i = 0; i < fuses.getContainerSize(); i++) {
                ItemStack stack = fuses.getItem(i);
                if (!stack.isEmpty()) ticks += Math.max(0, FUSE_TICKS - stack.getDamageValue());
            }
            return ticks;
        }

        public int remainingSeconds() {
            return speed() == 0 ? 0 : (int)Math.ceil(Math.max(0, charge() - wearFraction) / (20 * speed()));
        }

        private void consume(int ticks) {
            for (int i = 0; i < fuses.getContainerSize() && ticks > 0; i++) {
                ItemStack stack = fuses.getItem(i);
                if (stack.isEmpty()) continue;
                int left = Math.max(0, FUSE_TICKS - stack.getDamageValue());
                if (ticks >= left) {
                    fuses.removeItemNoUpdate(i);
                    ticks -= left;
                } else {
                    stack.setDamageValue(stack.getDamageValue() + ticks);
                    ticks = 0;
                }
            }
            fuses.setChanged();
        }

        public boolean runningSound(long now) { return active(now) && now >= soundStartsAt; }
        private double nextBarrel;

        Field(BlockPos pos, boolean central, long now) {
            this.pos = pos.immutable();
            this.central = central;
            barrelsPerMinute = central ? 0.5 : 0.2;
            nextBarrel = now + interval();
        }

        private double interval() { return 1200.0 / barrelsPerMinute; }
        public boolean active(long now) { return !central || (charge() > 0 && speed() > 0); }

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

    private boolean migrateOnAccess;

    public static OilFields get(ServerLevel level) {
        OilFields data = level.getDataStorage().computeIfAbsent(OilFields::load, OilFields::new, "morskoyboy_oil_fields");
        if (data.migrateOnAccess) {
            data.migrateOnAccess = false;
            for (Field field : data.fields.values()) data.migrate(field, level.getGameTime());
        }
        return data;
    }

    public Field register(BlockPos pos, boolean central, long now) {
        Field previous = fields.get(pos);
        if (previous != null && previous.central == central) return previous;
        Field field = new Field(pos, central, now);
        fields.put(field.pos, field);
        field.fuses.addListener(c -> setDirty());
        setDirty();
        return field;
    }

    public Field at(BlockPos pos) { return fields.get(pos); }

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

    private record Station(int rigId, RigSystem system) {}
    private final Map<BlockPos, Station> stations = new HashMap<>();

    public void bindStation(BlockPos pos, int rigId, RigSystem system) {
        Station next = new Station(rigId, system);
        if (rigId <= 0) removeStation(pos);
        else if (!next.equals(stations.put(pos.immutable(), next))) setDirty();
    }

    public void removeStation(BlockPos pos) {
        if (stations.remove(pos) != null) setDirty();
    }

    public void repair(Field field, RigSystem system) {
        field.faultMask &= ~system.bit();
        setDirty();
    }

    private void nextFault(ServerLevel level, Field f) {
        var cfg = WorldEventConfig.settings;
        if (f.untilFault <= 0) {
            f.untilFault = cfg.minFaultSeconds + level.random.nextInt(cfg.maxFaultSeconds - cfg.minFaultSeconds + 1);
        }
        if (--f.untilFault > 0) return;
        var available = java.util.EnumSet.noneOf(RigSystem.class);
        for (var station : stations.values()) {
            if (station.rigId == f.rigId && !f.broken(station.system)) available.add(station.system);
        }
        if (!available.isEmpty()) {
            var options = available.toArray(RigSystem[]::new);
            f.faultMask |= options[level.random.nextInt(options.length)].bit();
        }
    }

    private void startSound(ServerLevel level, Field f) {
        var sources = new ArrayList<>(speakersFor(f.rigId));
        sources.add(f.pos);
        for (var player : level.players()) {
            var nearest = java.util.Collections.min(sources, java.util.Comparator.comparingDouble(
                    pos -> pos.distToCenterSqr(player.position())));
            if (nearest.closerToCenterThan(player.position(), 96))
                player.connection.send(new ClientboundSoundPacket(MorskoyBoy.OIL_RIG_START.getHolder().orElseThrow(),
                        SoundSource.BLOCKS, nearest.getX()+0.5, nearest.getY()+0.5, nearest.getZ()+0.5,
                        1, 1, level.random.nextLong()));
        }
        f.soundStartsAt = level.getGameTime() + 180;
    }

    private void migrate(Field f, long now) {
        if (f.legacyPower == 0) return;
        int left = (int)Math.min(FUSE_TICKS, Math.max(0, f.legacyPower - now));
        if (left > 0) {
            var stack = new ItemStack(MorskoyBoy.RIG_FUSE.get());
            stack.setDamageValue(FUSE_TICKS - left);
            f.fuses.setItem(0, stack);
            f.production = Math.max(0, Math.min(1, 1 - (f.nextBarrel - now) / f.interval()));
        }
        f.hadPower = true;
        f.legacyPower = 0;
        setDirty();
    }

    public void collect(Field field) {
        field.stock--;
        setDirty();
    }

    public void tick(ServerLevel level) {
        long now = level.getGameTime();
        for (Field field : fields.values()) {
            if (field.central) {
                int charge = field.charge();
                if (charge == 0) {
                    if (field.hadPower) {
                        field.hadPower = false;
                        field.stock = 0;
                        field.production = field.wearFraction = 0;
                        field.owner = "";
                        field.clearCapture();
                        setDirty();
                    }
                    continue;
                }
                if (!field.hadPower) {
                    field.hadPower = true;
                    startSound(level, field);
                }
                if (field.speed() == 0) continue;
                double work = Math.min(charge - field.wearFraction, 20 * field.speed());
                double wear = field.wearFraction + work;
                field.consume((int)wear);
                field.wearFraction = wear - (int)wear;
                boolean pumping = field.stock < CAPACITY;
                if (pumping) {
                    field.production += work / field.interval();
                    int barrels = (int)(field.production + 1e-10);
                    field.stock = Math.min(CAPACITY, field.stock + barrels);
                    field.production = Math.max(0, field.production - barrels);
                    if (field.charge() > 0) nextFault(level, field);
                }
                setDirty();
            } else if (now >= field.nextBarrel) {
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
            entry.putLong("power", field.legacyPower);
            entry.putInt("faults", field.faultMask);
            entry.putInt("untilFault", field.untilFault);
            entry.putDouble("production", field.production);
            entry.putDouble("wear", field.wearFraction);
            entry.putBoolean("hadPower", field.hadPower);
            entry.putLong("soundStartsAt", field.soundStartsAt);
            for (int i = 0; i < 5; i++)
                if (!field.fuses.getItem(i).isEmpty()) entry.put("fuse" + i, field.fuses.getItem(i).save(new CompoundTag()));
            entry.putInt("radius", field.radius);
            entry.putDouble("rate", field.barrelsPerMinute);
            entry.putDouble("next", field.nextBarrel);
            entry.putInt("stock", field.stock);
            list.add(entry);
        }
        tag.put("fields", list);
        ListTag stationList = new ListTag();
        stations.forEach((pos, station) -> {
            CompoundTag record = new CompoundTag();
            record.putLong("pos", pos.asLong());
            record.putInt("id", station.rigId);
            record.putString("system", station.system.name());
            stationList.add(record);
        });
        tag.put("repairStations", stationList);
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
        data.migrateOnAccess = true;
        for (Tag item : tag.getList("fields", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) item;
            Field field = new Field(BlockPos.of(entry.getLong("pos")), entry.getBoolean("central"), 0);
            field.rigId = entry.getInt("rigId");
            field.owner = entry.getString("owner");
            field.legacyPower = entry.getLong("power");
            field.faultMask = entry.getInt("faults") & 7;
            field.untilFault = entry.getInt("untilFault");
            field.production = entry.getDouble("production");
            field.wearFraction = entry.getDouble("wear");
            field.hadPower = entry.getBoolean("hadPower");
            field.soundStartsAt = entry.getLong("soundStartsAt");
            for (int i = 0; i < 5; i++)
                if (entry.contains("fuse" + i)) field.fuses.setItem(i, ItemStack.of(entry.getCompound("fuse" + i)));
            field.fuses.addListener(c -> data.setDirty());
            if (validSettings(entry.getInt("radius"), entry.getDouble("rate"))) {
                field.radius = entry.getInt("radius");
                field.barrelsPerMinute = entry.getDouble("rate");
            }
            field.nextBarrel = entry.getDouble("next");
            field.stock = entry.getInt("stock");
            data.fields.put(field.pos, field);
        }
        for (Tag item : tag.getList("repairStations", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag)item;
            for (RigSystem system : RigSystem.values())
                if (system.name().equals(entry.getString("system")))
                    data.stations.put(BlockPos.of(entry.getLong("pos")), new Station(entry.getInt("id"), system));
        }
        for (Tag item : tag.getList("speakers", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) item;
            data.speakers.put(BlockPos.of(entry.getLong("pos")), entry.getInt("rigId"));
        }
        return data;
    }
}
