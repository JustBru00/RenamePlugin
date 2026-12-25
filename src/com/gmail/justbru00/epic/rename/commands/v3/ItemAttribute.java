package com.gmail.justbru00.epic.rename.commands.v3;

import java.util.List;
import java.util.Locale;

import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.gmail.justbru00.epic.rename.enums.v3.EpicRenameCommands;
import com.gmail.justbru00.epic.rename.main.v3.Main;
import com.gmail.justbru00.epic.rename.utils.v3.AttributeUtil;
import com.gmail.justbru00.epic.rename.utils.v3.Blacklists;
import com.gmail.justbru00.epic.rename.utils.v3.MaterialPermManager;
import com.gmail.justbru00.epic.rename.utils.v3.Messager;
import com.gmail.justbru00.epic.rename.utils.v3.RenameUtil;
import com.gmail.justbru00.epic.rename.utils.v3.WorldChecker;

/**
 * ISSUE #69
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
public class ItemAttribute implements CommandExecutor {

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (!command.getName().equalsIgnoreCase("itemattribute")) {
			return false;
		}
		
		if (!sender.hasPermission("epicrename.itemattribute")) {
			Messager.msgSenderWithConfigMsg("itemattribute.no_permission", sender);
			return true;
		}
		
		if (!(sender instanceof Player)) {
			Messager.msgSenderWithConfigMsg("itemattribute.wrong_sender", sender);
			return true;
		}
		
		Player player = (Player) sender;
		if (!WorldChecker.checkWorld(player)) {
			Messager.msgSenderWithConfigMsg("itemattribute.disabled_world", sender);
			return true;
		}
		
		if (args.length < 1) {
			Messager.msgSenderWithConfigMsg("itemattribute.wrong_args", sender);
			return true;
		}
		
		String action = args[0].toLowerCase(Locale.ENGLISH);
		if (!action.equals("add") && !action.equals("set") && !action.equals("remove")
				&& !action.equals("list") && !action.equals("clear")) {
			Messager.msgSenderWithConfigMsg("itemattribute.wrong_args", sender);
			return true;
		}
		
		if ((action.equals("add") || action.equals("set")) && (args.length < 3 || args.length > 4)) {
			Messager.msgSenderWithConfigMsg("itemattribute.wrong_args", sender);
			return true;
		}
		
		if (action.equals("remove") && args.length < 2) {
			Messager.msgSenderWithConfigMsg("itemattribute.wrong_args", sender);
			return true;
		}
		
		ItemStack inHand = RenameUtil.getInHand(player);
		Material m = inHand.getType();
		
		if (!Blacklists.checkMaterialBlacklist(m, player, EpicRenameCommands.ITEMATTRIBUTE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.blacklisted_material_found"), player);
			return true;
		}
		
		if (!Blacklists.checkExistingName(player, EpicRenameCommands.ITEMATTRIBUTE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.blacklisted_existing_name_found"), player);
			return true;
		}
		
		if (!Blacklists.checkExistingLore(player, EpicRenameCommands.ITEMATTRIBUTE)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.blacklisted_existing_lore_found"), player);
			return true;
		}
		
		if (!MaterialPermManager.checkPerms(EpicRenameCommands.ITEMATTRIBUTE, inHand, player)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.no_permission_for_material"), player);
			return true;
		}
		
		if ((m == Material.AIR || m == null)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.cannot_edit_air"), player);		
			return true;
		}
		
		ItemMeta im = inHand.getItemMeta();
		if (im == null) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.not_supported"), player);
			return true;
		}
		
		try {
			if (action.equals("list")) {
				return handleList(player, im);
			} else if (action.equals("clear")) {
				return handleClear(player, inHand, im);
			} else if (action.equals("remove")) {
				return handleRemove(player, inHand, im, args[1]);
			} else {
				return handleAddOrSet(player, inHand, im, args, action.equals("set"));
			}
		} catch (NoClassDefFoundError e) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.not_supported"), player);
			return true;
		}
	}
	
	private boolean handleList(Player player, ItemMeta im) {
		if (!AttributeUtil.hasModifiers(im)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.list_empty"), player);
			return true;
		}
		
		List<String> lines = AttributeUtil.listModifiers(im, Main.getMsgFromConfig("itemattribute.list_line"));
		if (lines.isEmpty()) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.list_empty"), player);
			return true;
		}
		
		Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.list_header"), player);
		for (int i = 0; i < lines.size(); i++) {
			Messager.msgPlayer(lines.get(i), player);
		}
		return true;
	}
	
	private boolean handleClear(Player player, ItemStack inHand, ItemMeta im) {
		if (!AttributeUtil.clearModifiers(im)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.clear_none"), player);
			return true;
		}
		
		inHand.setItemMeta(im);
		Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.clear_success"), player);
		return true;
	}
	
	private boolean handleRemove(Player player, ItemStack inHand, ItemMeta im, String attributeName) {
		Attribute attribute = AttributeUtil.getAttribute(attributeName);
		if (attribute == null) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.invalid_attribute"), player);
			return true;
		}
		
		if (!AttributeUtil.removeAttribute(im, attribute)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.remove_none")
					.replace("{attribute}", AttributeUtil.friendlyAttributeName(attribute)), player);
			return true;
		}
		
		inHand.setItemMeta(im);
		Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.remove_success")
				.replace("{attribute}", AttributeUtil.friendlyAttributeName(attribute)), player);
		return true;
	}
	
	private boolean handleAddOrSet(Player player, ItemStack inHand, ItemMeta im, String[] args, boolean replaceExisting) {
		Attribute attribute = AttributeUtil.getAttribute(args[1]);
		if (attribute == null) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.invalid_attribute"), player);
			return true;
		}
		
		double amount;
		try {
			amount = Double.parseDouble(args[2]);
		} catch (NumberFormatException e) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.invalid_amount"), player);
			return true;
		}
		
		if (Double.isNaN(amount) || Double.isInfinite(amount)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.invalid_amount"), player);
			return true;
		}
		
		AttributeModifier.Operation operation = AttributeUtil.getOperation(args.length >= 4 ? args[3] : null);
		if (operation == null) {
			if (args.length >= 4) {
				Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.invalid_operation"), player);
			} else {
				Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.not_supported"), player);
			}
			return true;
		}
		
		if (replaceExisting) {
			AttributeUtil.removeAttribute(im, attribute);
		}
		
		AttributeModifier modifier = AttributeUtil.createModifier(amount, operation);
		if (modifier == null) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.not_supported"), player);
			return true;
		}
		
		if (!AttributeUtil.addModifier(im, attribute, modifier)) {
			Messager.msgPlayer(Main.getMsgFromConfig("itemattribute.not_supported"), player);
			return true;
		}
		
		inHand.setItemMeta(im);
		
		String successKey = replaceExisting ? "itemattribute.set_success" : "itemattribute.add_success";
		String msg = Main.getMsgFromConfig(successKey);
		msg = msg.replace("{attribute}", AttributeUtil.friendlyAttributeName(attribute));
		msg = msg.replace("{amount}", AttributeUtil.formatAmount(amount));
		msg = msg.replace("{operation}", AttributeUtil.friendlyOperationName(operation));
		Messager.msgPlayer(msg, player);
		return true;
	}

}
