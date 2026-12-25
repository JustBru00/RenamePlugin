package com.gmail.justbru00.epic.rename.commands.v3;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.gmail.justbru00.epic.rename.enums.v3.EpicRenameCommands;
import com.gmail.justbru00.epic.rename.main.v3.Main;
import com.gmail.justbru00.epic.rename.utils.v3.Blacklists;
import com.gmail.justbru00.epic.rename.utils.v3.ItemFlagUtil;
import com.gmail.justbru00.epic.rename.utils.v3.MaterialPermManager;
import com.gmail.justbru00.epic.rename.utils.v3.Messager;
import com.gmail.justbru00.epic.rename.utils.v3.RenameUtil;
import com.gmail.justbru00.epic.rename.utils.v3.WorldChecker;

/**
 * ISSUE #69
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
public class ItemUnhide implements CommandExecutor {

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (!command.getName().equalsIgnoreCase("itemunhide")) {
			return false;
		}
		
		if (!sender.hasPermission("epicrename.itemunhide")) {
			Messager.msgSenderWithConfigMsg("itemunhide.no_permission", sender);
			return true;
		}
		
		if (!(sender instanceof Player)) {
			Messager.msgSenderWithConfigMsg("itemunhide.wrong_sender", sender);
			return true;
		}
		
		Player player = (Player) sender;
		if (!WorldChecker.checkWorld(player)) {
			Messager.msgSenderWithConfigMsg("itemunhide.disabled_world", sender);
			return true;
		}
		
		if (args.length != 1) {
			Messager.msgSenderWithConfigMsg("itemunhide.wrong_args", sender);
			return true;
		}
		
		ItemStack inHand = RenameUtil.getInHand(player);
		Material m = inHand.getType();
		
		if (!Blacklists.checkMaterialBlacklist(m, player, EpicRenameCommands.ITEMUNHIDE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemunhide.blacklisted_material_found"), player);
			return true;
		}
		
		if (!Blacklists.checkExistingName(player, EpicRenameCommands.ITEMUNHIDE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemunhide.blacklisted_existing_name_found"), player);
			return true;
		}
		
		if (!Blacklists.checkExistingLore(player, EpicRenameCommands.ITEMUNHIDE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemunhide.blacklisted_existing_lore_found"), player);
			return true;
		}
		
		if (!MaterialPermManager.checkPerms(EpicRenameCommands.ITEMUNHIDE, inHand, player)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemunhide.no_permission_for_material"), player);
			return true;
		}
		
		if ((m == Material.AIR || m == null)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemunhide.cannot_edit_air"), player);		
			return true;
		}
		
		ItemMeta im = inHand.getItemMeta();
		if (args[0].equalsIgnoreCase("all")) {
			List<ItemFlag> flags = ItemFlagUtil.getAllSupportedFlags();
			if (flags.size() == 0) {
				Messager.msgPlayer(Main.getMsgFromConfig("itemunhide.flag_not_supported"), player);
				return true;
			}
			for (ItemFlag flag : flags) {
				im.removeItemFlags(flag);
			}
		} else {
			ItemFlag flag = ItemFlagUtil.getFlag(args[0]);
			if (flag == null) {
				Messager.msgPlayer(Main.getMsgFromConfig("itemunhide.invalid_flag"), player);
				return true;
			}
			im.removeItemFlags(flag);
		}
		
		inHand.setItemMeta(im);
		Messager.msgPlayer(Main.getMsgFromConfig("itemunhide.success"), player);
		return true;
	}

}
