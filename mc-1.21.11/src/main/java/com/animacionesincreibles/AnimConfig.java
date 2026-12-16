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

    /**
     * Cuando una animación inclina el hueso "body" (agacharse), en Bedrock los brazos y la cabeza son hijos del
     * cuerpo y lo siguen. En Java son piezas sueltas, así que se emula la jerarquía: el cuerpo gira alrededor
     * de la cadera y arrastra brazos y cabeza. Pon false para volver al comportamiento anterior.
     */
    public static final boolean EMULATE_BODY_HIERARCHY = true;

    /** Altura de la cadera en píxeles (pivote de la inclinación del cuerpo). 12 = cadera. Prueba 0 si ves el cuerpo "despegado" de las piernas. */
    public static final double HIP_PIVOT_Y = 12.0;

    // ---- Ajustes finos de la postura al agacharse (solo si EMULATE_BODY_HIERARCHY es true) ----

    /** Grados EXTRA de inclinación del cuerpo hacia adelante, sumados a los del JSON. Más = más doblado. 0 = exactamente el JSON. */
    public static final double SNEAK_EXTRA_LEAN_DEG = 10.0;

    /** Píxeles que baja el torso, la cabeza y los brazos (las piernas no se mueven). Más = más agachado. */
    public static final double SNEAK_TORSO_DROP_PX = 2.0;

    /** Grados extra que la cabeza se mete hacia el pecho. Más = cabeza más metida. */
    public static final double SNEAK_HEAD_TUCK_DEG = 10.0;

    /** Inclinación (grados) y bajada (px) del cuerpo al agacharse en vanilla; la capa se corrige respecto a estos valores. */
    public static final double VANILLA_CROUCH_LEAN_DEG = 28.6;
    public static final double VANILLA_CROUCH_DROP_PX = 3.2;

    /** Factor para convertir walkAnimationSpeed (0..1) de Minecraft a bloques/segundo de Bedrock. */
    public static final double GROUND_SPEED_FACTOR = 5.0;
}
