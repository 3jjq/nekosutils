package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.feature.ShieldTint;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
abstract class ItemInHandRendererMixin {
	@Inject(method = "renderItem", at = @At("HEAD"))
	private void nekosutils$startShield(LivingEntity entity, ItemStack stack, ItemDisplayContext context, PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
		if (context.firstPerson() && entity instanceof LocalPlayer player && stack.getItem() instanceof ShieldItem) {
			ShieldTint.current = ShieldTint.own(player, stack);
			// The caller restores the pose right after drawing the item.
			pose.translate(0, (Settings.SHIELD_HEIGHT.get() - 100) / 200F, 0);
		}
	}

	@Inject(method = "renderItem", at = @At("RETURN"))
	private void nekosutils$endShield(CallbackInfo ci) {
		ShieldTint.current = ShieldTint.NONE;
	}
}
