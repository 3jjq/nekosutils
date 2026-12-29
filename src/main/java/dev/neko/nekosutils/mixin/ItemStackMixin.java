package dev.neko.nekosutils.mixin;

import dev.neko.nekosutils.feature.ShulkerPreview;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Optional;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
abstract class ItemStackMixin {
	@ModifyReturnValue(method = "getTooltipImage", at = @At("RETURN"))
	private Optional<TooltipComponent> nekosutils$shulkerPreview(Optional<TooltipComponent> original) {
		return original.isPresent() ? original : ShulkerPreview.of((ItemStack) (Object) this);
	}

	// The preview replaces the short text list of contents.
	@Inject(method = "addToTooltip", at = @At("HEAD"), cancellable = true)
	private void nekosutils$hideContentsText(CallbackInfo ci, @Local(argsOnly = true) DataComponentType<?> type) {
		if (type == DataComponents.CONTAINER && ShulkerPreview.of((ItemStack) (Object) this).isPresent()) {
			ci.cancel();
		}
	}
}
