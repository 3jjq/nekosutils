package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.config.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

public final class Zoom {
	private static final float MIN = 1.2F;
	private static final float MAX = 50;

	private static float target;
	private static float current = 1;
	private static long lastFrame;

	private Zoom() {
	}

	private static boolean held() {
		return Keys.ZOOM.isDown() && Minecraft.getInstance().gui.screen() == null;
	}

	/** Returns whether the scroll was used for zooming. */
	public static boolean scroll(double amount) {
		if (!held() || amount == 0) {
			return false;
		}
		target = Mth.clamp(target * (amount > 0 ? 1.2F : 1 / 1.2F), MIN, MAX);
		return true;
	}

	/** Called once per frame before the field of view is used. */
	public static float apply(float fov) {
		long now = Util.getMillis();
		float seconds = Math.min(now - lastFrame, 100) / 1000F;
		lastFrame = now;
		if (!held()) {
			target = 0;
		} else if (target == 0) {
			target = Settings.ZOOM.get() / 10F;
		}
		float goal = target == 0 ? 1 : target;
		current = Settings.ZOOM_SMOOTH.on() ? Mth.lerp(1 - (float) Math.exp(-14 * seconds), current, goal) : goal;
		if (Math.abs(current - goal) < 0.005F) {
			current = goal;
		}
		return fov / current;
	}

	/** Slows the mouse down to match the zoom. */
	public static double turn(double amount) {
		return amount / current;
	}
}
