package madoku.craft.mixin.pet;

import madoku.craft.java.pet.PetComponentsAPIManager.PetHolder;
import madoku.craft.java.pet.PetComponentsAPIManager.PetInventory;
import madoku.craft.java.core.json.JSONAPIManager;
import madoku.craft.java.core.rarity.RarityAPIManager;
import madoku.craft.java.pet.PetEntitiesAPIManager;
import madoku.craft.java.pet.PetHagAPIManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PetInventoryMixin implements PetHolder {
	@Unique
	private final PetInventory madokuCraft$petInventory = madokuCraft$createPetInventory();

	@Override
	public PetInventory madokuCraft$getPetInventory() {
		return madokuCraft$petInventory;
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void madokuCraft$savePets(CompoundTag output, CallbackInfo ci) {
		for (int slot = 0; slot < madokuCraft$petInventory.getContainerSize(); slot++) {
			ItemStack stack = madokuCraft$petInventory.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}

			ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
			if (itemId == null) {
				continue;
			}
			output.putString(madokuCraft$slotKey(slot), itemId.toString());
			output.putInt(madokuCraft$slotLevelKey(slot), PetEntitiesAPIManager.petLevel(stack));
			output.putInt(madokuCraft$slotCountKey(slot), stack.getCount());
			RarityAPIManager.Tier rarity = RarityAPIManager.detectAppliedRarity(stack);
			if (rarity != null) {
				output.putString(madokuCraft$slotRarityKey(slot), rarity.id());
			}
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void madokuCraft$loadPets(CompoundTag input, CallbackInfo ci) {
		madokuCraft$petInventory.runBulkUpdate(() -> {
			for (int slot = 0; slot < madokuCraft$petInventory.getContainerSize(); slot++) {
				String itemId = madokuCraft$getStringOr(input, madokuCraft$slotKey(slot), "");
				if (itemId.isBlank()) {
					madokuCraft$petInventory.setItem(slot, ItemStack.EMPTY);
					continue;
				}

				ResourceLocation identifier = ResourceLocation.tryParse(
					JSONAPIManager.normalizeRegistryIdentifierForLookup(itemId)
				);
				Item item = identifier == null ? null : BuiltInRegistries.ITEM.get(identifier);
				if (item == null) {
					madokuCraft$petInventory.setItem(slot, ItemStack.EMPTY);
					continue;
				}

				ItemStack stack = new ItemStack(item, Math.max(1, madokuCraft$getIntOr(input, madokuCraft$slotCountKey(slot), 1)));
				if (PetEntitiesAPIManager.isValid(stack)) {
					PetEntitiesAPIManager.setPetLevel(stack, madokuCraft$getIntOr(input, madokuCraft$slotLevelKey(slot), 1));
					madokuCraft$restoreRarity(stack, madokuCraft$getStringOr(input, madokuCraft$slotRarityKey(slot), ""));
					PetHagAPIManager.applyLore(stack);
					madokuCraft$petInventory.setItem(slot, stack);
				} else {
					madokuCraft$petInventory.setItem(slot, ItemStack.EMPTY);
				}
			}
		});
		madokuCraft$restoreLegacyUpgradeItems(input);
	}

	@Unique
	private static String madokuCraft$slotKey(int slot) {
		return "MadokuPets." + slot;
	}

	@Unique
	private static String madokuCraft$slotLevelKey(int slot) {
		return "MadokuPets." + slot + ".level";
	}

	@Unique
	private static String madokuCraft$slotCountKey(int slot) {
		return "MadokuPets." + slot + ".count";
	}

	@Unique
	private static String madokuCraft$slotRarityKey(int slot) {
		return "MadokuPets." + slot + ".rarity";
	}

	@Unique
	private static void madokuCraft$restoreRarity(ItemStack stack, String rarityId) {
		RarityAPIManager.Tier rarity = RarityAPIManager.fromString(rarityId);
		if (rarity != null) {
			RarityAPIManager.applyConfiguredRarity(stack, rarity);
		}
	}

	@Unique
	private void madokuCraft$restoreLegacyUpgradeItems(CompoundTag input) {
		if (!((Object) this instanceof ServerPlayer)) return;
		Player player = (Player) (Object) this;
		for (int slot = PetEntitiesAPIManager.SLOT_COUNT; slot < PetEntitiesAPIManager.SLOT_COUNT + 4; slot++) {
			String itemId = madokuCraft$getStringOr(input, madokuCraft$slotKey(slot), "");
			if (itemId.isBlank()) continue;

			ResourceLocation identifier = ResourceLocation.tryParse(JSONAPIManager.normalizeRegistryIdentifierForLookup(itemId));
			Item item = identifier == null ? null : BuiltInRegistries.ITEM.get(identifier);
			if (item == null) continue;

			ItemStack stack = new ItemStack(item, Math.max(1, madokuCraft$getIntOr(input, madokuCraft$slotCountKey(slot), 1)));
			if (PetEntitiesAPIManager.isValid(stack)) {
				PetEntitiesAPIManager.setPetLevel(stack, madokuCraft$getIntOr(input, madokuCraft$slotLevelKey(slot), 1));
				madokuCraft$restoreRarity(stack, madokuCraft$getStringOr(input, madokuCraft$slotRarityKey(slot), ""));
				PetHagAPIManager.applyLore(stack);
			}
			player.getInventory().placeItemBackInInventory(stack);
		}
	}

	@Unique
	private static String madokuCraft$getStringOr(CompoundTag tag, String key, String fallback) {
		return tag != null && tag.contains(key) ? tag.getString(key) : fallback;
	}

	@Unique
	private static int madokuCraft$getIntOr(CompoundTag tag, String key, int fallback) {
		return tag != null && tag.contains(key) ? tag.getInt(key) : fallback;
	}

	@Unique
	private PetInventory madokuCraft$createPetInventory() {
		PetInventory inventory = new PetInventory();
		inventory.setChangeListener(() -> {
			if ((Object) this instanceof ServerPlayer serverPlayer) {
				PetEntitiesAPIManager.onInventoryChanged(serverPlayer);
			}
		});
		return inventory;
	}
}


