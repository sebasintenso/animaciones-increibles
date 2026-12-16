package com.animacionesincreibles.anim;

public enum HandPose {
    NONE, ITEM, BLOCK, BOW, TRIDENT, CROSSBOW_CHARGE, CROSSBOW_HOLD, SPYGLASS, HORN, BRUSH;

    /** Convierte el nombre de HumanoidModel.ArmPose de Minecraft (por nombre, para no depender del enum). */
    public static HandPose fromVanilla(String armPoseName) {
        return switch (armPoseName) {
            case "ITEM" -> ITEM;
            case "BLOCK" -> BLOCK;
            case "BOW_AND_ARROW" -> BOW;
            case "THROW_TRIDENT", "THROW_SPEAR" -> TRIDENT;
            case "CROSSBOW_CHARGE" -> CROSSBOW_CHARGE;
            case "CROSSBOW_HOLD" -> CROSSBOW_HOLD;
            case "SPYGLASS" -> SPYGLASS;
            case "TOOT_HORN" -> HORN;
            case "BRUSH" -> BRUSH;
            default -> NONE;
        };
    }
}
