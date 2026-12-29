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
	private static final String SUBMIT = "submit(Lnet/minecraft/core/component/DataComponentMap;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V";

	// Banner patterns would cover the color, so they are left out while it shows.
	@ModifyVariable(method = SUBMIT, at = @At("HEAD"), argsOnly = true)
	private DataComponentMap nekosutils$hidePattern(DataComponentMap components) {
		return ShieldTint.current == ShieldTint.NONE ? components : null;
	}

	@ModifyArg(method = SUBMIT, index = 8, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModelPart(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ZZILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;I)V"))
	private int nekosutils$tint(int color) {
		return ShieldTint.current;
	}
}
