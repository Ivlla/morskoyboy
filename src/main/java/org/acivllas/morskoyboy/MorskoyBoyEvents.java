package org.acivllas.morskoyboy;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import org.acivllas.morskoyboy.block.entity.TerminalBlockEntity;
import org.acivllas.morskoyboy.block.entity.SupplyDropBlockEntity;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.acivllas.morskoyboy.config.ModConfigManager;
import org.acivllas.morskoyboy.data.*;
import org.acivllas.morskoyboy.util.RoleKitManager;

import java.util.*;

@Mod.EventBusSubscriber(modid = MorskoyBoy.MODID)
public class MorskoyBoyEvents {
    private static final Map<UUID, List<ItemStack>> savedRoleKitsOnDeath = new HashMap<>();

    private static boolean isVanillaOre(BlockState state) {
        Block block = state.getBlock();
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
        if (id == null || !id.getNamespace().equals("minecraft")) {
            return false;
        }
        return id.getPath().endsWith("_ore");
    }

    private static boolean isAirVehicle(Entity entity) {
        if (entity == null) return false;
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (key == null) return false;

        String fullId = key.toString().toLowerCase();
        String path = key.getPath().toLowerCase();

        for (ModConfigManager.MarketProduct p : ModConfigManager.marketProducts) {
            if ("air".equalsIgnoreCase(p.category)) {
                if (fullId.contains(p.id.toLowerCase()) || path.contains(p.id.toLowerCase())) {
                    return true;
                }
            }
        }

        return path.contains("plane")
                || path.contains("heli")
                || path.contains("aircraft")
                || path.contains("jet")
                || path.contains("su25")
                || path.contains("su34")
                || path.contains("mig29")
                || path.contains("a_10")
                || path.contains("f_15")
                || path.contains("f16")
                || path.contains("f22")
                || path.contains("f35")
                || path.contains("eurofighter")
                || path.contains("mi8")
                || path.contains("mi24")
                || path.contains("mi28")
                || path.contains("ka52")
                || path.contains("blackhawk")
                || path.contains("ah64")
                || path.contains("drone")
                || fullId.contains("fpvdrone");
    }

    private static boolean isDriverSeat(Entity mountTarget, ServerPlayer player) {
        if (isAirVehicle(mountTarget)) {
            List<Entity> passengers = mountTarget.getPassengers();
            return passengers.isEmpty() || passengers.get(0) == player;
        }

        Entity rootVehicle = mountTarget.getRootVehicle();
        if (isAirVehicle(rootVehicle)) {
            List<Entity> rootPassengers = rootVehicle.getPassengers();
            if (!rootPassengers.isEmpty() && rootPassengers.get(0) == mountTarget) {
                return true;
            }
            return rootVehicle.getPassengers().indexOf(mountTarget) == 0;
        }

        return false;
    }

