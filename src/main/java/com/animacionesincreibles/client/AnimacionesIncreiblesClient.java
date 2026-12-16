package com.animacionesincreibles.client;

import static com.animacionesincreibles.AnimacionesIncreibles.MOD_ID;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public final class AnimacionesIncreiblesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                Identifier.fromNamespaceAndPath(MOD_ID, "animations"),
                (ResourceManagerReloadListener) AnimationLibrary::reload);
    }
}
