package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.config.Settings;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@ModifyConstant(method = "bobHurt", constant = @Constant(doubleValue = 14.0))
	private double nekosutils$hurtCam(double degrees) {
		return degrees * Settings.HURT_CAM.get() / 100;
	}
}
