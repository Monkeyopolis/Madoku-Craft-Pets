package madoku.craft.java.pet;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.BatModel;
import net.minecraft.client.model.BeeModel;
import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.GoatModel;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.OcelotModel;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.RabbitModel;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.SilverfishModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Registers the client-side visual profiles for the neutral Madoku pet entity. */
public final class PetRendererManager {
	private PetRendererManager() {
	}

	public static void initialize() {
		EntityRendererRegistry.register(PetEntitiesManager.PET_ENTITY, MadokuPetRenderer::new);
	}

	private static final class MadokuPetRenderer extends EntityRenderer<MadokuPetEntity> {
		private final java.util.Map<String, PetModelProfile> profiles;

		MadokuPetRenderer(EntityRendererProvider.Context context) {
			super(context);
			shadowRadius = 0.35F;
			profiles = java.util.Map.ofEntries(
				profile("minecraft:bat", new BatModel(context.bakeLayer(ModelLayers.BAT)), "textures/entity/bat.png"),
				profile("minecraft:bee", new BeeModel<>(context.bakeLayer(ModelLayers.BEE)), "textures/entity/bee/bee.png"),
				profile("minecraft:chicken", new ChickenModel<>(context.bakeLayer(ModelLayers.CHICKEN)), "textures/entity/chicken/temperate_chicken.png"),
				profile("minecraft:cow", new CowModel<>(context.bakeLayer(ModelLayers.COW)), "textures/entity/cow/temperate_cow.png"),
				profile("minecraft:creeper", new CreeperModel<>(context.bakeLayer(ModelLayers.CREEPER)), "textures/entity/creeper/creeper.png"),
				profile("minecraft:donkey", new HorseModel<>(context.bakeLayer(ModelLayers.DONKEY)), "textures/entity/horse/donkey.png"),
				profile("minecraft:goat", new GoatModel<>(context.bakeLayer(ModelLayers.GOAT)), "textures/entity/goat/goat.png"),
				profile("minecraft:iron-golem", new IronGolemModel<>(context.bakeLayer(ModelLayers.IRON_GOLEM)), "textures/entity/iron_golem/iron_golem.png"),
				profile("minecraft:ocelot", new OcelotModel<>(context.bakeLayer(ModelLayers.OCELOT)), "textures/entity/cat/ocelot.png"),
				profile("minecraft:pig", new PigModel<>(context.bakeLayer(ModelLayers.PIG)), "textures/entity/pig/temperate_pig.png"),
				profile("minecraft:rabbit", new RabbitModel<>(context.bakeLayer(ModelLayers.RABBIT)), "textures/entity/rabbit/brown.png"),
				profile("minecraft:sheep", new SheepModel<>(context.bakeLayer(ModelLayers.SHEEP)), "textures/entity/sheep/sheep.png"),
				profile("minecraft:silverfish", new SilverfishModel<>(context.bakeLayer(ModelLayers.SILVERFISH)), "textures/entity/silverfish.png"),
				profile("minecraft:skeleton", new SkeletonModel<>(context.bakeLayer(ModelLayers.SKELETON)), "textures/entity/skeleton/skeleton.png"),
				profile("minecraft:spider", new SpiderModel<>(context.bakeLayer(ModelLayers.SPIDER)), "textures/entity/spider/spider.png"),
				profile("minecraft:zombie", new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), "textures/entity/zombie/zombie.png"),
				profile("minecraft:wolf", new WolfModel<>(context.bakeLayer(ModelLayers.WOLF)), "textures/entity/wolf/wolf.png")
			);
		}

		@Override
		public ResourceLocation getTextureLocation(MadokuPetEntity entity) {
			return ResourceLocation.withDefaultNamespace("textures/entity/pig/temperate_pig.png");
		}

		@Override
		public void render(MadokuPetEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
			MultiBufferSource buffer, int packedLight) {
			PetModelProfile profile = profiles.get(PetConfigManager.normalizePetId(entity.petId()));
			if (profile == null) {
				super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
				return;
			}
			poseStack.pushPose();
			poseStack.scale(entity.getScale(), entity.getScale(), entity.getScale());
			poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.getYRot()));
			poseStack.scale(-1.0F, -1.0F, 1.0F);
			poseStack.translate(0.0F, -1.501F, 0.0F);
			profile.render(poseStack, buffer, packedLight);
			poseStack.popPose();
		}

		private static java.util.Map.Entry<String, PetModelProfile> profile(String id, EntityModel<?> model, String path) {
			return java.util.Map.entry(id, new PetModelProfile(model, ResourceLocation.fromNamespaceAndPath("minecraft", path)));
		}
	}

	private record PetModelProfile(EntityModel<?> model, ResourceLocation texture) {
		private void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
			model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(texture)), packedLight,
				OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		}
	}
}
