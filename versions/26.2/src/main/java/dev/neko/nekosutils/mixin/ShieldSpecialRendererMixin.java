package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.feature.ShieldTint;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.core.component.DataComponentMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ShieldSpecialRenderer.class)
abstract class ShieldSpecialRendererMixin {
	@Unique
	private static final String SUBMIT = "submit(Lnet/minecraft/core/component/DataComponentMap;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V";

	// Banner patterns would cover the color, so they are left out while it shows.
	@ModifyVariable(method = SUBMIT, at = @At("HEAD"), argsOnly = true)
	private DataComponentMap nekosutils$hidePattern(DataComponentMap components) {
		return ShieldTint.current == ShieldTint.NONE ? components : null;
	}

	@ModifyArg(method = SUBMIT, index = 5, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;IIILnet/minecraft/client/resources/model/sprite/SpriteId;Lnet/minecraft/client/resources/model/sprite/SpriteGetter;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"))
	private int nekosutils$tint(int color) {
		return ShieldTint.current;
	}
}
