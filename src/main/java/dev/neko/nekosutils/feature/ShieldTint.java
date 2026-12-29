package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.config.Settings;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.BlocksAttacks;

public final class ShieldTint {
	public static final int NONE = -1;
	/** The color for the shield that is being drawn right now. */
	public static int current = NONE;

	private ShieldTint() {
	}

	public static int own(LocalPlayer player, ItemStack stack) {
		if (!(stack.getItem() instanceof ShieldItem)) {
			return NONE;
		}
		if (Settings.SHIELD_COLORS.on() && player.getCooldowns().isOnCooldown(stack)) {
			return Settings.SHIELD_DISABLED.opaque();
		}
		boolean using = player.isUsingItem() && player.getItemInHand(player.getUsedItemHand()) == stack;
		return raising(stack, using ? player.getTicksUsingItem() + 1 : 0);
	}

	/** Pass 0 ticks when the item is not in use. */
	public static int raising(ItemStack stack, float ticksUsed) {
		if (!Settings.SHIELD_COLORS.on() || ticksUsed <= 0 || !(stack.getItem() instanceof ShieldItem)) {
			return NONE;
		}
		BlocksAttacks blocking = stack.get(DataComponents.BLOCKS_ATTACKS);
		return blocking != null && ticksUsed <= blocking.blockDelayTicks() ? Settings.SHIELD_RAISING.opaque() : NONE;
	}
}
