package com.gmail.justbru00.epic.rename.commands.v3;

import java.util.List;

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
public class PasteLore implements CommandExecutor {

	@SuppressWarnings("deprecation")
	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (!command.getName().equalsIgnoreCase("pastelore")) {
			return false;
		}
		
		if (!sender.hasPermission("epicrename.pastelore")) {
			Messager.msgSenderWithConfigMsg("pastelore.no_permission", sender);
			return true;
		}
		
		if (!(sender instanceof Player)) {
			Messager.msgSenderWithConfigMsg("pastelore.wrong_sender", sender);
			return true;
		}
		
		Player player = (Player) sender;
		if (!WorldChecker.checkWorld(player)) {
			Messager.msgSenderWithConfigMsg("pastelore.disabled_world", sender);
			return true;
		}
		
		if (!ItemMetaClipboard.hasCopiedLore(player)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastelore.clipboard_empty"), player);
			return true;
		}
		
		ItemStack inHand = RenameUtil.getInHand(player);
		Material m = inHand.getType();
		
		if (!Blacklists.checkMaterialBlacklist(m, player, EpicRenameCommands.PASTELORE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastelore.blacklisted_material_found"), player);
			return true;
		}
		
		if (!Blacklists.checkExistingName(player, EpicRenameCommands.PASTELORE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastelore.blacklisted_existing_name_found"), player);
			return true;
		}
		
		if (!Blacklists.checkExistingLore(player, EpicRenameCommands.PASTELORE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastelore.blacklisted_existing_lore_found"), player);
			return true;
		}
		
		if (!MaterialPermManager.checkPerms(EpicRenameCommands.PASTELORE, inHand, player)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastelore.no_permission_for_material"), player);
			return true;
		}
		
		if ((m == Material.AIR || m == null)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastelore.cannot_edit_air"), player);		
			return true;
		}
		
		List<String> loreToPaste = ItemMetaClipboard.getCopiedLore(player);
		String[] loreAsArgs = loreToPaste.toArray(new String[loreToPaste.size()]);
		
		if (!Blacklists.checkTextBlacklist(loreAsArgs, player, EpicRenameCommands.PASTELORE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastelore.blacklisted_word_found"), player);
			return true;
		}
		
		if (!Blacklists.checkRegexBlacklist(loreAsArgs, player, EpicRenameCommands.PASTELORE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("pastelore.blacklisted_regex_found"), player);
			return true;
		}
		
		ItemMeta im = inHand.getItemMeta();
		im.setLore(loreToPaste);
		inHand.setItemMeta(im);
		if (Main.USE_NEW_GET_HAND) {
			player.getInventory().setItemInMainHand(inHand);
		} else {
			player.setItemInHand(inHand);
		}
		
		Messager.msgPlayer(Main.getMsgFromConfig("pastelore.success"), player);
		return true;
	}

}
