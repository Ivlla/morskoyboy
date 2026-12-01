package org.acivllas.morskoyboy.network.map;

import net.minecraft.network.FriendlyByteBuf;
import java.util.UUID;

public class MapPlayerDTO {
    public final String name;
    public final UUID uuid;
    public final double x, z;
    public final float yaw;
    public final String team;
    public final String role;
    public final boolean isCaptain;
    public final boolean isCommander;

    public MapPlayerDTO(String name, UUID uuid, double x, double z, float yaw, String team, String role, boolean isCaptain, boolean isCommander) {
        this.name = name;
        this.uuid = uuid;
        this.x = x;
        this.z = z;
        this.yaw = yaw;
        this.team = team != null ? team : "NEUTRAL";
        this.role = role != null ? role : "paratrooper";
        this.isCaptain = isCaptain;
        this.isCommander = isCommander;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(name);
        buf.writeUUID(uuid);
        buf.writeDouble(x);
        buf.writeDouble(z);
        buf.writeFloat(yaw);
        buf.writeUtf(team);
        buf.writeUtf(role);
        buf.writeBoolean(isCaptain);
        buf.writeBoolean(isCommander);
    }

    public static MapPlayerDTO decode(FriendlyByteBuf buf) {
        return new MapPlayerDTO(
                buf.readUtf(),
                buf.readUUID(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readFloat(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readBoolean(),
                buf.readBoolean()
        );
    }
}