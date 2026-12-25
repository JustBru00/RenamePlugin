/**
 * @author Justin "JustBru00" Brubaker
 * 
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
package com.gmail.justbru00.epic.rename.enums.v3;

public enum EpicRenameCommands {

	RENAME, LORE, EPICRENAME, SETLORELINE, REMOVELORELINE, INSERTLORELINE, GLOW, REMOVEGLOW, ALIGN, EXPORT, IMPORT, 
	REMOVENAME, REMOVELORE, HIDEENCHANTMENTS, UNHIDEENCHANTMENTS, ADDLORELINE, EDITNAME, EDITLORE, EDITLORELINE,
	COPYLORE, PASTELORE, COPYNAME, PASTENAME, ITEMHIDE, ITEMUNHIDE, UNBREAKABLE, REMOVEUNBREAKABLE, ANVIL;
	
	
	public static String getStringName(EpicRenameCommands e) {
		switch (e) {
		case RENAME: {return "rename";}
		case LORE: {return "lore";}
		case EPICRENAME: {return "epicrename";}
		case SETLORELINE: {return "setloreline";}
		case REMOVELORELINE: {return "removeloreline";}
		case INSERTLORELINE: {return "insertloreline";}
		case GLOW: {return "glow";}
		case REMOVEGLOW: {return "removeglow";}
		case ALIGN: {return "align";}
		case EXPORT: {return "export";}
		case IMPORT: {return "import";}
		case REMOVENAME: {return "removename";}
		case REMOVELORE: {return "removelore";}
		case HIDEENCHANTMENTS: {return "hideenchantments";}
		case UNHIDEENCHANTMENTS: {return "unhideenchantments";}
		case ADDLORELINE: {return "addloreline";}
		case EDITNAME: {return "editname";}
		case EDITLORE: {return "editlore";}
		case EDITLORELINE: {return "editloreline";}
		case COPYLORE: {return "copylore";}
		case PASTELORE: {return "pastelore";}
		case COPYNAME: {return "copyname";}
		case PASTENAME: {return "pastename";}
		case ITEMHIDE: {return "itemhide";}
		case ITEMUNHIDE: {return "itemunhide";}
		case UNBREAKABLE: {return "unbreakable";}
		case REMOVEUNBREAKABLE: {return "removeunbreakable";}
		case ANVIL: {return "anvil";}
		default:
			break;
		}
		return "Command not found";
	}
	
}
