package portchecks.aeronautics;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import java.nio.file.*;
import java.util.Properties;

/** Client half uses a real socket and the production packet manager/codec. */
final class AeronauticsTcpClientChecks {
    private boolean sent;
    void connect(Minecraft client) {
        try {
            int port=Integer.parseInt(Files.readString(Path.of(System.getProperty("simulated.port.tcpPortFile"))).trim());
            if(port<=0 || port>65535)throw new AssertionError("Invalid ephemeral test port");
            String address="127.0.0.1:"+port;
            net.minecraft.client.gui.screens.ConnectScreen.startConnecting(client.screen,client,
                    net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(address),
                    new net.minecraft.client.multiplayer.ServerData("Native TCP validation",address,net.minecraft.client.multiplayer.ServerData.Type.OTHER),false,null);
        }catch(java.io.IOException error){throw new RuntimeException(error);}
    }
    void update(Minecraft client,int ticks) {
        if(client.getSingleplayerServer()!=null || client.getConnection().getConnection().isMemoryConnection())
            throw new AssertionError("Multiplayer fixture used an integrated/in-memory connection");
        if(sent || ticks<20)return;
        var properties=new Properties();
        try(var reader=Files.newBufferedReader(Path.of(System.getProperty("simulated.port.tcpSceneFile")))) {properties.load(reader);}
        catch(java.io.IOException error){throw new RuntimeException(error);}
        String[] xyz=properties.getProperty("assembler").split(",");
        var pos=new BlockPos(Integer.parseInt(xyz[0]),Integer.parseInt(xyz[1]),Integer.parseInt(xyz[2]));
        if(!(client.level.getBlockEntity(pos) instanceof dev.simulated_team.simulated.content.blocks.physics_assembler.PhysicsAssemblerBlockEntity))return;
        foundry.veil.api.network.VeilPacketManager.server().sendPacket(new dev.simulated_team.simulated.network.packets.AssemblePacket(pos));
        sent=true;System.out.println("Sent the production AssemblePacket over a real encoded TCP connection");
    }
    void verify(Minecraft client) {
        if(!sent)throw new AssertionError("TCP client never sent its production assembly request");
        if(dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(client.level).getAllSubLevels().stream()
                .noneMatch(structure->structure.getPlot().getBoundingBox()!=null && structure.getPlot().getBoundingBox().volume()>=8))
            throw new AssertionError("Dedicated production assembly did not replicate over TCP");
        System.out.println("Dedicated assembly and sublevel data successfully decoded by the real TCP client");
    }
}
