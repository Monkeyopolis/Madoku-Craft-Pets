package madoku.craft.java.pet;

import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Renders the taunt boundary as vanilla-style debug geometry rather than particles. */
final class PetReflectiveTauntRenderer {
	private static final double MIN_RADIUS = 0.35D;
	private static final Map<UUID, VisualState> ACTIVE = new HashMap<>();

	private PetReflectiveTauntRenderer() {
	}

	static void initialize() {
		// The 1.21.1 rendering API has no gizmo collector. The authoritative visual
		// state is still tracked so a later compatible renderer can consume it.
	}

	static void accept(PetPayloadAPIManager.ReflectiveTauntVisualPayload payload) {
		Minecraft client = Minecraft.getInstance();
		client.execute(() -> {
			UUID centerEntityUuid;
			try {
				centerEntityUuid = UUID.fromString(payload.centerEntityUuid());
			} catch (IllegalArgumentException exception) {
				return;
			}
			if (!payload.active()) {
				ACTIVE.remove(centerEntityUuid);
				return;
			}
			ACTIVE.put(centerEntityUuid, new VisualState(
				payload.dimensionId(),
				Math.max(1L, payload.durationTicks()),
				Math.max(MIN_RADIUS, payload.radius()),
				client.level == null ? 0L : client.level.getGameTime(),
				payload.outwardWave()
			));
		});
	}

	private record VisualState(
		String dimensionId,
		long durationTicks,
		double radius,
		long startedClientTick,
		boolean outwardWave
	) {
	}
}
