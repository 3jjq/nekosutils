package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.feature.WorldLines;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
abstract class DebugRendererMixin {
	@Inject(method = "emitGizmos", at = @At("TAIL"))
	private void nekosutils$hitRange(Frustum frustum, double x, double y, double z, float partialTick, CallbackInfo ci) {
		WorldLines.hitRange(partialTick);
	}
}
