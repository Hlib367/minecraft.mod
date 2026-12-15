package com.example.modminecraft.client.mixin;

import com.example.modminecraft.client.FullbrightState;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** While Fullbright is on, the local player counts as having Night Vision. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "hasEffect(Lnet/minecraft/core/Holder;)Z", at = @At("HEAD"), cancellable = true)
	private void modminecraft$fullbrightNightVision(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
		if (FullbrightState.isEnabled()
				&& effect.equals(MobEffects.NIGHT_VISION)
				&& (Object) this == Minecraft.getInstance().player) {
			cir.setReturnValue(true);
		}
	}
}
