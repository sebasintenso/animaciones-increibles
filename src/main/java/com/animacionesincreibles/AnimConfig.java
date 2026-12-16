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

    /**
     * Grados que la cabeza se inclina hacia adelante al agacharse, ENCIMA de lo que dice el JSON
     * (en el JSON la cabeza queda casi recta: body 25.5 menos head_scale 25). 0 = exactamente el JSON.
     * Más = cabeza más agachada, menos = más recta.
     */
    public static final double SNEAK_HEAD_TILT_DEG = 20.0;

    /** Ajuste fino de la capa al agacharse: píxeles extra hacia atrás (positivo = más separada de la espalda). */
    public static final double CAPE_EXTRA_BACK_PX = 0.0;

    /** Sentido en que la capa gira con la inclinación del cuerpo. Si la ves separarse de la espalda, prueba con 1.0. */
    public static final double CAPE_ROT_SIGN = -1.0;

    /** Inclinación (grados) y bajada (px) del cuerpo al agacharse en vanilla; la capa se corrige respecto a estos valores. */
    public static final double VANILLA_CROUCH_LEAN_DEG = 28.6;
    public static final double VANILLA_CROUCH_DROP_PX = 3.2;

    /** Factor para convertir walkAnimationSpeed (0..1) de Minecraft a bloques/segundo de Bedrock. */
    public static final double GROUND_SPEED_FACTOR = 5.0;
}
