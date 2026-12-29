package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.config.Settings;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ChatComponent.class)
abstract class ChatComponentMixin {
	@ModifyConstant(method = {"addMessageToDisplayQueue", "addMessageToQueue", "addRecentChat"}, constant = @Constant(intValue = 100))
	private int nekosutils$historyLength(int length) {
		return Math.max(length, Settings.CHAT_HISTORY.get());
	}
}
