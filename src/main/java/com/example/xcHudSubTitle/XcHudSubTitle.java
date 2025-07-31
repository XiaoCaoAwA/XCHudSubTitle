package com.example.xcHudSubTitle;

import com.example.xcHudSubTitle.Placeholder.SubtitlePlaceholder;
import com.example.xcHudSubTitle.arcartx.ArcartXUIManager;
import com.example.xcHudSubTitle.command.SubtitleCommand;
import com.example.xcHudSubTitle.config.ConfigManager;
import com.example.xcHudSubTitle.manager.SubtitleManager;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class XcHudSubTitle extends JavaPlugin {
    private ConfigManager configManager;
    private SubtitleManager subtitleManager;
    private SubtitlePlaceholder placeholderExpansion;
    private ArcartXUIManager arcartXUIManager;

    @Override
    public void onEnable() {

        // 检查PlaceholderAPI
        if (!Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            getLogger().severe("PlaceholderAPI 未找到! 插件将被禁用。");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        // 保存默认资源文件
        saveDefaultResources();
        
        // 初始化管理器
        configManager = new ConfigManager(this);
        subtitleManager = new SubtitleManager(this, configManager);
        arcartXUIManager = new ArcartXUIManager(this);
        
        // 注册PlaceholderAPI扩展
        placeholderExpansion = new SubtitlePlaceholder(this, subtitleManager);
        if (!placeholderExpansion.register()) {
            getLogger().warning("PlaceholderAPI 扩展注册失败!");
        }
        
        // 注册命令
        SubtitleCommand commandExecutor = new SubtitleCommand(this, configManager, subtitleManager);
        Objects.requireNonNull(getCommand("xchudsub")).setExecutor(commandExecutor);
        Objects.requireNonNull(getCommand("xchudsub")).setTabCompleter(commandExecutor);
        printStartupMessage();
        // 注册 ArcartX UI 界面
        arcartXUIManager.registerAllUIs();

        getLogger().info("XcHudSubTitle 插件已启用!");
        getLogger().info("已加载 " + configManager.getConfigNames().length + " 个字幕配置文件");
    }

    @Override
    public void onDisable() {
        // 注销PlaceholderAPI扩展
        if (placeholderExpansion != null) {
            placeholderExpansion.unregister();
        }
        
        // 清理数据
        if (subtitleManager != null) {
            subtitleManager.clearAllData();
        }
        
        getLogger().info("XcHudSubTitle 插件已禁用!");
    }

    /**
     * 获取配置管理器
     */
    public ConfigManager getConfigManager() {
        return configManager;
    }

    /**
     * 获取字幕管理器
     */
    public SubtitleManager getSubtitleManager() {
        return subtitleManager;
    }
    
    /**
     * 获取 ArcartX UI 管理器
     */
    public ArcartXUIManager getArcartXUIManager() {
        return arcartXUIManager;
    }
    
    /**
     * 保存默认资源文件
     */
    private void saveDefaultResources() {
        try {
            // 保存 ArcartX UI 文件
            saveResource("ArcartX/xchudsubtitle_background.yml", false);
            saveResource("ArcartX/xchudsubtitle_caption.yml", false);
        } catch (Exception e) {
            getLogger().warning("保存默认资源文件时发生错误: " + e.getMessage());
        }
    }

    private static void printStartupMessage() {
        ConsoleCommandSender consoleSender = Bukkit.getConsoleSender();
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⡀⢀⣀");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢀⣿⣿⣿⡧");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣼⣿⠋⠉⠉⣿⡄");
        consoleSender.sendMessage("§7[§aXcHudSubTitlee§7] §b⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠙⣿⣤⣤⣴⣿⣃");
        consoleSender.sendMessage("§7[§aXcHudSubTitlee§7] §b⠀⠀⠀⠀⠀⠀⠀⠀⣀⣤⣀⣀⣤⣶⣿⠿⠿⠛⠛⠛⠛⠉⠛⠛⠛⠿⠿⣿⣶⣦⣤⣤⣤⣤⣀");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠀⠀⠀⠀⣾⣿⣿⡝⠛⠁⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠉⠛⣿⣿⣿");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠀⠀⠀⢀⣾⠿⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠈⢿⣧");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠀⠀⢠⣿⠋⠀⠀⠀⠀⢠⣶⣦⠀⠀⢠⣤⣴⣤⡄⠀⠀⢰⣶⣶⠀⠀⠀⠀⠀⠀⠀⠀⢿⣧");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠀⢀⣿⠃⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠈⢻⣿⠛⠃⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣿⡆");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠀⢾⡟⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣼⣿⠀⠀⠀⢀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢸⣿");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠘⣿⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢻⣿⡀⠀⠀⠘⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢸⣿");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠈⢛⡀⠀⠀⠀⠀⠀⠀⠀⣠⣶⣶⡄⢰⣿⣿⣿⡇⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢸⣿");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⢀⣠⣿⡿⠿⠿⠿⠿⠿⠿⠿⠿⠿⠿⠿⠿⣿⣦⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢀⣿⠏");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⢸⣟⣿⣿⣿⣿⣿⣿⣿⣿⣿⣿⣿⣿⣿⣿⣿⣿⣿⡀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢠⣿⠟");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⣿⣿⣿⣿⣿⣿⣿⣿⣿⢋⣴⣶⣶⡙⣿⣿⣿⣿⣿⣿⡇⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠸⣿");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⣿⠀⣿⣿⣿⠁⢹⣿⣿⢸⣿⣿⣿⡿⣿⣿⣿⣿⣿⣿⡇⡀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣿⡆");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠻⣿⣿⣿⣿⣿⣿⣿⣿⣷⣍⣛⣭⣾⣿⣿⣿⣿⣿⣿⣿⠿⠿⠿⠇⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣿⡇");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠸⣿⣿⣿⠿⠿⠿⠿⠿⠿⠿⠿⠿⠿⠿⠿⠿⢿⣿⣿⣷⣄⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣿⣿");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠸⣿⣿⣿⠿⠿⠿⠿⠿⠿⠿⠿⠿⠿⠿⠿⠿⢿⣿⣿⣷⣄⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣿⣿");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠉⠛⠛⣿⡿⠿⠿⠿⠿⠿⠿⠿⠿⠟⠛⠛⠁⠀⠉⠻⠃⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢸⣿");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b⠀⠀⠀⠀⠀⠀⣿⡁⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢸⣿");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b                                        ");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b欢迎使用XcHudSubTitle插件");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b作者:XiaoCaoAwA感谢您的支持！");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b加入官方插件交流群：966720491 快速反馈问题和需求");
        consoleSender.sendMessage("§7[§aXcHudSubTitle§7] §b官方插件交流群有许多有趣的小插件等您来获取哟！~");
    }
}
