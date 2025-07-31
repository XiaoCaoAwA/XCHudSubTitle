package com.example.xcHudSubTitle.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public class ConfigManager {
    private final JavaPlugin plugin;
    private final Map<String, FileConfiguration> subtitleConfigs;
    private final File subtitleFolder;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.subtitleConfigs = new HashMap<>();
        this.subtitleFolder = new File(plugin.getDataFolder(), "HubSubTitle");
        
        // 确保目录存在
        if (!subtitleFolder.exists()) {
            subtitleFolder.mkdirs();
        }
        
        loadAllConfigs();
    }

    /**
     * 加载所有字幕配置文件
     */
    public void loadAllConfigs() {
        subtitleConfigs.clear();
        
        // 从resources复制默认配置
        if (!new File(subtitleFolder, "default.yml").exists()) {
            plugin.saveResource("HubSubTitle/default.yml", false);
        }
        
        // 加载所有yml文件
        File[] files = subtitleFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files != null) {
            for (File file : files) {
                String configName = file.getName().replace(".yml", "");
                try {
                    FileConfiguration config = YamlConfiguration.loadConfiguration(file);
                    subtitleConfigs.put(configName, config);
                    plugin.getLogger().info("已加载字幕配置: " + configName);
                } catch (Exception e) {
                    plugin.getLogger().log(Level.WARNING, "加载字幕配置失败: " + configName, e);
                }
            }
        }
    }

    /**
     * 获取指定配置文件
     */
    public FileConfiguration getSubtitleConfig(String configName) {
        return subtitleConfigs.get(configName);
    }

    /**
     * 检查配置文件是否存在
     */
    public boolean hasConfig(String configName) {
        return subtitleConfigs.containsKey(configName);
    }

    /**
     * 获取所有配置文件名称
     */
    public String[] getConfigNames() {
        return subtitleConfigs.keySet().toArray(new String[0]);
    }

    /**
     * 重载所有配置
     */
    public void reloadConfigs() {
        loadAllConfigs();
        plugin.getLogger().info("已重载所有字幕配置文件");
    }

    /**
     * 获取字幕配置目录
     */
    public File getSubtitleFolder() {
        return subtitleFolder;
    }
}