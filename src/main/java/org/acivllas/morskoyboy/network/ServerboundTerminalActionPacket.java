package org.acivllas.morskoyboy.network;

import org.acivllas.morskoyboy.data.TeamBalancesData;
import org.acivllas.morskoyboy.data.InvestmentPlan;
import org.acivllas.morskoyboy.menu.TerminalMenu;
import net.minecraft.network.chat.Component;
import org.acivllas.morskoyboy.data.TeamRolesData;
import org.acivllas.morskoyboy.delivery.DeliveryManager;
import org.acivllas.morskoyboy.MorskoyBoy;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ServerboundTerminalActionPacket {
    public static final int MAX_BET = 1000;
    public static final int PLAY_SLOTS = 2;
    public static final int FIRST_ROULETTE_NUMBER = 11;

    private boolean isCasinoAction() {
        return actionType == PLAY_SLOTS || (actionType >= FIRST_ROULETTE_NUMBER && actionType < FIRST_ROULETTE_NUMBER + RouletteWheel.BET_COUNT);
    }

    private static void sendCasinoResult(ServerPlayer player, int first, int second, int third, int payout) {
        MorskoyBoy.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player),
                new ClientboundCasinoResultPacket(first, second, third, payout));
    }

    private void rejectBet(ServerPlayer player) {
        if (isCasinoAction()) sendCasinoResult(player, 0, 0, 0, -1);
    }

    private final int actionType;
    private final int value;
    private final BlockPos pos;

    private static final String[] MONEY_IDS = {
            "rich:banknote_1000", "rich:banknote_500", "rich:banknote_100", "rich:banknote_50",
            "rich:coin_10", "rich:coin_5", "rich:coin_2", "rich:coin_1"
    };

    private static final int[] MONEY_VALUES = {
            1000, 500, 100, 50,
            10, 5, 2, 1
    };

    private static int getMoneyValue(String registryName) {
        for (int i = 0; i < MONEY_IDS.length; i++) {
            if (MONEY_IDS[i].equals(registryName)) {
                return MONEY_VALUES[i];
            }
        }
        return 0;
    }

    private static class InventorySlotReference {
        final int slot;
        final int value;
        final int count;

        InventorySlotReference(int slot, int value, int count) {
            this.slot = slot;
            this.value = value;
            this.count = count;
        }
    }

    public ServerboundTerminalActionPacket(int actionType, int value, BlockPos pos) {
        this.actionType = actionType;
        this.value = value;
        this.pos = pos;
    }

    public static void encode(ServerboundTerminalActionPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.actionType);
        buf.writeInt(msg.value);
        buf.writeBlockPos(msg.pos);
    }

    public static ServerboundTerminalActionPacket decode(FriendlyByteBuf buf) {
        return new ServerboundTerminalActionPacket(buf.readInt(), buf.readInt(), buf.readBlockPos());
    }

    public static void handle(ServerboundTerminalActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            if (team == null) {
                msg.rejectBet(player);
                return;
            }

            String teamName = team.getName().toLowerCase();
            TeamBalancesData balanceData = TeamBalancesData.get(player.level());

            TeamRolesData rolesData = TeamRolesData.get(player.level());
            String playerUuid = player.getUUID().toString();
            String role = rolesData.getPlayerRole(playerUuid); // Получаем роль игрока

            // Добавлена передача роли в метод проверки командира
            if (!playerUuid.equals(rolesData.getCaptain(teamName)) && !rolesData.isCommander(teamName, role, playerUuid)) {
                msg.rejectBet(player);
                return;
            }

            InvestmentPlan plan = InvestmentPlan.fromAction(msg.actionType);
            if (plan != null) {
                if (!(player.containerMenu instanceof TerminalMenu menu) || !menu.getPos().equals(msg.pos)
                        || !menu.stillValid(player)) return;
                if (balanceData.invest(teamName, msg.value, plan, System.currentTimeMillis())) {
                    balanceData.syncToTeam(player.serverLevel(), teamName);
                    player.sendSystemMessage(Component.literal("Вклад открыт. Через " + plan.minutes
                            + " мин команда получит $" + plan.payout(msg.value)));
                } else {
                    player.sendSystemMessage(Component.literal("Проверьте сумму вклада и доступный бюджет команды."));
                }
                return;
            }

            // Ввод наличных
            if (msg.actionType == 0) {
                int targetAmount = msg.value;
                if (targetAmount > 0) {
                    List<InventorySlotReference> moneySlots = new ArrayList<>();
                    int totalAvailable = 0;

                    for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                        net.minecraft.world.item.ItemStack stack = player.getInventory().getItem(slot);
                        if (!stack.isEmpty()) {
                            String itemRegName = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()).toString();
                            int val = getMoneyValue(itemRegName);
                            if (val > 0) {
                                moneySlots.add(new InventorySlotReference(slot, val, stack.getCount()));
                                totalAvailable += val * stack.getCount();
                            }
                        }
                    }

                    if (totalAvailable == 0) {
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§cУ вас нет наличных денег в инвентаре!"));
                        return;
                    }

                    if (targetAmount >= totalAvailable) {
                        for (InventorySlotReference ref : moneySlots) {
                            player.getInventory().setItem(ref.slot, net.minecraft.world.item.ItemStack.EMPTY);
                        }
                        balanceData.addBalance(teamName, totalAvailable);
                        balanceData.syncToTeam(player.serverLevel(), teamName);
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§aУспешно внесено: §6$" + totalAvailable));
                    } else {
                        moneySlots.sort((a, b) -> Integer.compare(b.value, a.value));

                        int takenValue = 0;
                        for (InventorySlotReference ref : moneySlots) {
                            if (takenValue >= targetAmount) break;
                            net.minecraft.world.item.ItemStack stack = player.getInventory().getItem(ref.slot);
                            int itemValue = ref.value;
                            int countInStack = stack.getCount();

                            for (int i = 0; i < countInStack; i++) {
                                if (takenValue >= targetAmount) break;
                                takenValue += itemValue;
                                stack.shrink(1);
                            }
                        }

                        int change = takenValue - targetAmount;
                        if (change > 0) {
                            dispenseMoney(player, change);
                        }

                        balanceData.addBalance(teamName, targetAmount);
                        balanceData.syncToTeam(player.serverLevel(), teamName);
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                "§aУспешно внесено: §6$" + targetAmount + (change > 0 ? " §a(Сдача: §6$" + change + "§a)" : "")
                        ));
                    }
                }
            }
            // Заказ техники
            else if (msg.actionType == 1) {
                int cost = msg.value;
                String sbwEntityRegistryName = "sbw:plane_heavy";

                if (cost == 2000) {
                    sbwEntityRegistryName = "sbw:turret_basic";
                }

                if (balanceData.getBalance(teamName) >= cost) {
                    DeliveryManager deliveryManager = player.serverLevel().getDataStorage().computeIfAbsent(DeliveryManager::load, DeliveryManager::new, "deliveries");

                    if (deliveryManager.isDeliveryActive(teamName, 0)) {
                        return;
                    }

                    balanceData.addBalance(teamName, -cost);
                    balanceData.syncToTeam(player.serverLevel(), teamName);
                    deliveryManager.addDelivery(teamName, sbwEntityRegistryName, 1200, 0);
                }
            }
            // Older clients submit dozen or color bets using actions 5–10.
            else if (msg.actionType >= 5 && msg.actionType <= 10) {
                sendCasinoResult(player, 0, 0, 0, -1);
            }
            // Казино
            else if (msg.isCasinoAction()) {
                int bet = msg.value;
                int balance = balanceData.getBalance(teamName);
                if (bet <= 0 || bet > MAX_BET || bet > balance) {
                    msg.rejectBet(player);
                    return;
                }

                CasinoRound round = msg.actionType == PLAY_SLOTS
                        ? CasinoRound.slots(player.getRandom()::nextInt)
                        : CasinoRound.roulette(player.getRandom()::nextInt, RouletteWheel.betNumber(msg.actionType - FIRST_ROULETTE_NUMBER));
                int payout = (int) (round.multiplier() * bet);
                balanceData.setBalance(teamName, (int) Math.min(Integer.MAX_VALUE, (long) balance - bet + payout));
                balanceData.syncToTeam(player.serverLevel(), teamName);
                sendCasinoResult(player, round.first(), round.second(), round.third(), payout);
            }
            // Вывод наличных
            else if (msg.actionType == 4) {
                int withdrawAmount = msg.value;
                if (withdrawAmount > 0) {
                    if (balanceData.getBalance(teamName) >= withdrawAmount) {
                        balanceData.addBalance(teamName, -withdrawAmount);
                        balanceData.syncToTeam(player.serverLevel(), teamName);
                        dispenseMoney(player, withdrawAmount);
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§aУспешно выведено: §6$" + withdrawAmount));
                    } else {
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§cНедостаточно средств на балансе команды!"));
                    }
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }

    private static void dispenseMoney(ServerPlayer player, int amount) {
        int remaining = amount;
        for (int i = 0; i < MONEY_VALUES.length; i++) {
            int val = MONEY_VALUES[i];
            int count = remaining / val;
            if (count > 0) {
                net.minecraft.resources.ResourceLocation loc = new net.minecraft.resources.ResourceLocation(MONEY_IDS[i]);
                net.minecraft.world.item.Item moneyItem = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(loc);
                if (moneyItem != null) {
                    int toGive = count;
                    while (toGive > 0) {
                        int num = Math.min(toGive, 64);
                        net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(moneyItem, num);
                        if (!player.getInventory().add(stack)) {
                            player.drop(stack, false);
                        }
                        toGive -= num;
                    }
                }
                remaining %= val;
            }
        }
    }
}