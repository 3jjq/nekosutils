package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.feature.WorldLines;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
abstract class EntityHitboxDebugRendererMixin {
	@Inject(method = "showHitboxes", at = @At("HEAD"), cancellable = true)
	private void nekosutils$customHitbox(Entity entity, float partialTick, boolean serverEntity, CallbackInfo ci) {
		if (Settings.HITBOX.on() && !serverEntity) {
			WorldLines.hitbox(entity, partialTick);
			ci.cancel();
		}
	}
}
