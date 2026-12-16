package com.skyblockeraddons.client.mixin;

import com.skyblockeraddons.client.protection.ProtectedStar;
import de.hysky.skyblocker.skyblock.item.ItemProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemProtection.class, remap = false)
public abstract class ItemProtectionMixin {
    @Inject(method = "drawSlotIcon", at = @At("HEAD"), cancellable = true)
    private static void skyblockeraddons$deferStar(CallbackInfo ci) {
        if (ProtectedStar.isSuppressed()) ci.cancel();
    }
}
