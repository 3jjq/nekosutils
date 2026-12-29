package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.config.Settings;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
	@Inject(method = "submitFire", at = @At("HEAD"))
	private static void nekosutils$lowerFire(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
		pose.pushPose();
		pose.translate(0, (Settings.FIRE.get() - 100) / 200F, 0);
	}

	@Inject(method = "submitFire", at = @At("RETURN"))
	private static void nekosutils$restoreFire(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
		pose.popPose();
	}

	@WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
	private void nekosutils$totemSize(PoseStack pose, float x, float y, float z, Operation<Void> original) {
		float size = Settings.TOTEM_SIZE.get() / 100F;
		original.call(pose, x * size, y * size, z * size);
	}
}
