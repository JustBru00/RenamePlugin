package com.gmail.justbru00.epic.rename.tabcompleters;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public class GenericChoiceTabCompleter implements TabCompleter {

	private ArrayList<String> empty = new ArrayList<String>();
	private ArrayList<String> choices = new ArrayList<String>();
	private String commandName;
	
	public GenericChoiceTabCompleter(String _commandName, String... _choices) {
		commandName = _commandName;
		if (_choices != null) {
			for (String choice : _choices) {
				choices.add(choice);
			}
		}
	}
	
	@Override
	public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
		if (!command.getName().equalsIgnoreCase(commandName)) {
			return null;
		}
		
		if (args.length == 1) {
			if (args[0].equals("")) {
				return choices;
			}
			
			ArrayList<String> completion = new ArrayList<String>();
			String prefix = args[0].toLowerCase(Locale.ENGLISH);
			for (String choice : choices) {
				if (choice.toLowerCase(Locale.ENGLISH).startsWith(prefix)) {
					completion.add(choice);
				}
			}
			return completion;
		}
		
		return empty;
	}

}
