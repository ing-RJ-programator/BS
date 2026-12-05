package cz.risa.maceboost.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Mixin(LivingEntity.class)
abstract class LivingEntityDropMixin {
	@Inject(
			method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;",
			at = @At("HEAD"),
			cancellable = true
	)
	private void maceboost$preventMaceDrop(
			ItemStack stack,
			boolean throwRandomly,
			boolean retainOwnership,
			CallbackInfoReturnable<ItemEntity> callback
	) {
		if (stack.is(Items.MACE) && (Object) this instanceof Player player) {
			ItemStack returnedMace = stack.copy();
			if (!player.getInventory().add(returnedMace) && player.getOffhandItem().isEmpty()) {
				player.setItemSlot(EquipmentSlot.OFFHAND, returnedMace);
			}
			callback.setReturnValue(null);
		}
	}
}
