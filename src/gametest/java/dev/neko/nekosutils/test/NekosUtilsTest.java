package dev.neko.nekosutils.test;

import dev.neko.nekosutils.config.Category;
import dev.neko.nekosutils.config.Setting;
import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.feature.ChatTools;
import dev.neko.nekosutils.feature.HitColor;
import dev.neko.nekosutils.feature.Keys;
import dev.neko.nekosutils.feature.TotemPops;
import dev.neko.nekosutils.hud.HudWidget;
import dev.neko.nekosutils.hud.HudWidgets;
import dev.neko.nekosutils.screen.HudEditorScreen;
import dev.neko.nekosutils.screen.MenuScreen;
import dev.neko.nekosutils.screen.SettingsScreen;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Goes through every feature once. Failures throw, and the looks are checked with the screenshots. */
public class NekosUtilsTest implements FabricClientGameTest {
	private static final int SETTLE = 5;

	private RemotePlayer other;

	@Override
	public void runTest(ClientGameTestContext context) {
		context.runOnClient(minecraft -> minecraft.options.framerateLimit().set(30));
		context.getInput().resizeWindow(1280, 720);
		logic(context);
		screens(context);
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			context.waitTicks(40);
			// Everything on, so every hook runs.
			context.runOnClient(minecraft -> {
				Settings.ALL.stream().filter(Setting.Bool.class::isInstance).map(Setting.Bool.class::cast)
						.filter(setting -> setting != Settings.ARMOR_VERTICAL && setting != Settings.FULLBRIGHT && setting != Settings.HIT_COLOR)
						.forEach(setting -> setting.set(true));
			});
			hud(context, server);
			items(context, server);
			fighting(context, server);
			view(context, server);
			death(context, server);
		}
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError(what);
		}
	}

	private static void shot(ClientGameTestContext context, String name) {
		context.waitTicks(SETTLE);
		context.takeScreenshot(name);
	}

	/** Saves the last frame as it was shown. The other way of taking screenshots leaves out the hitbox lines. */
	private static void frame(ClientGameTestContext context, String name) {
		context.runOnClient(minecraft -> net.minecraft.client.Screenshot.takeScreenshot(minecraft.gameRenderer.mainRenderTarget(), image -> {
			try (image) {
				image.writeToFile(minecraft.gameDirectory.toPath().resolve("screenshots").resolve("frame-" + name + ".png"));
			} catch (java.io.IOException e) {
				throw new java.io.UncheckedIOException(e);
			}
		}));
		context.waitTicks(3);
	}

	private static void logic(ClientGameTestContext context) {
		check(Setting.Color.parse("#FF8000") == 0xFF8000 && Setting.Color.parse("#12") == null, "color codes");
		context.runOnClient(minecraft -> {
			check(Keys.ALL.stream().allMatch(KeyMapping::isUnbound), "keys start unbound");
			HudWidget widget = HudWidgets.ALL.get(0);
			widget.moveTo(5, 7, 400, 300);
			check(widget.x(400) == 5 && widget.y(300) == 7, "widget stays where it was put");
			check(widget.x(800) == 5, "widget keeps its distance to the edge");
			widget.reset();

			Settings.HURT_CAM.set(30);
			Settings.save();
			Settings.HURT_CAM.set(100);
			Settings.load();
			check(Settings.HURT_CAM.get() == 30, "settings are saved and loaded");
			Settings.HURT_CAM.set(Settings.HURT_CAM.def);
			Settings.save();

			String name = minecraft.getUser().getName();
			Settings.HIGHLIGHT_WORDS.set("diamond");
			check(colored(ChatTools.decorate(Component.literal("<" + name + "> hi"))).isEmpty(), "own name tag is not highlighted");
			check(colored(ChatTools.decorate(Component.literal("<Bob> hi " + name + "!"))).equals(name), "name is highlighted");
			check(colored(ChatTools.decorate(Component.literal("diamonds and Diamond"))).equals("Diamond"), "whole words only");
			Settings.HIGHLIGHT_WORDS.set(Settings.HIGHLIGHT_WORDS.def);
		});
	}

	private static String colored(Component message) {
		StringBuilder text = new StringBuilder();
		message.visit((style, part) -> {
			if (style.getColor() != null && style.getColor().getValue() == Settings.HIGHLIGHT_COLOR.get()) {
				text.append(part);
			}
			return java.util.Optional.empty();
		}, net.minecraft.network.chat.Style.EMPTY);
		return text.toString();
	}

	private static void screens(ClientGameTestContext context) {
		context.setScreen(() -> new OptionsScreen(null, net.minecraft.client.Minecraft.getInstance().options, false));
		shot(context, "options");
		context.clickScreenButton("Nekos Utils...");
		context.waitForScreen(MenuScreen.class);
		shot(context, "menu");
		for (Category category : Category.values()) {
			context.setScreen(() -> new SettingsScreen(null, category));
			shot(context, "settings-" + category.name().toLowerCase(java.util.Locale.ROOT));
		}
		context.setScreen(() -> new SettingsScreen(null, null));
		context.waitTicks(SETTLE);
		context.getInput().typeChars("zoom");
		shot(context, "settings-search");

		// The positions belong to the 1280x720 test window.
		context.setScreen(() -> new SettingsScreen(null, Category.PVP));
		click(context, 811, 524);
		check(context.computeOnClient(minecraft -> minecraft.gui.screen().getTitle().getString().equals("Shield: Raising Color")), "color screen opens");
		context.runOnClient(minecraft -> Settings.SHIELD_RAISING.set(0x40FF80));
		context.runOnClient(minecraft -> minecraft.gui.screen().resize(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight()));
		shot(context, "color");
		context.clickScreenButton("controls.reset");
		check(Settings.SHIELD_RAISING.isDefault(), "color resets");
		context.clickScreenButton("gui.done");
		context.waitForScreen(SettingsScreen.class);

		context.setScreen(() -> new SettingsScreen(null, Category.KEYS));
		click(context, 811, 327);
		context.getInput().pressKey(InputConstants.KEY_V);
		context.waitTicks(2);
		check(Keys.ZOOM.getTranslatedKeyMessage().getString().equals("V"), "key can be bound");
		shot(context, "key-bound");
		click(context, 811, 327);
		context.getInput().pressKey(InputConstants.KEY_ESCAPE);
		context.waitTicks(2);
		check(Keys.ZOOM.isUnbound(), "escape clears the key");
		context.setScreen(() -> null);
	}

	private static void click(ClientGameTestContext context, int x, int y) {
		context.waitTicks(SETTLE);
		context.getInput().setCursorPos(x, y);
		context.waitTicks(1);
		context.getInput().pressMouse(0);
		context.waitTicks(2);
	}

	private static void hud(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("advancement grant @a everything");
		server.runCommand("recipe give @a *");
		context.waitTicks(200);
		server.runCommand("time set 1000");
		server.runCommand("gamemode survival @a");
		server.runCommand("item replace entity @a armor.head with netherite_helmet[damage=20]");
		server.runCommand("item replace entity @a armor.chest with diamond_chestplate[damage=500]");
		server.runCommand("item replace entity @a armor.legs with iron_leggings[damage=100]");
		server.runCommand("item replace entity @a armor.feet with netherite_boots");
		server.runCommand("item replace entity @a hotbar.0 with diamond_sword[damage=1555]");
		server.runCommand("item replace entity @a hotbar.1 with golden_carrot 12");
		server.runCommand("item replace entity @a hotbar.2 with ender_pearl 16");
		server.runCommand("item replace entity @a hotbar.3 with end_crystal 64");
		server.runCommand("item replace entity @a hotbar.4 with totem_of_undying");
		server.runCommand("item replace entity @a hotbar.5 with splash_potion[potion_contents={potion:\"minecraft:strong_healing\"}]");
		server.runCommand("item replace entity @a hotbar.6 with splash_potion[potion_contents={potion:\"minecraft:strong_healing\"}]");
		server.runCommand("item replace entity @a hotbar.7 with potion[potion_contents={potion:\"minecraft:swiftness\"}]");
		server.runCommand("item replace entity @a hotbar.8 with shulker_box[container=[{slot:0,item:{id:\"diamond\",count:12}},{slot:13,item:{id:\"ender_pearl\",count:16}},{slot:26,item:{id:\"elytra\"}}]]");
		server.runCommand("item replace entity @a weapon.offhand with shield");
		server.runCommand("effect give @a speed 90 1");
		server.runCommand("effect give @a fire_resistance infinite");
		server.runCommand("effect give @a slowness 700 0");
		server.runCommand("effect give @a hunger 2 60");
		context.waitTicks(80);
		context.runOnClient(minecraft -> {
			minecraft.gui.hud.getChat().addClientSystemMessage(Component.literal("<Bob> hey " + minecraft.getUser().getName() + ", nice mod"));
			minecraft.player.getInventory().setSelectedSlot(0);
		});
		shot(context, "hud");
		context.runOnClient(minecraft -> minecraft.player.getInventory().setSelectedSlot(1));
		shot(context, "hud-food");
		context.setScreen(() -> new HudEditorScreen(null));
		shot(context, "editor");
		HudWidget armor = HudWidgets.ALL.get(0);
		int[] at = context.computeOnClient(minecraft -> new int[] {armor.x(minecraft.getWindow().getGuiScaledWidth()),
				armor.y(minecraft.getWindow().getGuiScaledHeight()), (int) minecraft.getWindow().getGuiScale()});
		context.getInput().setCursorPos((at[0] + 5) * at[2], (at[1] + 5) * at[2]);
		context.waitTicks(1);
		context.getInput().holdMouse(0);
		context.waitTicks(1);
		context.getInput().setCursorPos(60 * at[2], 100 * at[2]);
		context.waitTicks(1);
		context.getInput().setCursorPos(3 * at[2], 120 * at[2]);
		context.waitTicks(2);
		shot(context, "editor-drag");
		context.getInput().releaseMouse(0);
		context.waitTicks(1);
		context.getInput().scroll(1);
		context.waitTicks(1);
		context.runOnClient(minecraft -> {
			check(armor.x(minecraft.getWindow().getGuiScaledWidth()) == 0, "dragging snaps to the edge");
			check(armor.scale == 110, "scrolling changes the size");
		});
		shot(context, "editor-hover");
		int[] cross = context.computeOnClient(minecraft -> new int[] {armor.x(minecraft.getWindow().getGuiScaledWidth()) + armor.width(),
				armor.y(minecraft.getWindow().getGuiScaledHeight()) - 2});
		// The x reaches past the widget, so go there from the inside like a real mouse.
		context.getInput().setCursorPos((cross[0] - 5) * at[2], (cross[1] + 8) * at[2]);
		context.waitTicks(2);
		context.getInput().setCursorPos((cross[0] + 1) * at[2], cross[1] * at[2]);
		shot(context, "editor-cross");
		context.getInput().pressMouse(0);
		context.waitTicks(2);
		context.runOnClient(minecraft -> {
			check(!Settings.ARMOR.on(), "the x removes a part");
			Settings.CLOCK.set(false);
		});
		shot(context, "editor-removed");
		context.clickScreenButton("Add...");
		shot(context, "editor-add");
		context.clickScreenButton("+ Armor HUD");
		context.clickScreenButton("+ Clock");
		context.runOnClient(minecraft -> {
			check(Settings.ARMOR.on() && Settings.CLOCK.on(), "the add list brings parts back");
			check(armor.x(minecraft.getWindow().getGuiScaledWidth()) == 0 && armor.scale == 110, "a removed part keeps its place and size");
		});
		context.setScreen(() -> null);
		context.runOnClient(minecraft -> {
			Settings.ARMOR_VERTICAL.set(true);
			HudWidgets.ALL.get(0).moveTo(0, 100, minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
			HudWidgets.ALL.get(0).scale = 150;
			minecraft.options.guiScale().set(2);
			minecraft.resizeGui();
		});
		shot(context, "hud-moved");
		context.runOnClient(minecraft -> {
			Settings.ARMOR_VERTICAL.set(false);
			HudWidgets.ALL.get(0).reset();
			minecraft.options.guiScale().set(0);
			minecraft.resizeGui();
		});
	}

	private static void items(ClientGameTestContext context, TestServerContext server) {
		context.setScreen(() -> new InventoryScreen(net.minecraft.client.Minecraft.getInstance().player));
		context.waitTicks(SETTLE);
		// The slot of the ninth hotbar item, then the food.
		hover(context, 8, 0, "tooltip-shulker");
		hover(context, 1, 0, "tooltip-food");
		context.setScreen(() -> null);

		context.runOnClient(minecraft -> minecraft.player.getInventory().setSelectedSlot(2));
		context.waitTicks(2);
		context.getInput().pressKey(options -> options.keyUse);
		shot(context, "cooldown");
		int before = context.computeOnClient(minecraft -> minecraft.player.getInventory().getSelectedSlot());
		context.getInput().scroll(1);
		context.waitTicks(2);
		check(before == context.computeOnClient(minecraft -> minecraft.player.getInventory().getSelectedSlot()), "scroll wheel is locked");
		context.runOnClient(minecraft -> Settings.NO_SCROLL.set(false));
		context.getInput().scroll(1);
		context.waitTicks(2);
		check(before != context.computeOnClient(minecraft -> minecraft.player.getInventory().getSelectedSlot()), "scroll wheel works again");
	}

	private static void hover(ClientGameTestContext context, int column, int row, String name) {
		double[] at = context.computeOnClient(minecraft -> {
			double scale = minecraft.getWindow().getGuiScale();
			int left = (minecraft.getWindow().getGuiScaledWidth() - 176) / 2;
			int top = (minecraft.getWindow().getGuiScaledHeight() - 166) / 2;
			return new double[] {(left + 16 + column * 18) * scale, (top + 150 + row * 18) * scale};
		});
		context.getInput().setCursorPos(at[0], at[1]);
		shot(context, name);
	}

	private void fighting(ClientGameTestContext context, TestServerContext server) {
		// The pearl from the cooldown check moves the player when it lands.
		context.waitTicks(80);
		context.runOnClient(minecraft -> {
			minecraft.player.setYRot(0);
			minecraft.player.setXRot(10);
			minecraft.player.getInventory().setSelectedSlot(0);
			other = new RemotePlayer(minecraft.level, new GameProfile(UUID.nameUUIDFromBytes(new byte[] {1}), "Bob"));
			other.setId(999999);
			other.snapTo(minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ() + 2.5, 180, 0);
			other.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
			minecraft.level.addEntity(other);
			for (int i = 0; i < 4; i++) {
				minecraft.getConnection().handleEntityEvent(new ClientboundEntityEventPacket(other, EntityEvent.PROTECTED_FROM_DEATH));
			}
			check(TotemPops.tag(other.getName(), other.getUUID()).getString().equals("Bob -4"), "pops are counted");
			minecraft.debugEntries.setStatus(net.minecraft.client.gui.components.debug.DebugScreenEntries.ENTITY_HITBOXES,
					net.minecraft.client.gui.components.debug.DebugScreenEntryStatus.ALWAYS_ON);
		});
		context.waitTicks(60);
		context.runOnClient(minecraft -> check(minecraft.crosshairPickEntity == other, "looking at " + minecraft.crosshairPickEntity + " from " + minecraft.player.position() + ", other at " + other.position()));
		frame(context, "fight");
		context.runOnClient(minecraft -> minecraft.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
		context.waitTicks(SETTLE);
		frame(context, "fight-behind");
		context.runOnClient(minecraft -> minecraft.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
		context.runOnClient(minecraft -> {
			Settings.HIT_COLOR.set(true);
			Settings.HIT_COLOR_COLOR.set(0x3050FF);
			HitColor.apply();
			other.hurtTime = 10;
			other.hurtDuration = 10;
		});
		context.waitTicks(1);
		context.takeScreenshot("hit-color");

		context.runOnClient(minecraft -> minecraft.level.removeEntity(other.getId(), net.minecraft.world.entity.Entity.RemovalReason.DISCARDED));
		context.runOnClient(minecraft -> minecraft.player.getCooldowns().addCooldown(minecraft.player.getOffhandItem(), 100));
		shot(context, "shield-disabled");
		context.waitTicks(100);
		context.getInput().holdKey(options -> options.keyUse);
		context.waitTicks(2);
		context.takeScreenshot("shield-raising");
		context.waitTicks(10);
		context.takeScreenshot("shield-up");
		context.getInput().releaseKey(options -> options.keyUse);
	}

	private static void view(ClientGameTestContext context, TestServerContext server) {
		context.runOnClient(minecraft -> {
			Keys.ZOOM.setKey(InputConstants.Type.KEYSYM.getOrCreate(InputConstants.KEY_C));
			KeyMapping.resetMapping();
		});
		context.getInput().holdKey(InputConstants.KEY_C);
		context.waitTicks(15);
		context.takeScreenshot("zoom");
		context.getInput().releaseKey(InputConstants.KEY_C);

		server.runCommand("time set 18000");
		context.waitTicks(25);
		context.takeScreenshot("night");
		context.runOnClient(minecraft -> Settings.FULLBRIGHT.set(true));
		shot(context, "night-fullbright");
		server.runCommand("time set 1000");

		server.runCommand("effect clear @a");
		context.runOnClient(minecraft -> Settings.FIRE.set(60));
		server.runCommand("execute at @a run setblock ~ ~ ~ fire");
		context.waitTicks(35);
		context.takeScreenshot("fire");
		server.runCommand("execute at @a run fill ~-1 ~ ~-1 ~1 ~ ~1 air");
		server.runCommand("effect give @a fire_resistance infinite");
	}

	private static void death(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("item replace entity @a weapon.offhand with totem_of_undying");
		context.waitTicks(20);
		context.runOnClient(minecraft -> Settings.TOTEM_SIZE.set(40));
		server.runCommand("damage @p 1000");
		context.waitTicks(22);
		context.takeScreenshot("totem-small");
		context.runOnClient(minecraft -> check(TotemPops.tag(Component.literal("me"), minecraft.player.getUUID()).getString().equals("me -1"), "own pop is counted"));
		context.waitTicks(40);
		server.runCommand("effect clear @a");
		context.waitTicks(5);
		context.getInput().holdKey(options -> options.keyShift);
		shot(context, "low-health");
		context.getInput().releaseKey(options -> options.keyShift);
		server.runCommand("clear @a");
		server.runCommand("gamerule immediate_respawn true");
		context.waitTicks(5);
		server.runCommand("kill @a");
		context.waitTicks(40);
		context.runOnClient(minecraft -> {
			check(TotemPops.tag(Component.literal("me"), minecraft.player.getUUID()).getString().equals("me"), "pops reset on death");
			if (minecraft.player.isDeadOrDying()) {
				minecraft.player.respawn();
				minecraft.gui.setScreen(null);
			}
		});
		context.waitTicks(20);
		server.runCommand("tp @a ~40 ~20 ~");
		context.waitTicks(20);
		context.takeScreenshot("after-death");
	}
}
