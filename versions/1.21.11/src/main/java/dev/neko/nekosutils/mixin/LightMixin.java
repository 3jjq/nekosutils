package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.config.Settings;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Replaces all light with full white ambient light, which the light shader reads as its first number and last color. */
@Mixin(LightTexture.class)
abstract class LightMixin {
	@ModifyArg(method = "updateLightTexture", at = @At(value = "INVOKE", ordinal = 0, target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;"))
	private float nekosutils$ambientStrength(float strength) {
		return Settings.FULLBRIGHT.on() ? 1 : strength;
	}

	@ModifyArg(method = "updateLightTexture", at = @At(value = "INVOKE", ordinal = 1, target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;"))
	private Vector3fc nekosutils$ambientColor(Vector3fc color) {
		return Settings.FULLBRIGHT.on() ? new Vector3f(1) : color;
	}
}
