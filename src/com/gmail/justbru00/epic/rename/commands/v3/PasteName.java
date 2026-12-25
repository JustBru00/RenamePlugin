package com.gmail.justbru00.epic.rename.commands.v3;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.gmail.justbru00.epic.rename.enums.v3.EpicRenameCommands;
import com.gmail.justbru00.epic.rename.main.v3.Main;
import com.gmail.justbru00.epic.rename.utils.v3.Blacklists;
import com.gmail.justbru00.epic.rename.utils.v3.CharLimit;
import com.gmail.justbru00.epic.rename.utils.v3.ItemMetaClipboard;
import com.gmail.justbru00.epic.rename.utils.v3.MaterialPermManager;
import com.gmail.justbru00.epic.rename.utils.v3.Messager;
import com.gmail.justbru00.epic.rename.utils.v3.RenameUtil;
import com.gmail.justbru00.epic.rename.utils.v3.WorldChecker;

/**
 * ISSUE #175
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
public class PasteName implements CommandExecutor {

	@SuppressWarnings("deprecation")
	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (!command.getName().equalsIgnoreCase("pastename")) {
			return false;
		}
		
		if (!sender.hasPermission("epicrename.pastename")) {
			Messager.msgSenderWithConfigMsg("pastename.no_permission", sender);
			return true;
		}
		
		if (!(sender instanceof Player)) {
			Messager.msgSenderWithConfigMsg("pastename.wrong_sender", sender);
			return true;
		}
		
		Player player = (Player) sender;
		if (!WorldChecker.checkWorld(player)) {
			Messager.msgSenderWithConfigMsg("pastename.disabled_world", sender);
			return true;
		}
		
		if (!ItemMetaClipboard.hasCopiedName(player)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastename.clipboard_empty"), player);
			return true;
		}
		
		ItemStack inHand = RenameUtil.getInHand(player);
		Material m = inHand.getType();
		
		if (!Blacklists.checkMaterialBlacklist(m, player, EpicRenameCommands.PASTENAME)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastename.blacklisted_material_found"), player);
			return true;
		}
		
		if (!Blacklists.checkExistingName(player, EpicRenameCommands.PASTENAME)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastename.blacklisted_existing_name_found"), player);
			return true;
		}
		
		if (!Blacklists.checkExistingLore(player, EpicRenameCommands.PASTENAME)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastename.blacklisted_existing_lore_found"), player);
			return true;
		}
		
		if (!MaterialPermManager.checkPerms(EpicRenameCommands.PASTENAME, inHand, player)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastename.no_permission_for_material"), player);
			return true;
		}
		
		if ((m == Material.AIR || m == null)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastename.cannot_edit_air"), player);		
			return true;
		}
		
		String nameToPaste = ItemMetaClipboard.getCopiedName(player);
		String reversed = Messager.reverseFromXToHex(Messager.reverseSectionSignTo(nameToPaste, '&'));
		String[] nameAsArgs = reversed.split(" ");
		
		if (!Blacklists.checkTextBlacklist(nameAsArgs, player, EpicRenameCommands.PASTENAME)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastename.blacklisted_word_found"), player);
			return true;
		}
		
		if (!Blacklists.checkRegexBlacklist(nameAsArgs, player, EpicRenameCommands.PASTENAME)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastename.blacklisted_regex_found"), player);
			return true;
		}
		
		if (!CharLimit.checkCharLimit(nameAsArgs, player)) {
			Messager.msgPlayer(Main.getMsgFromConfig("rename_character_limit.name_too_long"), player);
			return true;
		}
		
		ItemMeta im = inHand.getItemMeta();
		im.setDisplayName(nameToPaste);
		inHand.setItemMeta(im);
		if (Main.USE_NEW_GET_HAND) {
			player.getInventory().setItemInMainHand(inHand);
		} else {
			player.setItemInHand(inHand);
		}
		
		Messager.msgPlayer(Main.getMsgFromConfig("pastename.success"), player);
		return true;
	}

}
