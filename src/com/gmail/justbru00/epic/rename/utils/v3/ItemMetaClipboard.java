/**
 * ISSUE #175
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
package com.gmail.justbru00.epic.rename.utils.v3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemMetaClipboard {

	private static HashMap<UUID, List<String>> loreClipboard = new HashMap<UUID, List<String>>();
	private static HashMap<UUID, String> nameClipboard = new HashMap<UUID, String>();
	
	/**
	 * Copies lore from the given item for this player.
	 * @param player The player copying lore.
	 * @param item The item to copy from.
	 * @return True if lore was copied.
	 */
	public static boolean copyLore(Player player, ItemStack item) {
		if (item == null || !item.hasItemMeta()) {
			return false;
		}
		
		ItemMeta im = item.getItemMeta();
		if (im == null || !im.hasLore() || im.getLore() == null || im.getLore().size() == 0) {
			return false;
		}
		
		loreClipboard.put(player.getUniqueId(), new ArrayList<String>(im.getLore()));
		return true;
	}
	
	/**
	 * @param player The player to check.
	 * @return A copy of the stored lore, or null if none is stored.
	 */
	public static List<String> getCopiedLore(Player player) {
		List<String> stored = loreClipboard.get(player.getUniqueId());
		if (stored == null) {
			return null;
		}
		return new ArrayList<String>(stored);
	}
	
	/**
	 * @param player The player to check.
	 * @return True if this player has lore copied.
	 */
	public static boolean hasCopiedLore(Player player) {
		List<String> stored = loreClipboard.get(player.getUniqueId());
		return stored != null && stored.size() > 0;
	}
	
	/**
	 * Copies the display name from the given item for this player.
	 * @param player The player copying the name.
	 * @param item The item to copy from.
	 * @return True if a name was copied.
	 */
	public static boolean copyName(Player player, ItemStack item) {
		if (item == null || !item.hasItemMeta()) {
			return false;
		}
		
		ItemMeta im = item.getItemMeta();
		if (im == null || !im.hasDisplayName() || im.getDisplayName() == null) {
			return false;
		}
		
		nameClipboard.put(player.getUniqueId(), im.getDisplayName());
		return true;
	}
	
	/**
	 * @param player The player to check.
	 * @return The stored display name, or null if none is stored.
	 */
	public static String getCopiedName(Player player) {
		return nameClipboard.get(player.getUniqueId());
	}
	
	/**
	 * @param player The player to check.
	 * @return True if this player has a name copied.
	 */
	public static boolean hasCopiedName(Player player) {
		return nameClipboard.get(player.getUniqueId()) != null;
	}
	
	/**
	 * Clears clipboard data for a player. Called on quit.
	 * @param player The player to clear.
	 */
	public static void clear(Player player) {
		if (player == null) {
			return;
		}
		UUID id = player.getUniqueId();
		loreClipboard.remove(id);
		nameClipboard.remove(id);
	}
	
	/**
	 * Clears all clipboard data. Called on plugin disable.
	 */
	public static void clearAll() {
		loreClipboard.clear();
		nameClipboard.clear();
	}
}
