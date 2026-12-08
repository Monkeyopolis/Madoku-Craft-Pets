package madoku.craft.java.pet.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WitchRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Witch;

public class HagRenderer extends WitchRenderer {
	private static final ResourceLocation HAG_TEXTURE = ResourceLocation.fromNamespaceAndPath("madoku-craft", "textures/entities/hag.png");

	public HagRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public ResourceLocation getTextureLocation(Witch entity) {
		return HAG_TEXTURE;
	}
}
