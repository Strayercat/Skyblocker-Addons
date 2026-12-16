package com.skyblockeraddons.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.skyblockeraddons.client.protection.ProtectedStar;
import de.hysky.skyblocker.utils.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class ProtectedStarHudMixin {
    @Inject(method = "extractItemHotbar", at = @At("HEAD"))
    private void skyblockeraddons$suppressStar(CallbackInfo ci) {
        ProtectedStar.suppress(true);
    }

    @Inject(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V", ordinal = 0, shift = At.Shift.AFTER))
    private void skyblockeraddons$drawStarOverItem(CallbackInfo ci, @Local(name = "graphics") GuiGraphicsExtractor graphics, @Local(name = "i") int index, @Local(name = "x") int x, @Local(name = "y") int y, @Local(name = "player") Player player) {
        if (!Utils.isOnSkyblock()) return;
        ProtectedStar.drawOver(graphics, player.getInventory().getNonEquipmentItems().get(index), x, y);
    }

    @Inject(method = "extractItemHotbar", at = @At("RETURN"))
    private void skyblockeraddons$releaseStar(CallbackInfo ci) {
        ProtectedStar.suppress(false);
    }
}
