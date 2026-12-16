package com.skyblockeraddons.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.skyblockeraddons.client.SkyblockerAddonsClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AddonsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("skyblocker-addons.json");
    private static AddonsConfig instance = new AddonsConfig();

    public boolean darkAuctionMaxBidTooltip = true;
    public boolean darkAuctionMaxBidOnlyInDarkAuction = true;
    public boolean darkAuctionHighlightBids = true;
    public int darkAuctionMinProfit = 0;

    public static AddonsConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH)) {
                AddonsConfig loaded = GSON.fromJson(reader, AddonsConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                SkyblockerAddonsClient.LOGGER.error("Failed to load config", e);
            }
        }
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            SkyblockerAddonsClient.LOGGER.error("Failed to save config", e);
        }
    }
}
