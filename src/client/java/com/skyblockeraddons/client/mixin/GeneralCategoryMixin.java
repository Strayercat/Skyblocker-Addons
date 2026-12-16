package com.skyblockeraddons.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.skyblockeraddons.client.config.AddonsConfig;
import de.hysky.skyblocker.config.ConfigUtils;
import de.hysky.skyblocker.config.categories.GeneralCategory;
import net.azureaaron.dandelion.api.ConfigCategory;
import net.azureaaron.dandelion.api.Option;
import net.azureaaron.dandelion.api.OptionGroup;
import net.azureaaron.dandelion.api.controllers.IntegerController;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GeneralCategory.class, remap = false)
public abstract class GeneralCategoryMixin {
    @WrapOperation(method = "create", at = @At(value = "INVOKE", target = "Lnet/azureaaron/dandelion/api/ConfigCategory$Builder;group(Lnet/azureaaron/dandelion/api/OptionGroup;)Lnet/azureaaron/dandelion/api/ConfigCategory$Builder;"))
    private static ConfigCategory.Builder skyblockeraddons$addDarkAuctionGroup(ConfigCategory.Builder builder, OptionGroup group, Operation<ConfigCategory.Builder> original) {
        ConfigCategory.Builder result = original.call(builder, group);
        if (group.name().getContents() instanceof TranslatableContents contents && contents.getKey().equals("skyblocker.config.general.itemTooltip")) {
            result = original.call(result, skyblockeraddons$darkAuctionGroup());
        }
        return result;
    }

    @Unique
    private static OptionGroup skyblockeraddons$darkAuctionGroup() {
        AddonsConfig defaults = new AddonsConfig();
        return OptionGroup.createBuilder()
                .name(Component.literal("Dark Auction Flips (Skyblocker Addons)"))
                .collapsed(true)
                .option(Option.<Boolean>createBuilder()
                        .name(Component.literal("Show DA Max Bid"))
                        .description(Component.literal("Adds the highest Dark Auction bid that still profits after reselling at lowest BIN, accounting for the BIN listing fee (1% / 2% / 2.5%) and the 1% claim tax over 1M (4% with Derpy)."))
                        .binding(defaults.darkAuctionMaxBidTooltip,
                                () -> AddonsConfig.get().darkAuctionMaxBidTooltip,
                                newValue -> {
                                    AddonsConfig.get().darkAuctionMaxBidTooltip = newValue;
                                    AddonsConfig.save();
                                })
                        .controller(ConfigUtils.createBooleanController())
                        .build())
                .option(Option.<Integer>createBuilder()
                        .name(Component.literal("Minimum Profit"))
                        .description(Component.literal("Coins of profit you want at minimum. The max bid is lowered by this amount, so bids that would make less than this are treated as too high."))
                        .binding(defaults.darkAuctionMinProfit,
                                () -> AddonsConfig.get().darkAuctionMinProfit,
                                newValue -> {
                                    AddonsConfig.get().darkAuctionMinProfit = newValue;
                                    AddonsConfig.save();
                                })
                        .controller(IntegerController.createBuilder().min(0).build())
                        .build())
                .option(Option.<Boolean>createBuilder()
                        .name(Component.literal("Only in Dark Auction"))
                        .description(Component.literal("Only show the DA Max Bid line while you are in the Dark Auction."))
                        .binding(defaults.darkAuctionMaxBidOnlyInDarkAuction,
                                () -> AddonsConfig.get().darkAuctionMaxBidOnlyInDarkAuction,
                                newValue -> {
                                    AddonsConfig.get().darkAuctionMaxBidOnlyInDarkAuction = newValue;
                                    AddonsConfig.save();
                                })
                        .controller(ConfigUtils.createBooleanController())
                        .build())
                .option(Option.<Boolean>createBuilder()
                        .name(Component.literal("Highlight Bid Slots"))
                        .description(Component.literal("In the Dark Auction menu, highlights bid slots green when the bid is at or under the max bid and red when it is over. The highest bid that still meets your minimum profit is highlighted brighter."))
                        .binding(defaults.darkAuctionHighlightBids,
                                () -> AddonsConfig.get().darkAuctionHighlightBids,
                                newValue -> {
                                    AddonsConfig.get().darkAuctionHighlightBids = newValue;
                                    AddonsConfig.save();
                                })
                        .controller(ConfigUtils.createBooleanController())
                        .build())
                .build();
    }
}
