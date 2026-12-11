package portchecks.aeronautics;

import dev.eriksonn.aeronautics.index.AeroBlocks;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.simulated_team.simulated.index.SimBlocks;
import dev.simulated_team.simulated.content.blocks.physics_assembler.PhysicsAssemblerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;

/** Dedicated-server end of the real TCP/AssemblePacket test; no synthetic payload replaces mod behavior. */
@EventBusSubscriber(modid="aeronautics_port_checks",value=Dist.DEDICATED_SERVER)
public final class AeronauticsTcpChecks {
    private static boolean scene,assembled,udpAuthenticated;
    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
        if(!Boolean.getBoolean("simulated.port.tcpCheck"))return;
        var server=event.getServer();
        if(!server.getLocalIp().equals("127.0.0.1"))throw new AssertionError("TCP fixture must remain loopback-only");
        var channels=((portchecks.aeronautics.mixin.ServerChannelsAccessor)server.getConnection()).checks$listeningChannels();
        System.out.println("Native listener addresses: "+channels.stream().map(channel->channel.channel().localAddress().toString()).toList());
        int port=channels.stream().filter(channel->channel.channel() instanceof io.netty.channel.socket.ServerSocketChannel && channel.channel().isOpen() && channel.channel().isActive()).map(channel->channel.channel().localAddress())
                .filter(address->address instanceof InetSocketAddress socket && socket.getAddress().isLoopbackAddress())
                .mapToInt(address->((InetSocketAddress)address).getPort()).filter(value->value>0).findFirst().orElseThrow();
        try {Files.writeString(Path.of("tcp-port.txt"),Integer.toString(port));}
        catch(java.io.IOException error){throw new RuntimeException(error);}
        System.out.println("Dedicated native TCP fixture listener port="+port);
    }
    @SubscribeEvent
    public static void joined(PlayerEvent.PlayerLoggedInEvent event) {
        if(!Boolean.getBoolean("simulated.port.tcpCheck") || !(event.getEntity() instanceof ServerPlayer player))return;
        var level=player.level();
        var y=level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,0,4)+2;
        var assembler=new BlockPos(0,y,4);var anchor=assembler.above();var max=anchor.offset(1,1,1);
        SubLevelContainer.getContainer(level).physicsSystem().setPaused(true);
        for(var pos:BlockPos.betweenClosed(anchor,max))level.setBlock(pos,Blocks.STONE.defaultBlockState(),3);
        level.setBlock(anchor,AeroBlocks.LEVITITE.getDefaultState(),3);
        level.setBlock(max,Blocks.CHEST.defaultBlockState(),3);
        ((ChestBlockEntity)Objects.requireNonNull(level.getBlockEntity(max))).setItem(0,new ItemStack(Items.DIAMOND,3));
        level.addFreshEntity(new com.simibubi.create.content.contraptions.glue.SuperGlueEntity(level,
                new AABB(anchor.getX(),anchor.getY(),anchor.getZ(),max.getX()+1,max.getY()+1,max.getZ()+1)));
        level.setBlock(assembler,SimBlocks.PHYSICS_ASSEMBLER.getDefaultState()
                .setValue(PhysicsAssemblerBlock.FACE,AttachFace.CEILING).setValue(PhysicsAssemblerBlock.FACING,Direction.NORTH),3);
        player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        player.teleportTo(level,2.5,y,1.5,Set.of(),0,10,true);
        var properties=new Properties();properties.setProperty("assembler",assembler.getX()+","+assembler.getY()+","+assembler.getZ());
        try(var writer=Files.newBufferedWriter(Path.of("tcp-scene.properties"))) {properties.store(writer,"Isolated TCP scene");}
        catch(java.io.IOException error){throw new RuntimeException(error);}
        scene=true;
        System.out.println("Dedicated scene awaits the real clientbound interaction and serverbound AssemblePacket");
    }
    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if(!Boolean.getBoolean("simulated.port.tcpCheck") || !scene)return;
        var udp=dev.ryanhcode.sable.network.udp.SableUDPServer.getServer(event.getServer());
        if (!udpAuthenticated && udp!=null && event.getServer().getPlayerList().getPlayers().stream().anyMatch(udp::isConnectedTo)) {
            udpAuthenticated=true;
            System.out.println("Production Sable UDP authentication completed on the gameplay TCP port");
        }
        if(assembled)return;
        var level=event.getServer().overworld();
        for(var structure:SubLevelContainer.getContainer(level).getAllSubLevels()) {
            var box=structure.getPlot().getBoundingBox();
            if(box==null || box.volume()<8)continue;
            for(var pos:BlockPos.betweenClosed(new BlockPos(box.minX(),box.minY(),box.minZ()),new BlockPos(box.maxX(),box.maxY(),box.maxZ()))) {
                if(level.getBlockEntity(pos) instanceof ChestBlockEntity chest && chest.getItem(0).is(Items.DIAMOND) && chest.getItem(0).getCount()==3) {
                    assembled=true;
                    System.out.println("Actual TCP AssemblePacket assembled production blocks and retained native chest inventory");return;
                }
            }
        }
    }
    @SubscribeEvent
    public static void left(PlayerEvent.PlayerLoggedOutEvent event) {
        if(!Boolean.getBoolean("simulated.port.tcpCheck") || !(event.getEntity() instanceof ServerPlayer player))return;
        try {
            if(assembled && udpAuthenticated)Files.writeString(Path.of("tcp-server-checks.passed"),"Real TCP client joined, authenticated UDP, sent AssemblePacket and preserved chest inventory.\n");
        }catch(java.io.IOException error){throw new RuntimeException(error);}
        finally {player.level().getServer().halt(false);}
    }
}
