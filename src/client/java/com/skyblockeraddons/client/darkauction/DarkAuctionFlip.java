package com.skyblockeraddons.client.darkauction;

import com.skyblockeraddons.client.config.AddonsConfig;
import de.hysky.skyblocker.injected.SkyblockerStack;
import de.hysky.skyblocker.skyblock.item.tooltip.ItemTooltip;
import de.hysky.skyblocker.skyblock.item.tooltip.info.TooltipInfoType;
import de.hysky.skyblocker.utils.Location;
import de.hysky.skyblocker.utils.Utils;
import de.hysky.skyblocker.utils.mayor.MayorUtils;
import de.hysky.skyblocker.utils.render.text.GridComponent;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DarkAuctionFlip {
    private static final Pattern COINS = Pattern.compile("(?i)([\\d,]+(?:\\.\\d+)?)\\s*([kmb])?\\s*coins");
    private static final int AFFORDABLE = 0x6000FF00;
    private static final int LAST_AFFORDABLE = 0xA000FF00;
    private static final int TOO_HIGH = 0x60FF0000;

    private static AbstractContainerMenu cachedMenu;
    private static int cachedStateId = Integer.MIN_VALUE;
    private static int cachedMinProfit = -1;
    private static final Int2IntMap highlights = new Int2IntOpenHashMap();

    private DarkAuctionFlip() {}

    public static void init() {
        ItemTooltipCallback.EVENT.register((stack, _, _, lines) -> {
            AddonsConfig config = AddonsConfig.get();
            if (!config.darkAuctionMaxBidTooltip || !Utils.isOnSkyblock()) return;
            if (config.darkAuctionMaxBidOnlyInDarkAuction && !isInDarkAuction()) return;
            OptionalDouble price = lowestBin(stack);
            if (price.isEmpty()) return;
            int minProfit = config.darkAuctionMinProfit;
            String label = minProfit > 0 ? "DA Max Bid (" + formatShort(minProfit) + " profit):" : "DA Max Bid:";
            lines.add(GridComponent.of(
                    Component.literal(label).withStyle(ChatFormatting.DARK_PURPLE),
                    ItemTooltip.getCoinsMessage(maxBid(price.getAsDouble()), stack.getCount())));
        });
    }

    public static boolean isInDarkAuction() {
        return Utils.getLocation() == Location.DARK_AUCTION;
    }

    public static double maxBid(double sellPrice) {
        double listingRate = sellPrice < 10_000_000 ? 0.01 : sellPrice < 100_000_000 ? 0.02 : 0.025;
        double listingFee = sellPrice * listingRate;
        double claimTax = 0;
        if (sellPrice > 1_000_000) {
            double rate = MayorUtils.getActivePerks().contains("QUAD TAXES!!!") ? 0.04 : 0.01;
            claimTax = Math.min(sellPrice * rate, sellPrice - 1_000_000);
        }
        long minProfit = Math.max(1, AddonsConfig.get().darkAuctionMinProfit);
        return Math.max(0, Math.floor(sellPrice - listingFee - claimTax) - minProfit);
    }

    public static OptionalDouble lowestBin(ItemStack stack) {
        if (stack.isEmpty()) return OptionalDouble.empty();
        String id = ((SkyblockerStack) (Object) stack).getSkyblockApiId();
        if (id == null || id.isEmpty()) return OptionalDouble.empty();
        Object2DoubleMap<String> data = TooltipInfoType.LOWEST_BINS.getData();
        if (data == null || !data.containsKey(id)) return OptionalDouble.empty();
        return OptionalDouble.of(data.getDouble(id));
    }

    public static int highlightColor(AbstractContainerMenu menu, Slot slot) {
        if (!AddonsConfig.get().darkAuctionHighlightBids || !isInDarkAuction()) return 0;
        int minProfit = AddonsConfig.get().darkAuctionMinProfit;
        if (menu != cachedMenu || menu.getStateId() != cachedStateId || minProfit != cachedMinProfit) {
            cachedMenu = menu;
            cachedStateId = menu.getStateId();
            cachedMinProfit = minProfit;
            recompute(menu);
        }
        return highlights.getOrDefault(slot.index, 0);
    }

    private static void recompute(AbstractContainerMenu menu) {
        highlights.clear();
        Slot target = null;
        double maxBid = 0;
        for (Slot slot : menu.slots) {
            if (slot.container instanceof Inventory) continue;
            OptionalDouble price = lowestBin(slot.getItem());
            if (price.isPresent()) {
                target = slot;
                maxBid = maxBid(price.getAsDouble()) * slot.getItem().getCount();
                break;
            }
        }
        if (target == null) return;
        int lastAffordable = -1;
        long lastAffordableBid = -1;
        for (Slot slot : menu.slots) {
            if (slot == target || slot.container instanceof Inventory) continue;
            OptionalLong bid = bidAmount(slot.getItem());
            if (bid.isEmpty()) continue;
            long amount = bid.getAsLong();
            if (amount <= maxBid) {
                highlights.put(slot.index, AFFORDABLE);
                if (amount > lastAffordableBid) {
                    lastAffordableBid = amount;
                    lastAffordable = slot.index;
                }
            } else {
                highlights.put(slot.index, TOO_HIGH);
            }
        }
        if (lastAffordable != -1) highlights.put(lastAffordable, LAST_AFFORDABLE);
    }

    private static String formatShort(long coins) {
        if (coins >= 1_000_000_000) return trim(coins / 1_000_000_000d) + "B";
        if (coins >= 1_000_000) return trim(coins / 1_000_000d) + "M";
        if (coins >= 1_000) return trim(coins / 1_000d) + "k";
        return Long.toString(coins);
    }

    private static String trim(double value) {
        return value == Math.floor(value) ? Long.toString((long) value) : String.format(Locale.ENGLISH, "%.1f", value);
    }

    private static OptionalLong bidAmount(ItemStack stack) {
        if (stack.isEmpty()) return OptionalLong.empty();
        String name = stack.getHoverName().getString();
        boolean nameMentionsBid = name.toLowerCase(Locale.ROOT).contains("bid");
        List<String> lines = new ArrayList<>();
        lines.add(name);
        lines.addAll(((SkyblockerStack) (Object) stack).skyblocker$getLoreStrings());
        for (String line : lines) {
            if (!nameMentionsBid && !line.toLowerCase(Locale.ROOT).contains("bid")) continue;
            Matcher matcher = COINS.matcher(line);
            if (matcher.find()) return OptionalLong.of(parse(matcher));
        }
        return OptionalLong.empty();
    }

    private static long parse(Matcher matcher) {
        double value = Double.parseDouble(matcher.group(1).replace(",", ""));
        String suffix = matcher.group(2);
        if (suffix != null) {
            value *= switch (Character.toLowerCase(suffix.charAt(0))) {
                case 'k' -> 1_000d;
                case 'm' -> 1_000_000d;
                default -> 1_000_000_000d;
            };
        }
        return (long) value;
    }
}
