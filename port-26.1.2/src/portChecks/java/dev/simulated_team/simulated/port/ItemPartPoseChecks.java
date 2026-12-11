package dev.simulated_team.simulated.port;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.*;
public final class ItemPartPoseChecks {
    private static int assertions;
    private static void check(boolean value,String message){assertions++;if(!value)throw new AssertionError(message);}
    private static void near(Vector3f actual,Vector3f expected,String message){check(actual.distance(expected)<1e-5f,message);}
    public static void verify(){
        var root=new PoseStack();root.translate(10,20,30);root.mulPose(new Quaternionf().rotateY(.7f));root.scale(1.5f,1.5f,1.5f);
        var originalRoot=new Matrix4f(root.last().pose());
        var local=new Matrix4f().translation(.2f,.3f,.4f).rotateZ(.25f);
        var ordinary=new SimItemParts.Transform(new Matrix4f(local),null,null).apply(root);
        var expected=new Matrix4f(root.last().pose()).mul(local);
        near(ordinary.last().pose().transformPosition(new Vector3f(1,2,3)),expected.transformPosition(new Vector3f(1,2,3)),"Ordinary parts retain native hand and authored transforms");
        var basis=new Matrix4f(local);var rotation=new Quaternionf().rotateXYZ(.2f,.3f,.4f);
        var after=new Matrix4f(basis).scale(.8f);
        var aligned=new SimItemParts.Transform(after,basis,rotation).apply(root);
        var anchor=new Matrix4f(root.last().pose()).mul(basis).transformPosition(new Vector3f());
        near(aligned.last().pose().transformPosition(new Vector3f()),anchor,"World-aligned cube retains the animated hand anchor");
        for(var axis:new Vector3f[]{new Vector3f(1,0,0),new Vector3f(0,1,0),new Vector3f(0,0,1)}){
            var direction=aligned.last().pose().transformDirection(new Vector3f(axis));
            near(direction,new Matrix4f().rotation(rotation).scale(.8f).transformDirection(new Vector3f(axis)),"World alignment removes hand rotation while retaining captured cube scale");
        }
        check(root.last().pose().equals(originalRoot),"Part transforms do not mutate the caller pose");
        var emptyRoot=new PoseStack();emptyRoot.scale(0,0,0);
        var hidden=new SimItemParts.Transform(after,basis,rotation).apply(emptyRoot);
        check(hidden.last().pose().isFinite(),"Hidden hands do not invert singular matrices into non-finite positions");
        System.out.println(assertions+" native animated item part-pose assertions passed");
    }
}
