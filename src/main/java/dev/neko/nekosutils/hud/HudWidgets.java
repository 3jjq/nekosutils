package dev.neko.nekosutils.hud;

import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.feature.Cooldowns;
import dev.neko.nekosutils.feature.Deaths;
import dev.neko.nekosutils.hud.ItemWidget.Cell;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;

public final class HudWidgets {
	private static final Minecraft MC = Minecraft.getInstance();
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT);

	// Default spots sit around the vanilla hotbar without covering it, the offhand slot or the attack indicator.
	public static final List<HudWidget> ALL = List.of(
			new ItemWidget("armor", "Armor HUD", 0.5F, 1, -163, 0, Settings.ARMOR, HudWidgets::armor, () ->
					Stream.of(Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS)
							.map(item -> durability(new ItemStack(item), Settings.ARMOR_NUMBERS.on())).toList()),
			new ItemWidget("tool", "Tool Durability", 0.5F, 1, 150, 0, Settings.TOOL, HudWidgets::tool,
					() -> List.of(durability(new ItemStack(Items.NETHERITE_SWORD), true))),
			new ItemWidget("totems", "Totem Count", 0.5F, 1, 128, 0, Settings.TOTEMS, HudWidgets::totems,
					() -> List.of(sample(Items.TOTEM_OF_UNDYING, "3"))),
			new ItemWidget("potions", "Potion Count", 1, 1, 0, 0, Settings.POTIONS, HudWidgets::potions,
					() -> List.of(new Cell(PotionContents.createItemStack(Items.SPLASH_POTION, Potions.STRONG_HEALING), "5"))),
			new ItemWidget("items", "Item Counter", 1, 1, 0, -24, Settings.ITEMS, HudWidgets::items,
					() -> List.of(sample(Items.END_CRYSTAL, "64"), sample(Items.ENDER_PEARL, "16"))),
			new ItemWidget("cooldowns", "Cooldown Timers", 0.5F, 0.5F, 0, 30, Settings.COOLDOWNS, Cooldowns::cells,
					() -> List.of(sample(Items.ENDER_PEARL, "0.8"))),
			new TextWidget("health", "Low Health Warning", 0.5F, 0.5F, 0, -40, List.of(Settings.HEALTH), HudWidgets::health,
					"❤ Low Health"),
			new TextWidget("info", "FPS, Ping & Clock", 0, 0, 2, 2, List.of(Settings.FPS, Settings.PING, Settings.CLOCK), HudWidgets::info,
					"FPS: 144", "Ping: 20 ms", "12:34"),
			new TextWidget("coords", "Coordinates", 0, 0, 2, 34, List.of(Settings.COORDS), HudWidgets::coords,
					"XYZ: 100 64 -200", "Facing: North"),
			new TextWidget("movement", "Sprint & Sneak", 1, 0, -2, 56, List.of(Settings.MOVEMENT), HudWidgets::movement,
					"Sprinting (Toggled)"));

	private HudWidgets() {
	}

	public static void render(GuiGraphicsExtractor g) {
		// The editor draws the widgets itself.
		if (MC.player == null || MC.gui.screen() instanceof dev.neko.nekosutils.screen.HudEditorScreen
				|| MC.debugEntries.isOverlayVisible()) {
			return;
		}
		for (HudWidget widget : ALL) {
			if (widget.enabled()) {
				widget.render(g, false);
			}
		}
	}

	private static Cell sample(Item item, String text) {
		return new Cell(new ItemStack(item), text);
	}

	private static Cell durability(ItemStack stack, boolean number) {
		if (!stack.isDamageableItem()) {
			return new Cell(stack, null);
		}
		int left = stack.getMaxDamage() - stack.getDamageValue();
		// The same color as the durability bar.
		return new Cell(stack, number ? String.valueOf(left) : null, 0xFF000000 | stack.getBarColor(), isLow(stack));
	}

	public static boolean isLow(ItemStack stack) {
		if (!stack.isDamageableItem()) {
			return false;
		}
		int left = stack.getMaxDamage() - stack.getDamageValue();
		return left * 100L <= (long) stack.getMaxDamage() * Settings.ARMOR_WARN.get() && Settings.ARMOR_WARN.get() > 0;
	}

	private static List<Cell> armor(LocalPlayer player) {
		List<Cell> cells = new ArrayList<>(4);
		boolean any = false;
		for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
			ItemStack stack = player.getItemBySlot(slot);
			any |= !stack.isEmpty();
			if (!stack.isEmpty() || Settings.ARMOR_EMPTY.on()) {
				cells.add(durability(stack, Settings.ARMOR_NUMBERS.on()));
			}
		}
		return any ? cells : List.of();
	}

	private static List<Cell> tool(LocalPlayer player) {
		ItemStack stack = player.getMainHandItem();
		return stack.isDamageableItem() ? List.of(durability(stack, true)) : List.of();
	}

	private static int count(LocalPlayer player, Predicate<ItemStack> filter) {
		Inventory inventory = player.getInventory();
		int count = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (filter.test(stack)) {
				count += stack.getCount();
			}
		}
		return count;
	}

	private static List<Cell> totems(LocalPlayer player) {
		int count = count(player, stack -> stack.is(Items.TOTEM_OF_UNDYING));
		return count == 0 ? List.of() : List.of(sample(Items.TOTEM_OF_UNDYING, String.valueOf(count)));
	}

	private static List<Cell> potions(LocalPlayer player) {
		List<ItemStack> kinds = new ArrayList<>();
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			boolean potion = stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION);
			if (potion && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects()
					&& kinds.stream().noneMatch(kind -> ItemStack.isSameItemSameComponents(kind, stack))) {
				kinds.add(stack);
			}
		}
		return kinds.stream()
				.map(kind -> new Cell(kind, String.valueOf(count(player, stack -> ItemStack.isSameItemSameComponents(kind, stack)))))
				.toList();
	}

	private static List<Cell> items(LocalPlayer player) {
		List<Cell> cells = new ArrayList<>();
		for (String name : Settings.ITEM_LIST.entries()) {
			Identifier id = Identifier.tryParse(name.toLowerCase(Locale.ROOT).replace(' ', '_'));
			Item item = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
			int count = item == null ? 0 : count(player, stack -> stack.is(item));
			if (count > 0) {
				cells.add(sample(item, String.valueOf(count)));
			}
		}
		return cells;
	}

	public static boolean lowHealth(LocalPlayer player) {
		return MC.gameMode != null && MC.gameMode.getPlayerMode().isSurvival() && player.isAlive()
				&& player.getHealth() + player.getAbsorptionAmount() <= Settings.HEALTH_LIMIT.get();
	}

	private static List<Component> health(LocalPlayer player) {
		if (!lowHealth(player)) {
			return List.of();
		}
		ChatFormatting color = Util.getMillis() / 300 % 2 == 0 ? ChatFormatting.RED : ChatFormatting.WHITE;
		return List.of(Component.literal("❤ Low Health").withStyle(color));
	}

	private static List<Component> info(LocalPlayer player) {
		List<Component> lines = new ArrayList<>(3);
		if (Settings.FPS.on()) {
			lines.add(Component.literal("FPS: " + MC.getFps()));
		}
		PlayerInfo info = player.connection.getPlayerInfo(player.getUUID());
		if (Settings.PING.on() && !MC.isLocalServer() && info != null) {
			lines.add(Component.literal("Ping: " + info.getLatency() + " ms"));
		}
		if (Settings.CLOCK.on()) {
			lines.add(Component.literal(LocalTime.now().format(TIME)));
		}
		return lines;
	}

	private static List<Component> coords(LocalPlayer player) {
		List<Component> lines = new ArrayList<>(5);
		BlockPos pos = player.blockPosition();
		lines.add(Component.literal("XYZ: " + pos.getX() + " " + pos.getY() + " " + pos.getZ()));
		if (Settings.COORDS_FACING.on()) {
			String facing = player.getDirection().getName();
			String axis = switch (player.getDirection()) {
				case NORTH -> "-Z";
				case SOUTH -> "+Z";
				case WEST -> "-X";
				default -> "+X";
			};
			lines.add(Component.literal("Facing: " + Character.toUpperCase(facing.charAt(0)) + facing.substring(1) + " (" + axis + ")"));
		}
		if (Settings.COORDS_BIOME.on()) {
			player.level().getBiome(pos).unwrapKey().ifPresent(key ->
					lines.add(Component.literal("Biome: ").append(Component.translatable(Util.makeDescriptionId("biome", key.identifier())))));
		}
		if (Settings.COORDS_NETHER.on()) {
			if (player.level().dimension() == Level.OVERWORLD) {
				lines.add(Component.literal("Nether: " + Math.floorDiv(pos.getX(), 8) + " " + Math.floorDiv(pos.getZ(), 8)));
			} else if (player.level().dimension() == Level.NETHER) {
				lines.add(Component.literal("Overworld: " + pos.getX() * 8 + " " + pos.getZ() * 8));
			}
		}
		Deaths.line(player).ifPresent(lines::add);
		return lines;
	}

	private static List<Component> movement(LocalPlayer player) {
		List<Component> lines = new ArrayList<>(2);
		if (player.isSprinting() || MC.options.keySprint.isDown()) {
			lines.add(status("Sprinting", MC.options.toggleSprint().get() && MC.options.keySprint.isDown()));
		}
		if (player.isShiftKeyDown()) {
			lines.add(status("Sneaking", MC.options.toggleCrouch().get()));
		}
		return lines;
	}

	private static MutableComponent status(String text, boolean toggled) {
		return Component.literal(toggled ? text + " (Toggled)" : text);
	}
}
