/**
 * @author Justin "JustBru00" Brubaker
 * 
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
package com.gmail.justbru00.epic.rename.utils.v3;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;

import com.gmail.justbru00.epic.rename.enums.v3.EpicRenameCommands;
import com.gmail.justbru00.epic.rename.main.v3.Main;

public class Blacklists {

	// VERSION 3
	
	/**
	 * Issue #81
	 * Checks if the name of the item is one of the ones from the config.
	 * Useful to keep players from renaming important names.
	 * @param p The Player that we are checking for.
	 * @return True if the item can be edited. False if the item contains a blacklisted name.
	 */
	public static boolean checkExistingName(Player p) {
		return checkExistingName(p, null);
	}
	
	/**
	 * Issue #81 and Issue #169
	 * Checks if the name of the item is one of the ones from the config.
	 * Useful to keep players from renaming important names.
	 * @param p The Player that we are checking for.
	 * @param cmd The command being performed. Used for per-command blacklists. Can be null.
	 * @return True if the item can be edited. False if the item contains a blacklisted name.
	 */
	public static boolean checkExistingName(Player p, EpicRenameCommands cmd) {
		Debug.send("[Blacklists#checkExistingName(Player)] Method called");
		
			if (RenameUtil.getInHand(p).getType() == Material.AIR || RenameUtil.getInHand(p) == null) {
				Debug.send("[Blacklists#checkExistingName(Player)] Item was AIR or NULL");
				return true;
			}
			
			String itemName = RenameUtil.getInHand(p).getItemMeta().getDisplayName();
			itemName = ChatColor.stripColor(itemName);
			
			if (itemName == null) {
				Debug.send("[Blacklists#checkExistingName(Player)] Item existing name was NULL");
				return true;
			}
			
			for (String blacklistedString : getCombinedList("blacklists.existingname", "blacklists.existingname_per_command", cmd)) {
				if (blacklistedString != null) {
					
					blacklistedString = ChatColor.stripColor(Messager.color(blacklistedString));
					
					if (itemName.toLowerCase().contains(blacklistedString.toLowerCase())) {			
						Debug.send("[Blacklists#checkExistingName(Player)] Name contained '" + blacklistedString + "'");
						
						if (p.hasPermission("epicrename.bypass.existingname")) {
							// Player has bypass permission
							Debug.send("[Blacklists#checkExistingName(Player)] Player had the epicrename.bypass.existingname permission.");
							if (!Main.getBooleanFromConfig("disable_bypass_messages")) { // Issue #107
								Messager.msgPlayer(Main.getMsgFromConfig("blacklists.existingname.bypass"), p);
							} else {
								Debug.send("Bypass messages are disabled.");
							}
							return true;	
						} 							
						
						return false;						
					} 
				}				
			}
			
		return true;
	}
	
	/**
	 * Issue #81
	 * Checks if the lore of the item is one of the ones from the config file.
	 * Useful to keep players from changing important lore.
	 * @param p The Player that we are checking for.
	 * @return True if the item can be edited. False if the item contains a blacklisted lore string.
	 */
	public static boolean checkExistingLore(Player p) {
		return checkExistingLore(p, null);
	}
	
	/**
	 * Issue #81 and Issue #169
	 * Checks if the lore of the item is one of the ones from the config file.
	 * Useful to keep players from changing important lore.
	 * @param p The Player that we are checking for.
	 * @param cmd The command being performed. Used for per-command blacklists. Can be null.
	 * @return True if the item can be edited. False if the item contains a blacklisted lore string.
	 */
	public static boolean checkExistingLore(Player p, EpicRenameCommands cmd) {
		Debug.send("[Blacklists#checkExistingLore(Player)] Method called");
		
		if (RenameUtil.getInHand(p).getType() == Material.AIR || RenameUtil.getInHand(p) == null) {
			Debug.send("[Blacklists#checkExistingLore(Player)] Item was AIR or NULL");
			return true;
		}
		
			List<String> loreLines = RenameUtil.getInHand(p).getItemMeta().getLore();
			
			if (loreLines == null) {
				Debug.send("[Blacklists#checkExistingLore(Player)] Lore from existing item was NULL");
				return true;
			}
			
			for (String loreLine : loreLines) {
				loreLine = ChatColor.stripColor(loreLine);
				
				for (String blacklistedString : getCombinedList("blacklists.existingloreline", "blacklists.existingloreline_per_command", cmd)) {
					if (blacklistedString != null) {
					
						blacklistedString = ChatColor.stripColor(Messager.color(blacklistedString));
					
						if (loreLine.toLowerCase().contains(blacklistedString.toLowerCase())) {
							Debug.send("[Blacklists#checkExistingLore(Player)] Lore Line: '"+ loreLine +  "' contained '" + blacklistedString + "'");
							if (p.hasPermission("epicrename.bypass.existinglore")) {
								// Player has bypass permission
								Debug.send("[Blacklists#checkExistingLore(Player)] Player had the epicrename.bypass.existinglore permission.");
								if (!Main.getBooleanFromConfig("disable_bypass_messages")) { // Issue #107
									Messager.msgPlayer(Main.getMsgFromConfig("blacklists.existinglore.bypass"), p);
								} else {
									Debug.send("Bypass messages are disabled.");
								}
								return true;
							} 								
								
							return false;
						}
					}				
				}
			}	
		
		return true;
	}
	
	/**
	 * 
	 * @param m The Material from the {@link CommandExecutor}. This will also check is the player has the bypass permission. It will message the player.
	 * @return True if NO blacklisted material found. False if a blacklisted material is FOUND.
	 */
	public static boolean checkMaterialBlacklist(Material m, Player p) {
		return checkMaterialBlacklist(m, p, null);
	}
	
	/**
	 * Issue #169
	 * @param m The Material from the {@link CommandExecutor}. This will also check is the player has the bypass permission. It will message the player.
	 * @param cmd The command being performed. Used for per-command blacklists. Can be null.
	 * @return True if NO blacklisted material found. False if a blacklisted material is FOUND.
	 */
	public static boolean checkMaterialBlacklist(Material m, Player p, EpicRenameCommands cmd) {
		
		// Issue #74
		if (p.hasPermission("epicrename.bypass.materialblacklist")) {
			Debug.send("Player just bypassed the material blacklist.");			
			if (!Main.getBooleanFromConfig("disable_bypass_messages")) { // Issue #107
				Messager.msgPlayer(Main.getMsgFromConfig("blacklists.material.bypass"), p);
			} else {
				Debug.send("Bypass messages are disabled.");
			}
			return true;
		}
		// End issue #74
		
		for (String s : getCombinedList("blacklists.material", "blacklists.material_per_command", cmd)) {
			if (s != null) {
				if (m == Material.getMaterial(s)) {
					Debug.send("Material blacklist detected blacklisted material. (" + m.toString() + ")");
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * 
	 * @param args The arguments from the {@link CommandExecutor}. This will also check is the player has the bypass permission. It will message the player.
	 * @return True if NO blacklisted word found. False if a blacklisted word is FOUND.
	 */
	public static boolean checkTextBlacklist(String[] args, Player p) {
		return checkTextBlacklist(args, p, null);
	}
	
	/**
	 * Issue #169
	 * @param args The arguments from the {@link CommandExecutor}. This will also check is the player has the bypass permission. It will message the player.
	 * @param cmd The command being performed. Used for per-command blacklists. Can be null.
	 * @return True if NO blacklisted word found. False if a blacklisted word is FOUND.
	 */
	public static boolean checkTextBlacklist(String[] args, Player p, EpicRenameCommands cmd) {
		
		// Issue #74
		if (p.hasPermission("epicrename.bypass.textblacklist")) {
			Debug.send("Player just bypassed the text blacklist.");
			if (!Main.getBooleanFromConfig("disable_bypass_messages")) { // Issue #107
				Messager.msgPlayer(Main.getMsgFromConfig("blacklists.text.bypass"), p);
			} else {
				Debug.send("Bypass messages are disabled.");
			}
			
			return true;
		}
		// End issue #74
		
		String completeArgs = buildPlainTextFromArgs(args);
		
		for (String s : getCombinedList("blacklists.text", "blacklists.text_per_command", cmd)) {
			if (s != null) {
				if (completeArgs.toLowerCase().contains(s.toLowerCase())) {
					Debug.send("Text blacklist has found blacklisted word. (" + s + ")");
					return false;
				}
			}
		}

		return true;
	}
	
	/**
	 * Issue #184
	 * Checks player provided text against the regex blacklist.
	 * @param args The arguments from the command.
	 * @param p The player running the command.
	 * @return True if NO blacklisted regex matched. False if a blacklisted regex MATCHED.
	 */
	public static boolean checkRegexBlacklist(String[] args, Player p) {
		return checkRegexBlacklist(args, p, null);
	}
	
	/**
	 * Issue #184 and Issue #169
	 * Checks player provided text against the regex blacklist.
	 * @param args The arguments from the command.
	 * @param p The player running the command.
	 * @param cmd The command being performed. Used for per-command blacklists. Can be null.
	 * @return True if NO blacklisted regex matched. False if a blacklisted regex MATCHED.
	 */
	public static boolean checkRegexBlacklist(String[] args, Player p, EpicRenameCommands cmd) {
		
		if (p.hasPermission("epicrename.bypass.regexblacklist")) {
			Debug.send("Player just bypassed the regex blacklist.");
			if (!Main.getBooleanFromConfig("disable_bypass_messages")) {
				Messager.msgPlayer(Main.getMsgFromConfig("blacklists.regex.bypass"), p);
			} else {
				Debug.send("Bypass messages are disabled.");
			}
			return true;
		}
		
		String completeArgs = buildPlainTextFromArgs(args);
		
		if (matchesAnyRegex(completeArgs, getCombinedList("blacklists.regex", "blacklists.regex_per_command", cmd))) {
			return false;
		}

		return true;
	}
	
	/**
	 * Issue #184
	 * Returns true if the given text matches any of the provided regex patterns.
	 * Invalid patterns are skipped.
	 * @param text The text to test.
	 * @param patterns The regex patterns.
	 * @return True if a pattern matched.
	 */
	public static boolean matchesAnyRegex(String text, List<String> patterns) {
		if (text == null || patterns == null) {
			return false;
		}
		
		for (String pattern : patterns) {
			if (pattern == null || pattern.length() == 0) {
				continue;
			}
			try {
				if (Pattern.compile(pattern).matcher(text).find()) {
					Debug.send("Regex blacklist has found a match. (" + pattern + ")");
					return true;
				}
			} catch (PatternSyntaxException e) {
				Debug.send("Invalid regex in blacklist: " + pattern + " - " + e.getDescription());
			}
		}
		
		return false;
	}
	
	/**
	 * Issue #90
	 * Checks text against the blacklist without sending bypass messages.
	 * Used by the anvil listener so PrepareAnvilEvent does not spam chat.
	 * @return True if the text is blocked.
	 */
	public static boolean isTextBlacklisted(String[] args, EpicRenameCommands cmd) {
		String completeArgs = buildPlainTextFromArgs(args);
		
		for (String s : getCombinedList("blacklists.text", "blacklists.text_per_command", cmd)) {
			if (s != null && completeArgs.toLowerCase().contains(s.toLowerCase())) {
				return true;
			}
		}
		return false;
	}
	
	/**
	 * Issue #90
	 * Checks text against the regex blacklist without sending bypass messages.
	 * @return True if the text is blocked.
	 */
	public static boolean isRegexBlacklisted(String[] args, EpicRenameCommands cmd) {
		String completeArgs = buildPlainTextFromArgs(args);
		return matchesAnyRegex(completeArgs, getCombinedList("blacklists.regex", "blacklists.regex_per_command", cmd));
	}
	
	/**
	 * Builds a color-stripped, underscore-replaced string from command arguments.
	 * @param args The arguments to join.
	 * @return The plain text representation of the arguments.
	 */
	public static String buildPlainTextFromArgs(String[] args) {
		StringBuilder builder = new StringBuilder("");		
		String completeArgs = "";		
		
		if (args != null) {
			for (String item : args) {
				builder.append(item + " ");
			}
		}
		
		completeArgs = builder.toString().trim();
		if (Main.getInstance().getConfig().getBoolean("replace_underscores")) {
			completeArgs = completeArgs.replace("_", " ");
			Debug.send("Replaced the underscores.");
		}
		
		completeArgs = ChatColor.stripColor(Messager.color(completeArgs));
		return completeArgs;
	}
	
	/**
	 * Issue #169
	 * Combines the global blacklist with an optional per-command blacklist.
	 * Existing global lists keep working when no per-command values are set.
	 * @param globalPath The global config path.
	 * @param perCommandRoot The per-command config root, such as blacklists.material_per_command
	 * @param cmd The command. Can be null.
	 * @return Combined list of blacklist values.
	 */
	private static List<String> getCombinedList(String globalPath, String perCommandRoot, EpicRenameCommands cmd) {
		List<String> combined = new ArrayList<String>();
		
		List<String> global = Main.getInstance().getConfig().getStringList(globalPath);
		if (global != null) {
			combined.addAll(global);
		}
		
		if (cmd != null) {
			List<String> perCommand = Main.getInstance().getConfig().getStringList(perCommandRoot + "." + EpicRenameCommands.getStringName(cmd));
			if (perCommand != null) {
				combined.addAll(perCommand);
			}
		}
		
		return combined;
	}

}
