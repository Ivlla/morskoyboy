package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.client.AdminConfigClientData;
import org.acivllas.morskoyboy.config.ModConfigManager;
import org.acivllas.morskoyboy.config.RoleConfig;
import org.acivllas.morskoyboy.config.WorldEventConfig;
import java.util.function.Supplier;

public class ClientboundSyncAdminDataPacket {
    public static void encode(ClientboundSyncAdminDataPacket p, FriendlyByteBuf b) {
        b.writeInt(ModConfigManager.orePrices.size());
        for (var v : ModConfigManager.orePrices) { b.writeUtf(v.id); b.writeInt(v.price); }
        b.writeInt(RoleConfig.roleKits.size() + RoleConfig.captainKits.size());
        for (var v : RoleConfig.roleKits) {
            b.writeUtf(v.role); b.writeUtf(v.team);
            b.writeUtf(v.armor == null ? "" : String.join(",", v.armor));
            b.writeUtf(v.items == null ? "" : v.items.stream().map(i -> i.item + ":" + i.count).collect(java.util.stream.Collectors.joining(",")));
        }
        for (var v : RoleConfig.captainKits) {
            b.writeUtf("captain"); b.writeUtf(v.team);
            b.writeUtf(v.armor == null ? "" : String.join(",", v.armor));
            b.writeUtf(v.items == null ? "" : v.items.stream().map(i -> i.item + ":" + i.count).collect(java.util.stream.Collectors.joining(",")));
        }
        var w = WorldEventConfig.settings;
        b.writeInt(w.eruptionIntervalMinutes); b.writeInt(w.supplyDropIntervalMinutes);
        b.writeInt(w.supplySmokeSeconds); b.writeInt(w.supplyChestLifetimeMinutes); b.writeInt(w.oilBarrelPrice);
        b.writeUtf(w.supplyLoot == null ? "" : w.supplyLoot.stream().map(i -> i.item + ":" + i.count).collect(java.util.stream.Collectors.joining(",")), 4096);
    }
    public static ClientboundSyncAdminDataPacket decode(FriendlyByteBuf b) {
        int count=b.readInt(); java.util.List<String> ids=new java.util.ArrayList<>(); java.util.List<Integer> prices=new java.util.ArrayList<>();
        for(int i=0;i<count;i++){ids.add(b.readUtf());prices.add(b.readInt());}
        int roles=b.readInt(); java.util.List<String> roleIds=new java.util.ArrayList<>(), teams=new java.util.ArrayList<>();
        java.util.List<String> armor=new java.util.ArrayList<>(), items=new java.util.ArrayList<>();
        for(int i=0;i<roles;i++){roleIds.add(b.readUtf());teams.add(b.readUtf());armor.add(b.readUtf());items.add(b.readUtf());}
        return new ClientboundSyncAdminDataPacket(ids,prices,roleIds,teams,armor,items,b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readUtf(4096));
    }
    private final java.util.List<String> ids, roles, teams, armor, items;
    private final java.util.List<Integer> prices;
    private final int eruption,supply,smoke,chest,oil;
    private final String supplyLoot;
    private ClientboundSyncAdminDataPacket(java.util.List<String> ids,java.util.List<Integer> prices,java.util.List<String> roles,java.util.List<String> teams,java.util.List<String> armor,java.util.List<String> items,int eruption,int supply,int smoke,int chest,int oil,String supplyLoot){
        this.ids=ids;this.prices=prices;this.roles=roles;this.teams=teams;this.armor=armor;this.items=items;this.eruption=eruption;this.supply=supply;this.smoke=smoke;this.chest=chest;this.oil=oil;this.supplyLoot=supplyLoot;
    }
    public ClientboundSyncAdminDataPacket(){this(java.util.List.of(),java.util.List.of(),java.util.List.of(),java.util.List.of(),java.util.List.of(),java.util.List.of(),30,15,90,10,1000,"");}
    public static void handle(ClientboundSyncAdminDataPacket p,Supplier<NetworkEvent.Context> ctx){
        ctx.get().enqueueWork(()->net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,()->()->{
            AdminConfigClientData.revision++;
            AdminConfigClientData.oreIds.clear();AdminConfigClientData.oreIds.addAll(p.ids);
            AdminConfigClientData.orePrices.clear();AdminConfigClientData.orePrices.addAll(p.prices);
            AdminConfigClientData.roles.clear();AdminConfigClientData.roles.addAll(p.roles);
            AdminConfigClientData.roleTeams.clear();AdminConfigClientData.roleTeams.addAll(p.teams);
            AdminConfigClientData.roleArmor.clear();AdminConfigClientData.roleArmor.addAll(p.armor);
            AdminConfigClientData.roleItems.clear();AdminConfigClientData.roleItems.addAll(p.items);
            AdminConfigClientData.eruptionMinutes=p.eruption;AdminConfigClientData.supplyMinutes=p.supply;
            AdminConfigClientData.smokeSeconds=p.smoke;AdminConfigClientData.chestMinutes=p.chest;AdminConfigClientData.oilPrice=p.oil;AdminConfigClientData.supplyLoot=p.supplyLoot;
        }));
        ctx.get().setPacketHandled(true);
    }
}
