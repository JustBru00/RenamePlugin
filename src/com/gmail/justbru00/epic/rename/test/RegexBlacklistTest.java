package com.gmail.justbru00.epic.rename.test;

import java.util.ArrayList;
import java.util.List;

import com.gmail.justbru00.epic.rename.utils.v3.Blacklists;

/**
 * ISSUE #184
 */
public class RegexBlacklistTest {

	public static void main(String[] args) {
		if (test()) {
			System.out.println("TEST PASSED");
		} else {
			System.out.println("TEST FAILED");
		}
	}

	public static boolean test() {
		List<String> patterns = new ArrayList<String>();
		patterns.add("[^\\u0000-\\u007F]+");
		
		if (!Blacklists.matchesAnyRegex("Hello", patterns)) {
			if (Blacklists.matchesAnyRegex("Héllo", patterns)) {
				if (!Blacklists.matchesAnyRegex("Hello", new ArrayList<String>())) {
					if (!Blacklists.matchesAnyRegex("Hello", null)) {
						return true;
					}
				}
			}
		}
		
		return false;
	}
}
