package com.miluo.starwarp;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WarpManager {
    private final StarWarp plugin;
    private final Map<String, Warp> warps;
    private final File dataFile;

    public WarpManager(StarWarp plugin) {
        this.plugin = plugin;
        this.warps = new HashMap<>();
        this.dataFile = new File(plugin.getDataFolder(), "warps.yml");
    }

    // 加载地标数据
    public void loadWarps() {
        if (!dataFile.exists()) {
            return;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(dataFile);
        for (String key : config.getKeys(false)) {
            String name = key;
            String owner = config.getString(key + ".owner");
            double x = config.getDouble(key + ".x");
            double y = config.getDouble(key + ".y");
            double z = config.getDouble(key + ".z");
            String world = config.getString(key + ".world");
            float yaw = (float) config.getDouble(key + ".yaw");
            float pitch = (float) config.getDouble(key + ".pitch");
            double price = config.getDouble(key + ".price");

            Warp warp = new Warp(name, owner, new Location(plugin.getServer().getWorld(world), x, y, z, yaw, pitch), price);
            warps.put(name, warp);
        }

        plugin.getLogger().info("已加载 " + warps.size() + " 个地标");
    }

    // 保存地标数据
    public void saveWarps() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        YamlConfiguration config = new YamlConfiguration();
        for (Warp warp : warps.values()) {
            String key = warp.getName();
            config.set(key + ".owner", warp.getOwner());
            config.set(key + ".x", warp.getLocation().getX());
            config.set(key + ".y", warp.getLocation().getY());
            config.set(key + ".z", warp.getLocation().getZ());
            config.set(key + ".world", warp.getLocation().getWorld().getName());
            config.set(key + ".yaw", warp.getLocation().getYaw());
            config.set(key + ".pitch", warp.getLocation().getPitch());
            config.set(key + ".price", warp.getPrice());
        }

        try {
            config.save(dataFile);
            plugin.getLogger().info("已保存 " + warps.size() + " 个地标");
        } catch (IOException e) {
            plugin.getLogger().severe("保存地标数据时出错: " + e.getMessage());
        }
    }

    // 创建新地标
    public void createWarp(Player player, String name) {
        if (warps.containsKey(name)) {
            player.sendMessage(ChatColor.RED + "地标名称已存在!");
            return;
        }

        Warp warp = new Warp(name, player.getUniqueId().toString(), player.getLocation(), 0);
        warps.put(name, warp);
        saveWarps();
        player.sendMessage(ChatColor.GREEN + "地标 '" + name + "' 创建成功!");
    }

    // 列出所有地标
    public void listWarps(Player player) {
        if (warps.isEmpty()) {
            player.sendMessage(ChatColor.RED + "没有可用的地标!");
            return;
        }

        player.sendMessage(ChatColor.GREEN + "===== 可用地标 ======");
        for (Warp warp : warps.values()) {
            String ownerName = plugin.getServer().getOfflinePlayer(UUID.fromString(warp.getOwner())).getName();
            String priceInfo = warp.getPrice() > 0 ? " (价格: " + warp.getPrice() + ")" : " (免费)";
            player.sendMessage(ChatColor.YELLOW + "- " + warp.getName() + " 创建者: " + ownerName + priceInfo);
        }
    }

    // 传送到地标
    public void teleportToWarp(Player player, String name) {
        Warp warp = warps.get(name);
        if (warp == null) {
            player.sendMessage(ChatColor.RED + "找不到地标 '" + name + "'!");
            return;
        }

        // 检查玩家是否有权限或足够的金币
        if (warp.getPrice() > 0) {
            // 这里需要实现经济系统的集成
            // 假设我们使用Vault API来处理经济
            // 实际实现中需要检查Vault是否可用
            player.sendMessage(ChatColor.YELLOW + "此地标需要 " + warp.getPrice() + " 金币才能访问!");
            // 暂时跳过支付检查，直接传送
        }

        player.teleport(warp.getLocation());
        player.sendMessage(ChatColor.GREEN + "已传送到地标 '" + name + "'!");
    }

    // 设置地标价格
    public void setWarpPrice(Player player, String name, double price) {
        Warp warp = warps.get(name);
        if (warp == null) {
            player.sendMessage(ChatColor.RED + "找不到地标 '" + name + "'!");
            return;
        }

        // 检查是否是地标所有者
        if (!warp.getOwner().equals(player.getUniqueId().toString()) && !player.hasPermission("starwarp.admin")) {
            player.sendMessage(ChatColor.RED + "你不是这个地标的所有者，无法更改价格!");
            return;
        }

        if (price < 0) {
            player.sendMessage(ChatColor.RED + "价格不能为负数!");
            return;
        }

        warp.setPrice(price);
        saveWarps();
        player.sendMessage(ChatColor.GREEN + "地标 '" + name + "' 的价格已设置为 " + price + " 金币!");
    }

    // 获取所有地标
    public Map<String, Warp> getWarps() {
        return warps;
    }
}