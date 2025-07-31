package com.example.xcHudSubTitle.manager;

import com.example.xcHudSubTitle.XcHudSubTitle;
import com.example.xcHudSubTitle.config.ConfigManager;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

public class SubtitleManager {
    private final XcHudSubTitle plugin;
    private final ConfigManager configManager;
    
    // 存储玩家当前的字幕配置 <玩家UUID, 当前字幕ID>
    private final Map<UUID, Integer> playerCurrentSubtitleId;
    
    // 存储玩家当前使用的配置名 <玩家UUID, 配置名>
    private final Map<UUID, String> playerCurrentConfig;
    
    // 存储玩家的字幕切换任务 <玩家UUID, 任务>
    private final Map<UUID, BukkitTask> playerTasks;
    
    public SubtitleManager(XcHudSubTitle plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.playerCurrentSubtitleId = new HashMap<>();
        this.playerCurrentConfig = new HashMap<>();
        this.playerTasks = new HashMap<>();
    }

    /**
     * 设置玩家的字幕组
     */
    public boolean setPlayerSubtitleGroup(Player player, String configName) {
        if (!configManager.hasConfig(configName)) {
            return false;
        }
        
        UUID playerId = player.getUniqueId();
        
        // 检查玩家是否正在执行其他字幕组
        if (isPlayerSubtitleActive(playerId)) {
            return false; // 有字幕组正在执行，无法设置新的字幕组
        }
        
        // 取消之前的任务
        cancelPlayerTask(playerId);
        
        // 设置为第一个字幕ID（通常是1）
        FileConfiguration config = configManager.getSubtitleConfig(configName);
        if (config != null) {
            // 获取第一个可用的字幕ID
            for (String key : config.getKeys(false)) {
                if (config.isConfigurationSection(key)) {
                    try {
                        int subtitleId = Integer.parseInt(key);
                        playerCurrentSubtitleId.put(playerId, subtitleId);
                        playerCurrentConfig.put(playerId, configName);
                        
                        // 启动字幕轮播
                        startSubtitleRotation(playerId);
                        return true;
                    } catch (NumberFormatException e) {
                        // 跳过非数字键
                    }
                }
            }
        }
        
        return false;
    }

    /**
     * 获取玩家当前字幕文本（固定变量xchudsub_title使用）
     */
    public String getPlayerCurrentSubtitleText(UUID playerId) {
        String configName = playerCurrentConfig.get(playerId);
        Integer subtitleId = playerCurrentSubtitleId.get(playerId);
        
        if (configName == null || subtitleId == null) {
            return "";
        }
        
        FileConfiguration config = configManager.getSubtitleConfig(configName);
        if (config == null) {
            return "";
        }
        
        ConfigurationSection section = config.getConfigurationSection(String.valueOf(subtitleId));
        if (section == null) {
            return "";
        }
        
        String text = section.getString("text", "");
        
        // 处理PlaceholderAPI变量替换
        Player player = Bukkit.getPlayer(playerId);
        if (player != null && player.isOnline()) {
            text = PlaceholderAPI.setPlaceholders(player, text);
        }
        
        return text;
    }
    
    /**
     * 获取玩家当前字幕的动画时间（毫秒格式）
     */
    public String getPlayerCurrentSubtitleTime(UUID playerId) {
        String configName = playerCurrentConfig.get(playerId);
        Integer subtitleId = playerCurrentSubtitleId.get(playerId);
        
        if (configName == null || subtitleId == null) {
            return "";
        }
        
        FileConfiguration config = configManager.getSubtitleConfig(configName);
        if (config == null) {
            return "";
        }
        
        ConfigurationSection section = config.getConfigurationSection(String.valueOf(subtitleId));
        if (section == null) {
            return "";
        }
        
        int time = section.getInt("time", 0);
        return String.valueOf(time);
    }
    
    /**
     * 获取玩家当前字幕的字数
     */
    public String getPlayerCurrentSubtitleLength(UUID playerId) {
        String configName = playerCurrentConfig.get(playerId);
        Integer subtitleId = playerCurrentSubtitleId.get(playerId);
        
        if (configName == null || subtitleId == null) {
            return "";
        }
        
        FileConfiguration config = configManager.getSubtitleConfig(configName);
        if (config == null) {
            return "";
        }
        
        ConfigurationSection section = config.getConfigurationSection(String.valueOf(subtitleId));
        if (section == null) {
            return "";
        }
        
        int length = section.getInt("length", 0);
        return String.valueOf(length);
    }
    
    /**
     * 检查玩家是否有活跃的字幕组
     */
    public boolean isPlayerSubtitleActive(UUID playerId) {
        return playerCurrentConfig.containsKey(playerId) && playerCurrentSubtitleId.containsKey(playerId);
    }

