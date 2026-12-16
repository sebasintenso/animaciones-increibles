package com.animacionesincreibles.client;

import static com.animacionesincreibles.AnimacionesIncreibles.LOGGER;
import static com.animacionesincreibles.AnimacionesIncreibles.MOD_ID;

import com.animacionesincreibles.anim.BedrockAnimation;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Carga todos los assets/animaciones_increibles/animations/*.json (del mod y de cualquier resource pack).
 * Si dos archivos definen la misma animación, gana el que va después por orden alfabético.
 */
public final class AnimationLibrary {
    private static volatile Map<String, BedrockAnimation> animations = Map.of();

    private AnimationLibrary() {}

    public static Map<String, BedrockAnimation> get() {
        return animations;
    }

    public static void reload(ResourceManager manager) {
        Map<String, BedrockAnimation> loaded = new LinkedHashMap<>();
        Map<Identifier, Resource> found = manager.listResources("animations",
                id -> id.getNamespace().equals(MOD_ID) && id.getPath().endsWith(".json"));
        List<Identifier> ids = new ArrayList<>(found.keySet());
        ids.sort(Comparator.comparing(Identifier::toString));
        for (Identifier id : ids) {
            try (BufferedReader reader = found.get(id).openAsReader()) {
                String text = reader.lines().collect(Collectors.joining("\n"));
                Map<String, BedrockAnimation> parsed = BedrockAnimation.parse(text);
                loaded.putAll(parsed);
                LOGGER.info("Cargadas {} animaciones desde {}", parsed.size(), id);
            } catch (Exception e) {
                LOGGER.error("No se pudo leer la animación {}", id, e);
            }
        }
        animations = loaded;
    }
}
