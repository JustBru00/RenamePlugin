package com.gmail.justbru00.epic.rename.listeners.v3;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.gmail.justbru00.epic.rename.enums.v3.EpicRenameCommands;
import com.gmail.justbru00.epic.rename.main.v3.Main;
import com.gmail.justbru00.epic.rename.utils.v3.Blacklists;
import com.gmail.justbru00.epic.rename.utils.v3.CharLimit;
import com.gmail.justbru00.epic.rename.utils.v3.Debug;
import com.gmail.justbru00.epic.rename.utils.v3.FormattingPermManager;
import com.gmail.justbru00.epic.rename.utils.v3.Messager;
import com.gmail.justbru00.epic.rename.utils.v3.WorldChecker;

/**
 * ISSUE #90
 * Applies color codes to anvil rename results when enabled and the player has permission.
 * Failed checks leave the vanilla anvil result so repairing still works.
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
public class AnvilColorListener implements Listener {

	@EventHandler(priority = EventPriority.HIGH)
	public void onPrepareAnvil(PrepareAnvilEvent e) {
		if (!Main.getBooleanFromConfig("anvil.color_codes")) {
			return;
		}
		
		HumanEntity viewer = e.getView().getPlayer();
		if (!(viewer instanceof Player)) {
			return;
		}
		
		Player player = (Player) viewer;
		if (!player.hasPermission("epicrename.anvil")) {
			return;
		}
		
		if (!WorldChecker.checkWorld(player)) {
			return;
		}
		
		AnvilInventory inventory = e.getInventory();
		String renameText = inventory.getRenameText();
		if (renameText == null || renameText.length() == 0) {
			return;
		}
		
		ItemStack result = e.getResult();
		if (result == null || result.getType() == Material.AIR) {
			return;
		}
		
		String[] args = renameText.split(" ");
		
		if (!player.hasPermission("epicrename.bypass.textblacklist") && Blacklists.isTextBlacklisted(args, EpicRenameCommands.ANVIL)) {
			Debug.send("[AnvilColorListener] Text blacklist matched. Leaving vanilla name.");
			return;
		}
		
		if (!player.hasPermission("epicrename.bypass.regexblacklist") && Blacklists.isRegexBlacklisted(args, EpicRenameCommands.ANVIL)) {
			Debug.send("[AnvilColorListener] Regex blacklist matched. Leaving vanilla name.");
			return;
		}
		
		if (Main.getInstance().getConfig().getBoolean("rename_character_limit.enabled")
				&& !player.hasPermission("epicrename.bypass.charlimit")) {
			String plain = ChatColor.stripColor(Messager.color(renameText));
			if (plain.length() > CharLimit.getCharLimit()) {
				Debug.send("[AnvilColorListener] Character limit reached. Leaving vanilla name.");
				return;
			}
		}
		
		if (!FormattingPermManager.checkPerms(EpicRenameCommands.ANVIL, args, player, false)) {
			Debug.send("[AnvilColorListener] Player is missing format permission. Leaving vanilla name.");
			return;
		}
		
		ItemMeta meta = result.getItemMeta();
		if (meta == null) {
			return;
		}
		
		meta.setDisplayName(Messager.colorItemText(renameText));
		result.setItemMeta(meta);
		e.setResult(result);
	}
}
