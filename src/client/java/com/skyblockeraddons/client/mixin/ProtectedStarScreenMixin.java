package com.skyblockeraddons.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.skyblockeraddons.client.protection.ProtectedStar;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class ProtectedStarScreenMixin {
    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void skyblockeraddons$suppressStar(CallbackInfo ci) {
        ProtectedStar.suppress(true);
    }

    @Inject(method = "extractSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V", shift = At.Shift.AFTER))
    private void skyblockeraddons$drawStarOverItem(CallbackInfo ci, @Local(name = "graphics") GuiGraphicsExtractor graphics, @Local(name = "slot") Slot slot) {
        ProtectedStar.suppress(false);
        ProtectedStar.drawOver(graphics, slot.getItem(), slot.x, slot.y);
    }

    @Inject(method = "extractSlot", at = @At("RETURN"))
    private void skyblockeraddons$releaseStar(CallbackInfo ci) {
        ProtectedStar.suppress(false);
    }
}
