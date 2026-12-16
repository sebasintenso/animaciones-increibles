package com.animacionesincreibles.mixin;

import com.animacionesincreibles.client.PlayerPoseApplier;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Modelos de armadura (y demás HumanoidModel que no son el del jugador): reciben la misma pose que la skin. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void animacionesIncreibles$applyToArmor(HumanoidRenderState state, CallbackInfo ci) {
        Object self = this;
        if (self instanceof PlayerModel) return; // el jugador ya lo anima PlayerModelMixin
        if (!(state instanceof AvatarRenderState avatar)) return; // solo jugadores, no zombis ni soportes de armadura
        PlayerPoseApplier.apply((HumanoidModel<?>) self, avatar);
    }
}
