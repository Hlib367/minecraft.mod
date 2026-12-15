package com.example.modzoomify.client.mixin;

import com.example.modzoomify.client.ZoomState;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** While zoom is held, the field of view is divided by 4 (about 4x zoom). */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@ModifyReturnValue(method = "getFov(Lnet/minecraft/client/Camera;FZ)F", at = @At("RETURN"))
	private float modzoomify$zoom(float original) {
		return ZoomState.isZooming() ? original / 4.0F : original;
	}
}
