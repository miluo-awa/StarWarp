package com.miluo.starwarp;

import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;

public class WarpListener implements Listener {
    private final StarWarp plugin;

    public WarpListener(StarWarp plugin) {
        this.plugin = plugin;
    }

    // 处理菜单点击事件
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(ChatColor.GREEN + "地标菜单")) {
            return;
        }
        Inventory inventory = event.getInventory();

        event.setCancelled(true); // 阻止玩家拿走菜单中的物品

        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType().isAir()) {
            return;
        }

        int slot = event.getRawSlot();

        // 处理关闭按钮
        if (slot == 53 && clickedItem.getType().toString().equals("BARRIER")) {
            player.closeInventory();
            return;
        }

        // 处理地标点击
        if (slot >= 0 && slot < 53 && clickedItem.getType().toString().equals("ENDER_PEARL")) {
            String warpName = ChatColor.stripColor(clickedItem.getItemMeta().getDisplayName());
            plugin.getWarpManager().teleportToWarp(player, warpName);
            player.closeInventory();
        }
    }

    // 处理菜单关闭事件（可选）
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getView().getTitle().equals(ChatColor.GREEN + "地标菜单")) {
            // 这里可以添加菜单关闭时的逻辑
        }
    }
}