package com.thizthizzydizzy.treefeller.platform.folia.connector;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitPacketConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitPacketObserver;
import io.netty.channel.Channel;
import java.util.function.Function;
import org.bukkit.entity.Player;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_19_r3.FoliaChannelConnectorV1_19_R3;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_20_r1.FoliaChannelConnectorV1_20_R1;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_20_r2.FoliaChannelConnectorV1_20_R2;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_20_r3.FoliaChannelConnectorV1_20_R3;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_20_r4.FoliaChannelConnectorV1_20_R4;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_21_r1.FoliaChannelConnectorV1_21_R1;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_21_r3.FoliaChannelConnectorV1_21_R3;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_21_r4.FoliaChannelConnectorV1_21_R4;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_21_r5.FoliaChannelConnectorV1_21_R5;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_21_r6.FoliaChannelConnectorV1_21_R6;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v1_21_r7.FoliaChannelConnectorV1_21_R7;
import com.thizthizzydizzy.treefeller.platform.folia.connector.version.v26_r1.FoliaChannelConnectorV26_R1;
/** Reuse Bukkit packet formats while replacing Folia's connection lookup. */
public final class FoliaPacketConnectors{
    private FoliaPacketConnectors(){}
    public static BukkitPacketConnector create(String version,BukkitPacketConnector packets){
        Function<Player,Channel> channel;
        switch(version){
            case "1_19_R3": channel=new FoliaChannelConnectorV1_19_R3();break;
            case "1_20_R1": channel=new FoliaChannelConnectorV1_20_R1();break;
            case "1_20_R2": channel=new FoliaChannelConnectorV1_20_R2();break;
            case "1_20_R3": channel=new FoliaChannelConnectorV1_20_R3();break;
            case "1_20_R4": channel=new FoliaChannelConnectorV1_20_R4();break;
            case "1_21_R1": channel=new FoliaChannelConnectorV1_21_R1();break;
            case "1_21_R3": channel=new FoliaChannelConnectorV1_21_R3();break;
            case "1_21_R4": channel=new FoliaChannelConnectorV1_21_R4();break;
            case "1_21_R5": channel=new FoliaChannelConnectorV1_21_R5();break;
            case "1_21_R6": channel=new FoliaChannelConnectorV1_21_R6();break;
            case "1_21_R7": channel=new FoliaChannelConnectorV1_21_R7();break;
            case "26_R2": case "26_R1": channel=new FoliaChannelConnectorV26_R1();break;
            default:throw new IllegalArgumentException("No Folia channel connector for "+version);
        }
        return new BukkitPacketConnector(){
            @Override public Channel channel(Player player){return channel.apply(player);}
            @Override public void actionbar(Player player,String text){packets.actionbar(player,text);}
            @Override public void observe(Object packet,BukkitPacketObserver observer){packets.observe(packet,observer);}
        };
    }
}
