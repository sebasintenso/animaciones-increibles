package com.veryrareanimations.client;

import static com.veryrareanimations.VeryRareAnimations.MOD_ID;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

public final class VeryRareAnimationsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public ResourceLocation getFabricId() {
                        return ResourceLocation.fromNamespaceAndPath(MOD_ID, "animations");
                    }

                    @Override
                    public void onResourceManagerReload(ResourceManager manager) {
                        AnimationLibrary.reload(manager);
                    }
                });
    }
}
