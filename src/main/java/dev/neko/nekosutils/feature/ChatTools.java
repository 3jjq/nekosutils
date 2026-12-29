package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.config.Settings;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public final class ChatTools {
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

	private ChatTools() {
	}

	/** Changes how a new message looks in chat. */
	public static Component decorate(Component message) {
		String text = message.getString();
		BitSet marked = marks(text, words(), ownName());
		if (!marked.isEmpty()) {
			message = color(message, marked, Settings.HIGHLIGHT_COLOR.get());
			if (Settings.HIGHLIGHT_SOUND.on()) {
				Warnings.ping();
			}
		}
		if (Settings.TIMESTAMPS.on()) {
			message = Component.empty()
					.append(Component.literal("[" + LocalTime.now().format(TIME) + "] ").withStyle(ChatFormatting.GRAY))
					.append(message);
		}
		return message;
	}

	private static String ownName() {
		return Minecraft.getInstance().getUser().getName();
	}

	private static List<String> words() {
		List<String> words = new ArrayList<>(Settings.HIGHLIGHT_WORDS.entries());
		if (Settings.HIGHLIGHT_NAME.on()) {
			words.add(ownName());
		}
		return words;
	}

	/** Finds the characters to color. The sender's own name tag in front of a message does not count. */
	static BitSet marks(String text, List<String> words, String ownName) {
		BitSet marked = new BitSet();
		String tag = "<" + ownName + ">";
		int start = text.startsWith(tag) ? tag.length() : 0;
		String lower = text.toLowerCase(Locale.ROOT);
		// A few letters change length in lower case, which would shift every position after them.
		String searched = lower.length() == text.length() ? lower : text;
		for (String word : words) {
			String wanted = word.toLowerCase(Locale.ROOT);
			for (int at = searched.indexOf(wanted, start); at >= 0; at = searched.indexOf(wanted, at + wanted.length())) {
				int end = at + wanted.length();
				boolean whole = (at == 0 || !isWord(searched.charAt(at - 1))) && (end == searched.length() || !isWord(searched.charAt(end)));
				if (whole) {
					marked.set(at, end);
				}
			}
		}
		return marked;
	}

	private static boolean isWord(char c) {
		return Character.isLetterOrDigit(c) || c == '_';
	}

	private static Component color(Component message, BitSet marked, int color) {
		MutableComponent result = Component.empty();
		int[] position = {0};
		message.visit((Style style, String part) -> {
			int offset = position[0];
			for (int from = 0; from < part.length(); ) {
				boolean on = marked.get(offset + from);
				int next = on ? marked.nextClearBit(offset + from) : marked.nextSetBit(offset + from);
				int to = next < 0 ? part.length() : Math.min(part.length(), next - offset);
				result.append(Component.literal(part.substring(from, to)).setStyle(on ? style.withColor(color) : style));
				from = to;
			}
			position[0] += part.length();
			return Optional.empty();
		}, Style.EMPTY);
		return result;
	}
}
