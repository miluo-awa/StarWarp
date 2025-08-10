package com.miluo.starwarp;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.ChatColor;
import java.util.ArrayList;
import java.util.List;

public class WarpMenu {
    private final StarWarp plugin;
    private final Inventory inventory;

    public WarpMenu(StarWarp plugin, Player player) {
        this.plugin = plugin;
        // 创建一个大箱子菜单 (54个格子)
        this.inventory = Bukkit.createInventory(player, 54, ChatColor.GREEN + "地标菜单");
        populateMenu();
    }

    // 填充菜单内容
    private void populateMenu() {
        // 清空菜单
        inventory.clear();

        // 添加地标物品
        int slot = 0;
        for (Warp warp : plugin.getWarpManager().getWarps().values()) {
            if (slot >= 54) break; // 防止超出菜单容量

            ItemStack item = new ItemStack(Material.ENDER_PEARL);
            ItemMeta meta = item.getItemMeta();

            meta.setDisplayName(ChatColor.YELLOW + warp.getName());

            List<String> lore = new ArrayList<>();
            String ownerName = plugin.getServer().getOfflinePlayer(java.util.UUID.fromString(warp.getOwner())).getName();
            lore.add(ChatColor.GRAY + "创建者: " + ownerName);
            lore.add(ChatColor.GRAY + "价格: " + (warp.getPrice() > 0 ? warp.getPrice() + " 金币" : "免费"));
            lore.add("");
            lore.add(ChatColor.GREEN + "点击传送到此地标");
            meta.setLore(lore);

            item.setItemMeta(meta);
            inventory.setItem(slot, item);
            slot++;
        }

        // 添加关闭按钮
        ItemStack closeItem = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = closeItem.getItemMeta();
        closeMeta.setDisplayName(ChatColor.RED + "关闭菜单");
        closeItem.setItemMeta(closeMeta);
        inventory.setItem(53, closeItem);
    }

    // 打开菜单
    public void open(Player player) {
        player.openInventory(inventory);
    }

    // 刷新菜单
    public void refresh() {
        populateMenu();
    }
}