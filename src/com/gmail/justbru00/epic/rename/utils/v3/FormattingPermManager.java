/**
 * @author Justin "JustBru00" Brubaker
 * 
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
package com.gmail.justbru00.epic.rename.utils.v3;

import org.bukkit.entity.Player;

import com.gmail.justbru00.epic.rename.enums.v3.EpicRenameCommands;
import com.gmail.justbru00.epic.rename.main.v3.Main;

public class FormattingPermManager {

	public static final String FORMAT_PERM = "epicrename.{CMD}.format.{CODE}";
	public static final String[] FORMAT_CODES = {"a","b","c","d","e","f","0","1","2","3","4","5","6","7","8","9","m","n","l","k","o"};

	/**
	 * Checks the provided players permissions for the color codes in their proposed text.
	 * @param erc The command this text will be used for.
	 * @param args The uncolored/unformatted arguments. (Still has '&' color codes)
	 * @param p The player to check permissions of.
	 * @return True if the player has permission. False if the player doesn't have permission.
	 */
	public static boolean checkPerms(EpicRenameCommands erc, String[] args, Player p) {
		return checkPerms(erc, args, p, true);
	}
	
	/**
	 * Checks the provided players permissions for the color codes in their proposed text.
	 * @param erc The command this text will be used for.
	 * @param args The uncolored/unformatted arguments. (Still has '&' color codes)
	 * @param p The player to check permissions of.
	 * @param sendMessages True to send denial messages.
	 * @return True if the player has permission. False if the player doesn't have permission.
	 */
	public static boolean checkPerms(EpicRenameCommands erc, String[] args, Player p, boolean sendMessages) {
		StringBuilder builder = new StringBuilder("");				
		for (String item : args) {
			builder.append(item + " ");
		}
		return checkPerms(erc, builder.toString().trim(), p, sendMessages);
	}
	
	/**
	 * Checks the provided players permissions for the color codes in their proposed text.
	 * @param erc The command this text will be used for.
	 * @param unformattedString The uncolored/unformatted string. (Still has '&' color codes)
	 * @param p The player to check permissions of.
	 * @return True if the player has permission. False if the player doesn't have permission.
	 */
	public static boolean checkPerms(EpicRenameCommands erc, String unformattedString, Player p) {
		return checkPerms(erc, unformattedString, p, true);
	}
	
	/**
	 * Checks the provided players permissions for the color codes in their proposed text.
	 * @param erc The command this text will be used for.
	 * @param unformattedString The uncolored/unformatted string. (Still has '&' color codes)
	 * @param p The player to check permissions of.
	 * @param sendMessages True to send denial messages.
	 * @return True if the player has permission. False if the player doesn't have permission.
	 */
	public static boolean checkPerms(EpicRenameCommands erc, String unformattedString, Player p, boolean sendMessages) {		
		// ISSUE #174
		if (Main.getBooleanFromConfig("block_&x_color_codes") && (unformattedString.contains("&x") || unformattedString.contains("&X"))) {
			if (sendMessages) {
				Messager.msgPlayer(Main.getMsgFromConfig("format_code_permission.&x_color_code_blocked").replace("{code}", "&x"), p);
			}
			return false;
		}		
				
		for (String code : FORMAT_CODES) {
			String perm = FORMAT_PERM.replace("{CMD}", EpicRenameCommands.getStringName(erc)).replace("{CODE}", code);
			boolean hasLegacyCode = unformattedString.toLowerCase().contains("&" + code);
			boolean hasMiniMessageTag = MiniMessageUtil.isEnabled() && MiniMessageUtil.containsFormatTag(unformattedString, code);
			if (hasLegacyCode || hasMiniMessageTag) {
				Debug.send("[FormattingPermManager] The string has the formatting code: " + code);
				if (!p.hasPermission(perm)) {
					Debug.send("[FormattingPermManager] The player doesn't have the permission: " + perm);
					if (sendMessages) {
						Messager.msgPlayer(Main.getMsgFromConfig("format_code_permission.no_permission").replace("{code}", code), p);
					}
					return false;
				}
			}
		}
		
		// ISSUE #150
		boolean hasLegacyHex = unformattedString.matches(".*&#[0-9a-fA-F]{6}.*");
		boolean hasMiniMessageHex = MiniMessageUtil.isEnabled() && MiniMessageUtil.containsFormatTag(unformattedString, "hex");
		if (hasLegacyHex || hasMiniMessageHex) {
			String perm = FORMAT_PERM.replace("{CMD}", EpicRenameCommands.getStringName(erc)).replace("{CODE}", "hex");
			Debug.send("[FormattingPermManager] The string has hex color code");
			if (!p.hasPermission(perm)) {
				Debug.send("[FormattingPermManager] The player doesn't have the permission: " + perm);
				if (sendMessages) {
					Messager.msgPlayer(Main.getMsgFromConfig("format_code_permission.no_permission").replace("{code}", "hex color code"), p);
				}
				return false;
			}
		}
		
		return true;
	}
}
