package dev.simulated_team.simulated.mixin.new_ponder;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.simulated_team.simulated.data.SimLang;
import dev.simulated_team.simulated.ponder.new_ponder_tooltip.NewPonderTooltipManager;
import dev.simulated_team.simulated.service.SimConfigService;
import net.createmod.catnip.api.lang.LangBuilder;
import net.createmod.ponder.impl.client.tooltip.PonderTooltipHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PonderTooltipHandler.class)
public class PonderTooltipHandlerMixin {
	@WrapOperation(method="determineTooltip",at=@At(value="INVOKE",target="Lnet/createmod/ponder/impl/client/tooltip/PonderTooltipHandler;makeProgressBar(F)Lnet/minecraft/network/chat/Component;"))
    private static net.minecraft.network.chat.Component simulated$appendUnwatched(float progress,
            Operation<net.minecraft.network.chat.Component> original,
            @com.llamalad7.mixinextras.sugar.Local(argsOnly=true) ItemStack stack) {
        var result=original.call(progress);
        if(SimConfigService.INSTANCE.client().itemConfig.showNewPonderTag.get()
                && !NewPonderTooltipManager.hasWatchedAllScenes(stack.getItem()))
            return result.copy().append(" ").append(SimLang.translate("tooltip.new_ponder").style(ChatFormatting.GOLD).component());
        return result;
    }
}
