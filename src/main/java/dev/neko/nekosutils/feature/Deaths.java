package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.config.Settings;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;

public final class Deaths {
	/** Dropped items last five minutes once their chunk is loaded, so the line stays up a bit longer than that. */
	private static final long SHOW_MILLIS = 10 * 60 * 1000;

	private static boolean dead;
	private static BlockPos pos;
	private static ResourceKey<Level> dimension;
	private static long time;

	private Deaths() {
	}

	public static void tick(LocalPlayer player) {
		boolean deadNow = player.isDeadOrDying();
		if (deadNow && !dead) {
			if (Settings.POPS_RESET.on()) {
				TotemPops.clear();
			}
			if (Settings.DEATH.on()) {
				pos = player.blockPosition();
				dimension = player.level().dimension();
				time = Util.getMillis();
				String text = pos.getX() + " " + pos.getY() + " " + pos.getZ();
				Component message = Component.literal("You died at ")
						.append(Component.literal(text).withStyle(style -> style.withColor(ChatFormatting.GREEN)
								.withClickEvent(new ClickEvent.CopyToClipboard(text))
								.withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.copy.click")))))
						.append(" in " + dimensionName());
				Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(message);
			}
		}
		dead = deadNow;
	}

	public static void leave() {
		dead = false;
		pos = null;
	}

	/** The line on the coordinates display, until you are back or it is old. */
	public static Optional<Component> line(LocalPlayer player) {
		if (pos == null || !Settings.DEATH.on() || player.isDeadOrDying()) {
			return Optional.empty();
		}
		boolean here = player.level().dimension() == dimension;
		if (Util.getMillis() - time > SHOW_MILLIS || here && player.blockPosition().closerThan(pos, 5)) {
			pos = null;
			return Optional.empty();
		}
		String text = "Died at: " + pos.getX() + " " + pos.getY() + " " + pos.getZ();
		return Optional.of(Component.literal(here ? text : text + " (" + dimensionName() + ")").withStyle(ChatFormatting.RED));
	}

	private static String dimensionName() {
		return dimension == Level.OVERWORLD ? "the Overworld"
				: dimension == Level.NETHER ? "the Nether"
				: dimension == Level.END ? "the End"
				: dimension.identifier().toString();
	}
}
