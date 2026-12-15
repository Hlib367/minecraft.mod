package com.example.modminecraft.client.mixin;

import com.example.modminecraft.client.FullbrightState;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** While Fullbright is on, Night Vision strength is always full. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Inject(method = "getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F",
			at = @At("HEAD"), cancellable = true)
	private static void modminecraft$fullbrightScale(LivingEntity entity, float partialTick,
			CallbackInfoReturnable<Float> cir) {
		if (FullbrightState.isEnabled()) {
			cir.setReturnValue(1.0F);
		}
	}
}
