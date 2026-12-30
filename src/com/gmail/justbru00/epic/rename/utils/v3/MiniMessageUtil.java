/**
 * ISSUE #194
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
package com.gmail.justbru00.epic.rename.utils.v3;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.ChatColor;

import com.gmail.justbru00.epic.rename.enums.v3.MCVersion;
import com.gmail.justbru00.epic.rename.main.v3.Main;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class MiniMessageUtil {

	private static MiniMessage miniMessage = null;
	private static LegacyComponentSerializer legacySerializer = null;
	
	private static final Pattern NAMED_TAG_PATTERN = Pattern.compile("</?([a-zA-Z0-9_]+)(?::[^>]*)?>");
	private static final Pattern HEX_TAG_PATTERN = Pattern.compile("<#([0-9a-fA-F]{6})>");
	private static final Pattern COLOR_HEX_TAG_PATTERN = Pattern.compile("<(?:color|colour|c):#([0-9a-fA-F]{6})>", Pattern.CASE_INSENSITIVE);
	
	/**
	 * @return True if MiniMessage parsing is enabled in the config.
	 */
	public static boolean isEnabled() {
		return Main.getBooleanFromConfig("minimessage.enabled");
	}
	
	/**
	 * Parses MiniMessage tags into legacy section-sign color codes.
	 * Returns the original string if parsing fails, MiniMessage is disabled,
	 * the text has no MiniMessage tags, or the text is already legacy-colored.
	 * @param input The player provided text.
	 * @return Legacy formatted text.
	 */
	public static String parseToLegacy(String input) {
		if (input == null) {
			return input;
		}
		
		if (!isEnabled()) {
			return input;
		}
		
		if (containsLegacySectionCodes(input)) {
			return input;
		}
		
		if (!containsMiniMessageTags(input)) {
			return input;
		}
		
		try {
			Component component = getMiniMessage().deserialize(input);
			return getLegacySerializer().serialize(component);
		} catch (Exception e) {
			Debug.send("[MiniMessageUtil] Failed to parse MiniMessage: " + e.getMessage());
			return input;
		}
	}
	
	/**
	 * MiniMessage throws when it sees section-sign color codes. Skip those strings
	 * so a second colorItemText pass on already colored text is safe.
	 */
	private static boolean containsLegacySectionCodes(String input) {
		int section = input.indexOf(ChatColor.COLOR_CHAR);
		if (section < 0) {
			return false;
		}
		
		for (int i = section; i < input.length() - 1; i++) {
			if (input.charAt(i) != ChatColor.COLOR_CHAR) {
				continue;
			}
			char next = Character.toLowerCase(input.charAt(i + 1));
			if ((next >= '0' && next <= '9') || (next >= 'a' && next <= 'f')
					|| next == 'r' || (next >= 'k' && next <= 'o') || next == 'x') {
				return true;
			}
		}
		return false;
	}
	
	private static boolean containsMiniMessageTags(String input) {
		int open = input.indexOf('<');
		if (open < 0) {
			return false;
		}
		return input.indexOf('>', open) > open;
	}
	
	/**
	 * Checks if the given unformatted player text uses a MiniMessage tag that maps to the provided format code.
	 * Used so format permissions still apply when MiniMessage is enabled.
	 * @param unformattedString Player text before coloring.
	 * @param formatCode A format code such as a, b, l, or hex.
	 * @return True if a matching MiniMessage tag is present.
	 */
	public static boolean containsFormatTag(String unformattedString, String formatCode) {
		if (unformattedString == null || formatCode == null) {
			return false;
		}
		
		String lower = unformattedString.toLowerCase(Locale.ENGLISH);
		
		if (formatCode.equalsIgnoreCase("hex")) {
			if (HEX_TAG_PATTERN.matcher(unformattedString).find()) {
				return true;
			}
			if (COLOR_HEX_TAG_PATTERN.matcher(unformattedString).find()) {
				return true;
			}
			if (lower.contains("<gradient") || lower.contains("<rainbow")) {
				return true;
			}
			return false;
		}
		
		String[] tags = getTagsForFormatCode(formatCode);
		if (tags.length == 0) {
			return false;
		}
		
		Matcher matcher = NAMED_TAG_PATTERN.matcher(unformattedString);
		while (matcher.find()) {
			String tagName = matcher.group(1).toLowerCase(Locale.ENGLISH);
			for (String tag : tags) {
				if (tagName.equals(tag)) {
					return true;
				}
			}
		}
		
		return false;
	}
	
	/**
	 * Counts MiniMessage formatting tags so formatting_code_limit still applies.
	 * @param value The player text.
	 * @return The number of MiniMessage tags that count as formatting codes.
	 */
	public static int countFormattingTags(String value) {
		if (value == null || !isEnabled()) {
			return 0;
		}
		
		int count = 0;
		Matcher named = NAMED_TAG_PATTERN.matcher(value);
		while (named.find()) {
			String tagName = named.group(1).toLowerCase(Locale.ENGLISH);
			if (isFormattingTagName(tagName) && !named.group().startsWith("</")) {
				count++;
			}
		}
		
		Matcher hex = HEX_TAG_PATTERN.matcher(value);
		while (hex.find()) {
			count++;
		}
		
		Matcher colorHex = COLOR_HEX_TAG_PATTERN.matcher(value);
		while (colorHex.find()) {
			count++;
		}
		
		String lower = value.toLowerCase(Locale.ENGLISH);
		int gradientIndex = 0;
		while ((gradientIndex = lower.indexOf("<gradient", gradientIndex)) != -1) {
			count++;
			gradientIndex += 9;
		}
		int rainbowIndex = 0;
		while ((rainbowIndex = lower.indexOf("<rainbow", rainbowIndex)) != -1) {
			count++;
			rainbowIndex += 8;
		}
		
		return count;
	}
	
	private static boolean isFormattingTagName(String tagName) {
		return tagName.equals("black") || tagName.equals("dark_blue") || tagName.equals("dark_green")
				|| tagName.equals("dark_aqua") || tagName.equals("dark_red") || tagName.equals("dark_purple")
				|| tagName.equals("gold") || tagName.equals("gray") || tagName.equals("grey")
				|| tagName.equals("dark_gray") || tagName.equals("dark_grey") || tagName.equals("blue")
				|| tagName.equals("green") || tagName.equals("aqua") || tagName.equals("red")
				|| tagName.equals("light_purple") || tagName.equals("yellow") || tagName.equals("white")
				|| tagName.equals("obfuscated") || tagName.equals("obf") || tagName.equals("bold")
				|| tagName.equals("b") || tagName.equals("strikethrough") || tagName.equals("st")
				|| tagName.equals("underlined") || tagName.equals("u") || tagName.equals("italic")
				|| tagName.equals("em") || tagName.equals("i") || tagName.equals("color")
				|| tagName.equals("colour") || tagName.equals("c") || tagName.equals("reset");
	}
	
	private static String[] getTagsForFormatCode(String formatCode) {
		String code = formatCode.toLowerCase(Locale.ENGLISH);
		if (code.equals("0")) {
			return new String[] {"black"};
		} else if (code.equals("1")) {
			return new String[] {"dark_blue"};
		} else if (code.equals("2")) {
			return new String[] {"dark_green"};
		} else if (code.equals("3")) {
			return new String[] {"dark_aqua"};
		} else if (code.equals("4")) {
			return new String[] {"dark_red"};
		} else if (code.equals("5")) {
			return new String[] {"dark_purple"};
		} else if (code.equals("6")) {
			return new String[] {"gold"};
		} else if (code.equals("7")) {
			return new String[] {"gray", "grey"};
		} else if (code.equals("8")) {
			return new String[] {"dark_gray", "dark_grey"};
		} else if (code.equals("9")) {
			return new String[] {"blue"};
		} else if (code.equals("a")) {
			return new String[] {"green"};
		} else if (code.equals("b")) {
			return new String[] {"aqua"};
		} else if (code.equals("c")) {
			return new String[] {"red"};
		} else if (code.equals("d")) {
			return new String[] {"light_purple"};
		} else if (code.equals("e")) {
			return new String[] {"yellow"};
		} else if (code.equals("f")) {
			return new String[] {"white"};
		} else if (code.equals("k")) {
			return new String[] {"obfuscated", "obf"};
		} else if (code.equals("l")) {
			return new String[] {"bold", "b"};
		} else if (code.equals("m")) {
			return new String[] {"strikethrough", "st"};
		} else if (code.equals("n")) {
			return new String[] {"underlined", "u"};
		} else if (code.equals("o")) {
			return new String[] {"italic", "em", "i"};
		}
		return new String[0];
	}
	
	private static MiniMessage getMiniMessage() {
		if (miniMessage == null) {
			miniMessage = MiniMessage.miniMessage();
		}
		return miniMessage;
	}
	
	private static LegacyComponentSerializer getLegacySerializer() {
		if (legacySerializer == null) {
			LegacyComponentSerializer.Builder builder = LegacyComponentSerializer.builder()
					.character(ChatColor.COLOR_CHAR);
			
			if (Main.MC_VERSION == MCVersion.ONE_DOT_SIXTEEN_OR_NEWER
					|| Main.MC_VERSION == MCVersion.ONE_DOT_TWENTY_DOT_FIVE_OR_NEWER) {
				builder.hexColors().useUnusualXRepeatedCharacterHexFormat();
			}
			
			legacySerializer = builder.build();
		}
		return legacySerializer;
	}
}
