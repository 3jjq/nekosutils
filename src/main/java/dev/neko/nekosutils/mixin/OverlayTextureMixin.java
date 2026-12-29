package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.feature.HitColor;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OverlayTexture.class)
abstract class OverlayTextureMixin {
	@Shadow
	@Final
	private DynamicTexture texture;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void nekosutils$hitColor(CallbackInfo ci) {
		HitColor.created(texture);
	}

	@Inject(method = "close", at = @At("HEAD"))
	private void nekosutils$closed(CallbackInfo ci) {
		HitColor.closed(texture);
	}
}
