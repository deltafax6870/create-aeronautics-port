package dev.simulated_team.simulated.mixin.ponder;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.Rotate;
import net.createmod.ponder.impl.client.element.WorldSectionElementImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldSectionElementImpl.class)
public class WorldSectionElementImplMixin {

    @WrapOperation(method="transformMS", at=@At(value="INVOKE", target="Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;", ordinal=1))
    private org.joml.Quaternionf fixRotateY(com.mojang.math.Axis axis, float degrees,
            Operation<org.joml.Quaternionf> original, @Local(ordinal=1) double rotation) {
        return com.mojang.math.Axis.ZP.rotationDegrees((float) rotation);
    }

    @WrapOperation(method="transformMS", at=@At(value="INVOKE", target="Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;", ordinal=2))
    private org.joml.Quaternionf fixRotateZ(com.mojang.math.Axis axis, float degrees,
            Operation<org.joml.Quaternionf> original, @Local(ordinal=2) double rotation) {
        return com.mojang.math.Axis.YP.rotationDegrees((float) rotation);
    }

    @WrapOperation(method="transformMS", at=@At(value="INVOKE", target="Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;", ordinal=4))
    private org.joml.Quaternionf fixUnRotateY(com.mojang.math.Axis axis, float degrees,
            Operation<org.joml.Quaternionf> original, @Local(ordinal=1) double rotation) {
        return com.mojang.math.Axis.ZP.rotationDegrees((float) -rotation);
    }

    @WrapOperation(method="transformMS", at=@At(value="INVOKE", target="Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;", ordinal=5))
    private org.joml.Quaternionf fixUnRotateZ(com.mojang.math.Axis axis, float degrees,
            Operation<org.joml.Quaternionf> original, @Local(ordinal=2) double rotation) {
        return com.mojang.math.Axis.YP.rotationDegrees((float) -rotation);
    }

}
