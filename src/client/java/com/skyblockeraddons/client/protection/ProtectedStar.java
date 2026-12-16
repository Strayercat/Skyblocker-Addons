package com.skyblockeraddons.client.protection;

import de.hysky.skyblocker.skyblock.item.ItemProtection;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class ProtectedStar {
    private static boolean suppressed;

    private ProtectedStar() {}

    public static boolean isSuppressed() {
        return suppressed;
    }

    public static void suppress(boolean value) {
        suppressed = value;
    }

    public static void drawOver(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        if (!ItemProtection.isItemProtected(stack)) return;
        boolean prev = suppressed;
        suppressed = false;
        ItemProtection.drawSlotIcon(graphics, x, y);
        suppressed = prev;
    }
}
