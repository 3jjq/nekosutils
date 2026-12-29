package dev.neko.nekosutils;

import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.feature.Deaths;
import dev.neko.nekosutils.feature.Keys;
import dev.neko.nekosutils.feature.Overlays;
import dev.neko.nekosutils.feature.ShulkerPreview;
import dev.neko.nekosutils.feature.TotemPops;
import dev.neko.nekosutils.feature.Warnings;
import dev.neko.nekosutils.hud.HudWidgets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NekosUtils implements ClientModInitializer {
	public static final String MOD_ID = "nekosutils";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		Settings.load();
		Keys.register();
		ClientTickEvents.END_CLIENT_TICK.register(NekosUtils::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((listener, minecraft) -> minecraft.execute(() -> {
			TotemPops.clear();
			Deaths.leave();
		}));
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("widgets"), (g, delta) -> HudWidgets.render(g));
		HudElementRegistry.attachElementAfter(VanillaHudElements.MOB_EFFECTS, id("effects"), (g, delta) -> Overlays.effects(g));
		HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR, id("food"), (g, delta) -> Overlays.food(g));
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> Overlays.foodTooltip(stack, lines));
		ClientTooltipComponentCallback.EVENT.register(data -> data instanceof ShulkerPreview.Data shulker ? new ShulkerPreview(shulker) : null);
		LOGGER.info("Nekos Utils loaded");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void tick(Minecraft minecraft) {
		Keys.tick(minecraft);
		if (minecraft.player != null && minecraft.level != null) {
			Deaths.tick(minecraft.player);
			TotemPops.tick(minecraft.level);
			Warnings.tick(minecraft.player);
		}
	}
}
