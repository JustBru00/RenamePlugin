/**
 * ISSUE #69
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
package com.gmail.justbru00.epic.rename.utils.v3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemFlagUtil {

	public static final String[] FLAG_CHOICES = new String[] {
			"attributes", "enchantments", "unbreakable", "destroys", "placedon",
			"potion_effects", "dye", "armor_trim", "all"
	};
	
	/**
	 * Resolves a player provided flag name to an ItemFlag available on this server.
	 * @param name The player argument.
	 * @return The matching ItemFlag, or null if it is unknown or not supported.
	 */
	public static ItemFlag getFlag(String name) {
		if (name == null) {
			return null;
		}
		
		String key = name.toLowerCase(Locale.ENGLISH).replace("-", "").replace("_", "");
		
		if (key.equals("attributes") || key.equals("attribute")) {
			return valueOfSafe("HIDE_ATTRIBUTES");
		} else if (key.equals("enchantments") || key.equals("enchants") || key.equals("enchantment")) {
			return valueOfSafe("HIDE_ENCHANTS");
		} else if (key.equals("unbreakable")) {
			return valueOfSafe("HIDE_UNBREAKABLE");
		} else if (key.equals("destroys") || key.equals("destroy")) {
			return valueOfSafe("HIDE_DESTROYS");
		} else if (key.equals("placedon") || key.equals("placed_on") || key.equals("canplaceon")) {
			return valueOfSafe("HIDE_PLACED_ON");
		} else if (key.equals("potioneffects") || key.equals("effects") || key.equals("potion") || key.equals("additionaltooltip")) {
			ItemFlag potionEffects = valueOfSafe("HIDE_POTION_EFFECTS");
			if (potionEffects != null) {
				return potionEffects;
			}
			return valueOfSafe("HIDE_ADDITIONAL_TOOLTIP");
		} else if (key.equals("dye")) {
			return valueOfSafe("HIDE_DYE");
		} else if (key.equals("armortrim") || key.equals("trim")) {
			return valueOfSafe("HIDE_ARMOR_TRIM");
		} else if (key.equals("storedenchantments") || key.equals("stored")) {
			return valueOfSafe("HIDE_STORED_ENCHANTS");
		}
		
		return null;
	}
	
	/**
	 * @return All item flags that can be resolved on this server from {@link #FLAG_CHOICES}.
	 */
	public static List<ItemFlag> getAllSupportedFlags() {
		List<ItemFlag> flags = new ArrayList<ItemFlag>();
		for (String choice : FLAG_CHOICES) {
			if (choice.equals("all")) {
				continue;
			}
			ItemFlag flag = getFlag(choice);
			if (flag != null && !flags.contains(flag)) {
				flags.add(flag);
			}
		}
		return flags;
	}
	
	/**
	 * Makes an item unbreakable using the API available on this server version.
	 * @param im The item meta to edit.
	 * @param unbreakable True to make unbreakable.
	 * @return True if the value was set.
	 */
	public static boolean setUnbreakable(ItemMeta im, boolean unbreakable) {
		if (im == null) {
			return false;
		}
		
		try {
			im.setUnbreakable(unbreakable);
			return true;
		} catch (NoSuchMethodError e) {
			return setUnbreakableLegacy(im, unbreakable);
		}
	}
	
	/**
	 * @param im The item meta to check.
	 * @return True if the item is unbreakable.
	 */
	public static boolean isUnbreakable(ItemMeta im) {
		if (im == null) {
			return false;
		}
		
		try {
			return im.isUnbreakable();
		} catch (NoSuchMethodError e) {
			return isUnbreakableLegacy(im);
		}
	}
	
	private static boolean setUnbreakableLegacy(ItemMeta im, boolean unbreakable) {
		try {
			Object spigotMeta = im.getClass().getMethod("spigot").invoke(im);
			spigotMeta.getClass().getMethod("setUnbreakable", boolean.class).invoke(spigotMeta, unbreakable);
			return true;
		} catch (Throwable t) {
			Debug.send("[ItemFlagUtil] Unbreakable is not supported: " + t.getMessage());
			return false;
		}
	}
	
	private static boolean isUnbreakableLegacy(ItemMeta im) {
		try {
			Object spigotMeta = im.getClass().getMethod("spigot").invoke(im);
			Object value = spigotMeta.getClass().getMethod("isUnbreakable").invoke(spigotMeta);
			return Boolean.TRUE.equals(value);
		} catch (Throwable t) {
			Debug.send("[ItemFlagUtil] Reading unbreakable is not supported: " + t.getMessage());
			return false;
		}
	}
	
	private static ItemFlag valueOfSafe(String flagName) {
		try {
			return ItemFlag.valueOf(flagName);
		} catch (IllegalArgumentException e) {
			Debug.send("[ItemFlagUtil] ItemFlag " + flagName + " is not available on this version.");
			return null;
		}
	}
}
