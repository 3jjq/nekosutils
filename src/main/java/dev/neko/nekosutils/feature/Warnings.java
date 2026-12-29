package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.hud.HudWidgets;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public final class Warnings {
	private static int lastDamage = -1;
	private static float lastHealth;

	private Warnings() {
	}

	public static void tick(LocalPlayer player) {
		ItemStack tool = player.getMainHandItem();
		int damage = tool.isDamageableItem() ? tool.getDamageValue() : -1;
		// Repeats on every use of a worn tool, and also when switching to one.
		if (damage != lastDamage && Settings.TOOL_WARNING.on() && HudWidgets.isLow(tool)) {
			int left = tool.getMaxDamage() - damage;
			Minecraft.getInstance().gui.hud.setOverlayMessage(Component.empty().append(tool.getHoverName())
					.append(" is about to break! (" + left + " left)").withStyle(ChatFormatting.RED), false);
		}
		lastDamage = damage;

		float health = player.getHealth() + player.getAbsorptionAmount();
		if (health < lastHealth && Settings.HEALTH.on() && Settings.HEALTH_SOUND.on() && HudWidgets.lowHealth(player)) {
			ping();
		}
		lastHealth = health;
	}

	public static void ping() {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1, 0.25F));
	}
}
