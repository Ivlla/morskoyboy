package org.acivllas.morskoyboy.block.entity;

import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.data.GameStateData;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.PlayerTeam;

import java.util.List;

public class AlarmBlockEntity extends BlockEntity {
    private String ownerTeam = "";
    private int soundCooldown = 0;
    public static final double DETECTION_RADIUS = 750.0D;

    public AlarmBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.ALARM_BLOCK_ENTITY.get(), pos, state);
    }

    public String getOwnerTeam() {
        return ownerTeam;
    }

    public void setOwnerTeam(String team) {
        this.ownerTeam = team.toLowerCase().trim();
        this.setChanged();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, AlarmBlockEntity entity) {
        if (level.isClientSide) return;

        if (!GameStateData.get(level).isGameStarted()) return;

        if (entity.soundCooldown > 0) {
            entity.soundCooldown--;
        }

        if (level.getGameTime() % 20 == 0 && !entity.ownerTeam.isEmpty()) {
            AABB detectionArea = new AABB(pos).inflate(DETECTION_RADIUS);
            List<Player> players = level.getEntitiesOfClass(Player.class, detectionArea);

            boolean enemyDetected = false;
            for (Player player : players) {
                if (player.isSpectator() || !player.isAlive()) continue;

                PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                String playerTeamName = team != null ? team.getName().toLowerCase().trim() : "";

                if (playerTeamName.isEmpty() || !playerTeamName.equals(entity.ownerTeam)) {
                    enemyDetected = true;
                    break;
                }
            }

            // Громкость 64.0F обеспечивает распространение звука на ~1000 блоков
            if (enemyDetected && entity.soundCooldown <= 0) {
                level.playSound(
                        null,
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5,
                        MorskoyBoy.ALARM_SOUND.get(),
                        SoundSource.BLOCKS,
                        64.0F,
                        1.0F
                );
                entity.soundCooldown = 200;
                entity.setChanged();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putString("ownerTeam", ownerTeam);
        tag.putInt("soundCooldown", soundCooldown);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.ownerTeam = tag.getString("ownerTeam").toLowerCase().trim();
        this.soundCooldown = tag.getInt("soundCooldown");
    }
}