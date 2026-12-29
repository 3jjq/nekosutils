package dev.neko.nekosutils.hud;

import dev.neko.nekosutils.config.Setting;
import dev.neko.nekosutils.config.Settings;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

public final class TextWidget extends HudWidget {
	private static final int LINE = 10;
	/** The color behind lines on the debug screen. */
	private static final int BACKGROUND = 0x90505050;

	private final List<Setting.Bool> switches;
	private final Function<LocalPlayer, List<Component>> source;
	private final List<Component> sample;
	private List<Component> lines = List.of();

	/** The widget shows while any of the switches is on. */
	public TextWidget(String id, String name, float anchorX, float anchorY, int x, int y, List<Setting.Bool> switches,
			Function<LocalPlayer, List<Component>> source, String... sample) {
		super(id, name, anchorX, anchorY, x, y);
		this.switches = switches;
		this.source = source;
		this.sample = java.util.Arrays.stream(sample).<Component>map(Component::literal).toList();
	}

	@Override
	public boolean enabled() {
		return switches.stream().anyMatch(Setting.Bool::on);
	}

	@Override
	public void toggle() {
		boolean on = !enabled();
		switches.forEach(s -> s.set(on));
		Settings.save();
	}

	@Override
	protected void update(boolean preview) {
		lines = MC.player == null ? List.of() : source.apply(MC.player);
		if (preview && lines.isEmpty()) {
			lines = sample;
		}
	}

	@Override
	protected int contentWidth() {
		return lines.stream().mapToInt(MC.font::width).max().orElse(-2) + 2;
	}

	@Override
	protected int contentHeight() {
		return lines.size() * LINE;
	}

	@Override
	protected void draw(GuiGraphicsExtractor g) {
		int width = contentWidth();
		for (int i = 0; i < lines.size(); i++) {
			Component line = lines.get(i);
			int lineWidth = MC.font.width(line);
			int x = 1 + Math.round((width - 2 - lineWidth) * anchorX);
			int y = i * LINE;
			if (Settings.TEXT_BACKGROUND.on()) {
				g.fill(x - 1, y, x + lineWidth + 1, y + LINE, BACKGROUND);
			}
			g.text(MC.font, line, x, y + 1, -1);
		}
	}
}
