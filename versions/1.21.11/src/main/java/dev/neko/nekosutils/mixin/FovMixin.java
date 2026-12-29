package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.feature.Zoom;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
abstract class FovMixin {
	@ModifyReturnValue(method = "getFov", at = @At("RETURN"))
	private float nekosutils$zoom(float fov, @Local(argsOnly = true) boolean world) {
		// The hand uses its own field of view and stays as it is.
		return world ? Zoom.apply(fov) : fov;
	}
}
