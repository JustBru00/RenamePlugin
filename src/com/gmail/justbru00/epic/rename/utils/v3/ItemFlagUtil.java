/**
 * ISSUE #69
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
package com.gmail.justbru00.epic.rename.utils.v3;

import org.bukkit.inventory.meta.ItemMeta;

public class ItemFlagUtil {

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
}
