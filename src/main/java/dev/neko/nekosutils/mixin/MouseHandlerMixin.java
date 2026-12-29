package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.feature.Zoom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void nekosutils$scroll(long window, double x, double y, CallbackInfo ci) {
		if (window != minecraft.getWindow().handle() || minecraft.gui.screen() != null || minecraft.player == null) {
			return;
		}
		if (Zoom.scroll(y) || Settings.NO_SCROLL.on() && !minecraft.player.isSpectator()) {
			ci.cancel();
		}
	}

	@ModifyArg(method = "turnPlayer", index = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
	private double nekosutils$zoomTurnX(double x) {
		return Zoom.turn(x);
	}

	@ModifyArg(method = "turnPlayer", index = 1, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
	private double nekosutils$zoomTurnY(double y) {
		return Zoom.turn(y);
	}
}
