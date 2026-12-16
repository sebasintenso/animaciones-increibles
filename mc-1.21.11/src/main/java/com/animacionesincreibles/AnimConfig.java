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

    /** Capa al agacharse: grados que se separa el borde de abajo de la capa de la espalda (0 = totalmente pegada al torso). */
    public static final double CAPE_FLARE_DEG = 3.0;

    /** Capa al agacharse: píxeles extra hacia atrás (positivo = más separada de la espalda, negativo = más metida). */
    public static final double CAPE_EXTRA_BACK_PX = 0.0;

    /** Factor para convertir walkAnimationSpeed (0..1) de Minecraft a bloques/segundo de Bedrock. */
    public static final double GROUND_SPEED_FACTOR = 5.0;
}
