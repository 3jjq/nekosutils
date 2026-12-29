package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.NekosUtils;
import dev.neko.nekosutils.config.Settings;
import com.google.common.collect.Ordering;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

/** Details drawn on top of vanilla HUD parts. The positions match the vanilla ones. */
public final class Overlays {
	private static final Minecraft MC = Minecraft.getInstance();
	private static final Identifier FOOD_FULL = Identifier.withDefaultNamespace("hud/food_full");
	private static final Identifier FOOD_HALF = Identifier.withDefaultNamespace("hud/food_half");
	private static final Identifier SATURATION_FULL = NekosUtils.id("hud/saturation_full");
	private static final Identifier SATURATION_HALF = NekosUtils.id("hud/saturation_half");

	private Overlays() {
	}

	public static void effects(GuiGraphicsExtractor g) {
		if (MC.player == null || MC.gui.screen() != null && MC.gui.screen().showsActiveEffects()) {
			return;
		}
		int good = 0;
		int bad = 0;
		for (MobEffectInstance effect : Ordering.natural().reverse().sortedCopy(MC.player.getActiveEffects())) {
			if (!effect.showIcon()) {
				continue;
			}
			boolean beneficial = effect.getEffect().value().isBeneficial();
			int x = g.guiWidth() - 25 * (beneficial ? ++good : ++bad);
			int y = (MC.isDemo() ? 16 : 1) + (beneficial ? 0 : 26);
			if (Settings.EFFECT_LEVELS.on() && effect.getAmplifier() > 0) {
				String level = String.valueOf(effect.getAmplifier() + 1);
				g.text(MC.font, level, x + 22 - MC.font.width(level), y + 3, -1);
			}
			if (Settings.EFFECT_TIMERS.on()) {
				String time = effect.isInfiniteDuration() ? "∞" : time(effect.getDuration());
				g.text(MC.font, time, x + 12 - MC.font.width(time) / 2, y + 15, -1);
			}
		}
	}

	/** Kept to four characters so it fits the icon. */
	static String time(int ticks) {
		int seconds = Mth.ceil(ticks / 20F);
		if (seconds < 60) {
			return seconds + "s";
		}
		int minutes = seconds / 60;
		return minutes < 10 ? String.format(Locale.ROOT, "%d:%02d", minutes, seconds % 60)
				: minutes < 60 ? minutes + "m" : minutes / 60 + "h";
	}

	public static void food(GuiGraphicsExtractor g) {
		LocalPlayer player = MC.player;
		if (player == null || MC.gameMode == null || !MC.gameMode.canHurtPlayer()) {
			return;
		}
		FoodData data = player.getFoodData();
		int food = data.getFoodLevel();
		float saturation = data.getSaturationLevel();
		if (Settings.FOOD_PREVIEW.on()) {
			FoodProperties held = player.getMainHandItem().get(DataComponents.FOOD);
			if (held == null) {
				held = player.getOffhandItem().get(DataComponents.FOOD);
			}
			if (held != null && player.canEat(held.canAlwaysEat())) {
				int after = Math.min(20, food + held.nutrition());
				float pulse = 0.55F + 0.3F * Mth.sin(Util.getMillis() / 250F);
				icons(g, FOOD_FULL, FOOD_HALF, food, after, ARGB.white(pulse));
				if (Settings.SATURATION.on()) {
					float saturationAfter = Math.min(after, saturation + held.saturation());
					icons(g, SATURATION_FULL, SATURATION_HALF, Mth.ceil(saturation), Mth.ceil(saturationAfter), ARGB.white(pulse));
				}
			}
		}
		if (Settings.SATURATION.on()) {
			icons(g, SATURATION_FULL, SATURATION_HALF, 0, Mth.ceil(saturation), -1);
		}
	}

	/** Draws the icons that differ between two hunger levels, which are counted in half icons. */
	private static void icons(GuiGraphicsExtractor g, Identifier full, Identifier half, int from, int to, int color) {
		for (int i = from / 2; i < 10 && i * 2 < to; i++) {
			int x = g.guiWidth() / 2 + 91 - i * 8 - 9;
			g.blitSprite(RenderPipelines.GUI_TEXTURED, i * 2 + 1 == to ? half : full, x, g.guiHeight() - 39, 9, 9, color);
		}
	}

	public static void foodTooltip(ItemStack stack, List<Component> lines) {
		FoodProperties food = stack.get(DataComponents.FOOD);
		if (food != null && Settings.FOOD_TOOLTIP.on()) {
			lines.add(Component.literal("+" + food.nutrition() + " Hunger, +" + String.format(Locale.ROOT, "%.1f", food.saturation()) + " Saturation")
					.withStyle(ChatFormatting.BLUE));
		}
	}
}
