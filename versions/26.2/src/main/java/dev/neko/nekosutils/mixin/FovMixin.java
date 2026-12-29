package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.feature.Zoom;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
abstract class FovMixin {
	@ModifyReturnValue(method = "calculateFov", at = @At("RETURN"))
	private float nekosutils$zoom(float fov) {
		return Zoom.apply(fov);
	}
}
