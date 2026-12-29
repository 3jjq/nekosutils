package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.feature.Cooldowns;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemCooldowns.class)
abstract class ItemCooldownsMixin {
	@Inject(method = "addCooldown(Lnet/minecraft/resources/Identifier;I)V", at = @At("TAIL"))
	private void nekosutils$rememberLength(Identifier group, int ticks, CallbackInfo ci) {
		Cooldowns.started((ItemCooldowns) (Object) this, group, ticks);
	}
}
