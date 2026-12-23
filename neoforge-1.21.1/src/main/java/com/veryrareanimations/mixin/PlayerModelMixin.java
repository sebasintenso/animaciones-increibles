package com.veryrareanimations.mixin;

import com.veryrareanimations.client.PlayerPoseApplier;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin<T extends LivingEntity> {
    @Shadow @Final private ModelPart cloak;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void veryRareAnimations$apply(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                                          float netHeadYaw, float headPitch, CallbackInfo ci) {
        // Solo jugadores (el piglin también usa este modelo).
        if (!(entity instanceof Player)) return;
        PlayerPoseApplier.apply((PlayerModel<?>) (Object) this, entity, this.cloak,
                limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }
}
