package portchecks.aeronautics;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.simulated_team.simulated.util.SimAssemblyHelper;
import dev.eriksonn.aeronautics.index.AeroBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

/** Actual Simulated assembly, native Rapier motion, replicated geometry and block-entity persistence. */
final class AeronauticsStructureChecks {
    private final AtomicReference<Throwable> failure=new AtomicReference<>();
    private volatile ServerSubLevel structure;
    private volatile UUID id;
    private volatile boolean moved,ready;
    private boolean requested;
    private final boolean reloading=Boolean.getBoolean("simulated.port.reloadCheck");
    private int serverTicks;
    private double initialX;
    private BlockPos chestPos;
    private BlockPos stationaryWorldBlock;
    AeronauticsStructureChecks() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(this::serverTick);
    }
    static Properties scene() {
        var properties=new Properties();
        try(var reader=Files.newBufferedReader(Path.of("structure-scene.properties"))) {properties.load(reader);}
        catch(java.io.IOException error){throw new IllegalStateException("No saved disposable scene",error);}
        return properties;
    }
    static String savedWorld() {
        String world=scene().getProperty("world");
        if(world==null || !world.matches("aeronautics-validation-[0-9]+"))throw new IllegalStateException("Invalid disposable world name");
        return world;
    }
    void update(Minecraft client,int ticks) {
        if(failure.get()!=null)throw new AssertionError("Production assembly check failed",failure.get());
        if(!requested) {
            requested=true;
            var server=Objects.requireNonNull(client.getSingleplayerServer());
            server.execute(()-> {
                var player=server.getPlayerList().getPlayers().getFirst();
                var nearby=player.blockPosition().offset(-3,0,5);
                int ground=server.overworld().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,nearby.getX(),nearby.getZ());
                stationaryWorldBlock=new BlockPos(nearby.getX(),ground+1,nearby.getZ());
                server.overworld().setBlock(stationaryWorldBlock,AeroBlocks.LEVITITE.getDefaultState(),3);
                System.out.println("Static mineral fixture placed relative to the actual server player and terrain height");
            });
            if(reloading) {
                var metadata=scene();id=UUID.fromString(metadata.getProperty("structure"));
                var position=metadata.getProperty("chest").split(",");
                chestPos=new BlockPos(Integer.parseInt(position[0]),Integer.parseInt(position[1]),Integer.parseInt(position[2]));
                server.execute(()->{
                    try {
                        structure=(ServerSubLevel)SubLevelContainer.getContainer(server.overworld()).getAllSubLevels().stream()
                                .filter(value->id.equals(value.getUniqueId())).findFirst().orElseThrow(()->new AssertionError("Saved production structure was not restored"));
                        SubLevelContainer.getContainer(server.overworld()).physicsSystem().setPaused(true);
                        if(structure.getPlot().getBoundingBox().volume()!=8)throw new AssertionError("Saved geometry bounds changed");
                        verifyInventory();moved=true;ready=true;
                        System.out.println("Real world reload restored production structure, Levitite and populated chest");
                    }catch(Throwable error){failure.set(error);}
                });
                return;
            }
            var anchor=client.player.blockPosition().offset(0,2,6).immutable();
            server.execute(()->{
                try {
                    var level=server.overworld();
                    var physics=SubLevelContainer.getContainer(level).physicsSystem();
                    if(!physics.getPipeline().getClass().getSimpleName().contains("Rapier"))throw new AssertionError("Native Rapier backend is absent");
                    physics.setPaused(true);
                    var max=anchor.offset(1,1,1);
                    for(var pos:BlockPos.betweenClosed(anchor,max))level.setBlock(pos,Blocks.STONE.defaultBlockState(),3);
                    level.setBlock(anchor,AeroBlocks.LEVITITE.getDefaultState(),3);
                    level.setBlock(max,Blocks.CHEST.defaultBlockState(),3);
                    ((ChestBlockEntity)Objects.requireNonNull(level.getBlockEntity(max))).setItem(0,new ItemStack(Items.DIAMOND,3));
                    level.addFreshEntity(new com.simibubi.create.content.contraptions.glue.SuperGlueEntity(level,
                            new AABB(anchor.getX(),anchor.getY(),anchor.getZ(),max.getX()+1,max.getY()+1,max.getZ()+1)));
                    var result=SimAssemblyHelper.assembleFromSingleBlock(level,anchor.below(),anchor,true,true);
                    if(result==null || !(result.subLevel() instanceof ServerSubLevel assembled))throw new AssertionError("Simulated did not assemble the glued blocks");
                    structure=assembled;id=assembled.getUniqueId();
                    if(assembled.getPlot().getBoundingBox().volume()!=8)throw new AssertionError("Assembly did not retain eight blocks");
                    if(!level.getBlockState(anchor).isAir())throw new AssertionError("Assembly left its source blocks in place");
                    chestPos=max.offset(result.offset());
                    verifyInventory();
                    physics.getPipeline().teleport(assembled,new Vector3d(anchor.getX()+.5,anchor.getY()+.5,anchor.getZ()+.5),new Quaterniond().rotateY(.35));
                    initialX=assembled.logicalPose().position().x();
                    var metadata=new Properties();
                    metadata.setProperty("world",server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).normalize().getFileName().toString());
                    metadata.setProperty("structure",id.toString());
                    metadata.setProperty("chest",chestPos.getX()+","+chestPos.getY()+","+chestPos.getZ());
                    try(var writer=Files.newBufferedWriter(Path.of("structure-scene.properties"))) {metadata.store(writer,"Disposable production assembly validation");}
                    ready=true;
                    System.out.println("Production Simulated assembled eight real blocks, Levitite and a populated chest");
                }catch(Throwable error){failure.set(error);}
            });
        }
    }
    private void serverTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if(!ready || moved || failure.get()!=null)return;
        try {
            var physics=SubLevelContainer.getContainer(structure.getLevel()).physicsSystem();
            if(++serverTicks==8) {
                physics.getPipeline().addLinearAndAngularVelocity(structure,new Vector3d(.6,.4,0),new Vector3d(0,.2,0));
                if(physics.getPipeline().getLinearVelocity(structure,new Vector3d()).x()<.1)
                    throw new AssertionError("Native velocity update did not reach the assembled rigid body");
                physics.setPaused(false);
            }
            if(serverTicks==30) {
                physics.setPaused(true);
                if(Math.abs(structure.logicalPose().position().x()-initialX)<.001)
                    throw new AssertionError("Real Rapier simulation did not move the assembled body");
                verifyInventory();moved=true;
                System.out.println("Production rigid body motion and chest contents verified after physics stepping");
            }
        }catch(Throwable error){failure.set(error);}
    }
    private void verifyInventory() {
        if(!(structure.getLevel().getBlockEntity(chestPos) instanceof ChestBlockEntity chest)
                || !chest.getItem(0).is(Items.DIAMOND) || chest.getItem(0).getCount()!=3)
            throw new AssertionError("Assembly lost real chest inventory data");
    }
    void verify(Minecraft client) {
        if(failure.get()!=null)throw new AssertionError("Production assembly check failed",failure.get());
        if(!moved)throw new AssertionError("Production body did not finish its motion checks");
        var replicated=SubLevelContainer.getContainer(client.level).getAllSubLevels().stream()
                .filter(value->id.equals(value.getUniqueId())).findFirst().orElseThrow(()->new AssertionError("Client did not receive assembled sublevel"));
        if(replicated.getPlot().getBoundingBox().volume()!=8)throw new AssertionError("Replicated geometry bounds changed");
        if(net.neoforged.fml.ModList.get().isLoaded("sodium")) {
            if(!client.level.getBlockState(stationaryWorldBlock).is(AeroBlocks.LEVITITE.get()))
                throw new AssertionError("Static world mineral never replicated to client");
            if(dev.eriksonn.aeronautics.port.LevititeSodiumMeshes.meshCount()==0) {
                var state=client.level.getBlockState(stationaryWorldBlock);
                var model=client.getModelManager().getBlockStateModelSet().get(state);
                var parts=new java.util.ArrayList<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>();
                model.collectParts(client.level,stationaryWorldBlock,state,net.minecraft.util.RandomSource.create(),parts);
                long custom=parts.stream().flatMap(part->part.getQuads(net.minecraft.core.Direction.NORTH).stream())
                        .filter(quad->quad.materialInfo().itemRenderType()==dev.eriksonn.aeronautics.index.client.AeroRenderTypes.levitite()).count();
                throw new AssertionError("Static mineral mesh missing: "+dev.eriksonn.aeronautics.port.LevititeSodiumMeshes.diagnostics()
                        +", model="+model.getClass().getName()+", custom north quads="+custom
                        +", static="+stationaryWorldBlock+", viewer="+client.player.position());
            }
            System.out.println("Sodium worker capture, accepted section ownership and static mineral mesh verified");
        }
        System.out.println("Client received real production assembly with the expected geometry bounds");
    }
}
