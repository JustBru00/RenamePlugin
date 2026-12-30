package com.gmail.justbru00.epic.rename.commands.v3;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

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
public class CopyLore implements CommandExecutor {

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (!command.getName().equalsIgnoreCase("copylore")) {
			return false;
		}
		
		if (!sender.hasPermission("epicrename.copylore")) {
			Messager.msgSenderWithConfigMsg("copylore.no_permission", sender);
			return true;
		}
		
		if (!(sender instanceof Player)) {
			Messager.msgSenderWithConfigMsg("copylore.wrong_sender", sender);
			return true;
		}
		
		Player player = (Player) sender;
		if (!WorldChecker.checkWorld(player)) {
			Messager.msgSenderWithConfigMsg("copylore.disabled_world", sender);
			return true;
		}
		
		ItemStack inHand = RenameUtil.getInHand(player);
		Material m = inHand.getType();
		
		if (!Blacklists.checkMaterialBlacklist(m, player, EpicRenameCommands.COPYLORE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("copylore.blacklisted_material_found"), player);
			return true;
		}
		
		if (!MaterialPermManager.checkPerms(EpicRenameCommands.COPYLORE, inHand, player)) {
			Messager.msgPlayer(Main.getMsgFromConfig("copylore.no_permission_for_material"), player);
			return true;
		}
		
		if ((m == Material.AIR || m == null)) {
			Messager.msgPlayer(Main.getMsgFromConfig("copylore.cannot_edit_air"), player);		
			return true;
		}
		
		if (!ItemMetaClipboard.copyLore(player, inHand)) {
			Messager.msgPlayer(Main.getMsgFromConfig("copylore.no_lore"), player);
			return true;
		}
		
		Messager.msgPlayer(Main.getMsgFromConfig("copylore.success"), player);
		return true;
	}

}
