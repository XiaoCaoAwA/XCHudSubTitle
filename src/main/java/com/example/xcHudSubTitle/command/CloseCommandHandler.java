package com.example.xcHudSubTitle.command;

import com.example.xcHudSubTitle.manager.SubtitleManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class CloseCommandHandler {
    private final SubtitleManager subtitleManager;

    public CloseCommandHandler(SubtitleManager subtitleManager) {
        this.subtitleManager = subtitleManager;
    }

    public boolean handle(CommandSender sender, String[] args) {
        if (args.length != 2) {
            sender.sendMessage("用法: /xchudsub close <玩家ID>");
            return true;
        }

        if (!sender.hasPermission("xchudsub.close")) {
            sender.sendMessage("§c你没有权限使用此命令!");
            return true;
        }

        String playerName = args[1];

        Player targetPlayer = Bukkit.getPlayer(playerName);
        if (targetPlayer == null) {
            sender.sendMessage("§c玩家 '" + playerName + "' 不在线或不存在!");
            return true;
        }

        if (!subtitleManager.isPlayerSubtitleActive(targetPlayer.getUniqueId())) {
            sender.sendMessage("§c玩家 " + targetPlayer.getName() + " 当前没有正在执行的字幕组!");
            return true;
        }
        subtitleManager.removePlayerSubtitle(targetPlayer.getUniqueId());
        
        sender.sendMessage("§a已成功关闭玩家 " + targetPlayer.getName() + " 的字幕组");
        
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
        }
        
        return completions;
    }
}