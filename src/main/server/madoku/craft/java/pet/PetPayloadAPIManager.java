package madoku.craft.java.pet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Public payload contracts used by the Madoku Pets network integration. */
public final class PetPayloadAPIManager {
	public record OpenPetMenuPayload() implements CustomPacketPayload {
		public static final Type<OpenPetMenuPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("madoku-craft", "open_pet_menu"));
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenPetMenuPayload> CODEC = StreamCodec.unit(new OpenPetMenuPayload());
		@Override public Type<OpenPetMenuPayload> type() { return TYPE; }
	}

	public record UpgradePetPayload() implements CustomPacketPayload {
		public static final Type<UpgradePetPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("madoku-craft", "upgrade_pet"));
		public static final StreamCodec<RegistryFriendlyByteBuf, UpgradePetPayload> CODEC = StreamCodec.unit(new UpgradePetPayload());
		@Override public Type<UpgradePetPayload> type() { return TYPE; }
	}

	public record PetInventoryPayload(List<ItemStack> slots) implements CustomPacketPayload {
		public static final Type<PetInventoryPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("madoku-craft", "pet_inventory"));
		public static final StreamCodec<RegistryFriendlyByteBuf, PetInventoryPayload> CODEC = StreamCodec.composite(
			ItemStack.OPTIONAL_LIST_STREAM_CODEC, PetInventoryPayload::slots,
			PetInventoryPayload::new
		);
		@Override public Type<PetInventoryPayload> type() { return TYPE; }
	}

	public record LeftClickAirPayload() implements CustomPacketPayload {
		public static final Type<LeftClickAirPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("madoku-craft", "pet_left_click_air"));
		public static final StreamCodec<RegistryFriendlyByteBuf, LeftClickAirPayload> CODEC = StreamCodec.unit(new LeftClickAirPayload());
		@Override public Type<LeftClickAirPayload> type() { return TYPE; }
	}

	public record ReflectiveTauntVisualPayload(
		String centerEntityUuid,
		String dimensionId,
		long durationTicks,
		double radius,
		boolean active,
		boolean outwardWave
	) implements CustomPacketPayload {
		public static final Type<ReflectiveTauntVisualPayload> TYPE =
			new Type<>(ResourceLocation.fromNamespaceAndPath("madoku-craft", "reflective_taunt_visual"));
		public static final StreamCodec<RegistryFriendlyByteBuf, ReflectiveTauntVisualPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.stringUtf8(64), ReflectiveTauntVisualPayload::centerEntityUuid,
			ByteBufCodecs.stringUtf8(128), ReflectiveTauntVisualPayload::dimensionId,
			ByteBufCodecs.VAR_LONG, ReflectiveTauntVisualPayload::durationTicks,
			ByteBufCodecs.DOUBLE, ReflectiveTauntVisualPayload::radius,
			ByteBufCodecs.BOOL, ReflectiveTauntVisualPayload::active,
			ByteBufCodecs.BOOL, ReflectiveTauntVisualPayload::outwardWave,
			ReflectiveTauntVisualPayload::new
		);

		@Override public Type<ReflectiveTauntVisualPayload> type() { return TYPE; }
	}

	public record PetAbilityHudPayload(
		int slot0Cooldown0, int slot0Cooldown1, int slot0Cooldown2,
		int slot1Cooldown0, int slot1Cooldown1, int slot1Cooldown2,
		int slot2Cooldown0, int slot2Cooldown1, int slot2Cooldown2,
		int slot3Cooldown0, int slot3Cooldown1, int slot3Cooldown2,
		int slot4Cooldown0, int slot4Cooldown1, int slot4Cooldown2
	) implements CustomPacketPayload {
		public static final Type<PetAbilityHudPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("madoku-craft", "pet_ability_hud"));
		// StreamCodec.composite has a 14-field limit; five slots with three cooldowns
		// each require a small explicit codec so slot 4 is not silently omitted.
		public static final StreamCodec<RegistryFriendlyByteBuf, PetAbilityHudPayload> CODEC = StreamCodec.of(
			(buffer, payload) -> {
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot0Cooldown0());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot0Cooldown1());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot0Cooldown2());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot1Cooldown0());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot1Cooldown1());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot1Cooldown2());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot2Cooldown0());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot2Cooldown1());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot2Cooldown2());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot3Cooldown0());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot3Cooldown1());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot3Cooldown2());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot4Cooldown0());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot4Cooldown1());
				ByteBufCodecs.VAR_INT.encode(buffer, payload.slot4Cooldown2());
			},
			buffer -> new PetAbilityHudPayload(
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer),
				ByteBufCodecs.VAR_INT.decode(buffer)
			)
		);
		public static PetAbilityHudPayload fromArray(int[] values) {
			int[] safe = values == null ? new int[PetAPIManager.SLOT_COUNT * PetAPIManager.MAX_ABILITY_COOLDOWNS_PER_PET] : values;
			return new PetAbilityHudPayload(
				valueAt(safe, 0), valueAt(safe, 1), valueAt(safe, 2),
				valueAt(safe, 3), valueAt(safe, 4), valueAt(safe, 5),
				valueAt(safe, 6), valueAt(safe, 7), valueAt(safe, 8),
				valueAt(safe, 9), valueAt(safe, 10), valueAt(safe, 11),
				valueAt(safe, 12), valueAt(safe, 13), valueAt(safe, 14)
			);
		}
		public int[] asArray() {
			return new int[] {
				slot0Cooldown0, slot0Cooldown1, slot0Cooldown2,
				slot1Cooldown0, slot1Cooldown1, slot1Cooldown2,
				slot2Cooldown0, slot2Cooldown1, slot2Cooldown2,
				slot3Cooldown0, slot3Cooldown1, slot3Cooldown2,
				slot4Cooldown0, slot4Cooldown1, slot4Cooldown2
			};
		}
		@Override public Type<PetAbilityHudPayload> type() { return TYPE; }
	}

	private PetPayloadAPIManager() { }
	private static int valueAt(int[] values, int index) { return index >= 0 && index < values.length ? Math.max(0, values[index]) : 0; }
}
