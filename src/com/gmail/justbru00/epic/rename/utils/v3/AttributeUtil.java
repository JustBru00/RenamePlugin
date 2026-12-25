/**
 * ISSUE #69
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
package com.gmail.justbru00.epic.rename.utils.v3;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.meta.ItemMeta;

import com.google.common.collect.Multimap;

public class AttributeUtil {

	public static final String[] ACTION_CHOICES = new String[] { "add", "set", "remove", "list", "clear" };
	public static final String[] OPERATION_CHOICES = new String[] { "add_number", "add_scalar", "multiply_scalar_1" };
	
	private static final String[] FRIENDLY_ATTRIBUTE_CHOICES = new String[] {
			"attack_damage", "attack_speed", "max_health", "armor", "armor_toughness",
			"knockback_resistance", "movement_speed", "luck", "attack_knockback",
			"flying_speed", "follow_range"
	};
	
	/**
	 * Resolves a player provided attribute name to an Attribute on this server.
	 * @param name The player argument.
	 * @return The matching Attribute, or null if it is unknown or not supported.
	 */
	public static Attribute getAttribute(String name) {
		if (name == null) {
			return null;
		}
		
		String key = normalize(name);
		
		if (key.equals("damage") || key.equals("attackdamage") || key.equals("attack_damage")) {
			Attribute found = valueOfAttribute("GENERIC_ATTACK_DAMAGE", "ATTACK_DAMAGE");
			if (found != null) {
				return found;
			}
		} else if (key.equals("attackspeed") || key.equals("attack_speed")) {
			Attribute found = valueOfAttribute("GENERIC_ATTACK_SPEED", "ATTACK_SPEED");
			if (found != null) {
				return found;
			}
		} else if (key.equals("health") || key.equals("maxhealth") || key.equals("max_health")) {
			Attribute found = valueOfAttribute("GENERIC_MAX_HEALTH", "MAX_HEALTH");
			if (found != null) {
				return found;
			}
		} else if (key.equals("armor")) {
			Attribute found = valueOfAttribute("GENERIC_ARMOR", "ARMOR");
			if (found != null) {
				return found;
			}
		} else if (key.equals("toughness") || key.equals("armortoughness") || key.equals("armor_toughness")) {
			Attribute found = valueOfAttribute("GENERIC_ARMOR_TOUGHNESS", "ARMOR_TOUGHNESS");
			if (found != null) {
				return found;
			}
		} else if (key.equals("knockbackresistance") || key.equals("knockback_resistance")) {
			Attribute found = valueOfAttribute("GENERIC_KNOCKBACK_RESISTANCE", "KNOCKBACK_RESISTANCE");
			if (found != null) {
				return found;
			}
		} else if (key.equals("movementspeed") || key.equals("movement_speed") || key.equals("movespeed")) {
			Attribute found = valueOfAttribute("GENERIC_MOVEMENT_SPEED", "MOVEMENT_SPEED");
			if (found != null) {
				return found;
			}
		} else if (key.equals("luck")) {
			Attribute found = valueOfAttribute("GENERIC_LUCK", "LUCK");
			if (found != null) {
				return found;
			}
		} else if (key.equals("attackknockback") || key.equals("attack_knockback")) {
			Attribute found = valueOfAttribute("GENERIC_ATTACK_KNOCKBACK", "ATTACK_KNOCKBACK");
			if (found != null) {
				return found;
			}
		} else if (key.equals("flyingspeed") || key.equals("flying_speed")) {
			Attribute found = valueOfAttribute("GENERIC_FLYING_SPEED", "FLYING_SPEED");
			if (found != null) {
				return found;
			}
		} else if (key.equals("followrange") || key.equals("follow_range")) {
			Attribute found = valueOfAttribute("GENERIC_FOLLOW_RANGE", "FOLLOW_RANGE");
			if (found != null) {
				return found;
			}
		}
		
		String enumName = key.toUpperCase(Locale.ENGLISH);
		Attribute direct = valueOfAttribute(enumName, "GENERIC_" + enumName);
		if (direct != null) {
			return direct;
		}
		
		try {
			Attribute[] values = Attribute.values();
			for (int i = 0; i < values.length; i++) {
				Attribute attr = values[i];
				if (normalize(attr.name()).equals(key) || normalize(attr.name()).equals("generic_" + key)) {
					return attr;
				}
			}
		} catch (Throwable t) {
			Debug.send("[AttributeUtil] Could not list attributes: " + t.getMessage());
		}
		
		return null;
	}
	
	/**
	 * Resolves a player provided operation name.
	 * @param name The player argument. Null uses ADD_NUMBER / ADD_VALUE.
	 * @return The matching operation, or null if it is unknown.
	 */
	public static AttributeModifier.Operation getOperation(String name) {
		if (name == null || name.isEmpty()) {
			AttributeModifier.Operation fallback = valueOfOperation("ADD_NUMBER", "ADD_VALUE");
			return fallback;
		}
		
		String key = normalize(name);
		if (key.equals("add") || key.equals("add_number") || key.equals("addnumber")
				|| key.equals("add_value") || key.equals("addvalue") || key.equals("number")) {
			return valueOfOperation("ADD_NUMBER", "ADD_VALUE");
		} else if (key.equals("multiply") || key.equals("add_scalar") || key.equals("addscalar")
				|| key.equals("scalar") || key.equals("percent") || key.equals("add_multiplied_base")
				|| key.equals("addmultipliedbase")) {
			return valueOfOperation("ADD_SCALAR", "ADD_MULTIPLIED_BASE");
		} else if (key.equals("multiply_total") || key.equals("multiplytotal") || key.equals("multiply_scalar")
				|| key.equals("multiply_scalar_1") || key.equals("multiplyscalar1")
				|| key.equals("add_multiplied_total") || key.equals("addmultipliedtotal")) {
			return valueOfOperation("MULTIPLY_SCALAR_1", "ADD_MULTIPLIED_TOTAL");
		}
		
		return valueOfOperation(key.toUpperCase(Locale.ENGLISH));
	}
	
	/**
	 * @return Attribute names for tab completion on this server.
	 */
	public static List<String> getAttributeChoices() {
		Set<String> choices = new LinkedHashSet<String>();
		for (int i = 0; i < FRIENDLY_ATTRIBUTE_CHOICES.length; i++) {
			choices.add(FRIENDLY_ATTRIBUTE_CHOICES[i]);
		}
		
		try {
			Attribute[] values = Attribute.values();
			for (int i = 0; i < values.length; i++) {
				choices.add(values[i].name().toLowerCase(Locale.ENGLISH));
			}
		} catch (Throwable t) {
			Debug.send("[AttributeUtil] Could not list attributes for tab complete: " + t.getMessage());
		}
		
		return new ArrayList<String>(choices);
	}
	
	/**
	 * Creates a main-hand attribute modifier using the API available on this server version.
	 * @param amount The modifier amount.
	 * @param operation The operation.
	 * @return The modifier, or null if it could not be created.
	 */
	public static AttributeModifier createModifier(double amount, AttributeModifier.Operation operation) {
		EquipmentSlot slot = valueOfSlot("HAND", "MAIN_HAND");
		try {
			return new AttributeModifier(UUID.randomUUID(), "epicrename", amount, operation, slot);
		} catch (NoSuchMethodError e) {
			return createModifierModern(amount, operation, slot);
		}
	}
	
	/**
	 * Adds a modifier to the item meta.
	 * @return True if the modifier was added.
	 */
	public static boolean addModifier(ItemMeta im, Attribute attribute, AttributeModifier modifier) {
		if (im == null || attribute == null || modifier == null) {
			return false;
		}
		
		try {
			return im.addAttributeModifier(attribute, modifier);
		} catch (IllegalArgumentException e) {
			Debug.send("[AttributeUtil] Could not add attribute modifier: " + e.getMessage());
			return false;
		} catch (NoSuchMethodError e) {
			Debug.send("[AttributeUtil] Attribute modifiers are not supported: " + e.getMessage());
			return false;
		}
	}
	
	/**
	 * Removes every modifier for the given attribute.
	 * @return True if at least one modifier was removed.
	 */
	public static boolean removeAttribute(ItemMeta im, Attribute attribute) {
		if (im == null || attribute == null) {
			return false;
		}
		
		try {
			Collection<AttributeModifier> existing = im.getAttributeModifiers(attribute);
			if (existing == null || existing.isEmpty()) {
				return false;
			}
			return im.removeAttributeModifier(attribute);
		} catch (NoSuchMethodError e) {
			Debug.send("[AttributeUtil] Attribute modifiers are not supported: " + e.getMessage());
			return false;
		}
	}
	
	/**
	 * Removes every attribute modifier from the item.
	 * @return True if modifiers were present and cleared.
	 */
	public static boolean clearModifiers(ItemMeta im) {
		if (im == null) {
			return false;
		}
		
		try {
			if (!hasModifiers(im)) {
				return false;
			}
			im.setAttributeModifiers(null);
			return true;
		} catch (NoSuchMethodError e) {
			Debug.send("[AttributeUtil] Clearing attribute modifiers is not supported: " + e.getMessage());
			return false;
		}
	}
	
	/**
	 * @return True if the item meta has at least one attribute modifier.
	 */
	public static boolean hasModifiers(ItemMeta im) {
		if (im == null) {
			return false;
		}
		
		try {
			return im.hasAttributeModifiers();
		} catch (NoSuchMethodError e) {
			return false;
		}
	}
	
	/**
	 * @return Display lines for every modifier on the item using the given template. Empty if none.
	 */
	public static List<String> listModifiers(ItemMeta im, String template) {
		List<String> lines = new ArrayList<String>();
		if (im == null) {
			return lines;
		}
		
		try {
			Multimap<Attribute, AttributeModifier> map = im.getAttributeModifiers();
			if (map == null || map.isEmpty()) {
				return lines;
			}
			
			for (Attribute attribute : map.keySet()) {
				Collection<AttributeModifier> mods = map.get(attribute);
				if (mods == null) {
					continue;
				}
				for (AttributeModifier modifier : mods) {
					lines.add(formatModifierLine(template, attribute, modifier));
				}
			}
		} catch (NoSuchMethodError e) {
			Debug.send("[AttributeUtil] Listing attribute modifiers is not supported: " + e.getMessage());
		}
		
		return lines;
	}
	
	/**
	 * Formats a single modifier for chat output.
	 * Placeholders are filled by the caller from this string:
	 * attribute, amount, operation, slot.
	 */
	public static String formatModifierLine(String template, Attribute attribute, AttributeModifier modifier) {
		String line = template;
		line = line.replace("{attribute}", friendlyAttributeName(attribute));
		line = line.replace("{amount}", formatAmount(modifier.getAmount()));
		line = line.replace("{operation}", friendlyOperationName(modifier.getOperation()));
		line = line.replace("{slot}", friendlySlotName(modifier));
		return line;
	}
	
	public static String friendlyAttributeName(Attribute attribute) {
		if (attribute == null) {
			return "unknown";
		}
		return attribute.name().toLowerCase(Locale.ENGLISH);
	}
	
	public static String friendlyOperationName(AttributeModifier.Operation operation) {
		if (operation == null) {
			return "unknown";
		}
		return operation.name().toLowerCase(Locale.ENGLISH);
	}
	
	private static String friendlySlotName(EquipmentSlot slot) {
		if (slot == null) {
			return "mainhand";
		}
		if (slot.name().equals("HAND") || slot.name().equals("MAIN_HAND")) {
			return "mainhand";
		} else if (slot.name().equals("OFF_HAND") || slot.name().equals("OFFHAND")) {
			return "offhand";
		}
		return slot.name().toLowerCase(Locale.ENGLISH);
	}
	
	public static String formatAmount(double amount) {
		if (amount > 0) {
			return "+" + stripTrailingZeros(amount);
		}
		return stripTrailingZeros(amount);
	}
	
	private static String friendlySlotName(AttributeModifier modifier) {
		try {
			return friendlySlotName(modifier.getSlot());
		} catch (NoSuchMethodError e) {
			return "unknown";
		}
	}
	
	private static String stripTrailingZeros(double amount) {
		String raw = Double.toString(amount);
		if (raw.contains("E") || raw.contains("e")) {
			return raw;
		}
		if (raw.indexOf('.') >= 0) {
			while (raw.endsWith("0")) {
				raw = raw.substring(0, raw.length() - 1);
			}
			if (raw.endsWith(".")) {
				raw = raw.substring(0, raw.length() - 1);
			}
		}
		return raw;
	}
	
	private static String normalize(String name) {
		return name.toLowerCase(Locale.ENGLISH).replace("-", "_").replace(".", "_").replace(" ", "_");
	}
	
	private static Attribute valueOfAttribute(String... names) {
		for (int i = 0; i < names.length; i++) {
			try {
				return Attribute.valueOf(names[i]);
			} catch (IllegalArgumentException e) {
				// Try the next name.
			} catch (NoSuchMethodError e) {
				return null;
			}
		}
		return null;
	}
	
	private static AttributeModifier.Operation valueOfOperation(String... names) {
		for (int i = 0; i < names.length; i++) {
			try {
				return AttributeModifier.Operation.valueOf(names[i]);
			} catch (IllegalArgumentException e) {
				// Try the next name.
			} catch (NoSuchMethodError e) {
				return null;
			}
		}
		return null;
	}
	
	private static EquipmentSlot valueOfSlot(String... names) {
		for (int i = 0; i < names.length; i++) {
			try {
				return EquipmentSlot.valueOf(names[i]);
			} catch (IllegalArgumentException e) {
				// Try the next name.
			}
		}
		return null;
	}
	
	private static AttributeModifier createModifierModern(double amount, AttributeModifier.Operation operation, EquipmentSlot slot) {
		try {
			Class<?> namespacedKeyClass = Class.forName("org.bukkit.NamespacedKey");
			Object key = namespacedKeyClass.getConstructor(String.class, String.class)
					.newInstance("epicrename", UUID.randomUUID().toString().replace("-", "").substring(0, 16));
			
			Class<?> slotGroupClass = Class.forName("org.bukkit.inventory.EquipmentSlotGroup");
			Object slotGroup;
			if (slot == null) {
				slotGroup = slotGroupClass.getField("ANY").get(null);
			} else {
				try {
					slotGroup = slotGroupClass.getMethod("of", EquipmentSlot.class).invoke(null, slot);
				} catch (Exception ex) {
					slotGroup = slotGroupClass.getField("ANY").get(null);
				}
			}
			
			Constructor<?> ctor = AttributeModifier.class.getConstructor(namespacedKeyClass, double.class,
					AttributeModifier.Operation.class, slotGroupClass);
			return (AttributeModifier) ctor.newInstance(key, amount, operation, slotGroup);
		} catch (Throwable t) {
			Debug.send("[AttributeUtil] Could not create attribute modifier: " + t.getMessage());
			return null;
		}
	}
}
