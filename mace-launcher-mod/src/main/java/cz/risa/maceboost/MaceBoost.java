package cz.risa.maceboost;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;

public final class MaceBoost implements ModInitializer {
	private static final double LAUNCH_VELOCITY = 1.0;
	private static final Map<UUID, ItemStack> RETAINED_MACES = new HashMap<>();
	private static final Set<UUID> INVENTORY_FULL_NOTIFIED = new HashSet<>();

	@Override
	public void onInitialize() {
		ServerPlayerEvents.JOIN.register(MaceBoost::restoreRetainedMace);
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> restoreRetainedMace(newPlayer));
		ServerTickEvents.END_SERVER_TICK.register(server ->
				server.getPlayerList().getPlayers().forEach(MaceBoost::ensureMace));

		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, damageSource, damageAmount) -> {
			if (entity instanceof ServerPlayer player) {
				ItemStack mace = findMace(player);
				if (mace != null) {
					RETAINED_MACES.put(player.getUUID(), mace.copy());
				}
			}
			return true;
		});
		ServerLivingEntityEvents.AFTER_DEATH.register(MaceBoost::grantRandomEnchantment);

		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (player.isSpectator() || !player.getItemInHand(hand).is(Items.MACE)) {
				return InteractionResult.PASS;
			}

			if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
				Vec3 velocity = serverPlayer.getDeltaMovement();
				serverPlayer.setDeltaMovement(velocity.x, LAUNCH_VELOCITY, velocity.z);
				serverPlayer.hurtMarked = true;
			}

			return InteractionResult.SUCCESS;
		});
	}

	private static void ensureMace(ServerPlayer player) {
		UUID playerId = player.getUUID();
		if (findMace(player) != null) {
			RETAINED_MACES.remove(playerId);
			INVENTORY_FULL_NOTIFIED.remove(playerId);
			return;
		}

		ItemStack mace = RETAINED_MACES.get(playerId);
		if (mace == null) {
			mace = new ItemStack(Items.MACE);
		}
		if (storeMace(player, mace)) {
			RETAINED_MACES.remove(playerId);
			INVENTORY_FULL_NOTIFIED.remove(playerId);
		} else if (INVENTORY_FULL_NOTIFIED.add(playerId)) {
			player.sendSystemMessage(Component.literal("Uvolni místo v inventáři pro svůj palcát."));
		}
	}

	private static void restoreRetainedMace(ServerPlayer player) {
		ensureMace(player);
	}

	private static boolean storeMace(ServerPlayer player, ItemStack mace) {
		if (player.getInventory().add(mace)) {
			return true;
		}
		if (player.getOffhandItem().isEmpty()) {
			player.setItemSlot(EquipmentSlot.OFFHAND, mace);
			return true;
		}
		return false;
	}

	private static ItemStack findMace(ServerPlayer player) {
		ItemStack mainHand = player.getMainHandItem();
		if (mainHand.is(Items.MACE)) {
			return mainHand;
		}

		ItemStack offHand = player.getOffhandItem();
		if (offHand.is(Items.MACE)) {
			return offHand;
		}

		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);
			if (stack.is(Items.MACE)) {
				return stack;
			}
		}

		return null;
	}

	private static void grantRandomEnchantment(
			LivingEntity deadEntity,
			DamageSource damageSource
	) {
		if (!(damageSource.getEntity() instanceof ServerPlayer player) || deadEntity == player) {
			return;
		}

		ensureMace(player);
		ItemStack mace = findMace(player);
		if (mace == null) {
			return;
		}

		List<Holder.Reference<Enchantment>> enchantments =
				player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements().toList();
		if (enchantments.isEmpty()) {
			throw new IllegalStateException("The enchantment registry is empty.");
		}

		Holder.Reference<Enchantment> enchantment = enchantments.get(player.getRandom().nextInt(enchantments.size()));
		int level = player.getRandom().nextInt(enchantment.value().getMaxLevel()) + 1;
		mace.enchant(enchantment, level);
	}
}
