package com.veryrareanimations.client;

import com.veryrareanimations.VeryRareAnimations;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

/** Punto de entrada de NeoForge: mod solo de cliente. */
@Mod(value = VeryRareAnimations.MOD_ID, dist = Dist.CLIENT)
public final class VeryRareAnimationsClient {
    public VeryRareAnimationsClient(IEventBus modBus) {
        modBus.addListener(VeryRareAnimationsClient::onRegisterReloadListeners);
    }

    private static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) AnimationLibrary::reload);
    }
}
