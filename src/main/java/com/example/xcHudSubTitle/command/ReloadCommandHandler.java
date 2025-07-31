package com.example.xcHudSubTitle.command;

import com.example.xcHudSubTitle.XcHudSubTitle;
import com.example.xcHudSubTitle.config.ConfigManager;
import com.example.xcHudSubTitle.manager.SubtitleManager;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public class ReloadCommandHandler {
    private final XcHudSubTitle plugin;
    private final ConfigManager configManager;
    private final SubtitleManager subtitleManager;

    public ReloadCommandHandler(XcHudSubTitle plugin, ConfigManager configManager, SubtitleManager subtitleManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.subtitleManager = subtitleManager;
    }

    public boolean handle(CommandSender sender, String[] args) {
        if (!sender.hasPermission("xchudsub.reload")) {
            sender.sendMessage(ChatColor.RED + "你没有权限重载配置!");
            return true;
        }

        try {
            // 重载配置文件
            configManager.reloadConfigs();

            subtitleManager.clearAllData();

            sender.sendMessage("§a配置文件已重载! ");
        } catch (Exception e) {
            plugin.getLogger().warning("重载配置时发生错误: " + e.getMessage());
        }

        return true;
    }

    public List<String> getTabCompletions(String[] args) {
        return new ArrayList<>();
    }
}