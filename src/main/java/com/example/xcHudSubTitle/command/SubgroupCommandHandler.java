package com.example.xcHudSubTitle.command;

import com.example.xcHudSubTitle.XcHudSubTitle;
import com.example.xcHudSubTitle.config.ConfigManager;
import com.example.xcHudSubTitle.manager.SubtitleManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class SubgroupCommandHandler {
    private final XcHudSubTitle plugin;
    private final ConfigManager configManager;
    private final SubtitleManager subtitleManager;

    public SubgroupCommandHandler(XcHudSubTitle plugin, ConfigManager configManager, SubtitleManager subtitleManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.subtitleManager = subtitleManager;
    }

    public boolean handle(CommandSender sender, String[] args) {
        if (args.length != 3) {
            sender.sendMessage(ChatColor.RED + "用法: /xchudsub subgroup <玩家ID> <字幕组文件>");
            return true;
        }

        if (!sender.hasPermission("xchudsub.use")) {
            sender.sendMessage(ChatColor.RED + "你没有权限使用此命令!");
            return true;
        }

        String playerName = args[1];
        String configName = args[2];

        if (!configManager.hasConfig(configName)) {
            sender.sendMessage(ChatColor.RED + "字幕组文件 '" + configName + "' 不存在!");
            sender.sendMessage(ChatColor.YELLOW + "可用的字幕组: " + String.join(", ", configManager.getConfigNames()));
            return true;
        }

        Player targetPlayer = Bukkit.getPlayer(playerName);
        if (targetPlayer == null) {
            sender.sendMessage(ChatColor.RED + "玩家 '" + playerName + "' 不在线或不存在!");
            return true;
        }

        if (subtitleManager.isPlayerSubtitleActive(targetPlayer.getUniqueId())) {
            String currentConfig = subtitleManager.getPlayerCurrentConfig(targetPlayer.getUniqueId());
            sender.sendMessage(ChatColor.RED + "玩家 " + targetPlayer.getName() + " 正在执行字幕组: " + currentConfig);
            sender.sendMessage(ChatColor.YELLOW + "请等待当前字幕组执行完成后再设置新的字幕组。");
            return true;
        }

        if (subtitleManager.setPlayerSubtitleGroup(targetPlayer, configName)) {
            plugin.getArcartXUIManager().openBackgroundUI(targetPlayer);
        } else {
            sender.sendMessage(ChatColor.RED + "设置字幕组失败! 配置文件可能有问题。");
        }

        return true;
    }

    public List<String> getTabCompletions(String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 2) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                    completions.add(player.getName());
                }
            }
        } else if (args.length == 3) {
            for (String configName : configManager.getConfigNames()) {
                if (configName.toLowerCase().startsWith(args[2].toLowerCase())) {
                    completions.add(configName);
                }
            }
        }
        
        return completions;
    }
}