    /**
     * 移除玩家的字幕配置
     */
    public void removePlayerSubtitle(UUID playerId) {
        // 取消任务
        cancelPlayerTask(playerId);
        
        playerCurrentSubtitleId.remove(playerId);
        playerCurrentConfig.remove(playerId);
        
        // 关闭ArcartX字幕界面
        Player player = Bukkit.getPlayer(playerId);
        if (player != null && player.isOnline()) {
            plugin.getArcartXUIManager().closeCaptionUI(player);
            plugin.getArcartXUIManager().closeBackgroundUI(player);
        }
    }

    /**
     * 清除玩家所有字幕配置
     */
    public void clearPlayerSubtitles(UUID playerId) {
        // 取消任务
        cancelPlayerTask(playerId);
        
        playerCurrentSubtitleId.remove(playerId);
        playerCurrentConfig.remove(playerId);
        
        // 关闭ArcartX字幕界面
        Player player = Bukkit.getPlayer(playerId);
        if (player != null && player.isOnline()) {
            plugin.getArcartXUIManager().closeCaptionUI(player);
            plugin.getArcartXUIManager().closeBackgroundUI(player);
        }
    }

    /**
     * 检查玩家是否有指定的字幕配置
     */
    public boolean hasPlayerSubtitle(UUID playerId, String configName) {
        String currentConfig = playerCurrentConfig.get(playerId);
        return currentConfig != null && currentConfig.equals(configName);
    }

    /**
     * 获取玩家当前的字幕配置名称
     */
    public String getPlayerCurrentConfig(UUID playerId) {
        return playerCurrentConfig.get(playerId);
    }

    /**
     * 重载时清除所有数据
     */
    public void clearAllData() {
        // 关闭所有玩家的ArcartX界面并取消任务
        for (UUID playerId : new HashSet<>(playerCurrentConfig.keySet())) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null && player.isOnline()) {
                plugin.getArcartXUIManager().closeCaptionUI(player);
                plugin.getArcartXUIManager().closeBackgroundUI(player);
            }
            cancelPlayerTask(playerId);
        }
        
        playerCurrentSubtitleId.clear();
        playerCurrentConfig.clear();
        playerTasks.clear();
    }
    
    /**
     * 启动字幕轮播
     */
    private void startSubtitleRotation(UUID playerId) {
        String configName = playerCurrentConfig.get(playerId);
        Integer currentId = playerCurrentSubtitleId.get(playerId);
        
        if (configName == null || currentId == null) {
            return;
        }
        
        FileConfiguration config = configManager.getSubtitleConfig(configName);
        if (config == null) {
            return;
        }
        
        ConfigurationSection section = config.getConfigurationSection(String.valueOf(currentId));
        if (section == null) {
            return;
        }
        
        // 打开ArcartX字幕内容界面
        Player player = Bukkit.getPlayer(playerId);
        if (player != null && player.isOnline()) {
            plugin.getArcartXUIManager().openCaptionUI(player);
        }
        
        int animationTime = section.getInt("time", 0); // 动画时间（毫秒）
        int keepTime = section.getInt("keep", 0);       // 保持时间（秒）
        
        // 总等待时间 = 动画时间（毫秒转tick） + 保持时间（秒转tick）
        // 1秒 = 20tick, 1000毫秒 = 20tick, 所以1毫秒 = 0.02tick
        long animationTicks = animationTime / 50L;  // 毫秒转tick (1000ms = 20tick, 所以 1ms = 0.02tick = 1/50tick)
        long keepTicks = keepTime * 20L;            // 秒转tick
        long totalWaitTicks = animationTicks + keepTicks;
        
        if (totalWaitTicks > 0) {
            BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
                switchToNextSubtitle(playerId);
            }, totalWaitTicks);
            
            playerTasks.put(playerId, task);
        }
    }
    
    /**
     * 切换到下一个字幕
     */
    private void switchToNextSubtitle(UUID playerId) {
        String configName = playerCurrentConfig.get(playerId);
        Integer currentId = playerCurrentSubtitleId.get(playerId);
        
        if (configName == null || currentId == null) {
            return;
        }
        
        // 关闭当前字幕的ArcartX内容界面
        Player player = Bukkit.getPlayer(playerId);
        if (player != null && player.isOnline()) {
            plugin.getArcartXUIManager().closeCaptionUI(player);
        }
        
        FileConfiguration config = configManager.getSubtitleConfig(configName);
        if (config == null) {
            return;
        }
        
        int nextId = currentId + 1;
        
        // 检查下一个ID是否存在
        if (config.isConfigurationSection(String.valueOf(nextId))) {
            playerCurrentSubtitleId.put(playerId, nextId);
            // 继续轮播
            startSubtitleRotation(playerId);
        } else {
            // 没有下一个字幕，停止显示（清除数据）
            playerCurrentSubtitleId.remove(playerId);
            playerCurrentConfig.remove(playerId);
            cancelPlayerTask(playerId);
            
            // 关闭ArcartX字幕背景界面
            if (player != null && player.isOnline()) {
                plugin.getArcartXUIManager().closeBackgroundUI(player);
            }
        }
    }
    
    /**
     * 取消玩家的任务
     */
    private void cancelPlayerTask(UUID playerId) {
        BukkitTask task = playerTasks.remove(playerId);
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
    }
}