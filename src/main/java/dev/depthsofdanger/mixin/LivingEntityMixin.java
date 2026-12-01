package dev.depthsofdanger.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.depthsofdanger.gameplay.Drinks;
import dev.depthsofdanger.gameplay.Hazards;
import dev.depthsofdanger.gameplay.Parry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Shadow
	protected ItemStack useItem;

	@Unique
	private ItemStack depthsofdanger$finishing = ItemStack.EMPTY;

	/** Parry: a block right after raising the shield staggers the attacker or returns the projectile. */
	@Inject(method = "applyItemBlocking", at = @At("RETURN"))
	private void depthsofdanger$parry(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
		Parry.onBlocked(level, (LivingEntity) (Object) this, source, cir.getReturnValueF());
	}

	/** Drinks quench thirst (and water cools heatstroke)... */
	@Inject(method = "completeUsingItem", at = @At("HEAD"))
	private void depthsofdanger$beforeDrink(CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		this.depthsofdanger$finishing = ItemStack.EMPTY;
		if (!self.level().isClientSide() && self.isUsingItem() && !this.useItem.isEmpty() && this.useItem.equals(self.getItemInHand(self.getUsedItemHand()))) {
			this.depthsofdanger$finishing = this.useItem.copy();
			Drinks.beforeFinish(self, this.depthsofdanger$finishing);
		}
	}

	/** ...and milk, once it has washed every effect away, leaves you Calm. */
	@Inject(method = "completeUsingItem", at = @At("RETURN"))
	private void depthsofdanger$afterDrink(CallbackInfo ci) {
		if (!this.depthsofdanger$finishing.isEmpty()) {
			Drinks.afterFinish((LivingEntity) (Object) this, this.depthsofdanger$finishing);
			this.depthsofdanger$finishing = ItemStack.EMPTY;
		}
	}

	/** Wet grass is slippery. */
	@ModifyExpressionValue(method = "travelInAir", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
	private float depthsofdanger$wetGrass(float original) {
		LivingEntity self = (LivingEntity) (Object) this;
		return Hazards.friction(self, self.getBlockPosBelowThatAffectsMyMovement(), original);
	}
}