    @SubscribeEvent
    public static void onEntityMount(EntityMountEvent event) {
        if (event.isMounting() && event.getEntityMounting() instanceof ServerPlayer player) {
            Entity mountTarget = event.getEntityBeingMounted();

            if (isDriverSeat(mountTarget, player)) {
                TeamRolesData rolesData = TeamRolesData.get(player.level());
                String role = rolesData.getPlayerRole(player.getUUID().toString());

                if (!role.equalsIgnoreCase("pilot")) {
                    event.setCanceled(true);
                    player.sendSystemMessage(Component.literal("§c[Отказ] Управлять авиацией может только ПИЛОТ! Вы можете садиться только на пассажирские места."), true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        ServerPlayer sender = event.getPlayer();
        if (sender == null) return;

        String rawText = event.getRawText();
        event.setCanceled(true);

        if (rawText.startsWith("!")) {
            String globalMsg = rawText.substring(1).trim();
            if (globalMsg.isEmpty()) return;

            Component message = Component.literal("§6[ALL] §f<" + sender.getScoreboardName() + "> §7" + globalMsg);
            sender.server.getPlayerList().getPlayers().forEach(player -> player.sendSystemMessage(message));
        } else {
            String teamMsg = rawText.trim();
            if (teamMsg.isEmpty()) return;

            PlayerTeam team = sender.getScoreboard().getPlayersTeam(sender.getScoreboardName());
            if (team == null) {
                sender.sendSystemMessage(Component.literal("§c[Чат] Вы не состоите в команде! Чтобы написать всем, поставьте §e! §cперед сообщением (например, §e!Привет§c)."));
                return;
            }

            String teamName = team.getName().toLowerCase();
            Component message = Component.literal("§b[TEAM] §f<" + sender.getScoreboardName() + "> §7" + teamMsg);

            sender.server.getPlayerList().getPlayers().forEach(receiver -> {
                PlayerTeam rTeam = receiver.getScoreboard().getPlayersTeam(receiver.getScoreboardName());
                if (rTeam != null && rTeam.getName().toLowerCase().equals(teamName)) {
                    receiver.sendSystemMessage(message);
                }
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            if (player.getVehicle() != null) {
                Entity mountTarget = player.getVehicle();
                if (isDriverSeat(mountTarget, player)) {
                    TeamRolesData rolesData = TeamRolesData.get(player.level());
                    String role = rolesData.getPlayerRole(player.getUUID().toString());

                    if (!role.equalsIgnoreCase("pilot")) {
                        player.stopRiding();
                        player.sendSystemMessage(Component.literal("§c[Отказ] Вы были высажены с места пилота! Управлять авиацией может только ПИЛОТ."), true);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void preventCollectingEruptionLava(PlayerInteractEvent.RightClickBlock event) {
        if (event.getItemStack().is(Items.BUCKET)
                && event.getLevel().getBlockState(event.getPos()).is(net.minecraft.world.level.block.Blocks.LAVA)
                && event.getLevel().getBlockState(event.getPos().below()).is(MorskoyBoy.OIL_ERUPTION_BLOCK.get())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            event.getEntity().displayClientMessage(Component.literal("§cЭту лаву нельзя собрать ведром!"), true);
        }
    }

    @SubscribeEvent
    public static void revealEnemiesNearTerminals(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % 100 != 0) return;
        for (ServerLevel level : event.getServer().getAllLevels()) {
            for (TerminalBlockEntity terminal : TerminalBlockEntity.getLoadedTerminals(level)) {
                String terminalTeam = terminal.getTeamName();
                if (terminalTeam.isBlank()) continue;
                BlockPos center = terminal.getBlockPos();
                for (ServerPlayer player : level.players()) {
                    PlayerTeam playerTeam = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                    if (playerTeam == null || playerTeam.getName().equalsIgnoreCase(terminalTeam)) continue;
                    if (player.distanceToSqr(center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5) <= 300.0D * 300.0D) {
                        player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, true, false, true));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void tickSupplyDropSmoke(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level && level.getGameTime() % 10L == 0L) {
            SupplyDropBlockEntity.tickWorld(level);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            BlockState state = event.getState();
            if (isVanillaOre(state)) {
                BlockPos pos = event.getPos();
                OreRespawnData respawnData = OreRespawnData.get(serverLevel);
                long respawnTime = serverLevel.getGameTime() + 6000L;
                respawnData.scheduleRespawn(pos, state, respawnTime);
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel serverLevel && serverLevel.dimension() == Level.OVERWORLD) {
            GameStateData gameState = GameStateData.get(serverLevel);

            // Обработка 2 часов игры и включение хардкора
            if (gameState.isGameStarted()) {
                if (!gameState.isHardcoreActive()) {
                    int currentTicks = gameState.getGameTicks() + 1;
                    gameState.setGameTicks(currentTicks);

                    if (currentTicks >= GameStateData.HARDCORE_DELAY_TICKS) {
                        gameState.setHardcoreActive(true);

                        serverLevel.getServer().getPlayerList().getPlayers().forEach(player -> {
                            player.sendSystemMessage(Component.literal(
                                    "§4§l========================================\n" +
                                            "         §c§lВНИМАНИЕ! НАСТУПИЛ ХАРДКОР!\n" +
                                            "  §fПрошло 2 часа с начала битвы.\n" +
                                            "  §cВозрождение отключено! После смерти вы перейдете в Наблюдатели.\n" +
                                            "§4§l========================================"
                            ));
                            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                                    SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 1.0F, 1.0F);
                        });
                    }
                }
            }

            OreRespawnData respawnData = OreRespawnData.get(serverLevel);
            long gameTime = serverLevel.getGameTime();
            Iterator<OreRespawnData.RespawnEntry> iterator = respawnData.getScheduledRespawns().iterator();
            boolean changed = false;

            while (iterator.hasNext()) {
                OreRespawnData.RespawnEntry entry = iterator.next();
                if (gameTime >= entry.respawnTime) {
                    if (serverLevel.isLoaded(entry.pos)) {
                        BlockState current = serverLevel.getBlockState(entry.pos);
                        if (current.isAir() || current.canBeReplaced()) {
                            serverLevel.setBlockAndUpdate(entry.pos, entry.state);
                        }
                        iterator.remove();
                        changed = true;
                    }
                }
            }

            if (changed) {
                respawnData.setDirty();
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            List<ItemStack> savedItems = new ArrayList<>();
            var iterator = event.getDrops().iterator();
            while (iterator.hasNext()) {
                var itemEntity = iterator.next();
                ItemStack stack = itemEntity.getItem();
                if (RoleKitManager.isRoleItem(stack)) {
                    savedItems.add(stack);
                    iterator.remove();
                }
            }
            if (!savedItems.isEmpty()) {
                savedRoleKitsOnDeath.put(player.getUUID(), savedItems);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerLevel level = player.serverLevel();
            GameStateData gameState = GameStateData.get(level);
            boolean gameStarted = gameState.isGameStarted();

            // Если наступил хардкор — переводим погибшего в режим наблюдателя
            if (gameStarted && gameState.isHardcoreActive()) {
                player.setGameMode(GameType.SPECTATOR);
                player.sendSystemMessage(Component.literal("§c[ХАРДКОР] Вы погибли в режиме хардкора и выбыли из игры (Наблюдатель)!"));
                return;
            }

            PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            String teamName = team != null ? team.getName().toLowerCase().trim() : "lobby";

            SpawnLocationsData spawnData = SpawnLocationsData.get(level);
            BlockPos targetSpawn = gameStarted ? spawnData.getPostStartSpawn(teamName) : spawnData.getPreStartSpawn(teamName);

            if (targetSpawn != null) {
                player.teleportTo(level, targetSpawn.getX() + 0.5, targetSpawn.getY() + 1.0, targetSpawn.getZ() + 0.5, player.getYRot(), player.getXRot());
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() && event.getEntity() instanceof ServerPlayer newPlayer) {
            List<ItemStack> saved = savedRoleKitsOnDeath.remove(event.getOriginal().getUUID());
            if (saved != null) {
                for (ItemStack stack : saved) {
                    if (!newPlayer.getInventory().add(stack)) {
                        newPlayer.drop(stack, false);
                    }
                }
            }
        }
    }
}