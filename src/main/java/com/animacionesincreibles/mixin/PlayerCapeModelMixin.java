package com.animacionesincreibles.mixin;

import com.animacionesincreibles.client.PlayerPoseApplier;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hace que la capa siga la espalda cuando el cuerpo se inclina y se adelanta. */
@Mixin(PlayerCapeModel.class)
public abstract class PlayerCapeModelMixin {
    @SuppressWarnings("rawtypes")
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"), require = 0)
    private void animacionesIncreibles$followBody(AvatarRenderState state, CallbackInfo ci) {
        PlayerPoseApplier.applyCape((Model) (Object) this, state);
    }
}
