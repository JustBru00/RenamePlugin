package com.gmail.justbru00.epic.rename.listeners.v3;

import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.gmail.justbru00.epic.rename.main.v3.Main;
import com.gmail.justbru00.epic.rename.utils.v3.Debug;

/**
 * ISSUE #83
 * Makes dropped item entities glow when enabled in the config.
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
public class DroppedItemGlowListener implements Listener {

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onItemSpawn(ItemSpawnEvent e) {
		if (!Main.getBooleanFromConfig("dropped_items.entity_glow")) {
			return;
		}
		
		Item item = e.getEntity();
		ItemStack stack = item.getItemStack();
		
		if (Main.getBooleanFromConfig("dropped_items.only_custom_named")) {
			if (stack == null || !stack.hasItemMeta()) {
				return;
			}
			ItemMeta meta = stack.getItemMeta();
			if (meta == null || !meta.hasDisplayName()) {
				return;
			}
		}
		
		try {
			item.setGlowing(true);
		} catch (NoSuchMethodError error) {
			Debug.send("[DroppedItemGlowListener] Entity glowing is not supported on this server version.");
		}
	}
}
