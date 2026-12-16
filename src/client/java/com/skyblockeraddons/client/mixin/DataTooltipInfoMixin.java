package com.skyblockeraddons.client.mixin;

import com.skyblockeraddons.client.config.AddonsConfig;
import de.hysky.skyblocker.skyblock.item.tooltip.info.DataTooltipInfo;
import de.hysky.skyblocker.skyblock.item.tooltip.info.TooltipInfoType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DataTooltipInfo.class, remap = false)
public abstract class DataTooltipInfoMixin {
    @Inject(method = "isDataEnabled", at = @At("RETURN"), cancellable = true)
    private void skyblockeraddons$keepLowestBins(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || (Object) this != TooltipInfoType.LOWEST_BINS) return;
        AddonsConfig config = AddonsConfig.get();
        if (config.darkAuctionMaxBidTooltip || config.darkAuctionHighlightBids) cir.setReturnValue(true);
    }
}
