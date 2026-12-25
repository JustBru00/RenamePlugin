package com.gmail.justbru00.epic.rename.listeners.v3;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import com.gmail.justbru00.epic.rename.utils.v3.ItemMetaClipboard;

/**
 * ISSUE #175
 * Clears copy/paste clipboard data when a player leaves.
 * @author Justin Brubaker
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
public class ClipboardCleanupListener implements Listener {

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		ItemMetaClipboard.clear(e.getPlayer());
	}
}
