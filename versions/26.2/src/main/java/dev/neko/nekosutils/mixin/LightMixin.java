package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.config.Settings;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
abstract class LightMixin {
	@Inject(method = "extract", at = @At("TAIL"))
	private void nekosutils$fullbright(LightmapRenderState state, float partialTick, CallbackInfo ci) {
		if (state.needsUpdate && Settings.FULLBRIGHT.on()) {
			state.ambientColor = LightmapRenderStateExtractor.WHITE;
		}
	}
}
