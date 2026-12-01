package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;

public class EnemyDetectorBlockEntity extends BlockEntity {
    private String teamName = "";

    public EnemyDetectorBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.ENEMY_DETECTOR_ENTITY.get(), pos, state);
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("teamName", teamName);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        teamName = tag.getString("teamName");
    }

    public static void tick(Level level, BlockPos pos, BlockState state, EnemyDetectorBlockEntity detector) {
        if (!(level instanceof ServerLevel server) || level.getGameTime() % 100 != 0 || detector.teamName.isBlank()) return;
        for (ServerPlayer player : server.players()) {
            var team = player.getTeam();
            if (team != null && !team.getName().equalsIgnoreCase(detector.teamName)
                    && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 300.0 * 300.0) {
                player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, true, false, true));
            }
        }
    }
}
