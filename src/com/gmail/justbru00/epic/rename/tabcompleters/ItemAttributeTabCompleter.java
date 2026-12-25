package com.gmail.justbru00.epic.rename.tabcompleters;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import com.gmail.justbru00.epic.rename.utils.v3.AttributeUtil;

/**
 * ISSUE #69
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
public class ItemAttributeTabCompleter implements TabCompleter {

	private ArrayList<String> empty = new ArrayList<String>();
	
	@Override
	public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
		if (!command.getName().equalsIgnoreCase("itemattribute")) {
			return null;
		}
		
		if (args.length == 1) {
			return filter(AttributeUtil.ACTION_CHOICES, args[0]);
		}
		
		if (args.length == 2) {
			String action = args[0].toLowerCase(Locale.ENGLISH);
			if (action.equals("add") || action.equals("set") || action.equals("remove")) {
				try {
					List<String> attributes = AttributeUtil.getAttributeChoices();
					return filter(attributes, args[1]);
				} catch (NoClassDefFoundError e) {
					return empty;
				}
			}
			return empty;
		}
		
		if (args.length == 3) {
			String action = args[0].toLowerCase(Locale.ENGLISH);
			if (action.equals("add") || action.equals("set")) {
				ArrayList<String> amountHint = new ArrayList<String>();
				if (args[2].equals("")) {
					amountHint.add("<amount>");
				}
				return amountHint;
			}
			return empty;
		}
		
		if (args.length == 4) {
			String action = args[0].toLowerCase(Locale.ENGLISH);
			if (action.equals("add") || action.equals("set")) {
				return filter(AttributeUtil.OPERATION_CHOICES, args[3]);
			}
			return empty;
		}
		
		return empty;
	}
	
	private List<String> filter(String[] choices, String prefix) {
		ArrayList<String> list = new ArrayList<String>();
		for (int i = 0; i < choices.length; i++) {
			list.add(choices[i]);
		}
		return filter(list, prefix);
	}
	
	private List<String> filter(List<String> choices, String prefix) {
		if (prefix == null || prefix.equals("")) {
			return choices;
		}
		
		ArrayList<String> completion = new ArrayList<String>();
		String lower = prefix.toLowerCase(Locale.ENGLISH);
		for (int i = 0; i < choices.size(); i++) {
			String choice = choices.get(i);
			if (choice.toLowerCase(Locale.ENGLISH).startsWith(lower)) {
				completion.add(choice);
			}
		}
		return completion;
	}

}
