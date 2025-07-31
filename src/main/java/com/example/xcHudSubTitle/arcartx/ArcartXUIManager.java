package com.example.xcHudSubTitle.arcartx;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import priv.seventeen.artist.arcartx.core.ui.ArcartXUIRegistry;
import java.io.File;

/**
 * ArcartX UI 界面管理器
 * 负责注册和管理字幕相关的 UI 界面
 */
public class ArcartXUIManager {
    private final JavaPlugin plugin;
    
    public ArcartXUIManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }
    
    /**
     * 注册所有 ArcartX UI 界面
     */
    public void registerAllUIs() {
        try {
            // 检查 ArcartX 插件是否启用
            if (!Bukkit.getPluginManager().isPluginEnabled("ArcartX")) {
                plugin.getLogger().warning("ArcartX 插件未找到，跳过 UI 界面注册");
                return;
            }
            
            // 注册字幕背景界面
            registerBackgroundUI();
            
            // 注册字幕内容界面
            registerCaptionUI();
            
        } catch (Exception e) {
            plugin.getLogger().severe("注册 ArcartX UI 界面时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 注册字幕背景界面
     */
    private void registerBackgroundUI() {
        File backgroundFile = new File(plugin.getDataFolder(), "ArcartX/xchudsubtitle_background.yml");
        if (backgroundFile.exists()) {
            ArcartXUIRegistry.INSTANCE.register("xchudsubtitle_background", backgroundFile);
            plugin.getLogger().info("已注册 ArcartX UI: xchudsubtitle_background");
        } else {
            plugin.getLogger().warning("ArcartX UI 文件未找到: " + backgroundFile.getPath());
        }
    }
    
    /**
     * 注册字幕内容界面
     */
    private void registerCaptionUI() {
        File captionFile = new File(plugin.getDataFolder(), "ArcartX/xchudsubtitle_caption.yml");
        if (captionFile.exists()) {
            ArcartXUIRegistry.INSTANCE.register("xchudsubtitle_caption", captionFile);
            plugin.getLogger().info("已注册 ArcartX UI: xchudsubtitle_caption");
        } else {
            plugin.getLogger().warning("ArcartX UI 文件未找到: " + captionFile.getPath());
        }
    }
    
    /**
     * 检查 ArcartX 是否可用
     * @return 如果 ArcartX 插件已启用则返回 true
     */
    public boolean isArcartXAvailable() {
        return Bukkit.getPluginManager().isPluginEnabled("ArcartX");
    }
    
    /**
     * 为玩家打开字幕背景界面
     * @param player 目标玩家
     */
    public void openBackgroundUI(Player player) {
        try {
            if (!isArcartXAvailable()) {
                plugin.getLogger().warning("ArcartX 插件未启用，无法打开界面");
                return;
            }

            ArcartXUIRegistry.INSTANCE.open(player, "xchudsubtitle_background");
        } catch (Exception e) {
            plugin.getLogger().severe("打开字幕背景界面时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 为玩家打开字幕内容界面
     * @param player 目标玩家
     */
    public void openCaptionUI(Player player) {
        try {
            if (!isArcartXAvailable()) {
                plugin.getLogger().warning("ArcartX 插件未启用，无法打开界面");
                return;
            }

            ArcartXUIRegistry.INSTANCE.open(player, "xchudsubtitle_caption");
        } catch (Exception e) {
            plugin.getLogger().severe("打开字幕内容界面时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 为玩家关闭字幕背景界面
     * @param player 目标玩家
     */
    public void closeBackgroundUI(Player player) {
        try {
            if (!isArcartXAvailable()) {
                plugin.getLogger().warning("ArcartX 插件未启用，无法关闭界面");
                return;
            }

            ArcartXUIRegistry.INSTANCE.close(player, "xchudsubtitle_background");
        } catch (Exception e) {
            plugin.getLogger().severe("关闭字幕背景界面时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 为玩家关闭字幕内容界面
     * @param player 目标玩家
     */
    public void closeCaptionUI(Player player) {
        try {
            if (!isArcartXAvailable()) {
                plugin.getLogger().warning("ArcartX 插件未启用，无法关闭界面");
                return;
            }

            ArcartXUIRegistry.INSTANCE.close(player, "xchudsubtitle_caption");
        } catch (Exception e) {
            plugin.getLogger().severe("关闭字幕内容界面时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}