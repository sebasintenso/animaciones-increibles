package com.veryrareanimations;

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

    /** Transición suave de 0.5 s al agacharse. false = la pose de agachado se aplica de golpe (sin transición). */
    public static final boolean SNEAK_ENTER_TRANSITION = false;

    /**
     * Cabeza al agacharse: la cabeza hereda la rotación del cuerpo (cuerpo * mirada), como en el mod de referencia.
     * Aquí puedes sumar grados EXTRA de inclinación hacia adelante (0 = solo lo que hereda del torso).
     */
    public static final double SNEAK_HEAD_EXTRA_TILT_DEG = 0.0;

    /** Cabeza al agacharse: píxeles extra hacia adelante y hacia abajo del pivote de la cabeza (0 = sigue al cuello tal cual). */
    public static final double SNEAK_HEAD_FORWARD_PX = 0.0;
    public static final double SNEAK_HEAD_DOWN_PX = 0.0;

    /**
     * Capa al agacharse: anclaje de la capa a lo largo de la espalda, en píxeles. Negativo = sube hacia los hombros/cuello,
     * positivo = baja. Si el borde de arriba de la capa nace a mitad del torso, hay que subirlo (negativo, ~ -6).
     */
    public static final double CAPE_PIVOT_Y_PX = -6.0;

    /** Capa al agacharse: grados que se separa el borde de abajo de la capa de la espalda (0 = totalmente pegada al torso). */
    public static final double CAPE_FLARE_DEG = 4.0;

    /** Capa al agacharse: píxeles extra hacia atrás (positivo = más separada de la espalda, negativo = más metida). */
    public static final double CAPE_EXTRA_BACK_PX = -2.5;

    /** Factor para convertir walkAnimationSpeed (0..1) de Minecraft a bloques/segundo de Bedrock. */
    public static final double GROUND_SPEED_FACTOR = 5.0;

    /**
     * Solo 1.21.1: inclinación (grados) con la que el juego dibuja la capa al agacharse (6 de base + 25 al agacharse).
     * Se usa para colocar la capa pegada a la espalda del cuerpo animado. Normalmente no hay que tocarlo.
     */
    public static final double CLOAK_LAYER_TILT_DEG = 31.0;
}
