package madoku.craft.java.pet.entity;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;

public final class MadokuEntitiesClient {
	private MadokuEntitiesClient() {
	}

	public static void initialize() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, MadokuEntities.HAG, HagRenderer::new);
	}
}
