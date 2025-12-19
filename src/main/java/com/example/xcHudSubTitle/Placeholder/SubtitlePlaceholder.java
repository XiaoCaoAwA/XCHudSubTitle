package com.example.xcHudSubTitle.Placeholder;

import com.example.xcHudSubTitle.XcHudSubTitle;
import com.example.xcHudSubTitle.manager.SubtitleManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SubtitlePlaceholder extends PlaceholderExpansion {
    private final XcHudSubTitle plugin;
    private final SubtitleManager subtitleManager;

    public SubtitlePlaceholder(XcHudSubTitle plugin, SubtitleManager subtitleManager) {
        this.plugin = plugin;
        this.subtitleManager = subtitleManager;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "xchudsub";
    }

    @Override
    public @NotNull String getAuthor() {
        return plugin.getDescription().getAuthors().toString();
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) {
            return "";
        }

        if (params.equals("title")) {
            return subtitleManager.getPlayerCurrentSubtitleText(player.getUniqueId());
        }

        if (params.equals("time")) {
            return subtitleManager.getPlayerCurrentSubtitleTime(player.getUniqueId());
        }

        if (params.equals("length")) {
            return subtitleManager.getPlayerCurrentSubtitleLength(player.getUniqueId());
        }

        return null;
    }
}