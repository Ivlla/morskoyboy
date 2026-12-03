package org.acivllas.morskoyboy.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.RepairStationBlock;
import org.acivllas.morskoyboy.block.entity.OilStationEntity;
import org.acivllas.morskoyboy.data.OilFields;
import org.acivllas.morskoyboy.data.RigSystem;

import java.util.Random;

public final class RigMenu extends AbstractContainerMenu {
    public static final int CABINET = 3, MONITOR = 4, STEPS = 5, BEAT = 12;
    public final int mode;
    public final int[] left, right;
    private final BlockPos pos;
    private final OilFields.Field field;
    private final ServerLevel level;
    private final Random random;
    // 0..15: pipe masks or Simon colors. Separate slots carry live monitor and game state.
    private final ContainerData data = new SimpleContainerData(22);
    private static final int PROGRESS = 16, PLAYBACK = 17, FAULTS = 18, SECONDS = 19, SPEED = 20, STOCK = 21;
    private long playbackEnds;

    public static void open(ServerPlayer player, BlockPos pos, OilFields.Field field, int mode) {
        long seed = player.getRandom().nextLong();
        String title = mode == CABINET ? "Шкафчик предохранителей" : mode == MONITOR ? "Монитор нефтевышки" : RigSystem.values()[mode].title;
        NetworkHooks.openScreen(player, new SimpleMenuProvider((id, inv, p) ->
                new RigMenu(id, inv, pos, mode, seed, field), Component.literal(title)), buf -> {
            buf.writeBlockPos(pos);
            buf.writeVarInt(mode);
            buf.writeLong(seed);
        });
    }

    public RigMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, buf.readBlockPos(), buf.readVarInt(), buf.readLong(), null);
    }

    private RigMenu(int id, Inventory inv, BlockPos pos, int mode, long seed, OilFields.Field field) {
        super(MorskoyBoy.RIG_MENU.get(), id);
        this.mode = mode;
        this.field = field;
        this.pos = pos;
        this.level = inv.player.level() instanceof ServerLevel server ? server : null;
        random = new Random(seed);
        left = RigPuzzle.wires(random);
        right = RigPuzzle.wires(random);
        if (mode == CABINET) {
            var fuses = field == null ? new SimpleContainer(5) : field.fuses;
            for (int i = 0; i < 5; i++) addSlot(new Slot(fuses, i, 44 + 18*i, 32) {
                @Override public boolean mayPlace(ItemStack stack) { return stack.is(MorskoyBoy.RIG_FUSE.get()); }
                @Override public int getMaxStackSize() { return 1; }
            });
            for (int row = 0; row < 3; row++)
                for (int col = 0; col < 9; col++)
                    addSlot(new Slot(inv, 9 + row*9 + col, 8 + col*18, 74 + row*18));
            for (int i = 0; i < 9; i++) addSlot(new Slot(inv, i, 8 + i*18, 132));
        } else if (mode == RigSystem.VALVE.ordinal()) {
            int[] pipes = RigPuzzle.pipes(random);
            for (int i = 0; i < pipes.length; i++) data.set(i, pipes[i]);
        } else if (mode == RigSystem.ENGINE.ordinal() && field != null) {
            startSequence();
        }
        addDataSlots(data);
        refresh();
    }

    public int tile(int i) { return data.get(i); }
    public int progress() { return data.get(PROGRESS); }
    public int playback() { return data.get(PLAYBACK); }
    public int faults() { return data.get(FAULTS); }
    public int seconds() { return data.get(SECONDS); }
    public BlockPos position() { return pos; }
    public int stock() { return data.get(STOCK); }
    public int speed() { return data.get(SPEED); }

    private void startSequence() {
        for (int i = 0; i < STEPS; i++) data.set(i, random.nextInt(4));
        data.set(PROGRESS, 0);
        playbackEnds = level.getGameTime() + STEPS * BEAT + BEAT;
        refresh();
    }

    private void refresh() {
        if (field == null) return;
        if (mode == MONITOR) {
            data.set(STOCK, field.stock);
            data.set(FAULTS, field.faultMask());
            data.set(SECONDS, field.speed() == 0 ? (field.charge()+19)/20 : field.remainingSeconds());
            data.set(SPEED, field.charge() == 0 ? 0 : (int)Math.round(100 * field.speed()));
        } else if (mode == RigSystem.ENGINE.ordinal()) {
            data.set(PLAYBACK, (int)Math.max(0, playbackEnds - level.getGameTime()));
        }
    }

    @Override public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    @Override public boolean stillValid(Player player) {
        if (field == null) return true;
        if (player.level() != level || !player.isAlive() || !pos.closerToCenterThan(player.position(), 8)
                || OilFields.get(level).at(field.pos) != field) return false;
        if (mode == MONITOR) return level.getBlockState(pos).is(MorskoyBoy.CENTRAL_RIG.get());
        if (!(level.getBlockEntity(pos) instanceof OilStationEntity station)
                || OilFields.get(level).findById(station.rigId()) != field) return false;
        if (mode == CABINET) return station.getBlockState().is(MorskoyBoy.FUSE_SOCKET.get());
        return station.getBlockState().getBlock() instanceof RepairStationBlock block
                && mode == block.system.ordinal() && field.broken(block.system);
    }

    @Override public boolean clickMenuButton(Player player, int action) {
        if (field == null || mode >= CABINET || action < 0 || !stillValid(player)) return false;
        int progress = progress();
        boolean solved;
        switch (RigSystem.values()[mode]) {
            case PANEL -> {
                if (action >= 25 || left[action / 5] != right[action % 5]) return false;
                progress |= 1 << (action / 5);
                data.set(PROGRESS, progress);
                solved = progress == 31;
            }
            case ENGINE -> {
                if (action >= 4 || level.getGameTime() < playbackEnds) return false;
                if (action != tile(progress)) {
                    startSequence();
                    return true;
                }
                data.set(PROGRESS, ++progress);
                solved = progress == STEPS;
            }
            case VALVE -> {
                if (action >= 16) return false;
                data.set(action, RigPuzzle.rotate(tile(action)));
                int[] board = new int[16];
                for (int i = 0; i < board.length; i++) board[i] = tile(i);
                solved = RigPuzzle.connected(board);
            }
            default -> throw new IllegalStateException();
        }
        if (solved) {
            OilFields.get(level).repair(field, RigSystem.values()[mode]);
            player.displayClientMessage(Component.literal(RigSystem.values()[mode].title + " · В норме"), true);
            player.closeContainer();
        }
        return true;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (mode != CABINET || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        if (index < 5 ? !moveItemStackTo(stack, 5, slots.size(), true)
                : !moveItemStackTo(stack, 0, 5, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
