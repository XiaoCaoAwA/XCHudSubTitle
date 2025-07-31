package com.example.xcHudSubTitle.command;

import com.example.xcHudSubTitle.manager.SubtitleManager;
import com.example.xcHudSubTitle.XcHudSubTitle;
import com.example.xcHudSubTitle.config.ConfigManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SubtitleCommand implements CommandExecutor, TabCompleter {
    private final XcHudSubTitle plugin;
    private final SubtitleManager subtitleManager;

    // 命令处理器
    private final SubgroupCommandHandler subgroupHandler;
    private final ReloadCommandHandler reloadHandler;
    private final CloseCommandHandler closeHandler;

    public SubtitleCommand(XcHudSubTitle plugin, ConfigManager configManager, SubtitleManager subtitleManager) {
        this.plugin = plugin;
        this.subtitleManager = subtitleManager;

        this.subgroupHandler = new SubgroupCommandHandler(plugin, configManager, subtitleManager);
        this.reloadHandler = new ReloadCommandHandler(plugin, configManager, subtitleManager);
        this.closeHandler = new CloseCommandHandler(subtitleManager);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        return switch (subCommand) {
            case "subgroup" -> subgroupHandler.handle(sender, args);
            case "reload" -> reloadHandler.handle(sender, args);
            case "close" -> closeHandler.handle(sender, args);
            default -> {
                sendHelp(sender);
                yield true;
            }
        };
    }



    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§eXcHudSubTitle 字幕插件帮助:");
        sender.sendMessage("§7作者: §fXiaoCaoAwA");
        sender.sendMessage("§a/xchudsub subgroup <玩家ID> <字幕组文件> §f- §7为玩家设置字幕组");
        sender.sendMessage("§a/xchudsub close <玩家ID> §f- §7关闭玩家正在执行的字幕组");
        sender.sendMessage("§a/xchudsub reload §f- §7重载配置文件");
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // 第一个参数：子命令
            List<String> subCommands = Arrays.asList("subgroup", "reload", "close");
            for (String subCmd : subCommands) {
                if (subCmd.toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(subCmd);
                }
            }
        } else if (args.length >= 2) {
            // 委托给对应的命令处理器
            String subCommand = args[0].toLowerCase();
            switch (subCommand) {
                case "subgroup" -> completions.addAll(subgroupHandler.getTabCompletions(args));
                case "reload" -> completions.addAll(reloadHandler.getTabCompletions(args));
                case "close" -> completions.addAll(closeHandler.getTabCompletions(args));
            }
        }

        return completions;
    }
}