package portchecks;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.simulated_team.simulated.port.SimBuffer;
import dev.simulated_team.simulated.port.SimLangBuilder;
import net.createmod.catnip.api.client.render.SuperByteBuffer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.joml.Vector3f;
import java.lang.reflect.Proxy;

public final class PresentationChecks {
    private static int checks;
    private static void check(boolean valid,String message) { checks++;if(!valid)throw new AssertionError(message); }
    private static void close(Vector3f actual,float x,float y,float z,String message) {check(actual.distance(x,y,z)<1e-5,message+": "+actual);}
    private static Vector3f point(PoseStack poses,float x,float y,float z) {return poses.last().pose().transformPosition(new Vector3f(x,y,z));}
    public static void main(String[] args) {
        PoseStack poses=new PoseStack();
        SuperByteBuffer backing=(SuperByteBuffer)Proxy.newProxyInstance(SuperByteBuffer.class.getClassLoader(),new Class<?>[]{SuperByteBuffer.class},(proxy,method,arguments)-> {
            if(method.getName().equals("getTransforms")) return poses;
            throw new UnsupportedOperationException("Unexpected buffer operation: "+method.getName());
        });
        SimBuffer buffer=SimBuffer.wrap(backing);
        buffer.rotateZCenteredDegrees(90);
        close(point(poses,1,.5f,.5f),.5f,1,.5f,"Z rotations must preserve the block center and use degrees");
        close(poses.last().normal().transform(new Vector3f(1,0,0)).normalize(),0,1,0,"Z rotations must rotate normals with the mesh");
        poses.setIdentity();buffer.rotateYCenteredDegrees(90);
        close(point(poses,1,.5f,.5f),.5f,.5f,0,"Y rotations must use the native right-handed orientation");
        poses.setIdentity();buffer.rotateXCenteredDegrees(90);
        close(point(poses,.5f,1,.5f),.5f,.5f,1,"X rotations must preserve the model pivot");
        poses.setIdentity();buffer.rotateZCenteredDegrees(-90);
        close(point(poses,1,.5f,.5f),.5f,0,.5f,"Negative angles must preserve rotation direction");
        poses.setIdentity();buffer.center().uncenter();
        close(point(poses,.2f,.4f,.6f),.2f,.4f,.6f,"Centering followed by uncentering must be an identity transform");
        PoseStack source=new PoseStack();source.translate(2,3,4);source.mulPose(new org.joml.Quaternionf().rotationY((float)Math.PI/2));source.scale(2,3,4);
        var sourcePose=new org.joml.Matrix4f(source.last().pose());var sourceNormal=new org.joml.Matrix3f(source.last().normal());
        poses.setIdentity();buffer.translate(5,0,0).transform(source);
        close(point(poses,0,0,0),7,3,4,"Borrowed contraption transforms must append to the existing buffer transform");
        close(poses.last().normal().transform(new Vector3f(1,0,0)).normalize(),0,0,-1,"Contraption normals must follow the native inverse-transpose transform");
        check(source.last().pose().equals(sourcePose)&&source.last().normal().equals(sourceNormal),"Buffer transforms must not mutate their borrowed source poses");
        source.last().normal().rotationZ(.3f);poses.setIdentity();buffer.transform(source);
        check(poses.last().normal().equals(source.last().normal()),"Borrowed contraption normal matrices must be retained even when adjusted independently of positions");
        for(var direction:net.minecraft.core.Direction.values()) {
            poses.setIdentity();buffer.rotateToFace(direction);
            close(poses.last().normal().transform(new Vector3f(0,0,-1)).normalize(),direction.getStepX(),direction.getStepY(),direction.getStepZ(),"Native Flywheel face orientation must point towards "+direction);
        }
        var label=new SimLangBuilder("simulated").text("Tinted").style(ChatFormatting.BOLD).color(0x123456);
        check(label.component().getStyle().isBold(),"RGB tooltip colors must preserve existing formatting");
        check(label.component().getStyle().getColor().getValue()==0x123456,"RGB tooltip colors must reach the native component style");
        check(label.component().getString().equals("Tinted"),"Coloring must preserve text contents");
        var translated=new SimLangBuilder("simulated").translate("fixture",label).space().add(Component.literal("tail")).color(0x654321);
        var contents=(TranslatableContents)translated.component().getSiblings().getFirst().getContents();
        check(contents.getArgs()[0] instanceof Component,"Nested Simulated builders must resolve through Catnip's native translation arguments");
        check(((Component)contents.getArgs()[0]).getStyle().getColor().getValue()==0x123456,"Explicit child colors must survive outer tooltip styling");
        System.out.println(checks+" native buffer-transform and tooltip checks passed");
    }
}
