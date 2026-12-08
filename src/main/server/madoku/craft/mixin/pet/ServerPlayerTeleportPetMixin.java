package madoku.craft.mixin.pet;

import madoku.craft.java.pet.PetAPIManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.RelativeMovement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerTeleportPetMixin {
	@Inject(method = "teleportTo(DDD)V", at = @At("TAIL"))
	private void madokuCraft$reconcilePetsAfterAbsoluteTeleport(
		double x,
		double y,
		double z,
		CallbackInfo ci
	) {
		PetAPIManager.handlePlayerTeleport((ServerPlayer) (Object) this);
	}

	@Inject(method = "teleportRelative(DDD)V", at = @At("TAIL"))
	private void madokuCraft$reconcilePetsAfterRelativeTeleport(
		double x,
		double y,
		double z,
		CallbackInfo ci
	) {
		PetAPIManager.handlePlayerTeleport((ServerPlayer) (Object) this);
	}

	@Inject(
		method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FF)Z",
		at = @At("TAIL")
	)
	private void madokuCraft$reconcilePetsAfterLevelTeleport(
		ServerLevel level,
		double x,
		double y,
		double z,
		Set<RelativeMovement> relative,
		float yaw,
		float pitch,
		CallbackInfoReturnable<Boolean> cir
	) {
		if (cir.getReturnValue()) {
			PetAPIManager.handlePlayerTeleport((ServerPlayer) (Object) this);
		}
	}

}

