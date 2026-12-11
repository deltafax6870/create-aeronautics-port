package portchecks;

import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.simulated_team.simulated.port.SimGeometrySnapshot;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import org.joml.Vector3f;

public final class GeometrySnapshotChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    public static void main(String[] args) throws Exception {
        var type=RenderType.create("snapshot-fixture",RenderSetup.builder(RenderPipelines.GUI).createRenderSetup());
        var recorder=new SimGeometrySnapshot();var vertices=recorder.getBuffer(type);
        for(int i=0;i<4;i++)vertices.addVertex(i+1,i+2,i+3).setColor(0x80402010).setUv(.25f,.75f)
                .setOverlay(0x00120034).setLight(0x00ab00cd).setNormal(0,1,0).setLineWidth(2);
        var frozen=recorder.freeze();
        check(frozen.size()==1 && frozen.getFirst().attributes().length==12,"All quad vertices and render type are captured");
        vertices.setColor(-1);vertices.addVertex(99,99,99);
        check(frozen.getFirst().attributes()[9]==0x80402010 && frozen.getFirst().values().length==36,"Snapshot owns arrays independently of later builder changes");
        try{frozen.clear();throw new AssertionError("Mutable snapshot list");}catch(UnsupportedOperationException expected){checks++;}
        var pose=new PoseStack();pose.translate(10,20,30);pose.scale(2,3,4);
        var expectedPose=pose.last().copy();
        var nodes=new SubmitNodeStorage();frozen.getFirst().submit(pose,nodes);pose.translate(1000,1000,1000);
        var storage=nodes.getSubmitsPerOrder().get(0).getCustomGeometrySubmits();
        var entries=new ArrayList<SubmitNodeStorage.CustomGeometrySubmit>();
        for(String fieldName:new String[]{"solidCustomGeometrySubmits","translucentCustomGeometrySubmits"}){
            var field=storage.getClass().getDeclaredField(fieldName);field.setAccessible(true);
            var map=(Map<?,?>)field.get(storage);
            for(var value:map.values())for(var submit:(List<?>)value)entries.add((SubmitNodeStorage.CustomGeometrySubmit)submit);
        }
        check(entries.size()==1,"Real native submit storage receives one procedural geometry batch");
        var replay=new SimGeometrySnapshot();
        var submit=entries.getFirst();submit.customGeometryRenderer().render(submit.pose(),replay.getBuffer(type));
        var actual=replay.freeze().getFirst();
        for(int vertex=0;vertex<4;vertex++){
            var point=expectedPose.pose().transformPosition(new Vector3f(vertex+1,vertex+2,vertex+3));int f=vertex*9,i=vertex*3;
            check(actual.values()[f]==point.x&&actual.values()[f+1]==point.y&&actual.values()[f+2]==point.z,"Native queue freezes and applies the submission pose");
            check(actual.attributes()[i]==0x80402010&&actual.attributes()[i+1]==0x00120034&&actual.attributes()[i+2]==0x00ab00cd,"Color, overlay and light retain packed channels");
            check(actual.values()[f+3]==.25f&&actual.values()[f+4]==.75f&&actual.values()[f+8]==2,"UVs and line width survive native replay");
            check(Math.abs(actual.values()[f+5])<1e-6&&Math.abs(actual.values()[f+6]-1)<1e-6&&Math.abs(actual.values()[f+7])<1e-6,"Normals are transformed and normalized by the native pose");
        }
        var captured = new dev.simulated_team.simulated.port.CapturedRenderBuffers();
        var original = new PoseStack(); original.translate(7,8,9); var count = new int[1];
        captured.enqueue(original, (copy,collector) -> {
            var position = copy.last().pose().transformPosition(new Vector3f());
            check(position.equals(new Vector3f(7,8,9)), "Captured native sub-renderers receive the frozen caller pose");
            copy.translate(500,500,500); count[0]++;
        });
        original.translate(100,100,100); captured.submit(new SubmitNodeStorage());
        check(count[0] == 1, "Native sub-renderers are invoked once");
        try { captured.submit(new SubmitNodeStorage()); throw new AssertionError("Duplicate submission accepted"); }
        catch (IllegalStateException expected) { checks++; }
        try { captured.enqueue(original, (copy,collector) -> {}); throw new AssertionError("Submission after freeze accepted"); }
        catch (IllegalStateException expected) { checks++; }
        dev.simulated_team.simulated.port.ItemPartPoseChecks.verify();
        System.out.println(checks+" actual native deferred geometry snapshot assertions passed");
    }
}
