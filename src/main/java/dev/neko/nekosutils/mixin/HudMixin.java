package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.config.Settings;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Hud.class)
abstract class HudMixin {
	@WrapOperation(method = "extractCrosshair", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
	private void nekosutils$crosshairColor(GuiGraphicsExtractor g, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (Settings.CROSSHAIR.on() && Minecraft.getInstance().crosshairPickEntity instanceof LivingEntity target && target.isAlive()) {
			// The normal crosshair inverts what is behind it, which would hide the color.
			g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, Settings.CROSSHAIR_COLOR.opaque());
		} else {
			original.call(g, pipeline, sprite, x, y, width, height);
		}
	}

	@ModifyVariable(method = "extractHearts", at = @At("HEAD"), argsOnly = true)
	private boolean nekosutils$heartBlink(boolean blink) {
		return blink && Settings.HEART_BLINK.on();
	}
}
