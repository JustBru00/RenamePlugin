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
import com.gmail.justbru00.epic.rename.utils.v3.Debug;
import com.gmail.justbru00.epic.rename.utils.v3.MaterialPermManager;
import com.gmail.justbru00.epic.rename.utils.v3.Messager;
import com.gmail.justbru00.epic.rename.utils.v3.RenameUtil;
import com.gmail.justbru00.epic.rename.utils.v3.WorldChecker;

/**
 * ISSUE #188
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
public class EditLoreLine implements CommandExecutor {

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (!command.getName().equalsIgnoreCase("editloreline")) {
			return false;
		}
		
		if (!sender.hasPermission("epicrename.editloreline")) {
			Messager.msgSenderWithConfigMsg("editloreline.no_permission", sender);
			return true;
		}
		
		if (!(sender instanceof Player)) {
			Messager.msgSenderWithConfigMsg("editloreline.wrong_sender", sender);
			return true;
		}
		
		Player player = (Player) sender;
		if (!WorldChecker.checkWorld(player)) {
			Messager.msgSenderWithConfigMsg("editloreline.disabled_world", sender);
			return true;
		}
		
		if (args.length != 1) {
			Messager.msgSenderWithConfigMsg("editloreline.wrong_args", sender);
			return true;
		}
		
		int lineNumber = -1;
		try {
			lineNumber = Integer.parseInt(args[0]);
		} catch (Exception e) {
			Debug.send(e.getMessage());
			Messager.msgPlayer(Main.getMsgFromConfig("editloreline.not_an_int"), player);
			return true;
		}
		
		if (lineNumber <= 0) {
			Messager.msgPlayer(Main.getMsgFromConfig("editloreline.invalid_number"), player);
			return true;
		}
		
		ItemStack inHand = RenameUtil.getInHand(player);
		Material m = inHand.getType();
		
		if (!Blacklists.checkMaterialBlacklist(m, player, EpicRenameCommands.EDITLORELINE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("editloreline.blacklisted_material_found"), player);
			return true;
		}
		
		if (!Blacklists.checkExistingName(player, EpicRenameCommands.EDITLORELINE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("editloreline.blacklisted_existing_name_found"), player);
			return true;
		}
		
		if (!Blacklists.checkExistingLore(player, EpicRenameCommands.EDITLORELINE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("editloreline.blacklisted_existing_lore_found"), player);
			return true;
		}
		
		if (!MaterialPermManager.checkPerms(EpicRenameCommands.EDITLORELINE, inHand, player)) {
			Messager.msgPlayer(Main.getMsgFromConfig("editloreline.no_permission_for_material"), player);
			return true;
		}
		
		if ((m == Material.AIR || m == null)) {
			Messager.msgPlayer(Main.getMsgFromConfig("editloreline.cannot_edit_air"), player);		
			return true;
		}
		
		ItemMeta im = inHand.getItemMeta();
		if (im == null || !im.hasLore() || im.getLore() == null) {
			Messager.msgPlayer(Main.getMsgFromConfig("editloreline.no_lore"), player);
			return true;
		}
		
		List<String> lore = im.getLore();
		if (lineNumber > lore.size()) {
			Messager.msgPlayer(Main.getMsgFromConfig("editloreline.out_of_bounds"), player);
			return true;
		}
		
		String loreLine = lore.get(lineNumber - 1);
		if (loreLine == null) {
			loreLine = "";
		}
		
		Debug.sendPlain("[EditLoreLine] Original: " + loreLine);
		String normalColorsReversed = Messager.reverseSectionSignTo(loreLine, '&');
		Debug.sendPlain("[EditLoreLine] Reversed: " + normalColorsReversed);	
		String hexReversed = Messager.reverseFromXToHex(normalColorsReversed);
		Debug.sendPlain("[EditLoreLine] Hex Reversal: " + hexReversed);
		
		if (label.equalsIgnoreCase("epeditloreline")) {
			Messager.sendCommandSuggestionToPlayer(Main.getMsgFromConfig("editloreline.click_to_edit"), "/epsetloreline " + lineNumber + " " + hexReversed, player);
		} else {
			Messager.sendCommandSuggestionToPlayer(Main.getMsgFromConfig("editloreline.click_to_edit"), "/setloreline " + lineNumber + " " + hexReversed, player);
		}		
		return true;
	}

}
