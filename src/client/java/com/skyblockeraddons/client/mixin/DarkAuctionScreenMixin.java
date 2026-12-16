package com.skyblockeraddons.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.skyblockeraddons.client.darkauction.DarkAuctionFlip;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class DarkAuctionScreenMixin {
    @Shadow
    @Final
    protected AbstractContainerMenu menu;

    @Inject(method = "extractSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void skyblockeraddons$highlightBid(CallbackInfo ci, @Local(name = "graphics", argsOnly = true) GuiGraphicsExtractor graphics, @Local(name = "slot", argsOnly = true) Slot slot) {
        int color = DarkAuctionFlip.highlightColor(menu, slot);
        if (color != 0) graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, color);
    }
}
