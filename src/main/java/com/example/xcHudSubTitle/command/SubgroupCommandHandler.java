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

        // 检查配置文件是否存在
        if (!configManager.hasConfig(configName)) {
            sender.sendMessage(ChatColor.RED + "字幕组文件 '" + configName + "' 不存在!");
            sender.sendMessage(ChatColor.YELLOW + "可用的字幕组: " + String.join(", ", configManager.getConfigNames()));
            return true;
        }

        // 查找玩家
        Player targetPlayer = Bukkit.getPlayer(playerName);
        if (targetPlayer == null) {
            sender.sendMessage(ChatColor.RED + "玩家 '" + playerName + "' 不在线或不存在!");
            return true;
        }

        // 检查玩家是否正在执行其他字幕组
        if (subtitleManager.isPlayerSubtitleActive(targetPlayer.getUniqueId())) {
            String currentConfig = subtitleManager.getPlayerCurrentConfig(targetPlayer.getUniqueId());
            sender.sendMessage(ChatColor.RED + "玩家 " + targetPlayer.getName() + " 正在执行字幕组: " + currentConfig);
            sender.sendMessage(ChatColor.YELLOW + "请等待当前字幕组执行完成后再设置新的字幕组。");
            return true;
        }
        
        // 设置字幕组
        if (subtitleManager.setPlayerSubtitleGroup(targetPlayer, configName)) {
            // 为玩家打开 ArcartX 字幕背景界面
            plugin.getArcartXUIManager().openBackgroundUI(targetPlayer);
        } else {
            sender.sendMessage(ChatColor.RED + "设置字幕组失败! 配置文件可能有问题。");
        }

        return true;
    }

    public List<String> getTabCompletions(String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 2) {
            // 第二个参数：在线玩家名
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                    completions.add(player.getName());
                }
            }
        } else if (args.length == 3) {
            // 第三个参数：配置文件名
            for (String configName : configManager.getConfigNames()) {
                if (configName.toLowerCase().startsWith(args[2].toLowerCase())) {
                    completions.add(configName);
                }
            }
        }
        
        return completions;
    }
}