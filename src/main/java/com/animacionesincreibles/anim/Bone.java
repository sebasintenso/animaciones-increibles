package com.animacionesincreibles.anim;

/** Huesos del modelo de jugador de Java que se pueden animar. root/waist/head_scale de Bedrock se ignoran. */
public enum Bone {
    HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG;

    public static final int COUNT = values().length;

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
