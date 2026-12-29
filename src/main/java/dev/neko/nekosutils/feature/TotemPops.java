package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.config.Settings;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class TotemPops {
	private static final Map<UUID, Integer> POPS = new HashMap<>();

	private TotemPops() {
	}

	public static void popped(Entity entity) {
		if (entity instanceof Player) {
			POPS.merge(entity.getUUID(), 1, Integer::sum);
		}
	}

	public static void clear() {
		POPS.clear();
	}

	public static void tick(ClientLevel level) {
		if (Settings.POPS_RESET.on()) {
			for (Player player : level.players()) {
				if (player.isDeadOrDying()) {
					POPS.remove(player.getUUID());
				}
			}
		}
	}

	/** Adds the count to a name, or returns the name unchanged. */
	public static Component tag(Component name, UUID player) {
		Integer count = POPS.get(player);
		if (count == null || !Settings.POPS.on()) {
			return name;
		}
		ChatFormatting color = count < 3 ? ChatFormatting.GREEN : count < 6 ? ChatFormatting.YELLOW : ChatFormatting.RED;
		return Component.empty().append(name).append(Component.literal(" -" + count).withStyle(color));
	}
}
