package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.hud.ItemWidget.Cell;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;

/** The game only offers cooldowns as a percentage, so the full length is remembered when one starts. */
public final class Cooldowns {
	private static final Map<Identifier, Integer> LENGTHS = new HashMap<>();

	private Cooldowns() {
	}

	public static void started(ItemCooldowns cooldowns, Identifier group, int ticks) {
		// The singleplayer server uses the same class on its own thread.
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.isSameThread() && minecraft.player != null && minecraft.player.getCooldowns() == cooldowns) {
			LENGTHS.put(group, ticks);
		}
	}

	public static List<Cell> cells(LocalPlayer player) {
		List<Cell> cells = new ArrayList<>();
		List<Identifier> seen = new ArrayList<>();
		ItemCooldowns cooldowns = player.getCooldowns();
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty() || !cooldowns.isOnCooldown(stack)) {
				continue;
			}
			Identifier group = cooldowns.getCooldownGroup(stack);
			Integer length = LENGTHS.get(group);
			if (length != null && !seen.contains(group)) {
				seen.add(group);
				float seconds = cooldowns.getCooldownPercent(stack, 0) * length / 20;
				cells.add(new Cell(stack, String.format(Locale.ROOT, seconds < 10 ? "%.1f" : "%.0f", seconds), false));
			}
		}
		return cells;
	}
}
