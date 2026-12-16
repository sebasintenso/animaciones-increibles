package com.animacionesincreibles.anim;

/**
 * Huesos del modelo de jugador de Java que se pueden animar (con su posición de reposo en píxeles,
 * ejes de Java: Y hacia abajo). root/waist/head_scale de Bedrock no existen en Java: se resuelven en el solver.
 */
public enum Bone {
    HEAD(0, 0, 0),
    BODY(0, 0, 0),
    RIGHT_ARM(-5, 2, 0),
    LEFT_ARM(5, 2, 0),
    RIGHT_LEG(-1.9, 12, 0),
    LEFT_LEG(1.9, 12, 0);

    public static final int COUNT = values().length;

    public final double restX, restY, restZ;

    Bone(double restX, double restY, double restZ) {
        this.restX = restX;
        this.restY = restY;
        this.restZ = restZ;
    }

    public static Bone fromBedrock(String name) {
        return switch (name) {
            case "head" -> HEAD;
            case "body" -> BODY;
            case "right_arm" -> RIGHT_ARM;
            case "left_arm" -> LEFT_ARM;
            case "right_leg" -> RIGHT_LEG;
            case "left_leg" -> LEFT_LEG;
            default -> null;
        };
    }
}
