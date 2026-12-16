package com.animacionesincreibles;

/** Ajustes de compilación. Cámbialos aquí si algo se ve al revés en tu juego. */
public final class AnimConfig {
    private AnimConfig() {}

    /**
     * Aplica también las "position" de los huesos del JSON (desplazamientos en píxeles).
     * Apagado por defecto: el modelo de jugador de Java ya posiciona cuerpo/piernas al agacharse
     * y el rig de Bedrock tiene otra jerarquía, así que las rotaciones son lo que manda.
     */
    public static final boolean APPLY_POSITIONS = false;

    /** Factor para convertir walkAnimationSpeed (0..1) de Minecraft a bloques/segundo de Bedrock. */
    public static final double GROUND_SPEED_FACTOR = 5.0;
}
