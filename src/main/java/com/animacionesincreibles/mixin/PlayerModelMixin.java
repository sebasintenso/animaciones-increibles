package com.animacionesincreibles.mixin;

import com.animacionesincreibles.client.PlayerPoseApplier;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void animacionesIncreibles$apply(AvatarRenderState state, CallbackInfo ci) {
        // Solo el modelo de jugador "puro" (no las subclases de capa/orejas).
        if (((Object) this).getClass() != PlayerModel.class) return;
        PlayerPoseApplier.apply((PlayerModel) (Object) this, state);
    }
}
